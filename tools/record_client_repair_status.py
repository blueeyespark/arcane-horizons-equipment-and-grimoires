"""Record actual installed client-probe results separately from native GameTest fixtures."""
from pathlib import Path
import json,hashlib
ROOT=Path(__file__).resolve().parents[1];BASE=Path(r'C:/Users/YOUR_USERNAME/curseforge/minecraft/Instances')
rows=[]
hash_cache={}
def archive_hash(path):
 stat=path.stat();key=(stat.st_dev,stat.st_ino or str(path.resolve()),stat.st_size,stat.st_mtime_ns)
 if key not in hash_cache:
  with path.open('rb') as stream:hash_cache[key]=hashlib.file_digest(stream,'sha256').hexdigest()
 return hash_cache[key]
for n in range(1,7):
 profile=BASE/('magic play test'+(' '+str(n) if n>1 else ''))
 meta=json.loads((profile/'minecraftinstance.json').read_text(encoding='utf-8-sig'))
 manifest=json.loads((profile/'ARCANE_HORIZONS_TEST_PACK.json').read_text())
 jars=sorted(p.name for p in (profile/'mods').glob('*.jar'))
 installed_hashes={name:archive_hash(profile/'mods'/name) for name in jars}
 probes=[]
 for result in sorted((ROOT/'build/production-client-probes').glob(f'pack-{n}-*/RESULT.json'),key=lambda p:p.stat().st_mtime):
  data=json.loads(result.read_text())
  input_jars=sorted(p.name for p in (result.parent/'mods').glob('*.jar') if p.name!='ah-startup-observer.jar')
  data['matches_current_jar_names']=input_jars==jars
  data['matches_current_forge']=data.get('forge')==meta['baseModLoader']['forgeVersion']
  data['matches_current_jar_hashes']=input_jars==jars and all(archive_hash(result.parent/'mods'/name)==digest for name,digest in installed_hashes.items())
  launch_inventory=result.parent/'INPUT_HASHES.json'
  data['hash_evidence']='post_run_archive_comparison'
  if launch_inventory.exists():
   frozen=json.loads(launch_inventory.read_text())
   hashes={name:digest for name,digest in frozen['archives'].items() if name!='ah-startup-observer.jar'}
   data['matches_current_jar_hashes']=hashes==installed_hashes and data['matches_current_jar_hashes']
   data['matches_current_forge']=data['matches_current_forge'] and frozen['forge']==meta['baseModLoader']['forgeVersion']
   data['hash_evidence']='recorded_before_launch'
  data['report']=str(result.relative_to(ROOT))
  probes.append(data)
 row=dict(pack=n,profile=profile.name,forge=meta['baseModLoader']['forgeVersion'],jars=len(jars),quarantined=manifest.get('crash_repair_quarantine',[]),latest_probe=probes[-1] if probes else None,latest_current_probe=next((d for d in reversed(probes) if d['matches_current_jar_hashes'] and d['matches_current_forge']),None))
 rows.append(row)
out=ROOT/'build/client-crash-repair-2026-11-10/STATUS.json';out.write_text(json.dumps(rows,indent=2)+'\n')
for row in rows:
 current=row['latest_current_probe'];print(row['pack'],row['forge'],row['jars'],'jars',current['status'] if current else 'No completed probe for current repaired inputs')
lines=['# Six-pack client crash repair','', 'Updated November 10, 2026. This report concerns installed client addon combinations. Native GameTest results are recorded separately and do not certify these combinations.','', '| Pack | Restored Forge | Active jars | Preserved incompatible jars | Latest completed probe of current jars |','| --- | --- | ---: | ---: | --- |']
for row in rows:
 current=row['latest_current_probe'];state=current['status'] if current else 'Pending retry'
 lines.append(f"| {row['pack']} | {row['forge']} | {row['jars']} | {len(row['quarantined'])} | {state} |")
lines+=['', 'Missing collision-prone config defaults were seeded from the same pack?s successful production startup. Existing config files were not overwritten. Manifests record startup evidence separately from pending gameplay acceptance.', '', '## Verification limits','','Offline production clients run in isolated workspace directories with the actual profile jars and a probe-only screen observer. Saved worlds and real account credentials are not used. Later probes copy profile config/defaultconfigs/kubejs/scripts. A title-screen pass is only startup acceptance; casting, storage, multiplayer, and existing-world acceptance remain separate. Timeouts are not passes.','', 'Forge settings were restored while CurseForge was closed. The official Forge 47.2.20 installer supplied eight missing production libraries; no existing libraries were overwritten.','', 'Each removed jar is preserved in its profile under `arcane-horizons-pack-backups/client-crash-repair-2026-11-10/`, with its original hash recorded in `ARCANE_HORIZONS_TEST_PACK.json`. No worlds or mod source were changed by these pack repairs. The probe-only observer is never installed into the six user profiles.','','## Per-pack changes','']
for row in rows:
 lines += [f"### Pack {row['pack']}",'']
 for q in row['quarantined']:lines.append(f"- `{q['name']}`: {q.get('reason','See initial repair plan.')}")
 current=row['latest_current_probe']
 if current:lines+=['',f"Probe: `{current['report']}`."]
 lines.append('')
(ROOT/'docs/testing/CLIENT_CRASH_REPAIR_2026-11-10.md').write_text('\n'.join(lines)+'\n',encoding='utf-8')
native_counts=['1849 / 1849','43 / 43','43 / 43','43 / 43','26 / 26','26 / 26']
iron=['3.16.3','3.16.3','3.15.6','3.15.0','3.4.0.11','3.4.0']
startup_passes=sum(1 for row in rows if row['latest_current_probe'] and row['latest_current_probe']['status']=='title_screen_confirmed')
summary=['# Six-pack readiness','',f'Updated November 10, 2026. **{startup_passes}/6 repaired profiles reached the title screen.** Full gameplay compatibility remains pending. See [the client repair record](CLIENT_CRASH_REPAIR_2026-11-10.md) for preserved jars, reasons, and actual probe evidence.','','| Pack | Forge / Iron | Source-matched native fixture | Current installed client check |','| --- | --- | --- | --- |']
for i,row in enumerate(rows):
 current=row['latest_current_probe'];state=current['status'] if current else 'Pending repaired-input retry'
 summary.append(f"| {row['pack']} | {row['forge']} / {iron[i]} | {native_counts[i]} passed | {state} |")
summary+=['','Native fixtures exercise AH-owned native adapters; they do not certify complete installed addon combinations. Historical and modern builds use separate typed artifacts. 5.6.206-dev remains installed: modern adapters in packs 1-4, iron34 in packs 5-6. Product source and jars were not changed during client pack repair.','','Client probes use offline accounts, isolated game directories, actual installed jar archives, and a probe-only observer. Configuration and scripts are copied for later probes. Saved worlds are not opened. Timeouts and unclassified loading notice screens are not passes. Title-screen success still leaves gameplay, multiplayer, storage, casting, and existing-world acceptance pending.','','Forge settings were restored while CurseForge was closed. Incompatible jar combinations are preserved in per-profile crash-repair backups. Addon versions are routed to appropriate Forge/Iron families; unsupported native classes or methods are not fabricated.','','Native fixture evidence: `build/six-pack-native-port-progress.json`. Client repair evidence: `build/client-crash-repair-2026-11-10/STATUS.json`. Addon linkage audit: `docs/research/SIX_PACK_ADDON_NATIVE_API_AUDIT_2026-11-09.md`.']
summary += ['', 'Gameplay retest instructions: [5.6.206 six-pack client retest](SIX_PACK_CLIENT_RETEST_5.6.206.md).']
(ROOT/'docs/testing/SIX_PACK_CURRENT_STATUS.md').write_text('\n'.join(summary)+'\n',encoding='utf-8')
