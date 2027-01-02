/* Extend only the reviewed two-argument native InkItem API; preserve all existing methods. */
function initializeCoreMod() {
    var O = Java.type('org.objectweb.asm.Opcodes');
    var MethodNode = Java.type('org.objectweb.asm.tree.MethodNode');
    var VarInsnNode = Java.type('org.objectweb.asm.tree.VarInsnNode');
    var MethodInsnNode = Java.type('org.objectweb.asm.tree.MethodInsnNode');
    var FieldInsnNode = Java.type('org.objectweb.asm.tree.FieldInsnNode');
    var InsnNode = Java.type('org.objectweb.asm.tree.InsnNode');
    var OWNER = 'io/redspace/ironsspellbooks/item/InkItem';
    var ITEM = 'net/minecraft/world/item/Item';
    var RARITY = 'Lio/redspace/ironsspellbooks/api/spells/SpellRarity;';
    var FLUID = 'Ljava/util/function/Supplier;';
    var PROPERTIES = 'Lnet/minecraft/world/item/Item$Properties;';
    var OLD = '(' + RARITY + FLUID + ')V';
    var NEW = '(' + RARITY + FLUID + PROPERTIES + ')V';
    function patch(node) {
        if (String(node.name) !== OWNER || String(node.superName) !== ITEM) return node;
        var old = null, modern = null, fields = {}, count = 0;
        for (var m = 0; m < node.methods.size(); m++) {
            var method = node.methods.get(m);
            if (String(method.name) !== '<init>') continue;
            if (String(method.desc) === NEW) modern = method;
            if (String(method.desc) === OLD) old = method;
        }
        if ((old == null && modern == null) || (old != null && modern != null)) return node;
        var original = old != null ? old : modern; // Preserve either native API family.
        for (var f = 0; f < node.fields.size(); f++) {
            var field = node.fields.get(f);
            if ((field.access & O.ACC_STATIC) !== 0) continue;
            fields[String(field.name)] = String(field.desc); count++;
        }
        if (count !== 2 || fields.rarity !== RARITY || fields.fluid !== FLUID) {
            print('AH_INK_CONSTRUCTOR_UNSUPPORTED field layout'); return node;
        }
        var instructions = [];
        for (var i = original.instructions.getFirst(); i != null; i = i.getNext())
            if (i.getOpcode() >= 0) instructions.push(i);
        // Verify the original constructor semantics before extending this class.
        var expected = [O.ALOAD,old != null ? O.INVOKESTATIC : O.ALOAD,O.INVOKESPECIAL,O.ALOAD,O.ALOAD,O.PUTFIELD,O.ALOAD,O.ALOAD,O.PUTFIELD,O.RETURN];
        if (instructions.length !== expected.length) return node;
        for (var n = 0; n < expected.length; n++) if (instructions[n].getOpcode() !== expected[n]) return node;
        if ((old != null && (String(instructions[1].owner) !== 'io/redspace/ironsspellbooks/util/ItemPropertiesHelper'
            || String(instructions[1].name) !== 'material' || String(instructions[1].desc) !== '()' + PROPERTIES))
            || String(instructions[2].owner) !== ITEM || String(instructions[2].name) !== '<init>'
            || String(instructions[2].desc) !== '(' + PROPERTIES + ')V'
            || String(instructions[5].owner) !== OWNER || String(instructions[5].name) !== 'rarity'
            || String(instructions[5].desc) !== RARITY || String(instructions[8].owner) !== OWNER
            || String(instructions[8].name) !== 'fluid' || String(instructions[8].desc) !== FLUID) return node;
        var loads = old != null ? [[0,0],[3,0],[4,1],[6,0],[7,2]] : [[0,0],[1,3],[3,0],[4,1],[6,0],[7,2]];
        for (var l = 0; l < loads.length; l++)
            if (instructions[loads[l][0]]['var'] !== loads[l][1]) return node;
        if (old == null) {
            var legacy = new MethodNode(O.ACC_PUBLIC, '<init>', OLD, null, null);
            legacy.visitVarInsn(O.ALOAD,0);legacy.visitVarInsn(O.ALOAD,1);legacy.visitVarInsn(O.ALOAD,2);
            legacy.visitMethodInsn(O.INVOKESTATIC,'io/redspace/ironsspellbooks/util/ItemPropertiesHelper','material','()'+PROPERTIES,false);
            legacy.visitMethodInsn(O.INVOKESPECIAL,OWNER,'<init>',NEW,false);legacy.visitInsn(O.RETURN);
            legacy.maxStack=4;legacy.maxLocals=3;node.methods.add(legacy);
            print('AH_INK_LEGACY_CONSTRUCTOR_BRIDGE native modern constructor retained');return node;
        }
        var ctor = new MethodNode(O.ACC_PUBLIC, '<init>', NEW, null, null);
        ctor.instructions.add(new VarInsnNode(O.ALOAD, 0));
        ctor.instructions.add(new VarInsnNode(O.ALOAD, 3));
        ctor.instructions.add(new MethodInsnNode(O.INVOKESPECIAL, ITEM, '<init>', '(' + PROPERTIES + ')V', false));
        ctor.instructions.add(new VarInsnNode(O.ALOAD, 0));
        ctor.instructions.add(new VarInsnNode(O.ALOAD, 1));
        ctor.instructions.add(new FieldInsnNode(O.PUTFIELD, OWNER, 'rarity', RARITY));
        ctor.instructions.add(new VarInsnNode(O.ALOAD, 0));
        ctor.instructions.add(new VarInsnNode(O.ALOAD, 2));
        ctor.instructions.add(new FieldInsnNode(O.PUTFIELD, OWNER, 'fluid', FLUID));
        ctor.instructions.add(new InsnNode(O.RETURN));
        ctor.maxStack = 2; ctor.maxLocals = 4; node.methods.add(ctor);
        print('AH_INK_CONSTRUCTOR_BRIDGE_APPLIED original methods preserved');
        return node;
    }
    return {arcane_horizons_ink_constructor: {target: {type: 'CLASS', name: OWNER.replace(/\//g, '.')}, optional: true, transformer: patch}};
}
