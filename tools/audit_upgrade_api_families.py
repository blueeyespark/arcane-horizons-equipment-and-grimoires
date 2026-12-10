"""Read installed native bytecode contracts for the remaining upgrade port; not runtime certification."""
from pathlib import Path
import hashlib,json,zipfile
from verify_production_mixins import parse_class

root=Path(__file__).resolve().parents[1]
prefix='io/redspace/ironsspellbooks/'
classes=['api/item/UpgradeData','capabilities/magic/UpgradeData','item/armor/UpgradeOrbType',
         'item/armor/UpgradeType','item/UpgradeOrbTypeData','item/UpgradeOrbItem',
         'util/UpgradeUtils','api/backwards_compat/UpgradeTypeCache','gui/arcane_anvil/ArcaneAnvilMenu',
         'item/SpellBook','item/curios/CurioBaseItem','item/armor/ImbuableChestplateArmorItem']
jars=[root/'build/compatibility-libs'/('irons_spellbooks-'+v+'.jar')
      for v in ['1.20.1-3.4.0','1.20.1-3.4.0.11','1.20.1-3.15.0']]
jars.append(root.parent/'irons_spellbooks-1.20.1-3.16.3.jar')
results=[]
for jar in jars:
    types={}
    with zipfile.ZipFile(jar) as archive:
        names=set(archive.namelist())
        for name in classes:
            entry=prefix+name+'.class'
            if entry not in names:
                types[name]=dict(present=False);continue
            _,methods,refs=parse_class(archive.read(entry))
            types[name]=dict(present=True,methods=[dict(name=n,descriptor=d) for n,d,_ in methods],
                native_upgrade_calls=[dict(owner=o,name=n,descriptor=d) for o,n,d in refs
                    if o.startswith(prefix) and ('Upgrade' in o or 'arcane_anvil' in o)])
    results.append(dict(jar=str(jar),sha256=hashlib.sha256(jar.read_bytes()).hexdigest(),types=types))
out=root/'build/native-upgrade-api-families.json'
out.write_text(json.dumps(dict(scope=__doc__,releases=results),indent=2)+'\n',encoding='utf-8')
print('Recorded exact class/method descriptors for '+str(len(results))+' native Iron releases: '+str(out))
