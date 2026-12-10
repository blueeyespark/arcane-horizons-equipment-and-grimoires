"""Review only the three pack-1 additions already exercised by the exact 211 startup trial."""
from pathlib import Path
import argparse,hashlib,json,shutil
from run_compatibility_profile import ROOT,source_hash

def sha(path):
    with path.open('rb') as stream:return hashlib.file_digest(stream,'sha256').hexdigest()

def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--apply',action='store_true');args=parser.parse_args()
    probe=ROOT/'build/production-client-probes/pack-1-1794885392592642800'
    result=json.loads((probe/'RESULT.json').read_text())
    acceptance=json.loads((ROOT/'build/shared-casting-bridge/ACCEPTANCE.json').read_text())
    assert result['status']=='title_screen_confirmed' and result['cooking_migration_confirmed']
    assert acceptance['source_sha256']==source_hash() and acceptance['version']=='5.6.211-dev'
    assert acceptance['probe']==str((probe/'RESULT.json').relative_to(ROOT))
    tested=json.loads((probe/'INPUT_HASHES.json').read_text())['archives']
    profile=ROOT.parents[2]/'magic play test';path=profile/'ARCANE_HORIZONS_TEST_PACK.json'
    before=path.read_bytes();manifest=json.loads(before)
    expected={row['name']:row['sha256'].lower() for row in manifest['files']}
    actual={p.name:sha(p) for p in (profile/'mods').glob('*.jar')}
    additions=set(actual)-set(expected)
    reviewed={'NarutoJutsu-1.20.1-1.3.0.jar','isa-1.20.1-1.1.jar','order_quarter_spell-1.0.4.jar'}
    assert set(expected)<=set(actual) and all(actual[name]==digest for name,digest in expected.items())
    assert additions==reviewed,'Unexpected inventory delta; do not refresh blindly'
    assert all(actual[name]==tested[name] for name in additions),'Additions differ from startup-tested archives'
    record=dict(profile=profile.name,manifest_before_sha256=hashlib.sha256(before).hexdigest(),
        additions={name:actual[name] for name in sorted(additions)},removed=[],changed=[],
        proof=str((probe/'RESULT.json').relative_to(ROOT)),applied=args.apply,
        scope='Inventory metadata reconciliation only; existing addon archives, configs and saves unchanged. Exact additions were present in the successful isolated candidate startup. Gameplay remains pending.')
    if args.apply:
        backup=profile/'arcane-horizons-pack-backups/reconciled-before-5.6.211-dev'
        backup.mkdir(parents=True,exist_ok=True);saved=backup/path.name
        if saved.exists():assert saved.read_bytes()==before,'Preserve an existing different backup'
        else:shutil.copy2(path,saved)
        assert path.read_bytes()==before
        manifest['files']=[dict(name=name,sha256=digest) for name,digest in sorted(actual.items())]
        manifest['inventory_reconciliation']=record
        path.write_text(json.dumps(manifest,indent=2)+'\n',encoding='utf-8')
        record['manifest_after_sha256']=sha(path)
    (ROOT/'build/current-compatibility-review/PACK1_INVENTORY_RECONCILIATION.json').write_text(json.dumps(record,indent=2)+'\n')
    print(json.dumps(record,indent=2))

if __name__=='__main__':main()
