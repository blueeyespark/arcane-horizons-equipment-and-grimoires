"""Prove the observed Bard/Familiars field moves in an isolated candidate, not a new mod fork."""
from pathlib import Path
import hashlib,json,zipfile
from build_addon_backports import candidate,relocate
from audit_six_pack_addon_linkage import native_types,inspect_addon,class_shape

ROOT=Path(__file__).resolve().parents[1]
DISCOVERY=ROOT/'build/addon-discovery-2026-11-12'
OUT=ROOT/'build/addon-backports/candidates/bard-familiars-v4'
MOVES={
 'net/alshanex/alshanex_familiars/registry/AFSchoolRegistry':'net/alshanex/familiarslib/registry/FSchoolRegistry',
 'net/alshanex/alshanex_familiars/registry/AttributeRegistry':'net/alshanex/familiarslib/registry/AttributeRegistry',
}
TARGETS={
 'net/chixozhmix/chiarmor/item/BardArmor.class',
 'net/chixozhmix/chiarmor/spells/custom/BardInspirationSpell.class',
 'net/chixozhmix/chiarmor/spells/custom/ManaRegenSpell.class',
 'net/chixozhmix/chiarmor/spells/custom/ViciousMockerySpell.class',
}


def main():
    row=next(r for r in json.loads((DISCOVERY/'STAGED_CANDIDATES.json').read_text()) if r['slug']=='chixozhmixs-bard-armor')
    source=DISCOVERY/'staged'/row['slug']/row['file']
    assert hashlib.sha512(source.read_bytes()).hexdigest()==row['sha512']
    providers={}
    mods=ROOT.parents[2]/'magic play test 2/mods'
    for path in mods.glob('*familiars*.jar'):providers.update(native_types(path,prefix='net/alshanex/'))
    for old,new in MOVES.items():assert old not in providers and new in providers
    expected_fields={('SOUND_RESOURCE','Lnet/minecraft/resources/ResourceLocation;'),
                     ('SOUND_SPELL_POWER','Lnet/minecraftforge/registries/RegistryObject;')}
    # Existing helper converts newer ResourceLocation factories to native 1.20.1 constructors.
    intermediate=candidate(source,['resource'],'bard-resource-1201')
    OUT.mkdir(parents=True,exist_ok=True);dest=OUT/row['file'];changes=[]
    with zipfile.ZipFile(source) as original,zipfile.ZipFile(intermediate['candidate']) as repaired,zipfile.ZipFile(dest,'w',zipfile.ZIP_DEFLATED) as result:
        assert set(original.namelist())==set(repaired.namelist())
        for entry in repaired.infolist():
            data=repaired.read(entry.filename)
            if entry.filename in TARGETS:
                shape=class_shape(data)
                moved=[(owner,name,descriptor) for owner,name,descriptor in shape['field_refs'] if owner in MOVES]
                assert len(moved)==1 and (moved[0][1],moved[0][2]) in expected_fields
                for owner,name,descriptor in moved:
                    assert (name,descriptor) in providers[MOVES[owner]]['fields']
                    data=relocate(data,owner,MOVES[owner])
            if data!=original.read(entry.filename):changes.append(entry.filename)
            result.writestr(entry,data)
    assert set(changes)==TARGETS,'Only the four evidenced classes may change'
    with zipfile.ZipFile(source) as original,zipfile.ZipFile(dest) as repaired:
        assert repaired.testzip() is None
        for name in original.namelist():
            if not name.endswith('.class'):assert original.read(name)==repaired.read(name)
            elif name in TARGETS:
                old=class_shape(original.read(name));new=class_shape(repaired.read(name))
                assert old['methods']<=new['methods'],'Existing methods must be preserved'
        # Recipe provider still uses the real, unchanged native rune provider.
        recipe=class_shape(repaired.read('net/chixozhmix/chiarmor/datagen/ModRecipeProvider.class'))
        assert ('net/alshanex/alshanex_familiars/registry/ItemRegistry','SOUND_RUNE','Lnet/minecraftforge/registries/RegistryObject;') in recipe['field_refs']
    review=inspect_addon(dest,providers,prefix='net/alshanex/')
    assert not review['review_findings'] and not review['parse_errors']
    overrides=[dict(name=dest.name,source=str(dest.resolve()),sha256=hashlib.sha256(dest.read_bytes()).hexdigest())]
    (DISCOVERY/'PACK2_BARD_REPAIRED_OVERRIDES.json').write_text(json.dumps(overrides,indent=2)+'\n')
    report=dict(source=str(source),source_sha256=hashlib.sha256(source.read_bytes()).hexdigest(),
                candidate=str(dest.resolve()),candidate_sha256=overrides[0]['sha256'],
                changed_entries=changes,field_moves=MOVES,all_resources_preserved=True,
                existing_methods_preserved=True,cross_provider_findings=review['review_findings'],
                installed=False,runtime_verified=False,
                scope='Local proof candidate. Not a distributable Arcane Horizons runtime bridge or a separate product.')
    (DISCOVERY/'BARD_FAMILIARS_REPAIR_CANDIDATE.json').write_text(json.dumps(report,indent=2)+'\n')
    print(json.dumps(dict(changed_classes=len(changes),resources_preserved=True,cross_provider_findings=0,installed=False)))


if __name__=='__main__':main()
