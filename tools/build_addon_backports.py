"""Retired foreign-archive patch recipes, retained only as historical provenance."""
from pathlib import Path
import hashlib, json, struct, subprocess, zipfile
from verify_production_mixins import parse_class

ROOT=Path(__file__).resolve().parents[1]
BASE=Path(r'C:/Users/YOUR_USERNAME/curseforge/minecraft/Instances')
OUT=ROOT/'build/addon-backports'
JAVA=Path(r'C:/Users/YOUR_USERNAME/.gradle/jdks/eclipse_adoptium-17-amd64-windows/jdk-17.0.19+10/bin/java.exe')
LIB=BASE.parent/'Install/libraries/org/ow2/asm'
CP=';'.join(map(str,[OUT/'classes',LIB/'asm/9.7.1/asm-9.7.1.jar',LIB/'asm-tree/9.7.1/asm-tree-9.7.1.jar']))

def relocate(data, old, new):
    """Replace ASCII names in modified-UTF8 constants without re-encoding other strings."""
    assert data[:4]==b'\xca\xfe\xba\xbe'
    out=bytearray(data[:10]);count=struct.unpack('>H',data[8:10])[0];i=1;pos=10
    widths={3:4,4:4,5:8,6:8,7:2,8:2,9:4,10:4,11:4,12:4,15:3,16:2,17:4,18:4,19:2,20:2}
    while i<count:
        tag=data[pos];pos+=1;out.append(tag)
        if tag==1:
            length=struct.unpack('>H',data[pos:pos+2])[0];pos+=2
            payload=data[pos:pos+length];pos+=length
            payload=payload.replace(old.encode(),new.encode()).replace(old.replace('/','.').encode(),new.replace('/','.').encode())
            out.extend(struct.pack('>H',len(payload)));out.extend(payload)
        else:
            size=widths[tag];out.extend(data[pos:pos+size]);pos+=size
            if tag in (5,6):i+=1
        i+=1
    out.extend(data[pos:]);return bytes(out)

def candidate(source, modes, label):
    raise RuntimeError('Foreign addon patch generation is retired. Implement compatibility in Arcane Horizons and verify preserved original inputs instead.')


def _historical_candidate_reference_only(source, modes, label):
    # Do not call: the body documents how existing historical fixtures were made.
    dest=OUT/'candidates'/label/source.name.removesuffix('.disabled').removesuffix('.original');dest.parent.mkdir(parents=True,exist_ok=True)
    # Resolve required bridge inputs before opening any output archive.
    bridge_name='com/blueeyespark/compatbridge/cgm/KnockbackBridgePlugin.class'
    bridge_data=(OUT/'classes'/bridge_name).read_bytes() if 'cgm-knockback-argument' in modes else None
    staged=dest.with_name(dest.name+'.building')
    changes=[];additions=[]
    with zipfile.ZipFile(source) as z,zipfile.ZipFile(staged,'w',zipfile.ZIP_DEFLATED) as out:
        assert not any(n.upper().endswith(('.SF','.RSA','.DSA')) for n in z.namelist()),'Signed jar requires separate review'
        for info in z.infolist():
            data=z.read(info.filename);name=info.filename;original=data
            if 'cgm-knockback-argument' in modes and name=='cgm.refmap.json':
                refmap=json.loads(data)
                old='com/mrcrayfish/guns/mixin/common/LivingEntityMixin'
                new=old.replace('LivingEntityMixin','LivingEntityCooperativeMixin')
                mappings=[refmap['mappings'],*refmap.get('data',{}).values()]
                for mapping in mappings:
                    assert old in mapping,'Review upstream gun refmap change'
                    assert new not in mapping,'Cooperative refmap already exists'
                    mapping[new]=dict(mapping[old])
                data=(json.dumps(refmap,indent=2)+'\n').encode()
            if 'cgm-knockback-argument' in modes and name=='cgm.mixins.json':
                config=json.loads(data)
                assert config['plugin']=='com.mrcrayfish.guns.mixin.MixinPlugin','Review upstream gun plugin change'
                config['plugin']='com.blueeyespark.compatbridge.cgm.KnockbackBridgePlugin'
                config['mixins'].append('common.LivingEntityCooperativeMixin')
                data=(json.dumps(config,indent=2)+'\n').encode()
            if 'namespace' in modes:
                old='dev/cammiescorner/icarus/client/models';new='antimagic/internal/icarus/client/models'
                if name.endswith('.class'):data=relocate(data,old,new)
                elif name.endswith(('.json','.cfg','.toml')):data=data.replace(old.encode(),new.encode()).replace(old.replace('/','.').encode(),new.replace('/','.').encode())
                name=name.replace(old,new)
            if 'legendary-monster-namespace' in modes:
                # Legendary Monsters moved these same two entity classes in 2.x.
                # Keep addon subclasses and mixins; update their actual native targets.
                old='net/miauczel/legendary_monsters/entity/AnimatedMonster/Mobs/AbandonedCrypt/'
                new='net/miauczel/legendary_monsters/entity/AnimatedMonster/Mobs/CollapsedKingdom/'
                for entity in ('HauntedGuardEntity','HauntedKnightEntity'):
                    if name.endswith('.class'):data=relocate(data,old+entity,new+entity)
                    elif name.endswith('.json'):data=data.replace((old+entity).encode(),(new+entity).encode())
            if name.endswith('.class') and set(modes)-{'namespace','legendary-monster-namespace'}:
                ann,methods,calls=parse_class(data)
                resource='resource' in modes and any(o=='net/minecraft/resources/ResourceLocation' and n in ('fromNamespaceAndPath','withDefaultNamespace','parse') for o,n,d in calls)
                renderer='renderer' in modes and any(o=='net/minecraftforge/client/event/EntityRenderersEvent$AddLayers' and n=='getRenderer' for o,n,d in calls)
                ctor='constructor' in modes and any(a=='Lnet/minecraftforge/fml/common/Mod;' for a,v in ann) and not any(n=='<init>' and d=='()V' for n,d,a in methods)
                config='constructor' in modes and any(o=='net/minecraftforge/fml/javafmlmod/FMLJavaModLoadingContext' and n=='registerConfig' for o,n,d in calls)
                config_lock='spartan-config-lock' in modes and name=='com/oblivioussp/spartanweaponry/util/Config.class'
                skin='player-skin' in modes and any(o=='net/minecraftforge/client/event/EntityRenderersEvent$AddLayers' and n=='getPlayerSkin' for o,n,d in calls)
                setup_queue='client-setup-queue' in modes and name=='com/userofbricks/expanded_combat/ExpandedCombat.class'
                gun_argument='cgm-knockback-argument' in modes and name=='com/mrcrayfish/guns/mixin/common/LivingEntityMixin.class'
                owner_supplier='summon-owner-supplier' in modes and name.startswith('com/gametechbc/iasspellbooks/entity/summons/') and any('Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;' in d for o,n,d in calls)
                empty_defaults='wizardry-empty-defaults' in modes and name=='zettasword/wizardry_require/Config.class'
                side_factory='illage-dist-factory' in modes and name=='com/yellowbrossproductions/illageandspillage/IllageAndSpillage.class'
                recolor_fire='recolor-fire-compose' in modes and name in {'com/recolortablet/mixin/vanilla/ScreenEffectRendererMixin.class','com/recolortablet/mixin/vanilla/EntityRenderDispatcherMixin.class'}
                if resource or renderer or ctor or config or config_lock or skin or setup_queue or gun_argument or owner_supplier or empty_defaults or side_factory or recolor_fire:
                    temp=OUT/'transform-input.class';patched=OUT/'transform-output.class';temp.write_bytes(data)
                    r=subprocess.run([str(JAVA),'-cp',CP,'BackportClass',str(temp),str(patched),','.join(modes)],capture_output=True,text=True)
                    if r.returncode:raise RuntimeError(r.stderr)
                    data=patched.read_bytes()
            if 'cgm-knockback-argument' in modes and name=='com/mrcrayfish/guns/mixin/common/LivingEntityMixin.class':
                old=name.removesuffix('.class');new=old.replace('LivingEntityMixin','LivingEntityCooperativeMixin')
                cooperative=relocate(data,old,new);out.writestr(new+'.class',cooperative)
                additions.append({'entry':new+'.class','sha256':hashlib.sha256(cooperative).hexdigest()})
                data=original # The standalone gun path remains byte-for-byte original.
            if data!=original or name!=info.filename:changes.append({'entry':info.filename,'output_entry':name,'before':hashlib.sha256(original).hexdigest(),'after':hashlib.sha256(data).hexdigest()})
            out.writestr(name,data)
        if 'cgm-knockback-argument' in modes:
            name=bridge_name;data=bridge_data;out.writestr(name,data)
            additions.append({'entry':name,'sha256':hashlib.sha256(data).hexdigest()})
    with zipfile.ZipFile(staged) as completed:
        bad=completed.testzip()
        if bad is not None:raise ValueError('Corrupt candidate entry: '+bad)
    staged.replace(dest)
    return {'source':str(source),'source_sha256':hashlib.sha256(source.read_bytes()).hexdigest(),'candidate':str(dest),'candidate_sha256':hashlib.sha256(dest.read_bytes()).hexdigest(),'modes':modes,'changed_entries':changes,'added_entries':additions}

def main():
    OUT.mkdir(parents=True,exist_ok=True);rows=[]
    modern=BASE/'magic play test/arcane-horizons-pack-backups/addon-restoration-2026-11-11/antimagic-1.0.0.jar.original'
    if not modern.exists():modern=BASE/'magic play test/mods/antimagic-1.0.0.jar'
    rows.append(candidate(modern,['namespace'],'namespace'))
    historical=BASE/'magic play test 6/arcane-horizons-pack-backups/client-crash-repair-2026-11-10'
    wanted={r['jar'] for r in json.loads((ROOT/'build/client-crash-repair-2026-11-10/FORGE472_CONSTRUCTORS.json').read_text())}
    wanted.update(['samurai_dynasty-0.0.51-1.20.1-forge.jar','wc3model2mc-1.20.1-forge-1.0.1.jar','craftlevel-1.0.1.jar','Galosphere-1.20.1-1.5.2-Forge.jar','magicweapons-by-fox-1.0.0-forge-1.20.1.jar','moonlight_magic-1.20.1-1.2.0.jar','majobroom-forge-1.20.1-2.0.2.jar','paladin_spells-1.20.1-1.1.1.jar','kozhin_lib_k-1.1.5-1.20.1.jar','makan-2.13.jar','scrollshelf-1.20.1-1.0.5.jar'])
    for name in sorted(wanted):
        rows.append(candidate(historical/(name+'.disabled'),['constructor','resource'],'forge472'))
    rows.append(candidate(historical/'Anima-1.0.3+Neoforge-1.20.1.jar.disabled',['renderer','constructor','resource'],'anima'))
    spartan=BASE/'magic play test 6/arcane-horizons-pack-backups/addon-restoration-2026-11-11/SpartanWeaponry-1.20.1-forge-3.2.1-all.jar.original'
    if not spartan.exists():spartan=BASE/'magic play test 6/mods/SpartanWeaponry-1.20.1-forge-3.2.1-all.jar'
    rows.append(candidate(spartan,['spartan-config-lock'],'config-race'))
    legendary=OUT/'upstream/legendary_spellbooks-1.20.1+forge-0.3.2-hotfix.jar'
    if legendary.exists():
        rows.append(candidate(legendary,['player-skin'],'legendary3156'))
    legendary_old=OUT/'upstream/legendary_spellbooks-1.20.1-0.1.1+forge.jar'
    if legendary_old.exists():
        rows.append(candidate(legendary_old,['legendary-monster-namespace'],'legendary3150'))
    expanded=BASE/'magic play test 5/arcane-horizons-pack-backups/addon-restoration-2026-11-11/expanded_combat-1.20.1-3.2.7-all.jar.original'
    if not expanded.exists():expanded=BASE/'magic play test 5/mods/expanded_combat-1.20.1-3.2.7-all.jar'
    rows.append(candidate(expanded,['client-setup-queue'],'client-setup'))
    hazen=OUT/'upstream/hazennstuff-watered-down-edition-1.0.3.jar'
    if hazen.exists():rows.append(candidate(hazen,['constructor','resource'],'hazen472'))
    gun=BASE/'magic play test/arcane-horizons-pack-backups/addon-restoration-2026-11-11/CGM-Unofficial-1.4.20+Forge+1.20.1.jar.original'
    if not gun.exists():gun=BASE/'magic play test/mods/CGM-Unofficial-1.4.20+Forge+1.20.1.jar'
    if gun.exists():rows.append(candidate(gun,['cgm-knockback-argument'],'cgm-cooperation'))
    summons=BASE/'magic play test/arcane-horizons-pack-backups/addon-restoration-2026-11-11/ias_spellbooks-1.1.0-1.20.1.jar.original'
    if not summons.exists():summons=BASE/'magic play test/mods/ias_spellbooks-1.1.0-1.20.1.jar'
    if summons.exists():rows.append(candidate(summons,['summon-owner-supplier'],'ias-owner-modern'))
    illage=BASE/'magic play test/mods/illageandspillagerespillaged-1.2.8.jar'
    if illage.exists():rows.append(candidate(illage,['illage-dist-factory'],'illage-dist-factory'))
    recolor=BASE/'magic play test/arcane-horizons-pack-backups/client-crash-repair-2026-11-10/recolor_tablet-1.3.7+1.20.1.jar.disabled'
    if recolor.exists():rows.append(candidate(recolor,['recolor-fire-compose'],'recolor-fire-compose'))
    wizardry=OUT/'candidates/forge472/wizardry_require-1.1.0.jar'
    if wizardry.exists():rows.append(candidate(wizardry,['wizardry-empty-defaults'],'wizardry-config-defaults'))
    (OUT/'CANDIDATES.json').write_text(json.dumps(rows,indent=2)+'\n')
    for r in rows:print(Path(r['candidate']).name,len(r['changed_entries']),'patched entries',flush=True)

if __name__=='__main__':main()
