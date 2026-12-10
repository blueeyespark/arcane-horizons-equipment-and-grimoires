"""Record shared runtime evidence with original addon hashes and explicit test scope."""
from pathlib import Path
import json,subprocess
from prepare_shared_casting_trial import ROOT,sha
from prepare_casting_composition_trial import JAVA,CP
from run_compatibility_profile import source_hash

def main():
    out=ROOT/'build/shared-casting-bridge'
    plan=json.loads((out/'PLAN.json').read_text());assert plan['source_sha256']==source_hash()
    wanted=json.loads((out/'PACK1_ORIGINAL_ADDONS.json').read_text())
    matches=[]
    for result in (ROOT/'build/production-client-probes').glob('pack-1-*/RESULT.json'):
        overrides=result.parent/'CANDIDATE_OVERRIDES.json'
        if overrides.exists() and json.loads(overrides.read_text())==wanted:matches.append(result)
    assert matches,'No completed shared-product trial'
    accepted_statuses=('title_screen_confirmed','new_world_data_screen_confirmed','native_casting_classes_loaded_only')
    completed=[p for p in matches if json.loads(p.read_text())['status'] in accepted_statuses]
    assert completed,'No successful native composition trial; failed launches remain in production-client-probes'
    latest=max(completed,key=lambda p:p.stat().st_mtime);probe=latest.parent
    result=json.loads(latest.read_text())
    assert result['status'] in accepted_statuses and result.get('casting_classes_loaded')
    inventory=json.loads((probe/'INPUT_HASHES.json').read_text())['archives']
    assert all(sha(probe/'mods'/name)==value for name,value in inventory.items()),'Probe inputs changed after launch'
    for name,digest in plan['addon_inputs'].items():assert inventory[name]==digest,'Addon is not the reviewed original'
    for row in wanted:assert inventory[row['name']]==row['sha256']
    compile=subprocess.run([str(JAVA.with_name('javac.exe')),'-cp',CP,'-d',str(ROOT/'build/addon-backports/classes'),str(ROOT/'tools/compatibility/VerifyCastingComposition.java')],capture_output=True,text=True)
    assert compile.returncode==0,compile.stdout+compile.stderr
    world_tick_export=(probe/'.mixin.out/class/net/minecraft/server/level/ServerLevel.class').exists()
    check=subprocess.run([str(JAVA),'-cp',CP,'VerifyCastingComposition',str(probe/'.mixin.out/class'),*(['--world-ticks'] if world_tick_export else [])],capture_output=True,text=True)
    assert check.returncode==0,check.stdout+check.stderr
    (out/'NATIVE_COMPOSITION.txt').write_text(check.stdout)
    title=[]
    production={name:digest for name,digest in inventory.items() if name!='ah-startup-observer.jar'}
    for path in matches:
        previous=json.loads(path.read_text())
        frozen=json.loads((path.parent/'INPUT_HASHES.json').read_text())['archives']
        if previous['status'] in ('title_screen_confirmed','new_world_data_screen_confirmed') and {name:digest for name,digest in frozen.items() if name!='ah-startup-observer.jar'}==production:
            title.append(str(path.relative_to(ROOT)))
    report=dict(version=plan['version'],source_sha256=source_hash(),probe=str(latest.relative_to(ROOT)),
        other_trial_results=[dict(probe=str(p.relative_to(ROOT)),result=json.loads(p.read_text())) for p in matches if p not in completed],
        result=result,original_addon_sha256=plan['addon_inputs'],native_composition=check.stdout.strip(),
        exact_input_title_passes=title,installed=False,disabled_copies_restored=0,
        gameplay_verified=False,multiplayer_verified=False,world_tick_handlers_reachable=world_tick_export,
        scope='Shared product runtime with original addons; native handler reachability only unless an exact-input title pass is separately listed.')
    (out/'ACCEPTANCE.json').write_text(json.dumps(report,indent=2)+'\n')
    print(json.dumps(dict(status=result['status'],title_passes=len(title),original_addons=len(plan['addon_inputs']),installed=False)))

if __name__=='__main__':main()
