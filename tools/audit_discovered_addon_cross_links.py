"""Reuse the Bard failure to check cross-addon and Minecraft helper references before launch."""
from pathlib import Path
import json,zipfile
from audit_six_pack_addon_linkage import native_types,inspect_addon,class_shape

ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'build/addon-discovery-2026-11-12'
MC=Path('C:/Users/YOUR_USERNAME/curseforge/minecraft/Install/libraries/net/minecraft/client/1.20.1-20230612.114412/client-1.20.1-20230612.114412-srg.jar')
FIELD_MOVES=[
    ('net/alshanex/alshanex_familiars/registry/AFSchoolRegistry','SOUND_RESOURCE',
     'Lnet/minecraft/resources/ResourceLocation;', 'net/alshanex/familiarslib/registry/FSchoolRegistry'),
    ('net/alshanex/alshanex_familiars/registry/AttributeRegistry','SOUND_SPELL_POWER',
     'Lnet/minecraftforge/registries/RegistryObject;', 'net/alshanex/familiarslib/registry/AttributeRegistry'),
]


def main():
    staged=json.loads((OUT/'STAGED_CANDIDATES.json').read_text())
    minecraft=native_types(MC,prefix='net/minecraft/resources/')
    # Resolve the actual Java superclass too. An unknown Object parent would
    # otherwise turn a missing ResourceLocation helper into an inconclusive result.
    jdk=Path('C:/Users/YOUR_USERNAME/.gradle/jdks/eclipse_adoptium-17-amd64-windows/jdk-17.0.19+10')
    with zipfile.ZipFile(jdk/'jmods/java.base.jmod') as base:
        pending=['java/lang/Object','java/lang/Comparable']
        while pending:
            name=pending.pop()
            if name in minecraft:continue
            shape=class_shape(base.read('classes/'+name+'.class'))
            minecraft[name]=shape
            pending.extend(p for p in shape['parents'] if p.startswith('java/') and p not in minecraft)
    mc_reviews=[dict(slug=r['slug'],**inspect_addon(OUT/'staged'/r['slug']/r['file'],minecraft,
                prefix='net/minecraft/resources/')) for r in staged]
    lanes=[]
    for pack in range(1,7):
        profile=ROOT.parents[2]/('magic play test'+(' '+str(pack) if pack>1 else ''))
        providers={};files=[]
        for path in (profile/'mods').glob('*familiars*.jar'):
            files.append(path.name)
            providers.update(native_types(path,prefix='net/alshanex/'))
        reviews=[dict(slug=r['slug'],**inspect_addon(OUT/'staged'/r['slug']/r['file'],providers,
                    prefix='net/alshanex/')) for r in staged]
        moves=[dict(old_owner=old,name=name,descriptor=descriptor,new_owner=new,
                    old_owner_present=old in providers,
                    replacement_field_signature_present=new in providers and (name,descriptor) in providers[new]['fields'])
               for old,name,descriptor,new in FIELD_MOVES]
        lanes.append(dict(pack=pack,provider_jars=files,candidates=reviews,proposed_field_moves=moves))
    report=dict(scope='Static references only; optional/unreachable paths need review. No bytecode or profile files are changed.',
        reason='Bard Armor startup failed because the installed Familiars release moved a referenced registry.',
        minecraft_helper_reviews=mc_reviews,familiars_reviews=lanes,
        bridge_policy='Preserve old-provider paths when their exact fields exist. Remap only verified moved fields, not whole namespaces. ItemRegistry.SOUND_RUNE still exists in the installed Familiars provider.',
        runtime_repair_implemented=False)
    (OUT/'CROSS_ADDON_API_REVIEW.json').write_text(json.dumps(report,indent=2)+'\n')
    bard=next(r for r in lanes[1]['candidates'] if r['slug']=='chixozhmixs-bard-armor')
    assert any(r['kind']=='missing_native_class' and r['owner'].endswith('/AFSchoolRegistry') for r in bard['review_findings'])
    assert all(r['replacement_field_signature_present'] for r in lanes[1]['proposed_field_moves'])
    print(json.dumps(dict(candidate_minecraft_reviews=len(mc_reviews),candidate_provider_reviews=sum(len(l['candidates']) for l in lanes),
                          bard_pack2_findings=len(bard['review_findings']),verified_replacement_fields=2,
                          runtime_repair_implemented=False)))


if __name__=='__main__':main()
