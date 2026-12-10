"""Read exact installed companion bytes without launching a game or changing jars."""
from pathlib import Path
import hashlib,json,zipfile
from run_compatibility_profile import ROOT,source_hash

OUT=ROOT/'build/shared-composition-addons'
def read(p):return json.loads(p.read_text(encoding='utf-8-sig'))
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()

def main():
    rows=read(ROOT/'build/shared-compatibility-delivery/ACTIVE_INVENTORY.json')
    originals=read(OUT/'ORIGINAL_ARCHIVES.json');reports=[]
    for profile in sorted({p for row in originals for p in row['profiles']}):
        record={'profile':profile}
        for identity in ['mmorpg','legendary_monsters']:
            matches=[r for r in rows if r['profile']==profile and any(m['modId']==identity for m in r['mods'])]
            assert len(matches)<=1
            if not matches:record[identity]={'present':False};continue
            row=matches[0];path=Path(row['path']);assert sha(path)==row['sha256']
            with zipfile.ZipFile(path) as jar:
                if identity=='mmorpg':
                    entry='com/robertx22/mine_and_slash/mixins/SelfDamageNoTiltMixin.class'
                    digest=hashlib.sha256(jar.read(entry)).hexdigest()
                    assert digest=='8dd5153832f98ab1b7ffe307c493129808a9062ccecf7c71ab038d2fabdd8bcc'
                    data={'hook':entry,'hook_sha256':digest,'reviewed_cooperative_condition':True}
                else:
                    prefix='net/miauczel/legendary_monsters/entity/AnimatedMonster/Mobs/'
                    entries={suffix:prefix+suffix in jar.namelist() for suffix in ['CollapsedKingdom/HauntedGuardEntity.class','CollapsedKingdom/HauntedKnightEntity.class','AbandonedCrypt/HauntedGuardEntity.class','AbandonedCrypt/HauntedKnightEntity.class']}
                    data={'entries':entries,'collapsed_only_condition':all(v for n,v in entries.items() if n.startswith('Collapsed')) and not any(v for n,v in entries.items() if n.startswith('Abandoned'))}
                record[identity]={'present':True,'path':str(path),'sha256':row['sha256'],**data}
        if profile=='magic play test 4':assert record['legendary_monsters']['collapsed_only_condition']
        reports.append(record)
    report={'source_sha256':source_hash(),'profiles':reports,'checker_sha256':sha(Path(__file__)),
            'scope':'Exact companion archive inputs used by bootstrap predicates; not a whole-pack client/gameplay pass.'}
    (OUT/'BOOTSTRAP_INPUTS.json').write_text(json.dumps(report,indent=2)+'\n',encoding='utf-8')
    print('PASS: original companion inputs verified for all six profiles.')

if __name__=='__main__':main()
