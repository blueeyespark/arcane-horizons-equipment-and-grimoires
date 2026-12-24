"""Launch an offline, disposable Windows client from installed official metadata.

No account tokens, launcher sessions or player worlds are read. The supplied
game directory must be an explicit workspace test directory with its own mods.
"""
import argparse,json,os,re,subprocess,zipfile,sys,hashlib,uuid
from pathlib import Path

def allowed(rules):
    rules=rules or []
    result=not rules
    for rule in rules:
        platform=rule.get('os',{});features=rule.get('features',{})
        match=(platform.get('name','windows')=='windows' and platform.get('arch','amd64') in ('amd64','x86_64')
               and all(not value for value in features.values()))
        if match:result=rule['action']=='allow'
    return result

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--install',type=Path,required=True);p.add_argument('--game',type=Path,required=True);p.add_argument('--java',type=Path,required=True);p.add_argument('--forge',default='47.4.28');p.add_argument('--quick-world');p.add_argument('--heap-gib',type=int,default=6,choices=range(2,17));p.add_argument('--native-memory-tracking',action='store_true');p.add_argument('--string-deduplication',action='store_true');a=p.parse_args()
    install=a.install.resolve();game=a.game.resolve();assert game.is_relative_to(Path('build').resolve())
    game.mkdir(parents=True,exist_ok=True);natives=game/'natives';natives.mkdir(exist_ok=True)
    vanilla=json.loads((install/'versions/1.20.1/1.20.1.json').read_text());version='forge-'+a.forge
    forge=json.loads((install/'versions'/version/(version+'.json')).read_text());libraries={}
    for entry in vanilla['libraries']+forge['libraries']:
        if not allowed(entry.get('rules',[])):continue
        parts=entry['name'].split(':');classifier=parts[3] if len(parts)>3 else ''
        if classifier.endswith(('-arm64','-x86')):continue
        artifact=entry.get('downloads',{}).get('artifact',{});relative=artifact.get('path')
        if relative:
            path=install/'libraries'/relative;assert path.is_file(),str(path)
            libraries[(parts[0],parts[1],classifier)]=path
            if classifier=='natives-windows':
                with zipfile.ZipFile(path) as z:
                    for name in z.namelist():
                        if name.lower().endswith('.dll'):
                            target=natives/Path(name).name;data=z.read(name)
                            if not target.exists() or target.read_bytes()!=data:target.write_bytes(data)
    classpath=os.pathsep.join(str(x) for x in libraries.values())+os.pathsep+str(install/'versions'/version/(version+'.jar'))
    # Use vanilla's normal offline UUID format rather than a synthetic all-zero ID.
    offline_uuid=uuid.UUID(bytes=hashlib.md5(b'OfflinePlayer:ArcanePackCheck').digest(),version=3).hex
    values=dict(natives_directory=str(natives),launcher_name='ArcaneHorizonsOfflineCheck',launcher_version='1',classpath=classpath,
                library_directory=str(install/'libraries'),classpath_separator=os.pathsep,version_name=version,
                auth_player_name='ArcanePackCheck',game_directory=str(game),assets_root=str(install/'assets'),
                assets_index_name=vanilla['assetIndex']['id'],auth_uuid=offline_uuid,
                auth_access_token='0',clientid='0',auth_xuid='0',user_type='legacy',version_type='release')
    def expand(arguments):
        out=[]
        for item in arguments:
            if isinstance(item,dict):
                if not allowed(item.get('rules',[])):continue
                item=item['value']
            for text in item if isinstance(item,list) else [item]:
                text=re.sub(r'\$\{([^}]+)\}',lambda m:values[m[1]],text);out.append(text)
        return out
    args=[str(a.java),f'-Xmx{a.heap_gib}G',*(['-XX:NativeMemoryTracking=summary'] if a.native_memory_tracking else []),*(['-XX:+UseStringDeduplication'] if a.string_deduplication else []),'-Darcane.clientStartupProbe=true',*expand(vanilla['arguments']['jvm']),*expand(forge['arguments']['jvm']),forge['mainClass'],
          *expand(vanilla['arguments']['game']),*expand(forge['arguments']['game']),'--width','960','--height','540']
    if a.quick_world:
        world=(game/'saves'/a.quick_world).resolve()
        assert Path(a.quick_world).name==a.quick_world and world.is_relative_to(game/'saves') and world.is_dir()
        quicklog=game/'quickPlay/log.json';quicklog.parent.mkdir(exist_ok=True)
        args.extend(['--quickPlayPath',str(quicklog),'--quickPlaySingleplayer',a.quick_world])
    startup=subprocess.STARTUPINFO();startup.dwFlags|=subprocess.STARTF_USESHOWWINDOW;startup.wShowWindow=0
    (game/'OFFLINE_CLIENT_ARGUMENTS.json').write_text(json.dumps(args,indent=2)+'\n')
    with (game/'offline-client-console.log').open('w',encoding='utf8') as log:
        process=subprocess.Popen(args,cwd=game,stdout=log,stderr=subprocess.STDOUT,startupinfo=startup)
    (game/'OFFLINE_CLIENT_PROCESS.json').write_text(json.dumps(dict(pid=process.pid,game_directory=str(game),forge=a.forge,heap_gib=a.heap_gib,native_memory_tracking=a.native_memory_tracking,string_deduplication=a.string_deduplication,
        account='offline synthetic identity; no user token',scope='Disposable client and optional explicit disposable world only; no player-profile saves.'),indent=2)+'\n')
    subprocess.Popen([sys.executable,str(Path(__file__).with_name('record_client_exit.py')),
                      '--pid',str(process.pid),'--game',str(game)],
                     stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL,
                     startupinfo=startup,creationflags=subprocess.CREATE_NO_WINDOW)
    print('OFFLINE_CLIENT_PID',process.pid)

if __name__=='__main__':main()
