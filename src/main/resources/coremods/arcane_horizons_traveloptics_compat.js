/* Arcane Horizons compatibility for Traveloptics 6.3.0 and Cataclysm 3.31. */
var REMAPS = [
    ['com/github/L_Ender/cataclysm/items/Dungeon_Eye/DungeonEyeItem',
     'com/github/L_Ender/cataclysm/items/DungeonEyeItem'],
    ['com/github/L_Ender/cataclysm/entity/effect/Boltstrike_Entity',
     'com/github/L_Ender/cataclysm/entity/effect/Bolt_strike_Entity'],
    ['io/redspace/ironsspellbooks/entity/mobs/dead_king_boss/DeadKingAnimatedWarlockAttackGoal',
     'io/redspace/ironsspellbooks/entity/mobs/dead_king_boss/goals/DeadKingAnimatedWarlockAttackGoal'],
    ['com/github/L_Ender/cataclysm/client/render/entity/Ancient_Remnant_Rework_Renderer',
     'com/github/L_Ender/cataclysm/client/render/entity/Ancient_Remnant_Renderer']
];

var TARGETS = [
    'com.gametechbc.traveloptics.init.TravelopticsItems',
    'com.gametechbc.traveloptics.init.TravelopticsEntities',
    'com.gametechbc.traveloptics.entity.projectiles.aqua_trident.EternalMaelstromTridentEntity',
    'com.gametechbc.traveloptics.entity.projectiles.aqua_vortex.AquaVortexEntity',
    'com.gametechbc.traveloptics.entity.mobs.EnragedDeadKingBoss',
    'com.gametechbc.traveloptics.item.bossweapon.scourgeofthesands.ScourgeOfTheSandsItem',
    'com.gametechbc.traveloptics.item.bossweapon.scourgeofthesands.ScourgeOfTheSandsLevelOneItem',
    'com.gametechbc.traveloptics.item.bossweapon.scourgeofthesands.ScourgeOfTheSandsLevelTwoItem',
    'com.gametechbc.traveloptics.item.bossweapon.scourgeofthesands.ScourgeOfTheSandsLevelThreeItem',
    'com.gametechbc.traveloptics.spells.holy.SwordOfTheAncientsSpell',
    'com.gametechbc.traveloptics.spells.holy.SummonDesertDwellers',
    'com.gametechbc.traveloptics.entity.summons.SummonedKobolediator',
    'com.gametechbc.traveloptics.entity.summons.SummonedKoboleton',
    'com.gametechbc.traveloptics.entity.summons.SummonedWadjet',
    'net.acetheeldritchking.cataclysm_spellbooks.entity.render.mobs.PhantomAncientRemnantRenderer',
    'net.acetheeldritchking.cataclysm_spellbooks.entity.render.mobs.AncientRemnantTransLayer'
];

function remap(value) {
    if (typeof value !== 'string') return value;
    for (var i = 0; i < REMAPS.length; i++) {
        value = value.split(REMAPS[i][0]).join(REMAPS[i][1]);
    }
    return value;
}

function patchList(list) {
    if (list == null) return;
    for (var i = 0; i < list.size(); i++) {
        if (typeof list.get(i) === 'string') list.set(i, remap(list.get(i)));
    }
}

function patchClass(node) {
    var ASMType = Java.type('org.objectweb.asm.Type');
    var Handle = Java.type('org.objectweb.asm.Handle');
    function patchConstant(value) {
        if (value == null) return value;
        var className = '';
        try { className = String(value.getClass().getName()); } catch (ignored) {}
        if (className === 'org.objectweb.asm.Type') {
            return ASMType.getType(remap(String(value.getDescriptor())));
        }
        if (className === 'org.objectweb.asm.Handle') {
            return new Handle(value.getTag(), remap(String(value.getOwner())),
                String(value.getName()), remap(String(value.getDesc())), value.isInterface());
        }
        return value;
    }
    node.superName = remap(node.superName);
    patchList(node.interfaces);
    if (node.fields != null) for (var f = 0; f < node.fields.size(); f++) {
        node.fields.get(f).desc = remap(node.fields.get(f).desc);
    }
    if (node.methods != null) for (var m = 0; m < node.methods.size(); m++) {
        var method = node.methods.get(m);
        method.desc = remap(method.desc);
        var instructions = method.instructions;
        if (instructions == null) continue;
        for (var i = 0; i < instructions.size(); i++) {
            var insn = instructions.get(i);
            if (typeof insn.owner === 'string') insn.owner = remap(insn.owner);
            if (typeof insn.desc === 'string') insn.desc = remap(insn.desc);
            if (insn.cst != null) insn.cst = patchConstant(insn.cst);
            if (insn.bsm != null) insn.bsm = patchConstant(insn.bsm);
            if (insn.bsmArgs != null) {
                var args = Java.from(insn.bsmArgs);
                for (var a = 0; a < args.length; a++) insn.bsmArgs[a] = patchConstant(args[a]);
            }
            if (insn.local != null) patchList(insn.local);
            if (insn.stack != null) patchList(insn.stack);
        }
    }
    return node;
}

function initializeCoreMod() {
    var result = {};
    for (var i = 0; i < TARGETS.length; i++) {
        (function(index) {
            result['arcane_horizons_traveloptics_' + index] = {
                target: { type: 'CLASS', name: TARGETS[index] },
                optional: true,
                transformer: function(node) { return patchClass(node); }
            };
        })(i);
    }
    return result;
}
