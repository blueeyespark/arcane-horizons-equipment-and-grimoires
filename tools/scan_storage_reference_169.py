from pathlib import Path
import zipfile,json,hashlib,re,subprocess,shutil
root=Path(r'C:\Users\YOUR_USERNAME\curseforge\minecraft\Instances\storage\mods');out=Path('build/storage-reference-169');out.mkdir(exist_ok=True)
report=[];exe=next(Path(r'C:\Users\YOUR_USERNAME\.gradle\jdks\eclipse_adoptium-17-amd64-windows').rglob('javap.exe'))
wanted={'MEStorageScreen','Repo','Scrollbar','MEStorageMenu','BasicCellInventory','InventoryActionPacket','CraftingCalculation','StorageService','GridScreen','GridViewImpl','ItemStorageDisk','ItemStorageCache','ItemStorageTracker','ExternalStorageNetworkNode','CraftingManager','SecurityManager'}
for jar in sorted(root.glob('*.jar')):
    with zipfile.ZipFile(jar) as z:
        names=z.namelist();classes=[n for n in names if n.endswith('.class') and not n.startswith('META-INF/')];recipes=[n for n in names if '/recipes/' in n and n.endswith('.json')];langs={}
        for n in names:
            if n.endswith('/lang/en_us.json'):
                try:langs.update(json.loads(z.read(n)))
                except (ValueError,UnicodeError):pass
        mods=z.read('META-INF/mods.toml').decode(errors='replace') if 'META-INF/mods.toml' in names else ''
        rec={'jar':jar.name,'sha256':hashlib.sha256(jar.read_bytes()).hexdigest(),'classes':len(classes),'recipes':len(recipes),'mod_ids':re.findall(r'modId\s*=\s*"([^"]+)"',mods),'localized_entries':len(langs)};report.append(rec)
        (out/(jar.stem+'-inventory.json')).write_text(json.dumps({'classes':classes,'recipes':recipes,'language':langs},indent=2))
        if jar.name.startswith(('appliedenergistics2-','refinedstorage-1.')):
            source=out/jar.name;shutil.copy2(jar,source)
            with zipfile.ZipFile(source) as cz:
                selected=[n for n in cz.namelist() if n.endswith('.class') and '$' not in n and n.rsplit('/',1)[-1][:-6] in wanted]
                for n in selected:(out/(n[:-6].replace('/','.')+'.class')).write_bytes(cz.read(n))
            rec['bytecode_classes_inspected']=selected
            for n in selected:
                klass=n[:-6].replace('/','.');r=subprocess.run([str(exe),'-p','-c',str(out/(klass+'.class'))],capture_output=True,text=True)
                if r.returncode:raise RuntimeError(klass+r.stderr)
                (out/(klass+'.txt')).write_text(r.stdout)
(out/'manifest.json').write_text(json.dumps(report,indent=2))
print('Inventoried',len(report),'jars;',sum(r['classes'] for r in report),'top-level classes;',sum(r['recipes'] for r in report),'recipes')
for r in report:
    if 'bytecode_classes_inspected' in r: print(r['jar'],len(r['bytecode_classes_inspected']),'subsystem bytecode scans')
