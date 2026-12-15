"""Account for every source row in the saved Iron inventory against this pack.

Read-only reference scan. Source claims, mod metadata and installed acceptance
are separate. Duplicate URLs/names are retained as individual source records.
"""
import argparse, collections, csv, hashlib, json, re, sys, tomllib, zipfile
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parents[2] / 'tools'))
from check_pack_versions import maven_probe

OUTSIDE = set('arcane_mag irons_epic_spell_slingers create_wizardry barrelspell irons_spellbooks_emc'.split())
POLICY = set('arcaneascension beyond_legendary custom_magic_schools dynamic_difficulty_k innategrimoire iron_att ironautospell irons_recipe_additions goldcrownissb isa levelup no_concentration nomorespellbooks number_correction irons_spellbooks_tweaks skillbound_origins specs_irons_spellbooks spellranks spell_combo_system temponottime wyse spiritual_revival'.split())
OPTIONAL = set('efis_firstperson emf_compat_iron_spells shoulder_surfing_irons_spells_integration voicecastaddon voicecmd voicespells warspire_punchy_irons_compat recolor_tablet irons_spells_js portable_inscription_table'.split())
REPAIRS = {'antimagic':'Original-input model isolation is explicitly deferred.',
 'gtbcs_geomancy_plus':'Separate original resource edit remains deferred.',
 'farmers_spell':'Missing-item recipe and historical native-field findings remain held.',
 'legendary_spellbooks':'Current 0.4.1 production dependency/mixin failures remain held.',
 'overlord_spells':'Prior native review found absent ParticleHelper.SOUL_FIRE on Iron 3.15.6.',
 'ias_spellbooks':'Prior native review found missing summon-goal constructors on Iron 3.15.6.',
 'allthewizardgear':'Material/template acquisition absent; original code compatibility alone is insufficient.',
 'bielgg_spells':'Published patchwork original collected; complete TravelOptics/Roaring provider composition has not passed.',
 'elemental_synergies':'Original 1.0.4 requires undeclared FamiliarsLib and TravelOptics attributes; held after production failure.',
 'covenant_of_the_seven':'Original 1.0.3 has four missing orb recipe ingredients from TravelOptics, Geomancy Plus and Aeromancy Plus.',
 'elder_tales':'Current reference entry has no verified upstream download/fingerprint; verify official original first.',
 'icy_iron_spell':'Preserved quarantine/native-family API work needs exact original-input acceptance; no blanket restoration here.',
 'frozen_dominion_spells':'1.0.4 FrostShacklesSpell references two animation fields absent from Iron 3.15.6; held with backup until original-input compatibility is verified.'}
STANDALONE = set('levelup pufferfish_unofficial_additions dynamic_difficulty_k ws_effect_lib'.split())
ALIASES = {'irons-spells-n-spellbooks':'irons_spellbooks','winds-spellbooks':'wind_spellbooks',
 'an-assortment-of-spells':'sarps_spells','paladin-spells-irons-spells-addon':'paladin_spells',
 'alshanexs-familiars':'alshanex_familiars','apprentices-codex':'apprenticecodex',
 'deeper-and-darker-spellbooks':'darkermagic','magic-from-the-east':'iss_magicfromtheeast',
 'dungeons-and-minecraft':'dnmmod','dark-doppelganger':'darkdoppelganger',
 'arcanemag':'arcane_mag','irons-botany':'ironsbotany','golem-magicka':'golemmagicka',
 'dreaxters-ender-staves':'enderstaves','isskjs':'irons_spells_js','magic-team':'magic_team',
 'unraveling-the-spells':'unraveling_the_spells','irons-spells-n-spellbooks-restricitons':'irons_spells_restrictions'}

def norm(text): return re.sub('[^a-z0-9]', '', text.lower())

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--reference', type=Path, action='append', required=True)
    parser.add_argument('--source', type=Path, required=True)
    parser.add_argument('--lock', type=Path, required=True)
    parser.add_argument('--out', type=Path, required=True)
    args=parser.parse_args()
    sources=list(csv.DictReader(args.source.open(encoding='utf-8-sig')))
    saved_source_count=len(sources)
    lock=json.loads(args.lock.read_text(encoding='utf8'))
    installed={m['modId']:m['version'] for r in lock['mods'] for m in r['mods']}
    installed.update(forge=lock['forge'],minecraft=lock['minecraft'])
    catalog={}; parsed=set(); errors=[]; slugs={}
    for profile in args.reference:
        cache=json.loads((profile/'minecraftinstance.json').read_text(encoding='utf-8-sig')) if (profile/'minecraftinstance.json').exists() else {}
        entries={e.get('fileNameOnDisk'):e for e in cache.get('installedAddons',[])}
        for path in (profile/'mods').glob('*.jar'):
            # Same-named variants can differ: retain all profiles' metadata until
            # mod IDs are known, then choose the first exact metadata record.
            try:
                with zipfile.ZipFile(path) as z:
                    if 'META-INF/mods.toml' not in z.namelist(): continue
                    raw=z.read('META-INF/mods.toml'); signature=hashlib.sha256(raw).hexdigest()
                    if signature in parsed: continue
                    parsed.add(signature); meta=tomllib.loads(raw.decode('utf-8-sig'))
                    manifest=z.read('META-INF/MANIFEST.MF').decode('utf8',errors='replace') if 'META-INF/MANIFEST.MF' in z.namelist() else ''
                    entry=entries.get(path.name,{})
                    url=entry.get('webSiteURL') or ''
                    for m in meta.get('mods',[]):
                        mid=m['modId']; version=m.get('version','')
                        if version=='${file.jarVersion}':version=next((s.split(': ',1)[1] for s in manifest.splitlines() if s.startswith('Implementation-Version: ')),version)
                        record=dict(id=mid,version=version,filename=path.name,reference=profile.name,
                            name=m.get('displayName',mid),description=m.get('description',''),
                            dependencies=meta.get('dependencies',{}).get(mid,[]),url=url)
                        catalog.setdefault(mid,record)
                        if url:slugs.setdefault(url.rstrip('/').split('/')[-1],mid)
            except Exception as error:errors.append(dict(reference=profile.name,filename=path.name,error=str(error)))
    names=collections.defaultdict(set)
    for mid,record in catalog.items():names[norm(record['name'])].add(mid)
    def resolve(s):
        identity=s['Identity']
        mid=identity if identity in catalog else ALIASES.get(identity) or slugs.get(identity)
        if not mid and identity.replace('-','_') in catalog:mid=identity.replace('-','_')
        if not mid:
            choices=names.get(norm(s['Name']),set())
            if len(choices)==1:mid=next(iter(choices))
        return mid
    covered={resolve(s) for s in sources}
    installed_addons={m['modId'] for r in lock['mods'] if r['category']=='iron-addon' for m in r['mods']}
    for mid,r in sorted(catalog.items()):
        direct=any(d['modId']=='irons_spellbooks' for d in r['dependencies'])
        claimed=bool(re.search(r"iron.{0,20}spell|\bISS\b",r['description'],re.I))
        if mid not in covered and (direct or claimed or mid in installed_addons):
            sources.append(dict(Source='Current workspace metadata supplement',Identity=mid,Name=r['name'],Versions=r['version'],Content=r['description'],URLs=r['url']))
            covered.add(mid)
    pairs=[];checks=[]
    for mid,r in catalog.items():
        for d in r['dependencies']:
            dep=d['modId']
            if dep not in installed or d.get('side','BOTH') not in ['BOTH','CLIENT','SERVER']:continue
            checks.append((mid,dep,d.get('versionRange','[0,)'),installed[dep]))
            pairs.append((d.get('versionRange','[0,)'),installed[dep]))
    answers=maven_probe(pairs);reject=collections.defaultdict(list)
    for (mid,dep,range_,version),answer in zip(checks,answers):
        if answer!='true':reject[mid].append(dict(dependency=dep,range=range_,installed=version,result=answer))
    rows=[]
    for index,s in enumerate(sources,1):
        identity=s['Identity'];mid=resolve(s)
        r=catalog.get(mid);text=(s['Name']+' '+s['Content']).lower()
        relation='Source claims Iron integration; original archive confirmation pending' if re.search(r'iron|\biss\b',text) else 'Unconfirmed research/supporting lead; not counted as a verified Iron addon'
        if r and any(d['modId']=='irons_spellbooks' for d in r['dependencies']):relation='Explicit Iron dependency in local metadata (original provenance/runtime separate)'
        if mid in STANDALONE:relation='Supporting standalone mod; not itself established as an Iron content addon'
        missing=[d['modId'] for d in r['dependencies'] if d.get('mandatory') and d['modId'] not in installed] if r else []
        reason='Verify official archive, direct Iron linkage, partner scope and runtime before selecting.';state='New: archive verification/review'
        if mid in installed:state='Done: installed; gameplay pending';reason='Exact installed version is in current lock; consult current verification and rune/casting checklist.'
        elif mid in OUTSIDE or any(t in text for t in ['tacz','gun magazines','gun-magazine','projecte emc','industrial','createbigcannon']) or any(t in norm(identity) for t in ['projecte','createenhancedmastery','createwizardry','spelltrigger','arcanemag']):state='Outside current theme';reason='Gun/industrial/EMC integration is outside this Iron-first medieval selection.'
        elif mid in REPAIRS:state='Held: documented gate';reason=REPAIRS[mid]
        elif mid in POLICY or any(t in text for t in ['unraveling','restrictions','ink upgrade recipes','craftable arcane essence','mana-free casting','dynamic skill trees']):state='Held: progression design review';reason='May alter acquisition, spell learning, power scaling or existing end-game restrictions; review policy before installation.'
        elif mid in OPTIONAL or any(t in text for t in ['voice recognition','voice-cast','voice casting','first-person','first person','3d cast preview','render priority']):state='Optional: UI/tooling review';reason='Iron support/presentation integration, not a priority content addon; platform/client checks required.'
        elif mid in STANDALONE:state='Supporting mod; not Iron content';reason='Keep separate from the Iron addon count.'
        elif r and relation.startswith('Unconfirmed'):state='New: verify Iron relationship';reason='Local metadata does not establish this as an Iron addon. Check original code/registry integration before selecting as Iron content.'
        elif r and reject[mid]:state='Held: declared runtime mismatch';reason='Exact reference metadata rejects current dependency version(s); do not lower floors or silently upgrade core.'
        elif r and missing:state='New: partner/library needed';reason='Theme candidate; required providers absent: '+', '.join(missing)+'. Review complete provider scope and originals.'
        elif r:state='Started: exact candidate screening';reason='Thematic/local candidate; metadata is not original-input/API/gameplay acceptance.'
        if mid in ['irons_spellbooks','school_equipment_complements']:relation='Core/anchor, not a separate addon'
        if mid in installed:reason='Installed '+installed[mid]+'. Only the current lock has recorded acceptance; other source/reference versions are not implied tested.'
        rows.append(dict(source_row=index,source=s['Source'],identity=identity,name=s['Name'],source_versions=s['Versions'],
            matched_mod_id=mid,installed_version=installed.get(mid),reference_archive=r['filename'] if r else None,reference_version=r['version'] if r else None,
            iron_relationship=relation,status=state,reason=reason,missing_dependencies=missing,
            declared_rejections=reject.get(mid,[]),urls=s['URLs'] or (r['url'] if r else ''),
            description=s['Content']))
    assert len(rows)==len(sources) and [r['source_row'] for r in rows]==list(range(1,len(sources)+1))
    result=dict(date='2026-12-14',pack_version=lock['version'],source_rows=len(sources),saved_source_rows=saved_source_count,workspace_supplements=len(sources)-saved_source_count,
        source_sha256=hashlib.sha256(args.source.read_bytes()).hexdigest(),counts=dict(collections.Counter(r['status'] for r in rows)),
        reference_profiles=[p.name for p in args.reference],reference_scan_errors=errors,
        reference_selection='First available metadata record per mod ID in the explicit reference order. Historical/source versions are preserved, not individually certified by that match.',rows=rows,
        scope='Every saved source row accounted for; rows are not unique mods or compatibility certificates. Aliases retain source identity/version. Reference metadata is not proof of official provenance or gameplay. No third-party archive modified.')
    args.out.mkdir(parents=True,exist_ok=True)
    (args.out/'ALL_IRON_ADDON_REVIEW.json').write_text(json.dumps(result,indent=2)+'\n',encoding='utf8')
    fields=['source_row','source','identity','name','source_versions','matched_mod_id','installed_version','reference_archive','reference_version','iron_relationship','status','reason','urls']
    with (args.out/'ALL_IRON_ADDON_REVIEW.csv').open('w',newline='',encoding='utf8') as f:
        w=csv.DictWriter(f,fieldnames=fields,extrasaction='ignore');w.writeheader();w.writerows(rows)
    lines=['# Full Iron inventory review','',f"Reviewed **all {saved_source_count} saved source rows plus {len(rows)-saved_source_count} current-workspace supplements** against pack `{lock['version']}`. These include duplicate projects, versions, research leads and supporting mods, not that many unique accepted addons.",'',
        'Every row is preserved in `ALL_IRON_ADDON_REVIEW.csv` and the evidence JSON. Theme candidates are not blanket compatibility approvals. Current core stays Forge 47.4.10 / Iron 3.15.6 / IronsLib 1.0.2.','',
        'Partner magic systems may be considered later; their bridges are retained in the queue. Original archive verification, direct native API review, production startup and per-spell/client/rune acceptance are distinct gates. No Grimoire progression overhaul is enabled implicitly.','']
    for status,count in sorted(result['counts'].items()):
        lines.extend(['## '+status+f' ({count} source rows)','', '| Row | Source identity / name | Exact reference | Gate |','|---|---|---|---|'])
        for r in rows:
            if r['status']==status:lines.append('| '+' | '.join(value.replace('|','/').replace('\n',' ') for value in [str(r['source_row']),r['identity'] or r['name'],r['reference_archive'] or 'Original archive not verified',r['reason']])+' |')
        lines.append('')
    (args.out/'ALL_IRON_ADDON_REVIEW.md').write_text('\n'.join(lines).rstrip()+'\n',encoding='utf8')
    print(json.dumps({'source_rows':len(rows),'statuses':result['counts'],'reference_errors':len(errors)}))

if __name__=='__main__':main()
