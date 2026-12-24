// Reviewed API namespace migrations; preserve original code and native registry objects.
var REMAPS = [
  ["se/mickelus/tetra/items/modular/impl/crossbow/ModularCrossbowItem", "se/mickelus/tetra/items/modular/impl/crossbow/ModularCrossbowItemImpl", "arcanehorizons.compat.tetra.crossbow617", "exact"],
  [
    "com/gametechbc/traveloptics/api/init/TravelopticsAttributes",
    "com/gametechbc/traveloptics/init/TravelopticsAttributes",
    "arcanehorizons.compat.gaia.coral72"
  ],
  [
    "com/gametechbc/traveloptics/api/init/TravelopticsSchools",
    "com/gametechbc/traveloptics/init/TravelopticsSchools",
    "arcanehorizons.compat.gaia.coral72"
  ],
  [
    "io/redspace/ironsspellbooks/network/spell/ClientboundFieryExplosionParticles",
    "io/redspace/ironsspellbooks/network/particles/FieryExplosionParticlesPacket",
    "arcanehorizons.compat.safefall.starfall3164"
  ]
];
var TARGETS = [
  "com.inolia_zaicek.tetra_spell_book.TetraSpellBook",
  "com.inolia_zaicek.tetra_spell_book.Modular.ars.ModularArsSpellBow",
  "com.inolia_zaicek.tetra_spell_book.Modular.ars.ModularArsSpellCrossBow",
  "com.example.chaotic_world_content.mixin.armor_of_remnants.TravelopticsAquaAttributeMixin",
  "net.hazen.elemental_synergies.Entities.Mobs.Mages.Deeplings.DeeplingArchmage.DeeplingArchmageEntity",
  "net.hazen.elemental_synergies.Entities.Mobs.Mages.Deeplings.DeeplingSorcerest.DeeplingSorcerestEntity",
  "net.hazen.elemental_synergies.Items.Extensions.ESArmorMaterial",
  "com.rinko1231.gogspells.compat.traveloptics.entity.SummonedSiren",
  "com.rinko1231.gogspells.compat.traveloptics.spell.SummonSirenSpell",
  "com.flarelabsmc.sbfc.mixin.MediumFireballMixin"
];
function remap(value) {
    if (typeof value !== 'string') return value;
    for (var i = 0; i < REMAPS.length; i++) {
        if (Java.type('net.minecraftforge.coremod.api.ASMAPI').getSystemPropertyFlag(REMAPS[i][2])) {
            if (REMAPS[i][3] === 'exact') {
                if(value===REMAPS[i][0])value=REMAPS[i][1];
                else value=value.split('L'+REMAPS[i][0]+';').join('L'+REMAPS[i][1]+';');
            } else {value = value.split(REMAPS[i][0]).join(REMAPS[i][1]);value = value.split(REMAPS[i][0].replace(/\//g,'.')).join(REMAPS[i][1].replace(/\//g,'.'));}
        }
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
    function annotations(list) {
        if(list==null)return;
        for(var i=0;i<list.size();i++) {
            var a=list.get(i);if(a.values==null)continue;
            for(var j=1;j<a.values.size();j+=2)a.values.set(j,annotationValue(a.values.get(j)));
        }
    }
    function annotationValue(value) {
        if(value==null)return value;
        if(typeof value==='string')return remap(value);
        if(typeof value.desc==='string' && value.values!=null) {
            for(var j=1;j<value.values.size();j+=2)value.values.set(j,annotationValue(value.values.get(j)));
        } else if(typeof value.size==='function' && typeof value.set==='function') {
            for(var i=0;i<value.size();i++)value.set(i,annotationValue(value.get(i)));
        } else if(typeof value.getDescriptor==='function') {
            return ASMType.getType(remap(String(value.getDescriptor())));
        }
        return value;
    }
    annotations(node.visibleAnnotations);annotations(node.invisibleAnnotations);
    node.superName = remap(node.superName);
    patchList(node.interfaces);
    if (node.fields != null) for (var f = 0; f < node.fields.size(); f++) {
        annotations(node.fields.get(f).visibleAnnotations);annotations(node.fields.get(f).invisibleAnnotations);
        node.fields.get(f).desc = remap(node.fields.get(f).desc);
    }
    if (node.methods != null) for (var m = 0; m < node.methods.size(); m++) {
        var method = node.methods.get(m);
        annotations(method.visibleAnnotations);annotations(method.invisibleAnnotations);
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
    print('AH_PACK_API_NAMESPACE_COMPOSITION '+node.name);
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
