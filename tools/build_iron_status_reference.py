"""Reconcile local identities, shared code references and version-scoped receipts."""
import csv, html, json, re
from collections import Counter, defaultdict
from pathlib import Path
from run_compatibility_profile import ROOT, source_hash

OUT=ROOT/'docs/compatibility/iron-content-plan-2026-12-09'
def read(p):return json.loads(p.read_text(encoding='utf-8'))
def main():
    census=read(ROOT/'build/addon-discovery-2026-12-09/NINE_PROFILE_IRON_CENSUS.json')
    queue=read(OUT/'BUILD_QUEUE.json');plan=read(OUT/'PLAN.json')
    assert queue['source_sha256']==source_hash(), 'Refresh BUILD_QUEUE first'
    sources=[p for p in (ROOT/'src/main/java').rglob('*.java') if 'gametest' not in p.parts]
    sources+=list((ROOT/'src/main/resources/coremods').glob('*.js'))
    texts={str(p.relative_to(ROOT)):p.read_text(encoding='utf-8') for p in sources}
    profiles=(ROOT/'src/main/java/com/blueeyespark/schoolequipment/compat/CompatibilityIntegrationProfiles.java').read_text(encoding='utf-8')
    policies=set(re.findall(r'Map.entry\("([^"]+)"',profiles))
    known={r['id']:r for r in census['mods'] if r['id']!='school_equipment_complements'}
    historical=read(ROOT/'build/disabled-compatibility-status/AUDIT.json')
    quarantine=defaultdict(list)
    for profile in historical['profiles']:
        for q in profile['quarantined']:
            for mid in q['mod_ids']:
                quarantine[mid].append(dict(profile=profile['profile'],reason=q.get('reason','See historical crash evidence'),original=q.get('original',''),historical=True))
                known.setdefault(mid,dict(id=mid,title=mid,versions=[],active_profiles=[],disabled_profiles=[],
                    category='Historical integration / quarantine',description='',evidence=[],urls=[]))
    scope_map={'irons_spellbooks':'shared-absorption-march2','order_quarter_spell':'order-quarter-1.0.4-content',
               'ars_nouveau_spellbooks':'ars-content','ff_fungus':'fungus-content'}
    done={r['id']:r for r in queue['completed_scopes']}
    priorities={r['mod_id']:r['remaining'] for r in queue['active_priority']}
    rows=[]
    for mid,m in sorted(known.items()):
        pattern=re.compile(r'[\"\x27]'+re.escape(mid)+r'(?=[:\"\x27])')
        refs=sorted(path for path,text in texts.items() if pattern.search(text))
        checks=[done[scope_map[mid]]] if mid in scope_map and scope_map[mid] in done else []
        started=bool(refs or checks or quarantine[mid])
        remaining=priorities.get(mid, ['Exact-version original-archive acceptance','Learning, casting costs, progression, save/relog and multiplayer checks','Other releases and optional-parent combinations'])
        flags=[]
        if m.get('disabled_profiles'):flags.append('Disabled archive present; runtime repair not certified')
        if quarantine[mid]:flags.append('Historical quarantine retained; does not establish current disabled state')
        if mid=='antimagic':flags.append('Historical addon-side model patch recorded; shared replacement remains unverified')
        if mid=='gtbcs_geomancy_plus':flags.append('Historical external loot-table edit recorded; equivalent shared repair remains unverified')
        if mid=='somakespells':flags.append('Installed fixaltar filename needs upstream-original checksum verification')
        rows.append(dict(mod_id=mid,name=m['title'],status='Started' if started else 'New',
            status_reason='Version-scoped checks / shared references / historical repair evidence exist' if started else 'Discovered; no addon-specific implementation or acceptance identified',
            versions=m['versions'],category=m['category'],description=m.get('description',''),
            active_profiles=m['active_profiles'],disabled_profiles=m['disabled_profiles'],
            policy_profile=mid in policies,shared_source_references=refs,done_scopes=checks,
            remaining=remaining,flags=flags,historical_quarantine=quarantine[mid],urls=m.get('urls',[])))
    archives=defaultdict(set)
    for m in census['mods']:
        for e in m['evidence']:archives[e['archive']].add(m['id'])
    leads=[]
    for e in plan['entries']:
        if e['key'].startswith('local:'):continue
        raw=e['raw_evidence'];matched=set()
        for name in raw.get('active_filename_matches',[]):matched.update(archives[name])
        leads.append(dict(key=e['key'],name=e['name'],identity=e['identity'],versions=e['versions'],
            linked_local_mod_ids=sorted(matched),status='Linked discovery record' if matched else 'New / identity review',
            notes=e['notes'],urls=e['urls'],content=e['content']))
    counts=dict(local_census_mod_ids=len(census['mods']),canonical_targets=len(rows),
        started=sum(r['status']=='Started' for r in rows),new=sum(r['status']=='New' for r in rows),
        done_scopes=len(done),fully_certified_addons=0,public_source_records=len(leads),
        public_records_linked_by_filename=sum(bool(r['linked_local_mod_ids']) for r in leads))
    result=dict(date='2026-12-09',source_sha256=source_hash(),counts=counts,profiles=census['profiles'],
        definitions={'Done':'Only the named version/scope passed its recorded acceptance checks.',
            'Started':'Shared code references, a policy profile, a tested scope or historical repair exists; remaining behavior is pending.',
            'New':'Discovered target without addon-specific work identified. Generic registry support may already apply.'},
        done=list(done.values()),mods=rows,public_leads=leads,
        limitations=['A source-code reference or policy description is not proof of working integration.',
            'No addon is certified across every behavior and every version.',
            'Public leads overlap local identities and each other; do not add these counts as distinct mods.',
            'Historical external repairs and quarantines remain flagged; they are not promoted to Done.',
            'Inventory refreshed locally; public release research is the retained December 9 snapshot, not a new web search.'])
    assert len(rows)==len({r['mod_id'] for r in rows})
    assert {r['id'] for r in census['mods']} - {'school_equipment_complements'} <= {r['mod_id'] for r in rows}
    (OUT/'STATUS_REFERENCE.json').write_text(json.dumps(result,indent=2,ensure_ascii=False),encoding='utf-8')
    with (OUT/'STATUS_REFERENCE.csv').open('w',encoding='utf-8-sig',newline='') as f:
        w=csv.writer(f);w.writerow(['Status','Mod ID','Name','Observed versions','Done scopes','Current source tested','Shared source files','Active profiles','Disabled profiles','Remaining','Flags'])
        for r in rows:w.writerow([r['status'],r['mod_id'],r['name'],'; '.join(r['versions']),'; '.join(c['scope'] for c in r['done_scopes']),all(c['current_source'] for c in r['done_scopes']) if r['done_scopes'] else '', '; '.join(r['shared_source_references']),'; '.join(r['active_profiles']),'; '.join(r['disabled_profiles']),'; '.join(r['remaining']),'; '.join(r['flags'])])
    esc=lambda v:html.escape(str(v),quote=True)
    page='''<!doctype html><html lang="en"><meta charset="utf-8"><title>Iron compatibility status reference</title>
<style>body{font:16px system-ui;max-width:1300px;margin:2rem auto;padding:0 1rem;background:#f5eedc;color:#302638}h1,h2{color:#553165}article,details{background:#fffaf0;padding:1rem;margin:1rem 0;border-left:4px solid #92709b}summary{cursor:pointer;font-weight:650}input,select{font:inherit;padding:.6rem;margin:.3rem}input{width:50%}small{color:#685d61}.flag{color:#873f28}li{margin:.35rem 0}a{color:#604074}nav{position:sticky;top:0;background:#f5eedc;padding:.6rem;border-bottom:1px solid #bca77d}</style>
<h1>Iron’s Spells compatibility reference</h1><p>Forge 1.20.1 · One shared Arcane Horizons mod · December 9, 2026</p>'''
    page+='<p>'+esc(counts['canonical_targets'])+' canonical targets: <b>'+esc(counts['started'])+' Started</b>, <b>'+esc(counts['new'])+' New</b>. <b>'+esc(counts['done_scopes'])+' Done test scopes</b>; no entire addon is certified across all versions.</p>'
    page+='<h2>Done — verified scopes</h2>'
    for r in result['done']:page+='<article><b>'+esc(r['version'])+'</b><p>'+esc(r['scope'])+'</p>'+esc(r['status'])+'<br><small>'+('Current source' if r['current_source'] else 'Earlier source; regression pending')+'</small></article>'
    page+='<h2>Started and New — canonical mod list</h2><nav><input id="q" placeholder="Search names, versions, packs, remaining work" aria-label="Search"><select id="state" aria-label="Status"><option>All</option><option>Started</option><option>New</option></select><span id="count"></span></nav><div id="mods">'
    for r in rows:
        page+='<details class="mod" data-state="'+r['status']+'"><summary>'+esc(r['status']+' · '+r['name']+' — '+r['mod_id'])+'</summary><p>Versions: '+esc(', '.join(r['versions']) or 'Historical evidence only')+'</p><p>'+esc(r['description'])+'</p><p>Active archives: '+esc(', '.join(r['active_profiles']) or 'None in current census')+'</p><p>'+esc(r['status_reason'])+'</p>'
        if r['done_scopes']:page+='<p>Done scopes: '+esc('; '.join(c['scope'] for c in r['done_scopes']))+'</p>'
        page+='<b>Remaining</b><ul>'+''.join('<li>'+esc(s)+'</li>' for s in r['remaining'])+'</ul>'
        if r['flags']:page+='<p class="flag">'+esc('; '.join(r['flags']))+'</p>'
        page+='<small>Shared references: '+esc('; '.join(r['shared_source_references']) or 'No addon-specific reference identified')+'</small></details>'
    page+='</div><h2>Public discovery leads</h2><p>Separate source records; unresolved names are not counted as additional unique addons.</p>'
    for r in leads:page+='<details><summary>'+esc(r['name']+' · '+r['status'])+'</summary><p>'+esc(r['content'])+'</p><p>'+esc(r['notes'])+'</p><p>Filename-linked IDs: '+esc(', '.join(r['linked_local_mod_ids']) or 'Unresolved')+'</p>'+''.join('<a href="'+esc(u)+'">Source</a> ' for u in r['urls'] if u.startswith('https://'))+'</details>'
    page+='<h2>Evidence limits</h2><ul>'+''.join('<li>'+esc(s)+'</li>' for s in result['limitations'])+'</ul><script>const q=document.querySelector("#q"),s=document.querySelector("#state"),rows=[...document.querySelectorAll(".mod")];function filter(){let n=0;rows.forEach(r=>{r.hidden=!(s.value==="All"||r.dataset.state===s.value)||!r.textContent.toLowerCase().includes(q.value.toLowerCase());if(!r.hidden)n++});document.querySelector("#count").textContent=n+" targets"}q.addEventListener("input",filter);s.addEventListener("change",filter);filter()</script></html>'
    (OUT/'STATUS_REFERENCE.html').write_text(page,encoding='utf-8')
    print(json.dumps(counts))
if __name__=='__main__':main()
