"""Resolve static nested-version ambiguities with the native Forge-selected version census."""
from pathlib import Path
import argparse,hashlib,json
from run_compatibility_profile import ROOT

def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('probe',type=Path)
    probe=parser.parse_args().probe.resolve();assert probe.is_relative_to((ROOT/'build/production-client-probes').resolve())
    result=json.loads((probe/'RESULT.json').read_text());assert result['status'] in ('title_screen_confirmed','new_world_data_screen_confirmed')
    number=result['pack'];name='magic_play_test'+('_'+str(number) if number>1 else '')
    audit=json.loads((ROOT/'build/six-pack-addon-linkage'/f'{name}.json').read_text())
    frozen=json.loads((probe/'INPUT_HASHES.json').read_text())['archives']
    for row in audit['addons']:assert frozen[row['jar']]==row['sha256'],'Audited addon differs from native selection trial'
    census=json.loads((probe/'AH_RUNTIME_REGISTRY_CENSUS.json').read_text())
    selected=census['selected_mod_versions'];rows=[]
    for unresolved in audit['metadata']['unresolved']:
        version=selected.get(unresolved['dependency'])
        rows.append(dict(**unresolved,native_selected_version=version,
            selection_status='resolved by native Forge census' if version is not None else 'not present in native census'))
    record=dict(pack=number,probe=str(probe.relative_to(ROOT)),
        static_ambiguities=len(rows),native_selected=sum(row['native_selected_version'] is not None for row in rows),
        absent=sum(row['native_selected_version'] is None for row in rows),rows=rows,
        scope='Actual native selected versions for this exact addon inventory. This does not independently validate version-range semantics or certify API/gameplay behavior; missing optional dependencies remain distinguishable.')
    out=ROOT/'build/current-compatibility-review';(out/f'PACK{number}_RUNTIME_DEPENDENCIES.json').write_text(json.dumps(record,indent=2)+'\n')
    print(json.dumps({key:record[key] for key in ('pack','static_ambiguities','native_selected','absent')}))

if __name__=='__main__':main()
