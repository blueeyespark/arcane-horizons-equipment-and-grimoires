"""Read-only six-pack native API census. Findings require runtime review, not automatic removal.

Checks all top-level addon class constant pools, including inherited method resolution.
Optional integrations and unused constant-pool references can produce review findings.
Declared nested jars are inventoried by the metadata preflight, but Forge selects them.
"""
from pathlib import Path
import hashlib,json,re,struct,zipfile
from check_pack_versions import scan,evaluate
from verify_production_mixins import Reader,parse_class

ROOT=Path(__file__).resolve().parents[1]
PREFIX='io/redspace/ironsspellbooks/'

def class_shape(data):
    """Extract symbolic class hierarchy and class references without loading foreign code."""
    r=Reader(data)
    if r.u4()!=0xCAFEBABE:raise ValueError('Invalid class header')
    r.read(4);pool=[None]*r.u2();i=1
    while i<len(pool):
        tag=r.u1()
        if tag==1:pool[i]=r.read(r.u2()).decode('utf-8',errors='replace')
        elif tag in (3,4):r.read(4)
        elif tag in (5,6):r.read(8);i+=1
        elif tag in (7,8,16,19,20):pool[i]=(tag,r.u2())
        elif tag in (9,10,11,12,17,18):pool[i]=(tag,r.u2(),r.u2())
        elif tag==15:r.read(3)
        else:raise ValueError('Unknown pool tag '+str(tag))
        i+=1
    def name(index):return pool[pool[index][1]] if index else None
    r.u2();own=name(r.u2());parent=name(r.u2())
    parents=([parent] if parent else [])+[name(r.u2()) for _ in range(r.u2())]
    fields=set()
    for _ in range(r.u2()):
        r.u2();field_name=pool[r.u2()];descriptor=pool[r.u2()]
        fields.add((field_name,descriptor))
        for _ in range(r.u2()):
            r.u2();r.read(r.u4())
    field_refs=set()
    for v in pool:
        if isinstance(v,tuple) and v[0]==9:
            _,field_name,descriptor=pool[v[2]]
            field_refs.add((name(v[1]),pool[field_name],pool[descriptor]))
    refs={name(i) for i,v in enumerate(pool) if isinstance(v,tuple) and v[0]==7}
    _,methods,calls=parse_class(data)
    return dict(name=own,parents=parents,classes=refs,methods={(n,d) for n,d,_ in methods},calls=calls,
        fields=fields,field_refs=field_refs)


def resolve_field(types,owner,name,descriptor,seen=None):
    """Resolve inherited fields; Object has no fields. Unknown external parents remain review-only."""
    seen=set() if seen is None else seen
    if owner=='java/lang/Object' or owner in seen:return False
    seen.add(owner)
    if owner not in types:return None
    shape=types[owner]
    if (name,descriptor) in shape['fields']:return True
    unknown=False
    for parent in shape['parents']:
        found=resolve_field(types,parent,name,descriptor,seen)
        if found is True:return True
        unknown|=found is None
    return None if unknown else False

def resolve_method(types,owner,name,descriptor,seen=None):
    """True=resolved, False=proven absent in native hierarchy, None=external parent unknown."""
    seen=set() if seen is None else seen
    if owner in seen:return False
    seen.add(owner)
    if owner not in types:return None
    shape=types[owner]
    if (name,descriptor) in shape['methods']:return True
    if name=='<init>':return False  # Constructors are never inherited.
    unknown=False
    for parent in shape['parents']:
        # Object methods are outside this native-only audit.
        found=resolve_method(types,parent,name,descriptor,seen)
        if found is True:return True
        unknown|=found is None
    return None if unknown else False

def native_types(path,prefix=PREFIX):
    with zipfile.ZipFile(path) as z:
        return {n[:-6]:class_shape(z.read(n)) for n in z.namelist() if n.startswith(prefix) and n.endswith('.class')}

def inspect_addon(path,types,prefix=PREFIX):
    findings=[];native_classes=set();calls=set();field_refs=set();spell_refs=[];school_refs=[];orb_refs=[];errors=[]
    with zipfile.ZipFile(path) as z:
        own={n[:-6] for n in z.namelist() if n.endswith('.class')}
        for n in sorted(own):
            data=z.read(n+'.class')
            if prefix.encode() not in data:continue
            try:s=class_shape(data)
            except (ValueError,IndexError,struct.error) as e:
                errors.append(dict(source=n,reason=str(e)));continue
            refs={c for c in s['classes'] if c.startswith(prefix)}
            native_classes.update(refs)
            if any('AbstractSpell' in c for c in refs):spell_refs.append(n)
            if any('SchoolType' in c or 'SchoolRegistry' in c for c in refs):school_refs.append(n)
            if any('UpgradeOrb' in c or 'UpgradeType' in c for c in refs):orb_refs.append(n)
            for c in sorted(refs-types.keys()-own):
                findings.append(dict(source=n,kind='missing_native_class',owner=c))
            for owner,name,descriptor in s['calls']:
                if not owner.startswith(prefix) or owner in own:continue
                calls.add((owner,name,descriptor))
                if owner not in types:continue # Already reported as a missing class.
                if resolve_method(types,owner,name,descriptor) is False:
                    findings.append(dict(source=n,kind='missing_native_method',owner=owner,name=name,descriptor=descriptor))
            for owner,name,descriptor in s['field_refs']:
                if not owner.startswith(prefix) or owner in own:continue
                field_refs.add((owner,name,descriptor))
                if owner in types and resolve_field(types,owner,name,descriptor) is False:
                    findings.append(dict(source=n,kind='missing_native_field',owner=owner,name=name,descriptor=descriptor))
    return dict(native_class_references=len(native_classes),native_method_references=len(calls),
        native_field_references=len(field_refs),
        spell_reference_classes=spell_refs,school_reference_classes=school_refs,orb_reference_classes=orb_refs,
        review_findings=findings,parse_errors=errors)

def main():
    base=ROOT.parents[2];out=ROOT/'build/six-pack-addon-linkage';out.mkdir(parents=True,exist_ok=True)
    cache={};profiles=[]
    catalog=(ROOT/'src/main/java/com/blueeyespark/schoolequipment/compat/MagicCompatibilityCatalog.java').read_text()
    explicit=set(re.findall(r'entry\("([a-z0-9_]+)"',catalog))
    for i in range(1,7):
        profile=base/('magic play test'+(' '+str(i) if i>1 else ''))
        manifest=json.loads((profile/'ARCANE_HORIZONS_TEST_PACK.json').read_text())
        mods=profile/'mods'
        before={p.name:hashlib.sha256(p.read_bytes()).hexdigest() for p in mods.glob('*.jar')}
        records,warnings,count=scan(mods)
        metadata=evaluate(records,manifest['forge'],'1.20.1','both')
        native=next(r for r in records if r['id']=='irons_spellbooks' and r['depth']==0)
        native_path=mods/native['jar'];native_hash=before[native['jar']]
        types=native_types(native_path);addons=[]
        # Our exact-source native fixture and parity checks cover the product;
        # external addon findings must not count Arcane Horizons as an addon.
        top={r['jar'] for r in records if r['depth']==0 and r['id'] not in ('irons_spellbooks','school_equipment_complements')}
        for filename in sorted(top):
            path=mods/filename;sha=before[filename];key=(native_hash,sha)
            if key not in cache:cache[key]=inspect_addon(path,types)
            result=cache[key]
            owners=[r for r in records if r['jar']==filename and r['depth']==0]
            declared=any(d['modId']=='irons_spellbooks' for r in owners for d in r['dependencies'])
            if not declared and not result['native_class_references'] and not result['parse_errors']:continue
            addons.append(dict(jar=filename,sha256=sha,mods=[dict(id=r['id'],version=r['version'],catalog='explicit' if r['id'] in explicit else 'registry discovery') for r in owners],**result))
        after={p.name:hashlib.sha256(p.read_bytes()).hexdigest() for p in mods.glob('*.jar')}
        report=dict(profile=profile.name,forge=manifest['forge'],iron=native['version'],jars=count,
            inventory_unchanged=before==after,metadata=metadata,metadata_warnings=warnings,addons=addons,
            scope=__doc__,runtime_certified=False)
        (out/(profile.name.replace(' ','_')+'.json')).write_text(json.dumps(report,indent=2)+'\n',encoding='utf-8')
        summary=dict(profile=profile.name,forge=manifest['forge'],iron=native['version'],jars=count,
            iron_related_archives=len(addons),archives_needing_review=sum(bool(a['review_findings'] or a['parse_errors']) for a in addons),
            declared_conflicts=len(metadata['declared_conflicts']),unresolved=len(metadata['unresolved']),inventory_unchanged=before==after)
        profiles.append(summary);print(json.dumps(summary),flush=True)
        if before!=after:raise RuntimeError('Inventory changed during audit: '+profile.name)
    (out/'SUMMARY.json').write_text(json.dumps(dict(profiles=profiles,runtime_certified=False,scope=__doc__),indent=2)+'\n',encoding='utf-8')

if __name__=='__main__':main()
