"""Bind the packaged original-addon API bridge to exact-input native runtime evidence."""
from pathlib import Path
import argparse,hashlib,json,subprocess,zipfile
from run_compatibility_profile import ROOT,source_hash
from prepare_casting_composition_trial import JAVA,CP

def sha(path):return hashlib.sha256(path.read_bytes()).hexdigest()

def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('probe',type=Path)
    parser.add_argument('--definitions-probe',type=Path,required=True,help='Exact-inventory focused Java instrumentation capture')
    args=parser.parse_args()
    probe=args.probe.resolve();assert probe.is_relative_to((ROOT/'build/production-client-probes').resolve())
    definitions=args.definitions_probe.resolve();assert definitions.is_relative_to((ROOT/'build/production-client-probes').resolve())
    out=ROOT/'build/iron-addon-api-bridge'
    script=json.loads((out/'SCRIPT_CHECKS.json').read_text())
    resource=ROOT/'src/main/resources/coremods/arcane_horizons_iron_addon_api.js'
    assert script['script_sha256']==sha(resource)
    candidate=json.loads((ROOT/'build/native-port-candidates.json').read_text());assert candidate['source_sha256']==source_hash()
    result=json.loads((probe/'RESULT.json').read_text())
    assert result['pack']==1 and result['status']=='new_world_data_screen_confirmed' and result.get('addon_api_confirmed')
    frozen=json.loads((probe/'INPUT_HASHES.json').read_text())['archives']
    assert all(sha(probe/'mods'/name)==value for name,value in frozen.items()),'Probe inputs changed'
    captured_inputs=json.loads((definitions/'INPUT_HASHES.json').read_text())['archives']
    assert captured_inputs==frozen,'Class definitions and startup used different addon inputs'
    assert all(sha(definitions/'mods'/name)==value for name,value in captured_inputs.items()),'Capture inputs changed'
    capture_result=json.loads((definitions/'RESULT.json').read_text())
    assert capture_result['status']=='native_addon_definitions_captured_only'
    agent=json.loads((definitions/'DEFINITION_AGENT.json').read_text());assert sha(Path(agent['path']))==agent['sha256']
    modern=next(row for row in candidate['artifacts'] if row['family']=='modern')
    assert frozen[Path(modern['artifact']).name]==modern['sha256']
    for name,digest in script['original_addon_sha256'].items():assert frozen[name]==digest
    with zipfile.ZipFile(modern['artifact']) as jar:assert jar.read('coremods/'+resource.name)==resource.read_bytes()
    classes=out/'runtime-check-classes';classes.mkdir(exist_ok=True)
    compile=subprocess.run([str(JAVA.with_name('javac.exe')),'-cp',CP,'-d',str(classes),str(ROOT/'tools/compatibility/VerifyAddonApiRuntime.java')],capture_output=True,text=True)
    assert compile.returncode==0,compile.stdout+compile.stderr
    paths=list(script['identical_transformed_classes'])
    run=subprocess.run([str(JAVA),'-cp',str(classes)+';'+CP,'VerifyAddonApiRuntime',str(definitions/'addon-api-definitions'),*paths],capture_output=True,text=True)
    assert run.returncode==0,run.stdout+run.stderr
    (out/'NATIVE_RUNTIME.txt').write_text(run.stdout)
    record=dict(version=candidate['version'],source_sha256=source_hash(),probe=str(probe.relative_to(ROOT)),
        original_addon_sha256=script['original_addon_sha256'],result=result,
        definitions_probe=str(definitions.relative_to(ROOT)),definitions_capture=capture_result,
        definition_agent_sha256=agent['sha256'],
        runtime_exports=run.stdout.strip(),native_identity_check=(probe/'AH_ADDON_API_CONFIRMED.txt').read_text(),
        gameplay_verified=False,multiplayer_verified=False,
        scope='Actual transformed caller exports, native particle identities and native packet construction. No original addon spell cast or summon AI gameplay acceptance.')
    (out/'ACCEPTANCE.json').write_text(json.dumps(record,indent=2)+'\n')
    print(run.stdout.strip())

if __name__=='__main__':main()
