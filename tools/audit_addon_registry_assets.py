"""Inventory native orb datapack definitions from all six packs. JSON presence is not live registration."""
from pathlib import Path
import hashlib,json,zipfile
from audit_six_pack_addon_linkage import ROOT

def main():
    base=ROOT.parents[2];out=ROOT/'build/six-pack-addon-linkage';out.mkdir(parents=True,exist_ok=True)
    reports=[]
    for i in range(1,7):
        profile=base/('magic play test'+(' '+str(i) if i>1 else ''))
        entries=[];errors=[]
        for jar in sorted((profile/'mods').glob('*.jar')):
            with zipfile.ZipFile(jar) as z:
                for name in z.namelist():
                    parts=name.split('/')
                    if len(parts)<5 or parts[0]!='data' or parts[2:4]!=['irons_spellbooks','upgrade_orb_type'] or not name.endswith('.json'):continue
                    raw=z.read(name)
                    try:
                        definition=json.loads(raw)
                        if not isinstance(definition,dict):raise ValueError('Orb definition must be an object')
                    except (ValueError,UnicodeError) as e:
                        errors.append(dict(jar=jar.name,path=name,reason=str(e)));continue
                    entries.append(dict(jar=jar.name,id=parts[1]+':'+('/'.join(parts[4:])[:-5]),path=name,
                        sha256=hashlib.sha256(raw).hexdigest(),definition=definition))
        report=dict(profile=profile.name,orb_definitions=entries,parse_errors=errors,
            scope=__doc__,runtime_registered=False)
        reports.append(report)
        print(profile.name,len(entries),'declared orb definitions;',len(errors),'JSON errors',flush=True)
    (out/'REGISTRY_ASSETS.json').write_text(json.dumps(reports,indent=2)+'\n',encoding='utf-8')

if __name__=='__main__':main()
