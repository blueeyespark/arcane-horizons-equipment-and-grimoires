/* Preserve original addon behavior across the reviewed Iron particle/owner API migrations. */
var ADDON_API_TARGETS = [
    'com.havnnek.advspellarts.entity.RealHellfist',
    'com.havnnek.advspellarts.spells.nature.GroundSlamSpell',
    'org.yunz21.powerofthevoid.spells.orokin.ThermalSunderFireSpell',
    'org.yunz21.powerofthevoid.spells.orokin.ThermalSunderNewSpell',
    'org.yunz21.powerofthevoid.spells.orokin.ThermalSunderSpell',
    'com.gametechbc.iasspellbooks.entity.summons.SummonedChagrinSentry',
    'com.gametechbc.iasspellbooks.entity.summons.SummonedMobSpirit',
    'com.gametechbc.iasspellbooks.entity.summons.SummonedRagno',
    'com.gametechbc.iasspellbooks.entity.summons.SummonedSpiritHand'
];

function initializeCoreMod() {
    var O = Java.type('org.objectweb.asm.Opcodes');
    var Type = Java.type('org.objectweb.asm.Type');
    var LdcInsnNode = Java.type('org.objectweb.asm.tree.LdcInsnNode');
    var MethodInsnNode = Java.type('org.objectweb.asm.tree.MethodInsnNode');
    var HELPER = 'com/blueeyespark/schoolequipment/compat/IronAddonApiBridge';
    var PACKET = 'io/redspace/ironsspellbooks/network/spell/ClientboundParticleShockwave';
    var PACKET_ARGS = '(Lnet/minecraft/world/phys/Vec3;FLnet/minecraft/core/particles/ParticleType;)';
    var GETTER = 'Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;';
    var SUPPLIER = 'Ljava/util/function/Supplier;';
    var GOALS = {
        'GenericOwnerHurtByTargetGoal': ['hurtBy', '(Lnet/minecraft/world/entity/Mob;' + GETTER + ')V'],
        'GenericOwnerHurtTargetGoal': ['hurtTarget', '(Lnet/minecraft/world/entity/Mob;' + GETTER + ')V'],
        'GenericCopyOwnerTargetGoal': ['copyTarget', '(Lnet/minecraft/world/entity/PathfinderMob;' + GETTER + ')V'],
        'GenericFollowOwnerGoal': ['follow', '(Lnet/minecraft/world/entity/PathfinderMob;' + GETTER + 'DFFZF)V']
    };
    function nextReal(instruction) {
        var next = instruction.getNext();
        while (next != null && next.getOpcode() < 0) next = next.getNext();
        return next;
    }
    function goal(owner) {
        var prefix = 'io/redspace/ironsspellbooks/entity/mobs/goals/';
        return owner.indexOf(prefix) === 0 ? GOALS[owner.substring(prefix.length)] : null;
    }
    function patch(node) {
        var edits = [], goalCalls = 0, ownerLambdas = 0;
        var isSummon = String(node.name).indexOf('com/gametechbc/iasspellbooks/entity/summons/') === 0;
        try {
            for (var m = 0; m < node.methods.size(); m++) {
                var method = node.methods.get(m), allocations = [];
                for (var insn = method.instructions.getFirst(); insn != null; insn = insn.getNext()) {
                    var opcode = insn.getOpcode();
                    if (opcode === O.GETSTATIC && String(insn.owner) === 'io/redspace/ironsspellbooks/registries/ParticleRegistry'
                            && (String(insn.name) === 'BLOOD_PARTICLE' || String(insn.name) === 'FIRE_PARTICLE')) {
                        if (String(insn.desc) !== 'Lnet/minecraftforge/registries/RegistryObject;') continue;
                        var get = nextReal(insn);
                        if (get == null || get.getOpcode() !== O.INVOKEVIRTUAL
                                || String(get.owner) !== 'net/minecraftforge/registries/RegistryObject'
                                || String(get.name) !== 'get' || String(get.desc) !== '()Ljava/lang/Object;')
                            throw 'nonstandard particle supplier access';
                        edits.push({kind: 'particle', method: method, field: insn, get: get, name: String(insn.name)});
                    }
                    if (insn.bsm != null && String(insn.desc).substring(String(insn.desc).length - GETTER.length) === GETTER) {
                        var args = Java.from(insn.bsmArgs);
                        if (!isSummon || String(insn.name) !== 'get' || String(insn.bsm.getOwner()) !== 'java/lang/invoke/LambdaMetafactory'
                                || String(insn.bsm.getName()) !== 'metafactory' || args.length !== 3
                                || String(args[1].getOwner()) !== String(node.name) || String(args[1].getName()) !== 'getSummoner'
                                || String(args[1].getDesc()) !== '()Lnet/minecraft/world/entity/LivingEntity;')
                            throw 'nonstandard live owner lambda';
                        edits.push({kind: 'lambda', instruction: insn}); ownerLambdas++;
                    }
                    if (opcode === O.NEW && (String(insn.desc) === PACKET || (isSummon && goal(String(insn.desc)) != null))) {
                        var dup = nextReal(insn);
                        if (dup == null || dup.getOpcode() !== O.DUP) throw 'nonstandard native allocation';
                        allocations.push({owner: String(insn.desc), allocation: insn, dup: dup});
                    }
                    if (allocations.length > 0 && (insn.getType() === 7 || opcode === O.TABLESWITCH || opcode === O.LOOKUPSWITCH))
                        throw 'branch during native allocation';
                    if (opcode !== O.INVOKESPECIAL || String(insn.name) !== '<init>') continue;
                    var owner = String(insn.owner), contract = goal(owner);
                    if (owner !== PACKET && !(isSummon && contract != null && String(insn.desc).indexOf(GETTER) >= 0)) continue;
                    var allocation = allocations.pop();
                    if (allocation == null || allocation.owner !== owner) throw 'unpaired native allocation';
                    var descriptor, factory;
                    if (owner === PACKET) {
                        if (String(insn.desc) !== PACKET_ARGS + 'V') throw 'changed shockwave constructor';
                        descriptor = PACKET_ARGS + 'Ljava/lang/Object;'; factory = 'shockwave';
                    } else {
                        if (String(insn.desc) !== contract[1]) throw 'changed native owner-goal constructor';
                        descriptor = String(insn.desc).replace(GETTER, SUPPLIER).replace(')V', ')L' + owner + ';');
                        factory = contract[0]; goalCalls++;
                    }
                    edits.push({kind: 'constructor', method: method, allocation: allocation.allocation,
                        dup: allocation.dup, call: insn, descriptor: descriptor, factory: factory});
                }
                if (allocations.length !== 0) throw 'unmatched native allocation';
            }
            if (goalCalls !== ownerLambdas) throw 'owner callback count does not match native goals';
            // No mutation occurs before every reviewed call site passes shape checks.
            for (var i = 0; i < edits.length; i++) {
                var edit = edits[i];
                if (edit.kind === 'particle') {
                    edit.method.instructions.set(edit.field, new LdcInsnNode(edit.name));
                    edit.method.instructions.set(edit.get, new MethodInsnNode(O.INVOKESTATIC, HELPER, 'particle', '(Ljava/lang/String;)Ljava/lang/Object;', false));
                } else if (edit.kind === 'lambda') {
                    edit.instruction.desc = String(edit.instruction.desc).replace(GETTER, SUPPLIER);
                    edit.instruction.bsmArgs[0] = Type.getMethodType('()Ljava/lang/Object;');
                } else {
                    edit.method.instructions.remove(edit.allocation); edit.method.instructions.remove(edit.dup);
                    edit.method.instructions.set(edit.call, new MethodInsnNode(O.INVOKESTATIC, HELPER, edit.factory, edit.descriptor, false));
                }
            }
            if (edits.length > 0) print('AH_ADDON_API_BRIDGE_APPLIED ' + node.name + ' edits=' + edits.length);
        } catch (unsupported) {
            print('AH_ADDON_API_BRIDGE_UNSUPPORTED ' + node.name + ': ' + unsupported);
        }
        return node;
    }
    var result = {};
    for (var i = 0; i < ADDON_API_TARGETS.length; i++) result['arcane_horizons_addon_api_' + i] = {
        target: {type: 'CLASS', name: ADDON_API_TARGETS[i]}, optional: true, transformer: patch
    };
    return result;
}
