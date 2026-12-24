"""Boot a private disposable Forge server, generate a Forgotten Realm chunk, save and stop.
Does not touch the player's profile or saves. Server installation is a separate step.
"""
import argparse,hashlib,json,os,shutil,subprocess,threading,time
from pathlib import Path

def data_diagnostics(lines,lock):
 recipe_errors=[line.strip() for line in lines if 'Parsing error loading recipe' in line]
 registry_data_errors=[line.strip() for line in lines if '/ERROR]' in line and any(marker in line for marker in ['minecraft/TagLoader','minecraft/RegistryDataLoader','minecraft/RegistrySetBuilder','minecraft/RegistryOps'])]
 advancement_errors=[line.strip() for line in lines if any(marker in line for marker in ['Parsing error loading custom advancement','Couldn\'t parse element advancements:'])]
 attributes=sorted(set(line.split('Entity ',1)[-1].strip() for line in lines if '/ERROR]' in line and 'Entity ' in line and 'has no attributes' in line))
 receipt=Path(__file__).with_name('PROJECTILE_DIAGNOSTICS.json')
 reviewed=json.loads(receipt.read_text(encoding='utf8')) if receipt.exists() else {'archives':{},'diagnostics':[]}
 hashes={r['filename']:r['sha256'] for r in lock['mods']}
 allowed=reviewed['diagnostics'] if reviewed['archives'] and all(hashes.get(k)==v for k,v in reviewed['archives'].items()) else []
 return dict(recipe_errors=recipe_errors,registry_data_errors=registry_data_errors,advancement_errors=advancement_errors,
  entity_attribute_diagnostics=attributes,unreviewed_entity_attribute_diagnostics=[s for s in attributes if s not in allowed])

def main():
 p=argparse.ArgumentParser();p.add_argument('--server',type=Path,required=True);p.add_argument('--staging',type=Path,required=True);p.add_argument('--lock',type=Path,required=True);p.add_argument('--java',type=Path,required=True);p.add_argument('--timeout',type=int,default=2400);p.add_argument('--heap-mib',type=int,default=11264);p.add_argument('--level-name',default='world');p.add_argument('--reuse-mods',action='store_true');p.add_argument('--require-log-marker',action='append',default=[]);p.add_argument('--check-medieval-toggle',action='store_true');a=p.parse_args()
 if a.check_medieval_toggle:a.require_log_marker.extend(['Medieval equipment rule: OFF. 4 configured items.', 'Medieval equipment rule: ON. 4 configured items.'])
 server=a.server.resolve();lock=json.loads(a.lock.read_text());mods=server/'mods';mods.mkdir(exist_ok=True)
 if list(mods.glob('*.jar')):
  expected={r['filename']:r['sha512'] for r in lock['mods'] if r['server']!='unsupported'}
  if not a.reuse_mods or {f.name:hashlib.sha512(f.read_bytes()).hexdigest() for f in mods.glob('*.jar')}!=expected:raise RuntimeError('Existing server mod inventory differs from lock')
 selected=[]
 for record in lock['mods']:
  if record['server']=='unsupported':continue
  src=a.staging/record['filename']; dest=mods/record['filename']
  # Reuse a fully hash-verified dedicated-server inventory without copying
  # hundreds of immutable third-party JARs again.
  if not (a.reuse_mods and dest.is_file()):
   if hashlib.sha512(src.read_bytes()).hexdigest()!=record['sha512']:
    raise RuntimeError(f'Staging mod failed SHA-512 verification: {src.name}')
   shutil.copy2(src,dest)
  selected.append(dest.name)
 (server/'eula.txt').write_text('eula=true\n')
 # This disposable no-login test has no exported server settings and binds only loopback.
 (server/'server.properties').write_text('server-ip=127.0.0.1\nserver-port=0\nonline-mode=false\nlevel-seed=20261212\nview-distance=2\nsimulation-distance=2\nmax-players=2\nspawn-protection=0\nlevel-name='+a.level_name+'\n')
 # The 387-JAR pack requires Forge 47.4.28; never boot an old hardcoded
 # 47.4.10 Windows instance (or silently switch to the wrong native profile).
 forge_version=lock.get('forge')
 minecraft_version=lock.get('minecraft')
 if not forge_version or not minecraft_version:
  raise RuntimeError('Pack lock must declare exact Forge and Minecraft versions')
 args_name='win_args.txt' if os.name=='nt' else 'unix_args.txt'
 argsfile=server/'libraries'/'net'/'minecraftforge'/'forge'/f'{minecraft_version}-{forge_version}'/args_name
 if not argsfile.is_file():
  raise FileNotFoundError(f'Expected exact locked server bootstrap: {argsfile}')
 if a.heap_mib<1024 or a.timeout<60:
  raise ValueError('Heap must be >= 1024 MiB and startup timeout >= 60 seconds')
 argv=[str(a.java),f'-Xmx{a.heap_mib}M','@'+str(argsfile),'nogui'];started=time.monotonic();lines=[];ready=False;generated=False
 with (server/'smoke-console.log').open('w',encoding='utf8') as log:
  proc=subprocess.Popen(argv,cwd=server,stdin=subprocess.PIPE,stdout=subprocess.PIPE,stderr=subprocess.STDOUT,text=True,encoding='utf8',errors='replace')
  def watchdog():
   time.sleep(a.timeout)
   if proc.poll() is None:proc.kill()
  threading.Thread(target=watchdog,daemon=True).start()
  for line in proc.stdout:
   log.write(line);log.flush();lines.append(line)
   if 'Done (' in line and not ready:
    ready=True;print('SERVER_READY',flush=True)
    if a.check_medieval_toggle:proc.stdin.write('arcane-medieval off\narcane-medieval on\n');proc.stdin.flush()
    proc.stdin.write('execute in school_equipment_complements:forgotten_realm run forceload add 0 0\n');proc.stdin.flush()
    def probe_realm():
     for attempt in range(60):
      time.sleep(1)
      if proc.poll() is not None or generated:return
      proc.stdin.write('execute in school_equipment_complements:forgotten_realm if loaded 0 110 0 run setblock 0 110 0 minecraft:gold_block\nexecute in school_equipment_complements:forgotten_realm if loaded 0 110 0 if block 0 110 0 minecraft:gold_block run say NEW_MAGIC_PACK_REALM_CHUNK_LOADED\n');proc.stdin.flush()
    threading.Thread(target=probe_realm,daemon=True).start()
   if '[Server]' in line and 'NEW_MAGIC_PACK_REALM_CHUNK_LOADED' in line and not generated:
    generated=True;proc.stdin.write('save-all flush\nstop\n');proc.stdin.flush()
  code=proc.wait()
 text=''.join(lines);fatal=[s for s in ['Failed to load registries','Encountered an unexpected exception','LoadingFailedException','MixinApplyError','ModLoadingException','NoSuchMethodError'] if s in text]
 diagnostics=data_diagnostics(lines,lock)
 data_ok=not any(diagnostics[k] for k in ['recipe_errors','registry_data_errors','advancement_errors','unreviewed_entity_attribute_diagnostics'])
 missing_markers=[marker for marker in a.require_log_marker if marker not in text]
 script_errors=[line.strip() for line in lines if ('/ERROR]' in line and 'KubeJS' in line) or any(marker in line for marker in ['Error loading KubeJS script','Unknown event ', 'ARCANE_MEDIEVAL_POLICY_FAILED'])]
 result=dict(**diagnostics,server_ready=ready,realm_chunk_loaded_and_block_confirmed=generated,exit_code=code,fatal_markers=fatal,
  required_log_markers=a.require_log_marker,missing_log_markers=missing_markers,script_errors=script_errors,
  medieval_toggle_on_off_verified=a.check_medieval_toggle and not missing_markers,
  passed=ready and generated and code==0 and not fatal and data_ok and not missing_markers and not script_errors,server_mod_count=len(selected),client_pack_mod_count=len(lock['mods']),
  minecraft_version=minecraft_version,forge_version=forge_version,heap_mib=a.heap_mib,timeout_seconds=a.timeout,
  elapsed_seconds=round(time.monotonic()-started,1),log_sha256=hashlib.sha256((server/'smoke-console.log').read_bytes()).hexdigest(),
  scope='Production Forge dedicated-server startup and disposable world/realm chunk generation, save and shutdown. Client rendering, combat balance and live multiplayer remain pending.')
 (server/'SMOKE_RESULT.json').write_text(json.dumps(result,indent=2)+'\n',encoding='utf8');print(json.dumps(result,indent=2))
 if not result['passed']:raise SystemExit(1)
if __name__=='__main__':main()
