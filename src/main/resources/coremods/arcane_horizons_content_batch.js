/* Narrow optional-addon bridges. Foreign archives and client rendering stay intact. */
function initializeCoreMod() {
    var O = Java.type('org.objectweb.asm.Opcodes');
    var Call = Java.type('org.objectweb.asm.tree.MethodInsnNode');
    function ars(node) {
        if (String(node.name) !== 'com/inolia_zaicek/ars_nouveau_spellbooks/item/SourceMageArmorItem') return node;
        for (var j = 0; j < node.methods.size(); j++) {
            var m = node.methods.get(j);
            if (String(m.name) !== 'supplyRenderer' || String(m.desc) !== '()Lsoftware/bernie/geckolib/renderer/GeoArmorRenderer;') continue;
            var createsRenderer = false, annotated = false;
            for (var n = m.instructions.getFirst(); n != null; n = n.getNext())
                if (n.getOpcode() === O.NEW && String(n.desc) === 'com/inolia_zaicek/ars_nouveau_spellbooks/item/SourceMageArmorRenderer') createsRenderer = true;
            if (m.visibleAnnotations != null) for (var a = 0; a < m.visibleAnnotations.size(); a++)
                if (String(m.visibleAnnotations.get(a).desc) === 'Lnet/minecraftforge/api/distmarker/OnlyIn;') annotated = true;
            if (!createsRenderer || annotated) return node;
            // Forge strips this renderer-only signature before server reflection
            // resolves its client HumanoidModel ancestor. Client bytecode is kept.
            var side = m.visitAnnotation('Lnet/minecraftforge/api/distmarker/OnlyIn;', true);
            side.visitEnum('value', 'Lnet/minecraftforge/api/distmarker/Dist;', 'CLIENT');
            side.visitEnd();
            print('AH_ARS_RENDERER_SIDE_APPLIED');
        }
        return node;
    }
    function fungus(node) {
        if (String(node.name) !== 'ff/fungus/BoundLogic') return node;
        for (var j = 0; j < node.methods.size(); j++) {
            var m = node.methods.get(j);
            if (String(m.name) !== 'field' || String(m.desc) !== '(Ljava/lang/String;)Ljava/lang/reflect/Field;' || (m.access & O.ACC_STATIC) === 0) continue;
            var calls = [], mob = false;
            for (var n = m.instructions.getFirst(); n != null; n = n.getNext()) {
                if (n.getOpcode() === O.LDC && String(n.cst) === 'Lnet/minecraft/world/entity/Mob;') mob = true;
                if (n.getOpcode() === O.INVOKEVIRTUAL && String(n.owner) === 'java/lang/Class' && String(n.name) === 'getDeclaredField'
                        && String(n.desc) === '(Ljava/lang/String;)Ljava/lang/reflect/Field;') calls.push(n);
            }
            if (!mob || calls.length !== 1) return node;
            // Forge maps the same upstream SRG field name in development and in
            // production. Keep the addon's accessibility and failure handling.
            m.instructions.set(calls[0], new Call(O.INVOKESTATIC, 'net/minecraftforge/fml/util/ObfuscationReflectionHelper',
                'findField', '(Ljava/lang/Class;Ljava/lang/String;)Ljava/lang/reflect/Field;', false));
            print('AH_FUNGUS_FIELD_MAPPING_APPLIED');
        }
        return node;
    }
    return {
        ars_renderer_side: {target: {type: 'CLASS', name: 'com.inolia_zaicek.ars_nouveau_spellbooks.item.SourceMageArmorItem'}, transformer: ars},
        fungus_bound_field: {target: {type: 'CLASS', name: 'ff.fungus.BoundLogic'}, transformer: fungus}
    };
}
