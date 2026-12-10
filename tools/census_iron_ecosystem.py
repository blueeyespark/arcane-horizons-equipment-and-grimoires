"""Read-only Iron ecosystem census; never install, enable or modify foreign mods."""
from pathlib import Path
from collections import defaultdict, Counter
import csv, html, io, json, re, sys, tomllib, zipfile

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / 'build/addon-discovery-2026-12-09'
BASE = ROOT.parents[2]
PROFILES = ['magic test', 'magic play test'] + ['magic play test '+str(i) for i in range(2,7)] + ['yay', '1.20.1 Clockwork Server SMP  edit']

def read_archive(source, profile, state, location, depth=0):
    rows=[]
    try:
        with zipfile.ZipFile(source) as jar:
            names=set(jar.namelist())
            if 'META-INF/mods.toml' in names:
                meta=tomllib.loads(jar.read('META-INF/mods.toml').decode('utf-8-sig'))
                for mod in meta.get('mods',[]):
                    mid=mod.get('modId','')
                    rows.append(dict(id=mid, title=mod.get('displayName',mid), version=mod.get('version',''),
                        description=mod.get('description',''), url=mod.get('displayURL',''),
                        dependencies=meta.get('dependencies',{}).get(mid,[]), profile=profile,
                        state=state, archive=location, embedded=depth>0))
            if depth < 4 and 'META-INF/jarjar/metadata.json' in names:
                embedded=json.loads(jar.read('META-INF/jarjar/metadata.json'))
                for entry in embedded.get('jars',[]):
                    path=entry.get('path','')
                    if path in names:
                        rows.extend(read_archive(io.BytesIO(jar.read(path)),profile,state,location+'!/'+path,depth+1))
    except Exception as error:
        ERRORS.append(dict(profile=profile,archive=location,error=str(error)))
    return rows

def category(row):
    text=(row['title']+' '+row.get('description','')).lower()
    if row['id']=='irons_spellbooks':return 'Base mod'
    if row['id']=='school_equipment_complements':return 'Our product'
    if any(x in text for x in ['spell school','new school','schools of magic']):return 'Schools / magic content'
    if any(x in text for x in ['spellbook','spell book','new spells','spells addon','spell arts']):return 'Spells / books / related integration'
    if any(x in text for x in ['armor','armour','staff','staves','orb','weapon','equipment','curio','accessor']):return 'Equipment / upgrades'
    if any(x in text for x in ['skill','mastery','progression','restriction','leveling']):return 'Progression / rules'
    if any(x in text for x in ['cast','animation','voice','camera','spell bar','spellbar']):return 'Casting / UI'
    return 'Other Iron integration (review description)'

def main():
    sys.stdout.reconfigure(encoding='utf-8')
    OUT.mkdir(parents=True,exist_ok=True)
    records=[];profiles=[]
    for profile in PROFILES:
        folder=BASE/profile/'mods'
        paths=sorted(p for p in folder.iterdir() if p.is_file() and (p.name.endswith('.jar') or p.name.endswith('.disabled'))) if folder.exists() else []
        profiles.append(dict(profile=profile,exists=folder.exists(),top_level_archives=len(paths)))
        for p in paths:
            records.extend(read_archive(p,profile,'active_archive' if p.name.endswith('.jar') else 'disabled_archive',p.name))
    direct={r['id'] for r in records if any(d.get('modId')=='irons_spellbooks' for d in r['dependencies'])}
    related=set(direct)|{'irons_spellbooks'}
    # Keep transitive addon dependencies separate from direct Iron declarations.
    while True:
        expanded=related|{r['id'] for r in records if any(d.get('modId') in related for d in r['dependencies'])}
        if expanded==related:break
        related=expanded
    grouped=defaultdict(list)
    for r in records:
        if r['id'] in related:grouped[r['id']].append(r)
    local=[]
    for mid,rows in sorted(grouped.items()):
        exemplar=rows[0]
        local.append(dict(id=mid,title=exemplar['title'],description=exemplar['description'],
            category=category(exemplar),relationship='direct Iron dependency' if mid in direct else 'base or transitive dependency',
            urls=sorted({r['url'] for r in rows if r['url']}),versions=sorted({r['version'] for r in rows}),
            active_profiles=sorted({r['profile'] for r in rows if r['state']=='active_archive'}),
            disabled_profiles=sorted({r['profile'] for r in rows if r['state']=='disabled_archive'}),
            evidence=rows,compatibility='Archive presence / declared dependency only; runtime not tested in this census'))
    (OUT/'NINE_PROFILE_IRON_CENSUS.json').write_text(json.dumps(dict(profiles=profiles,all_metadata_records=len(records),
        direct_iron_mod_ids=len(direct),related_mod_ids=len(local),mods=local,errors=ERRORS),indent=2)+'\n',encoding='utf-8')
    with (OUT/'NINE_PROFILE_IRON_CENSUS.csv').open('w',encoding='utf-8-sig',newline='') as f:
        writer=csv.writer(f);writer.writerow(['Mod ID','Name','Category (description heuristic)','Relationship','Versions','Active archives in profiles','Disabled archives in profiles','Description'])
        for r in local:writer.writerow([r['id'],r['title'],r['category'],r['relationship'],'; '.join(r['versions']),'; '.join(r['active_profiles']),'; '.join(r['disabled_profiles']),r['description']])
    census=json.loads((OUT/'VERSION_CENSUS.json').read_text(encoding='utf-8'))
    old=json.loads((ROOT/'build/addon-discovery-2026-11-20/VERSION_CENSUS.json').read_text(encoding='utf-8'))
    prior={r['slug']:r for r in old}
    changes=[]
    for r in census:
        before=prior.get(r['slug'])
        if before is None or r.get('latest_version')!=before.get('latest_version'):
            changes.append(dict(title=r.get('title',r['slug']),url=r.get('url'),old_version=before.get('latest_version') if before else None,
                current_version=r.get('latest_version'),status='new catalog listing' if before is None else 'newer public version'))
    status=dict(date='2026-12-09',scope='Iron Spells ecosystem; Forge Minecraft 1.20.1',
        local_profiles=len(PROFILES),top_level_archives=sum(r['top_level_archives'] for r in profiles),
        local_direct_iron_mod_ids=len(direct),local_related_mod_ids=len(local),modrinth_projects_checked=len(census),
        modrinth_projects_with_matching_files=sum(bool(r.get('forge_1201_versions')) for r in census),
        public_changes_since_november20=changes,errors=ERRORS,
        public_errors=[r for r in census if r.get("error")],
        limits=['Not a proof of universal ecosystem completeness. CurseForge search indexing can lag.',
            'Public Modrinth entries and local mod IDs overlap; do not add the counts together.',
            'Active archive means present in mods, not that Forge selected it or gameplay passed.',
            'Embedded JarJar records are evidence, not claims that duplicate versions load together.',
            'Categories are description heuristics; no new spell/school count is inferred from them.',
            'No game launch, mod installation, release rebuild, config change or foreign archive modification.'])
    (OUT/'CENSUS_SUMMARY.json').write_text(json.dumps(status,indent=2)+'\n',encoding='utf-8')
    public=json.loads((OUT/'PUBLIC_CANDIDATES.json').read_text(encoding='utf-8')) if (OUT/'PUBLIC_CANDIDATES.json').exists() else []
    esc=lambda s:html.escape(str(s))
    sections=['<!doctype html><html><head><meta charset="utf-8"><title>Iron Spells ecosystem census</title><style>body{font:16px system-ui;background:#f8f3e5;color:#30243d;margin:32px}h1,h2{color:#592e70}table{border-collapse:collapse;width:100%;margin-bottom:30px}th,td{border:1px solid #c8bda7;padding:9px;text-align:left;vertical-align:top}th{background:#e7dbb9}input{padding:12px;width:95%;margin-bottom:16px}small{color:#665c65}</style></head><body>',
        '<h1>Iron’s Spells ecosystem — Forge 1.20.1</h1><p>Research dated December 9, 2026. No mods were installed or changed.</p>',
        f'<p>{len(PROFILES)} local profiles; {status["top_level_archives"]} top-level active/disabled archives; {len(direct)} direct Iron-dependent mod IDs; {len(local)} base/direct/transitive IDs. Public Modrinth: {len(census)} projects checked, {status["modrinth_projects_with_matching_files"]} with matching releases. These sets overlap.</p>',
        '<p>Archive presence and author claims are not runtime compatibility acceptance. Every entry still needs exact-version dependency, learning, casting, book and orb checks before promotion.</p>',
        '<input id="q" placeholder="Filter all tables by mod, school, spell, book, orb, profile or description"><h2>Public research additions and targeted refreshes</h2><table><tr><th>Project</th><th>Content</th><th>Forge 1.20.1 evidence / constraints</th></tr>']
    for r in public:sections.append(f'<tr class="entry"><td><a href="{esc(r["url"])}">{esc(r["name"])}</a></td><td>{esc(r["content"])}</td><td>{esc(r["evidence"])}</td></tr>')
    sections.append('</table><h2>Current local Iron-related archives — every matching mod ID</h2><table><tr><th>Mod / ID</th><th>Category / description</th><th>Versions</th><th>Profiles / state</th></tr>')
    for r in local:sections.append(f'<tr class="entry"><td>{esc(r["title"])}<br><small>{esc(r["id"])}</small></td><td>{esc(r["category"])}<br><small>{esc(r["description"])}</small></td><td>{esc(", ".join(r["versions"]))}</td><td>Active archives: {esc(", ".join(r["active_profiles"]))}<br>Disabled archives: {esc(", ".join(r["disabled_profiles"]))}</td></tr>')
    sections.append('</table><h2>Fresh public Modrinth version census</h2><table><tr><th>Project</th><th>Description</th><th>Forge 1.20.1 files</th><th>Latest matching version</th></tr>')
    for r in sorted(census,key=lambda x:x.get('title',x['slug']).lower()):
        sections.append(f'<tr class="entry"><td><a href="{esc(r.get("url",""))}">{esc(r.get("title",r["slug"]))}</a></td><td>{esc(r.get("description",""))}</td><td>{esc(r.get("forge_1201_versions",r.get("error","unknown")))}</td><td>{esc(r.get("latest_version","unresolved"))}</td></tr>')
    sections.append('</table><h2>Limits</h2><ul>'+''.join('<li>'+esc(x)+'</li>' for x in status['limits'])+'</ul><script>document.querySelector("#q").addEventListener("input",e=>{let q=e.target.value.toLowerCase();document.querySelectorAll(".entry").forEach(r=>r.hidden=!r.textContent.toLowerCase().includes(q))})</script></body></html>')
    (OUT/'IRON_ECOSYSTEM_CENSUS.html').write_text(''.join(sections),encoding='utf-8')
    print(json.dumps(status,indent=2))

ERRORS=[]
if __name__=='__main__':main()
