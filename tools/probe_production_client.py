"""Offline production-client startup probe in an isolated directory; never opens saved worlds."""
from pathlib import Path
import argparse,hashlib,json,os,re,shutil,subprocess,time,uuid,zipfile,msvcrt
ROOT=Path(__file__).resolve().parents[1];BASE=Path(r'C:/Users/YOUR_USERNAME/curseforge/minecraft/Instances');INSTALL=BASE.parent/'Install'

def capture_probe_window(pid,dest):
 """Capture only this tool's Minecraft window, never the user's desktop."""
 try:
  import ctypes
  from PIL import ImageGrab
  windows=[]
  @ctypes.WINFUNCTYPE(ctypes.c_bool,ctypes.c_void_p,ctypes.c_void_p)
  def visit(hwnd,param):
   owner=ctypes.c_ulong();ctypes.windll.user32.GetWindowThreadProcessId(hwnd,ctypes.byref(owner))
   if owner.value==pid and ctypes.windll.user32.IsWindowVisible(hwnd):windows.append(hwnd)
   return True
  ctypes.windll.user32.EnumWindows(visit,0)
  if windows:ImageGrab.grab(window=windows[0]).save(dest/'final-probe-window.png')
 except Exception as error:(dest/'window-capture-note.txt').write_text(str(error))
def allowed(rules):
 rules=rules or []
 result=not rules
 for rule in rules:
  osrule=rule.get('os',{});match=osrule.get('name','windows')=='windows' and osrule.get('arch','amd64') in ['amd64','x86_64'] and not rule.get('features')
  if match:result=rule['action']=='allow'
 return result
def values(entries):
 out=[]
 for entry in entries:
  if isinstance(entry,str):out.append(entry)
  elif allowed(entry.get('rules',[])):
   v=entry['value'];out.extend(v if isinstance(v,list) else [v])
 return out
def main():
 parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('pack',type=int);parser.add_argument('--timeout',type=int,default=180);parser.add_argument('--candidate-overrides',type=Path,help='Workspace JSON with add/replace archives, for isolated tests only');parser.add_argument('--export-living-entity',action='store_true',help='Export only the actually transformed LivingEntity class for injection-order review');parser.add_argument('--export-fire-renderers',action='store_true',help='Export native Minecraft classes for renderer and combat composition checks')
 parser.add_argument('--verify-bard-registries',action='store_true',help='Verify the shared Bard bridge returns the actual FamiliarsLib registry objects before accepting startup')
 parser.add_argument('--export-casting',action='store_true',help='Export actually transformed Iron classes for cooperative casting review')
 parser.add_argument('--export-world-ticks',action='store_true',help='Also export transformed Minecraft classes for scheduled-tick hook reachability checks')
 parser.add_argument('--casting-load-only',action='store_true',help='Stop after forced native casting/tooltip loading; this is not title-screen acceptance')
 parser.add_argument('--profile-directory',type=Path,help='Explicit restored workspace profile inputs; no CurseForge registration needed')
 parser.add_argument('--capture-registries',action='store_true',help='Capture actual selected mod versions and global item/school/spell keys at title screen')
 parser.add_argument('--verify-cooking-migration',action='store_true',help='Parse the two original Create/Galosphere cooking resources through native RecipeManager and verify migrated outputs')
 parser.add_argument('--verify-new-world-data',action='store_true',help='Open the native fresh-world screen after startup to validate default datapack loading; never press Create or load a save')
 parser.add_argument('--verify-addon-api',action='store_true',help='Load nine reviewed original addon classes and verify native particle and shockwave identities; no casts or summons')
 parser.add_argument('--addon-definitions-only',action='store_true',help='Use isolated instrumentation to capture nine native class definitions; not title-screen or gameplay acceptance')
 parser.add_argument('--inventory-load-only',action='store_true',help='Verify changed native inventory/client classes and transfer action registration; not GUI rendering or full startup acceptance')
 a=parser.parse_args()
 if a.casting_load_only and not a.export_casting:parser.error('--casting-load-only requires --export-casting')
 lock_path=ROOT/'build/production-client-probes/active-client.lock';lock_path.parent.mkdir(parents=True,exist_ok=True)
 client_lock=lock_path.open('a+b');client_lock.write(b'0');client_lock.flush();client_lock.seek(0)
 try:msvcrt.locking(client_lock.fileno(),msvcrt.LK_NBLCK,1)
 except OSError:raise SystemExit('Another isolated client probe is active. Run client probes sequentially to preserve native memory.')
 profile=a.profile_directory.resolve() if a.profile_directory else BASE/('magic play test'+(' '+str(a.pack) if a.pack>1 else ''));meta=json.loads((profile/'minecraftinstance.json').read_text(encoding='utf-8-sig'));forge=meta['baseModLoader']['forgeVersion'];native=json.loads(meta['baseModLoader']['versionJson']);vanilla=json.loads((INSTALL/'versions/1.20.1/1.20.1.json').read_text())
 dest=ROOT/'build/production-client-probes'/('pack-'+str(a.pack)+'-'+str(time.time_ns()));dest.mkdir(parents=True);(dest/'natives').mkdir()
 # Hardlinks are read-only archive inputs; all game-generated data stays isolated.
 (dest/'mods').mkdir()
 for jar in (profile/'mods').glob('*.jar'):os.link(jar,dest/'mods'/jar.name)
 if a.candidate_overrides:
  overrides=json.loads(a.candidate_overrides.read_text())
  for entry in overrides:
   source=Path(entry['source']).resolve();name=entry['name']
   assert Path(name).name==name and name.endswith('.jar'),name
   assert source.is_file() and zipfile.is_zipfile(source),source
   if entry.get('sha256'):
    assert hashlib.sha256(source.read_bytes()).hexdigest()==entry['sha256'],'Candidate archive changed'
   for replaced in entry.get('replaces',[]):
    old_name=replaced['name']
    assert Path(old_name).name==old_name and old_name.endswith('.jar'),old_name
    old=dest/'mods'/old_name
    assert old.is_file() and hashlib.sha256(old.read_bytes()).hexdigest()==replaced['sha256'],'Installed replacement input changed'
    old.unlink() # Remove only this isolated hardlink, retaining installed bytes.
   target=dest/'mods'/name
   if target.exists():target.unlink() # Only the isolated hardlink, never the profile jar.
   shutil.copy2(source,target)
  (dest/'CANDIDATE_OVERRIDES.json').write_text(json.dumps(overrides,indent=2)+'\n')
 observer=ROOT/'build/startup-observer/ah-startup-observer.jar'
 if observer.exists():shutil.copy2(observer,dest/'mods'/observer.name)
 # Freeze the launch inventory. Later changes to a hardlinked archive must not
 # retroactively become evidence that those new bytes passed an earlier launch.
 launch_hashes={p.name:hashlib.sha256(p.read_bytes()).hexdigest() for p in sorted((dest/'mods').glob('*.jar'))}
 (dest/'INPUT_HASHES.json').write_text(json.dumps(dict(forge=forge,source_profile=profile.name,source_profile_directory=str(profile),archives=launch_hashes),indent=2)+'\n')
 # Copy pack-owned configuration/scripts; never copy saves, accounts, or launcher state.
 for folder in ['config','defaultconfigs','kubejs','scripts']:
  if (profile/folder).is_dir():shutil.copytree(profile/folder,dest/folder)
 (dest/'options.txt').write_text('autoJump:false\nfullscreen:false\nrenderDistance:2\nsimulationDistance:5\nmaxFps:20\n')
 libraries={}
 for lib in vanilla['libraries']+native['libraries']:
  if allowed(lib.get('rules',[])):
   parts=lib['name'].split(':');libraries[':'.join(parts[:2])+(':'+parts[3] if len(parts)>3 else '')]=lib
 classpath=[];missing=[]
 for lib in libraries.values():
  artifact=(lib.get('downloads') or {}).get('artifact')
  if artifact:
   path=INSTALL/'libraries'/artifact['path']
   if not path.is_file():missing.append(str(path))
   else:classpath.append(path)
  classifier=(lib.get('natives') or {}).get('windows')
  if classifier:
   artifact=lib['downloads']['classifiers'][classifier.replace('${arch}','64')];path=INSTALL/'libraries'/artifact['path']
   if not path.exists():missing.append(str(path));continue
   with zipfile.ZipFile(path) as z:
    for name in z.namelist():
     if name.lower().endswith('.dll'):(dest/'natives'/Path(name).name).write_bytes(z.read(name))
 for artifact in ['fmlcore','javafmllanguage','lowcodelanguage','mclanguage']:
  path=INSTALL/f'libraries/net/minecraftforge/{artifact}/1.20.1-{forge}/{artifact}-1.20.1-{forge}.jar'
  if not path.exists():missing.append(str(path))
  else:classpath.append(path)
 for path in [INSTALL/f'libraries/net/minecraftforge/forge/1.20.1-{forge}/forge-1.20.1-{forge}-client.jar',INSTALL/f'libraries/net/minecraftforge/forge/1.20.1-{forge}/forge-1.20.1-{forge}-universal.jar',INSTALL/'libraries/net/minecraft/client/1.20.1-20230612.114412/client-1.20.1-20230612.114412-extra.jar']:
  if not path.exists():missing.append(str(path))
  else:classpath.append(path)
 if missing:
  (dest/'RESULT.json').write_text(json.dumps(dict(pack=a.pack,forge=forge,probe_infrastructure_missing=missing),indent=2));print('Missing installed production libraries:',len(missing),dest,flush=True);return
 cp=';'.join(str(p) for p in classpath)
 replace={'natives_directory':str(dest/'natives'),'launcher_name':'ArcaneHorizonsOfflineProbe','launcher_version':'1','classpath':cp,'library_directory':str(INSTALL/'libraries'),'classpath_separator':';','version_name':'forge-'+forge,'auth_player_name':'AHStartupProbe','game_directory':str(dest),'assets_root':str(INSTALL/'assets'),'assets_index_name':vanilla['assetIndex']['id'],'auth_uuid':uuid.uuid4().hex,'auth_access_token':'0','clientid':'0','auth_xuid':'0','user_type':'legacy','version_type':'release'}
 def expand(s):
  for key,value in replace.items():s=s.replace('${'+key+'}',value)
  assert '${' not in s,s
  return s
 heap_mib=max(4096,min(10240,int(meta.get('allocatedMemory',8192))))
 args=['-Xmx'+str(heap_mib)+'M','-Xms512M','-XX:-OmitStackTraceInFastThrow','-DlegacyClassPath='+cp]+values(vanilla['arguments']['jvm'])+values(native['arguments']['jvm'])+[native['mainClass']]+values(vanilla['arguments']['game'])+values(native['arguments']['game'])+['--width','854','--height','480']
 if a.export_fire_renderers:args[:0]=['-Dmixin.debug.export=true','-Dmixin.debug.export.filter='+('net.**' if a.verify_bard_registries else 'net.minecraft.**'),'-Dah.probe.fireRenderers=true']
 elif a.export_casting:args[:0]=['-Dmixin.debug.export=true','-Dmixin.debug.export.filter='+('**' if a.export_world_ticks else 'io.redspace.ironsspellbooks.**'),'-Dah.probe.castingClasses=true']
 elif a.export_world_ticks:args[:0]=['-Dmixin.debug.export=true','-Dmixin.debug.export.filter=net.minecraft.server.level.ServerLevel']
 elif a.export_living_entity:args[:0]=['-Dmixin.debug.export=true','-Dmixin.debug.export.filter=net.minecraft.world.entity.LivingEntity']
 if a.verify_bard_registries:args[:0]=['-Dah.probe.bardRegistries=true']
 if a.casting_load_only:args[:0]=['-Dah.probe.castingEarly=true']
 if a.capture_registries:args[:0]=['-Dah.probe.captureRegistries=true']
 if a.verify_cooking_migration:args[:0]=['-Dah.probe.cookingMigration=true']
 if a.verify_new_world_data:args[:0]=['-Dah.probe.newWorldData=true']
 if a.verify_addon_api:args[:0]=['-Dah.probe.addonApi=true']
 if a.inventory_load_only:args[:0]=['-Dah.probe.inventoryClasses=true']
 if a.addon_definitions_only:
  capture=ROOT/'build/addon-definition-capture/ah-addon-definition-capture.jar'
  assert capture.is_file(),'Build the test-only definition observer first'
  args[:0]=['-javaagent:'+str(capture)]
  (dest/'DEFINITION_AGENT.json').write_text(json.dumps(dict(path=str(capture),sha256=hashlib.sha256(capture.read_bytes()).hexdigest()),indent=2)+'\n')
 args=[expand(v) for v in args];argfile=dest/'java.args';argfile.write_text('\n'.join('"'+v.replace('\\','\\\\').replace('"','\\"')+'"' for v in args),encoding='utf-8')
 java=INSTALL/'runtime/java-runtime-gamma/windows-x64/java-runtime-gamma/bin/java.exe'
 start=time.monotonic();status='timeout_without_startup_confirmation'
 with (dest/'console.log').open('w',encoding='utf-8') as stream:
  process=subprocess.Popen([str(java),'@'+str(argfile)],cwd=dest,stdout=stream,stderr=subprocess.STDOUT,creationflags=subprocess.CREATE_NO_WINDOW)
  (dest/'probe.pid').write_text(str(process.pid))
  try:
   while time.monotonic()-start<a.timeout and process.poll() is None:
    time.sleep(1)
    recent=(dest/'console.log').read_text(errors='replace')
    if a.inventory_load_only and (dest/'AH_INVENTORY_CLASSES_LOADED.txt').exists():status='native_inventory_classes_loaded_only';break
    if (dest/'AH_INVENTORY_CLASSLOAD_ERROR.txt').exists():status='confirmed_inventory_classload_failure';break
    if a.addon_definitions_only and len(list((dest/'addon-api-definitions').rglob('*.class')))==9:status='native_addon_definitions_captured_only';break
    if a.verify_new_world_data and (dest/'AH_NEW_WORLD_DATA_CONFIRMED.txt').exists():status='new_world_data_screen_confirmed';break
    if (dest/'AH_NEW_WORLD_DATA_ERROR.txt').exists():status='confirmed_new_world_data_probe_failure';break
    if (dest/'AH_ADDON_API_ERROR.txt').exists():status='confirmed_addon_api_failure';break
    if not a.verify_new_world_data and (dest/'AH_TITLE_SCREEN_CONFIRMED.txt').exists():status='title_screen_confirmed';break
    if a.casting_load_only and (dest/'AH_CASTING_CLASSES_LOADED.txt').exists():status='native_casting_classes_loaded_only';break
    if (dest/'AH_LOADING_ERROR_SCREEN.txt').exists():status='confirmed_loading_error_screen';break
    if (dest/'AH_NATIVE_CLASSLOAD_ERROR.txt').exists():status='confirmed_native_classload_failure';break
    if (dest/'AH_CASTING_CLASSLOAD_ERROR.txt').exists():status='confirmed_casting_classload_failure';break
    if (dest/'AH_BARD_REGISTRY_BRIDGE_ERROR.txt').exists():status='confirmed_bard_registry_bridge_failure';break
    if (dest/'AH_REGISTRY_CENSUS_ERROR.txt').exists():status='confirmed_registry_census_failure';break
    if (dest/'AH_COOKING_MIGRATION_ERROR.txt').exists():status='confirmed_cooking_migration_failure';break
    if any(marker in recent for marker in ['Exception in thread "main"','Failed to create mod instance.','Caused by: net.minecraftforge.fml.ModLoadingException:','Caused by: org.spongepowered.asm.mixin.injection.throwables.InjectionError','Caused by: org.spongepowered.asm.mixin.throwables.ClassMetadataNotFoundException','Crash report saved to:']):
     status='confirmed_startup_failure';break
   if process.poll() is not None and status!='confirmed_startup_failure':status='exited'
  finally:
   code=process.poll()
   if code is None:
    capture_probe_window(process.pid,dest)
    process.terminate();process.wait(timeout=20)
 text=(dest/'console.log').read_text(errors='replace');markers=[l for l in text.splitlines() if re.search(r'Caused by:|Exception in thread|Mixin apply failed|ResolutionException|Loading errors encountered|Sound engine started|Reloading ResourceManager|Created:.*atlas|OpenGL Renderer',l)]
 if 'There is insufficient memory for the Java Runtime Environment' in text:status='test_environment_native_memory_exhausted'
 result=dict(pack=a.pack,source_profile=profile.name,source_profile_directory=str(profile),forge=forge,directory=str(dest),status=status,exit_code=code,seconds=round(time.monotonic()-start),markers=markers[-18:],screens=[l for l in text.splitlines() if 'AH_PROBE_' in l][-12:],scope='Offline isolated production client startup with probe-only observer; no saved worlds or gameplay tested')
 result['bard_registry_bridge_confirmed']=(dest/'AH_BARD_REGISTRY_BRIDGE_CONFIRMED.txt').exists()
 result['casting_classes_loaded']=(dest/'AH_CASTING_CLASSES_LOADED.txt').exists()
 result['addon_api_confirmed']=(dest/'AH_ADDON_API_CONFIRMED.txt').exists()
 result['inventory_classes_loaded']=(dest/'AH_INVENTORY_CLASSES_LOADED.txt').exists()
 result['runtime_registry_census_captured']=(dest/'AH_RUNTIME_REGISTRY_CENSUS.json').exists()
 result['cooking_migration_confirmed']=(dest/'AH_COOKING_MIGRATION_CONFIRMED.txt').exists()
 result['title_screen_confirmed']=(dest/'AH_TITLE_SCREEN_CONFIRMED.txt').exists()
 result['new_world_data_screen_confirmed']=(dest/'AH_NEW_WORLD_DATA_CONFIRMED.txt').exists()
 if a.verify_new_world_data:result['scope']='Isolated production startup and native fresh-world datapack screen; no world created, saved world opened, gameplay or multiplayer tested'
 if a.casting_load_only:result['scope']='Focused isolated native casting/tooltip class loading only; not startup or gameplay acceptance'
 if a.addon_definitions_only:result['scope']='Instrumentation captured nine actual addon class definitions after Forge transformation; no startup, world or gameplay acceptance'
 if a.inventory_load_only:result['scope']='Focused isolated native client/inventory class loading and transfer actions; not title-screen, GUI rendering, gameplay or multiplayer acceptance'
 (dest/'RESULT.json').write_text(json.dumps(result,indent=2)+'\n');print(json.dumps(result,indent=2),flush=True)
if __name__=='__main__':main()
