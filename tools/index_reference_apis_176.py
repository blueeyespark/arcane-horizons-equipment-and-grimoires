"""Index local reference metadata/public signatures, not implementation source or executable code."""
from pathlib import Path
import struct,json,zipfile,hashlib,tomllib

root=Path(__file__).resolve().parents[1]
mods=Path(r'C:\Users\YOUR_USERNAME\curseforge\minecraft\Instances\storage\mods')
out=root/'build/storage-reference-api-176';out.mkdir(exist_ok=True)

class Reader:
    def __init__(self,data):self.data=data;self.offset=0
    def read(self,n):value=self.data[self.offset:self.offset+n];assert len(value)==n;self.offset+=n;return value
    def u1(self):return self.read(1)[0]
    def u2(self):return struct.unpack('>H',self.read(2))[0]
    def u4(self):return struct.unpack('>I',self.read(4))[0]

def signatures(data):
    r=Reader(data);assert r.u4()==0xcafebabe;r.u2();version=r.u2();count=r.u2();cp=[None]*count;i=1
    while i<count:
        tag=r.u1()
        if tag==1:cp[i]=r.read(r.u2()).decode('utf-8',errors='replace')
        elif tag in (3,4,9,10,11,12,17,18):r.read(4)
        elif tag in (5,6):r.read(8);i+=1
        elif tag in (7,8,16,19,20):r.read(2)
        elif tag==15:r.read(3)
        else:raise ValueError('Unknown constant pool tag '+str(tag))
        i+=1
    flags=r.u2();r.u2();r.u2();r.read(2*r.u2())
    members=[]
    for kind in ('field','method'):
        for n in range(r.u2()):
            access=r.u2();name=cp[r.u2()];descriptor=cp[r.u2()];code=0
            for k in range(r.u2()):
                attribute=cp[r.u2()];size=r.u4();payload=r.read(size)
                if attribute=='Code':code=struct.unpack_from('>I',payload,4)[0]
            if access&5:members.append({'kind':kind,'name':name,'descriptor':descriptor,'access':access,'code_bytes':code})
    return {'class_version':version,'access':flags,'members':members}

summary=[]
for jar in sorted(mods.glob('*.jar')):
    classes=[];errors=[];metadata={}
    with zipfile.ZipFile(jar) as archive:
        if 'META-INF/mods.toml' in archive.namelist():
            try:metadata=tomllib.loads(archive.read('META-INF/mods.toml').decode('utf-8-sig'))
            except (ValueError,UnicodeError) as error:metadata={'parse_error':str(error)}
        for name in archive.namelist():
            if name.endswith('.class') and not name.startswith('META-INF/'):
                try:classes.append({'class':name[:-6].replace('/','.'),**signatures(archive.read(name))})
                except (ValueError,AssertionError,struct.error) as error:errors.append({'class':name,'error':str(error)})
    result={'jar':jar.name,'sha256':hashlib.sha256(jar.read_bytes()).hexdigest(),'metadata':metadata,'classes':classes,'errors':errors}
    (out/(jar.stem+'.json')).write_text(json.dumps(result,indent=2),encoding='utf-8')
    summary.append({'jar':jar.name,'sha256':result['sha256'],'classes':len(classes),'public_protected_members':sum(len(c['members']) for c in classes),'errors':errors,'mod_ids':[m.get('modId','') for m in metadata.get('mods',[])]})
(out/'manifest.json').write_text(json.dumps(summary,indent=2),encoding='utf-8')
print(json.dumps({'jars':len(summary),'classes_indexed':sum(r['classes'] for r in summary),'public_protected_members':sum(r['public_protected_members'] for r in summary),'parse_errors':sum(len(r['errors']) for r in summary)},indent=2))
if any(r['errors'] for r in summary):raise SystemExit(1)
