"""Build reversible, isolated proof candidates; never install or certify gameplay."""
from pathlib import Path
import hashlib,json,subprocess,zipfile
from run_compatibility_profile import ROOT,source_hash

BASE=ROOT.parents[2];OUT=ROOT/'build/disabled-compatibility-status/casting-proof'
JAVA=Path('C:/Users/YOUR_USERNAME/.gradle/jdks/eclipse_adoptium-17-amd64-windows/jdk-17.0.19+10/bin/java.exe')
ASM=BASE.parent/'Install/libraries/org/ow2/asm'
CP=';'.join(map(str,[ROOT/'build/addon-backports/classes',*[ASM/f'{name}/9.7.1/{name}-9.7.1.jar' for name in ['asm','asm-tree','asm-analysis']]]))

def sha(path):return hashlib.sha256(path.read_bytes()).hexdigest()

def main():
    raise SystemExit('Retired foreign-archive proof generator. Use the shared Arcane Horizons casting hooks and original addon inputs.')
    OUT.mkdir(parents=True,exist_ok=True)
    reviewed=json.loads((ROOT/'build/disabled-compatibility-status/CASTING_REDIRECTS.json').read_text())
    selected=[r for r in reviewed if not r['entry'].endswith('CastCommandMixin.class')
        and r['method'] not in ('temponottime$showNormalizedScrollCooldown','apprentice_codex$redirectActiveSpellTooltipCooldown')]
    assert len(selected)==5
    audit=json.loads((ROOT/'build/disabled-compatibility-status/AUDIT.json').read_text())
    inputs={r['name']:r for profile in audit['profiles'] for r in profile['quarantined']}
    records=[]
    for jar_name in sorted({r['jar'] for r in selected}):
        source=Path(inputs[jar_name]['original']);assert sha(source)==inputs[jar_name]['sha256']
        handlers=[r for r in selected if r['jar']==jar_name];dest=OUT/jar_name;changes=[]
        with zipfile.ZipFile(source) as original,zipfile.ZipFile(dest,'w',zipfile.ZIP_DEFLATED) as result:
            assert not any(n.upper().endswith(('.SF','.RSA','.DSA')) for n in original.namelist())
            for info in original.infolist():
                data=original.read(info.filename);matches=[r for r in handlers if r['entry']==info.filename]
                if matches:
                    before=OUT/'input.class';after=OUT/'output.class';before.write_bytes(data)
                    command=[str(JAVA),'-cp',CP,'CooperativeCastRedirect',str(before),str(after),','.join(r['method'] for r in matches)]
                    run=subprocess.run(command,capture_output=True,text=True);assert run.returncode==0,run.stdout+run.stderr
                    data=after.read_bytes();changes.append(dict(entry=info.filename,handlers=[r['method'] for r in matches],evidence=run.stdout.strip()))
                result.writestr(info,data)
        with zipfile.ZipFile(source) as old,zipfile.ZipFile(dest) as new:
            assert old.namelist()==new.namelist()
            assert {n for n in old.namelist() if old.read(n)!=new.read(n)}=={r['entry'] for r in changes}
            assert new.testzip() is None
        records.append(dict(name=jar_name,source=str(source),source_sha256=sha(source),candidate=str(dest),sha256=sha(dest),changed_classes=changes))
    verify=subprocess.run([str(JAVA),'-cp',CP,'VerifyBackport',*[r['candidate'] for r in records]],capture_output=True,text=True)
    assert verify.returncode==0,verify.stdout+verify.stderr
    (OUT/'BYTECODE_CHECK.txt').write_text(verify.stdout)
    product=json.loads((ROOT/'build/native-port-candidates.json').read_text())
    assert product['source_sha256']==source_hash()
    modern=next(r for r in product['artifacts'] if r['family']=='modern')
    product_path=Path(modern['artifact']);assert sha(product_path)==modern['sha256']
    profile=BASE/'magic play test';existing=next((profile/'mods').glob('arcane_horizons_equipment_and_grimoires-*.jar'))
    overrides=[dict(name=product_path.name,source=str(product_path),sha256=sha(product_path),replaces=[dict(name=existing.name,sha256=sha(existing))])]
    for record in records:
        row=dict(name=record['name'],source=record['candidate'],sha256=record['sha256'])
        active=profile/'mods'/record['name']
        if active.exists():
            assert sha(active)==record['source_sha256'],'Installed source differs; review before replacement'
            row['replaces']=[dict(name=active.name,sha256=sha(active))]
        overrides.append(row)
    (OUT/'PACK1_OVERRIDES.json').write_text(json.dumps(overrides,indent=2)+'\n')
    (OUT/'PLAN.json').write_text(json.dumps(dict(status='isolated proof only; not installed',records=records,
        product_source_sha256=source_hash(),scope='Preserve all resources, original handler branches and exception scopes. Native fallback calls delegate through a cooperative operation; native startup and gameplay remain pending.'),indent=2)+'\n')
    print(verify.stdout.strip());print('Prepared 3 isolated addon candidates, 5 cooperative handlers; profiles unchanged.')

if __name__=='__main__':main()
