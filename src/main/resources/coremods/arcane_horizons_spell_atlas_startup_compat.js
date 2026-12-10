/*
 * Spell Atlas 1.85.x/1.86.0 calls Challenges.day() during the first integrated
 * server ticks. Forge has installed the MinecraftServer by then, but its
 * overworld can still be null. Preserve Atlas behavior once the level exists
 * and return day zero only during that short startup window.
 */
function initializeCoreMod() {
    var Opcodes = Java.type('org.objectweb.asm.Opcodes');
    var InsnNode = Java.type('org.objectweb.asm.tree.InsnNode');
    var JumpInsnNode = Java.type('org.objectweb.asm.tree.JumpInsnNode');
    var LabelNode = Java.type('org.objectweb.asm.tree.LabelNode');
    var InsnList = Java.type('org.objectweb.asm.tree.InsnList');

    return {
        'arcane_horizons_spell_atlas_day_guard': {
            target: { type: 'CLASS', name: 'dev.kubas.spellatlas.Challenges' },
            optional: true,
            transformer: function(node) {
                for (var m = 0; m < node.methods.size(); m++) {
                    var method = node.methods.get(m);
                    if (String(method.name) !== 'day' || String(method.desc) !== '()I') continue;

                    for (var insn = method.instructions.getFirst(); insn != null; insn = insn.getNext()) {
                        if (insn.getOpcode() !== Opcodes.INVOKEVIRTUAL) continue;
                        if (String(insn.owner) !== 'net/minecraft/server/MinecraftServer') continue;
                        if (String(insn.desc) !== '()Lnet/minecraft/server/level/ServerLevel;') continue;

                        var ready = new LabelNode();
                        var guard = new InsnList();
                        guard.add(new InsnNode(Opcodes.DUP));
                        guard.add(new JumpInsnNode(Opcodes.IFNONNULL, ready));
                        guard.add(new InsnNode(Opcodes.POP));
                        guard.add(new InsnNode(Opcodes.ICONST_0));
                        guard.add(new InsnNode(Opcodes.IRETURN));
                        guard.add(ready);
                        method.instructions.insert(insn, guard);
                        return node;
                    }
                }
                return node;
            }
        }
    };
}
