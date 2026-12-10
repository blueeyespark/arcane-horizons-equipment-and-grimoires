"""Read installed addon resources and prepare a version-specific build queue.
Resource keys are audit leads, not proof that a spell/item is registered at runtime.
"""
import hashlib
import json
import re
import zipfile
from pathlib import Path

ROOT=Path(__file__).resolve().parents[1]
DATA=ROOT/'build/addon-discovery-2026-12-09'
OUT=ROOT/'build/iron-content-batch-1'
TARGETS=('order_quarter_spell','ff_fungus','somakespells','ars_nouveau_spellbooks')

def main():
    census=json.loads((DATA/'NINE_PROFILE_IRON_CENSUS.json').read_text(encoding='utf-8'))
    result=[]
    for mid in TARGETS:
        mod=next(m for m in census['mods'] if m['id']==mid)
        seen=set();archives=[]
        for evidence in mod['evidence']:
            if evidence['embedded']:continue
            path=ROOT.parents[2]/evidence['profile']/'mods'/evidence['archive']
            digest=hashlib.sha256(path.read_bytes()).hexdigest()
            if digest in seen:continue
            seen.add(digest)
            with zipfile.ZipFile(path) as jar:
                names=jar.namelist();lang={}
                for name in names:
                    if name==f'assets/{mid}/lang/en_us.json':lang=json.loads(jar.read(name))
                keys={kind:sorted(k for k in lang if re.search(pattern,k)) for kind,pattern in {
                    'spell_labels':rf'^spell\.{mid}\.', 'school_labels':rf'^school\.{mid}\.',
                    'book_item_labels':rf'^item\.{mid}\..*(book|grimoire|codex|tome)',
                    'orb_item_labels':rf'^item\.{mid}\..*orb'}.items()}
                orb_resources={n:json.loads(jar.read(n)) for n in names if n.startswith(f'data/{mid}/irons_spellbooks/upgrade_orb_type/') and n.endswith('.json')}
                archives.append(dict(path=str(path),sha256=digest,version=evidence['version'],
                    dependencies=evidence['dependencies'],resource_leads=keys,orb_definitions=orb_resources,
                    scope='Read-only installed archive audit; upstream-original checksum and runtime acceptance are separate requirements.'))
            assert hashlib.sha256(path.read_bytes()).hexdigest()==digest
        result.append(dict(mod_id=mid,title=mod['title'],status='Queued: exact-version integration acceptance pending',archives=archives))
    OUT.mkdir(parents=True,exist_ok=True)
    (OUT/'ARCHIVE_AUDIT.json').write_text(json.dumps(result,indent=2,ensure_ascii=False),encoding='utf-8')
    print(json.dumps([dict(mod_id=r['mod_id'],distinct_archives=len(r['archives']),versions=[a['version'] for a in r['archives']]) for r in result]))

if __name__=='__main__':main()
