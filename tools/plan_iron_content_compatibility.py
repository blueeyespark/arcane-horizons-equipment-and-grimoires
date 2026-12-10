"""Build an offline, evidence-preserving compatibility backlog. Never edits addon jars."""
from pathlib import Path
import csv
import html
import json
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / 'build/addon-discovery-2026-12-09'
OUT = ROOT / 'docs/compatibility/iron-content-plan-2026-12-09'
CF = 'https://www.curseforge.com/minecraft/mc-mods/'

# Primary-source findings supplement, rather than overwrite, the earlier census.
# Counts here are author claims, never runtime registration counts.
FINDINGS = [
 ('Elder Sorcery', 'elder-sorcery', 'Basic, Sand, Atlantis and Doom schools; author advertises 86 spells and school / cast-time orbs.', 'Forge 1.20.1 beta 0.18.1, Dec 8. Requires Iron 3.x and Epic Fight. Preserve boss-only / unobtainable spell exclusions; distinct from Elder Tales.'),
 ('Origin and Finality', 'origin-and-finality', 'Finality school, Origin rarity and Voidland dimension.', 'Forge 1.20.1 0.0.3 listed. Exact dependency bounds and dedicated-server behavior pending; custom rarity must not be clamped to the base rarity list.'),
 ('Blood Manipulation', 'irons-spells-blood-manipulation-addon', 'Jujutsu Kaisen blood spells.', 'Forge 1.20.1 file 9883408. No verified new school, orb or book claim; dedicated-server validation pending.'),
 ('Meet Your Fight Iron Spells Expansion / Fortune Spells', 'meet-your-fight-irons-spells-expansion', 'Boss-trophy spells and seal-altar staff.', 'Forge 1.20.1 0.2.17 and 0.2.21-rc3 files. Resolve mod ID fortune_spells against originals. Preserve trophies and altar acquisition.'),
 ('W3 Spell', 'w3-spell', 'Warcraft-inspired spells; optional integration with Iron spellbooks; configurable spell definitions.', 'Already local as war3spells 0.14.11. Audit data-defined spells and native casting controls; display rename is not a new mod.'),
 ('Fantasy Ending', 'fantasy-ending', 'Magic adventure, bosses and equipment; Fantasy-school integration is a lead requiring registry audit.', 'Forge 1.20.1 2.7.20-all listed. Exact Iron-facing registrations and mandatory libraries pending; do not infer these from another addon description.'),
 ('Fantasy Iron Fix', 'fantasy-iron-fix', 'Compatibility support for Fantasy Ending with newer Iron versions.', 'Forge 1.20.1 1.0.0 listed. Dependency/helper target, not a new spell collection; inspect exact original archive before deciding whether our adapter is needed.'),
 ('Unholyhexcraft', 'unholyhexcraft', 'Unholy school, spells, equipment and artifacts bridging Iron and Goety.', 'Forge 1.20.1 unholyhexcraft-forge-1.2.7.jar, Dec 5. Preserve Goety soul costs and learning; exact Iron / Goety version ranges pending.'),
 ('Furnace Unsealed', 'irons-spells-furnace-unsealed', 'Sukuna-inspired spells and magic weapons; custom persistent states.', 'Forge 1.20.1 furnace_open-0.4.2.jar, file 9388363. Audit repeated-hit accounting, persistent states, finger-based progression and optional external chat integration.'),
 ('Spore Spells', 'spore-spells', 'Fungus school, Spore summons, scrolls and spellbooks.', 'Same local ff_fungus project: ff-fungus-1.7.1-forge-1.20.1.jar. Preserve summon ownership; do not double-count its older Flesh & Fungus display name.'),
 ('Cataclysm School Restrictions', 'cataclysm-spellbooks-school-restrictions-addon', 'Tomes unlock Technomancy and Abyssal schools.', 'Forge 1.20.1 cs_school_restrictions-1.0.0.jar, file 9365373. Learning gates must still apply after absorption, shop access and loadout changes.'),
 ('Cataclysm SpellBosses', 'cataclysm-spellbosses', 'Spells summon Cataclysm bosses.', 'Forge 1.20.1 1.20 listed Nov 20. Dedicated-server authority, summon limits and casting costs need explicit checks.'),
 ('Order Quarter Spell', 'oqs-order-quarter-spell-irons-spells-addon', 'Temporal school, 23 advertised spells, Temporal Upgrade Orb, rune and 12-slot Temporal Codex.', 'Already local order_quarter_spell 1.0.4; public 1.0.8 Nov 30. Scrolls excluded from normal random loot; preserve archaeology routes, Time Trace Watch behavior and echo cost / mastery accounting.'),
 ('Arcane Spell Sword', 'ass-arcane-spell-sword', 'Spell-power-scaled melee weapons upgraded with materials and ink.', 'Forge 1.20.1 1.0.6 listed. Equipment target; do not count passive damage as a successful player cast or claim a new school.'),
 ('Somake Spells', 'somake-spells-irons-spells-addon', 'Spells, spellbooks and Eldritch upgrade-orb recipes; optional Symmetry book with Magic From The East.', 'Already local somakespells 1.0.9; Forge 1.20.1 1.1.0 file 9671825. Exercise optional Cataclysm / Legendary Monsters / Born in Chaos / Magic From The East combinations.'),
 ('Ars Nouveau Spellbooks', '', 'Ars glyphs represented as Iron scrolls and cast through Iron spellbooks.', 'Local ars_nouveau_spellbooks 1.0.4 metadata confirms target identity. Public slug needs confirmation; preserve serialized glyph program, source costs and unsupported glyph restrictions.'),
 ('Ars n Spells current release review', 'ars-n-spells', 'Mana, carrier scrolls, school progression and cross-mod casting integration.', 'Forge 1.20.1 3.4.6 file 10147641, Dec 8; newer than cached Modrinth 3.3.5. Test original 3.3.x and 3.4.x separately; overlap with Iron Nouveau needs one authoritative payment / learning path.'),
 ('Dreamless', 'dreamless-spells', 'Spell expansion; Empty school described as future development.', 'WATCHLIST: only NeoForge 1.21.1 located; author says no ports below 1.21.1. Do not list as an installable Forge 1.20.1 target.'),
]

WAVES = [
 {'id': 1, 'name': 'Registry and acquisition foundation', 'work': 'Read registered spell, school, rarity and upgrade identities dynamically. Import only real source-book contents. Keep unknown / removed IDs recoverable without granting spells.', 'acceptance': 'Craft empty book; import each supported source; duplicate and unreadable sources; remove / restore addon; save / relog. No catalog-wide unlock or crash.', 'owners': ['grimoire/GrimoireImportService.java', 'grimoire/GrimoireCatalog.java', 'bridge/iron/NativeSchoolDefinitions.java']},
 {'id': 2, 'name': 'Spells, schools, orbs and books', 'work': 'Audit exact original files for native registrations, attributes, orb types, upgrade capacity and book slot rules. Standard registry discovery first; specific adapters only where necessary.', 'acceptance': 'Every registered supported spell visible and searchable; school names and icons; matching orb applies once within native limits; capacity and book contents survive relog.', 'owners': ['bridge/iron/NativeOrbCatalog.java', 'bridge/iron/NativeOrbDefinitions.java', 'bridge/iron/NativeUpgradeFactory.java', 'bridge/BookSchoolHints.java']},
 {'id': 3, 'name': 'Learning and special progression', 'work': 'Respect manuscripts, tomes, rituals, boss drops, bound cards, custom rarities and forbidden inscriptions. Explain unsupported integration without faking success.', 'acceptance': 'Locked casts stay locked through import, loadout, shop and crafting. Unlocking follows native requirements; no random shop or catalog bypass of special acquisition.', 'owners': ['compat/ExternalResearchCompatibility.java', 'compat/CompatibilityIntegrationProfiles.java', 'grimoire/GrimoireValidation.java']},
 {'id': 4, 'name': 'Cross-mod casting and mastery', 'work': 'Choose the native authority for mana / source / soul costs, cooldowns, channels, summons and mirrored casts. Record a real cast once; do not award repeat mastery for passive / proxy damage.', 'acceptance': 'Successful, canceled, failed, channeled and echoed casts; low resources; restrictions; damage ownership; client/server accounting. Native costs paid once, denied casts grant no mastery.', 'owners': ['compat/CastingCompatibility.java', 'grimoire/GrimoireMasteryEvents.java']},
 {'id': 5, 'name': 'Exact-version and pack acceptance', 'work': 'Keep one Arcane Horizons source/product with guarded version adapters. Test each supported original addon release with its declared Iron, Forge and library versions; optional-absent launch included.', 'acceptance': 'Dedicated server + client; persistence and upgrade/downgrade; Yay integration and isolated fixtures before reference packs. Publish tested combinations and failures, not an all-Forge guarantee.', 'owners': ['compat/AddonCompatibility.java', 'compat/MagicCompatibilityCatalog.java']},
]

def load(name):
    return json.loads((SOURCE / name).read_text(encoding='utf-8'))

def hints(text):
    """A search aid, explicitly not proof of actual content registrations."""
    patterns = {'spells': r'spell|法术', 'schools': r'school|学派', 'orbs': r'\borb|upgrade|升级', 'books': r'book|grimoire|tome|codex|scroll|魔法书'}
    return {key: 'Text lead; audit required' if re.search(pattern, text, re.I) else 'Unknown; retained for review' for key, pattern in patterns.items()}

def main():
    sys.stdout.reconfigure(encoding='utf-8')
    local, public, versions = load('NINE_PROFILE_IRON_CENSUS.json'), load('PUBLIC_CANDIDATES.json'), load('VERSION_CENSUS.json')
    supplemental = [dict(name=n, url=CF+s if s else '', content=c, evidence=e) for n,s,c,e in FINDINGS]
    rows=[]
    for m in local['mods']:
        rows.append(dict(key='local:'+m['id'], source='Local archive metadata', name=m['title'], identity=m['id'], versions=', '.join(m['versions']), content=m['description'], notes=m['category']+'; presence is not compatibility acceptance.', urls=m['urls'], raw_evidence=m, status='Metadata inventoried; content and runtime acceptance pending'))
    for m in versions:
        slug=m.get('slug',m.get('project_id','unknown'))
        rows.append(dict(key='modrinth:'+m.get('project_id',slug), source='Modrinth release census', name=m.get('title',slug), identity=slug, versions=m.get('latest_version',''), content=m.get('description',''), notes=str(m.get('forge_1201_versions',0))+' Forge 1.20.1 releases found. '+str(m.get('error',''))+' See raw record for errors and filename matches.', urls=[m.get('url','https://modrinth.com/mod/'+slug)], raw_evidence=m, status='Lookup failed; retained unresolved' if m.get('error') else 'Public release evidence; not runtime verified'))
    for index,m in enumerate(public+supplemental):
        rows.append(dict(key='research:'+str(index), source='Primary-source research', name=m['name'], identity='', versions='See evidence', content=m['content'], notes=m['evidence'], urls=[m['url']], raw_evidence=m, status='Author / listing evidence; not runtime verified'))
    for row in rows:
        row['axes']=hints(row['name']+' '+row['content'])
        row['next_action']='Inspect exact original archive and match identity / aliases; select applicable build wave and run acceptance checks.'
    expected=len(local['mods'])+len(versions)+len(public)+len(supplemental)
    assert len(rows)==expected and len({r['key'] for r in rows})==expected
    assert all(any(r['key']=='local:'+m['id'] for r in rows) for m in local['mods'])
    plan=dict(date='2026-12-09', target='Minecraft 1.20.1 Forge; Iron Spells ecosystem', counts=dict(local_mod_ids=len(local['mods']), modrinth_projects=len(versions), prior_public_records=len(public), supplemental_records=len(supplemental), source_rows=len(rows)), limitations=['Source rows overlap; their sum is NOT a count of distinct addons.', 'Public pages and static metadata do not prove runtime compatibility or feature totals.', 'Text leads are filters, not confirmed spells, schools, orbs or books.', 'Historical patched jars are evidence only; original-archive acceptance is required.', 'Web search cannot prove every existing project has been found. Unknowns and non-target watchlist entries remain visible.'], waves=WAVES, entries=rows)
    OUT.mkdir(parents=True,exist_ok=True)
    (OUT/'PLAN.json').write_text(json.dumps(plan,ensure_ascii=False,indent=2),encoding='utf-8')
    with (OUT/'TARGETS.csv').open('w',encoding='utf-8-sig',newline='') as f:
        writer=csv.writer(f);writer.writerow(['Source','Name','Identity','Versions','Spells','Schools','Orbs','Books','Content','Evidence','Status','URLs'])
        for r in rows:writer.writerow([r['source'],r['name'],r['identity'],r['versions'],*[r['axes'][k] for k in ['spells','schools','orbs','books']],r['content'],r['notes'],r['status'],' | '.join(r['urls'])])
    esc=lambda s:html.escape(str(s),quote=True)
    sections=''.join('<article><h3>'+str(w['id'])+'. '+esc(w['name'])+'</h3><p>'+esc(w['work'])+'</p><p><b>Pass condition:</b> '+esc(w['acceptance'])+'</p><p><b>Shared source:</b> '+esc(', '.join(w['owners']))+'</p></article>' for w in WAVES)
    table=''.join('<tr><td>'+esc(r['source'])+'</td><td><b>'+esc(r['name'])+'</b><br>'+esc(r['identity'])+'</td><td>'+esc(r['versions'])+'</td><td>'+esc(r['content'])+'</td><td>'+esc(r['notes'])+'</td><td>'+esc(r['status'])+'<br>'+''.join('<a href="'+esc(u)+'">Source</a> ' for u in r['urls'] if u.startswith(('https://','http://')))+'</td></tr>' for r in rows)
    page='''<!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Iron ecosystem compatibility build plan</title><style>body{font:16px system-ui;background:#f4ecd8;color:#302632;margin:2rem}h1,h2,h3{color:#553363}article{background:#fff9eb;border-left:4px solid #9e73a1;padding:.8rem 1rem;margin:1rem 0}input{padding:.7rem;width:90%;font:inherit}table{border-collapse:collapse;width:100%;margin-top:1rem;font-size:14px}th{background:#39234c;color:white;position:sticky;top:0}td,th{padding:.7rem;border:1px solid #d8c8a7;text-align:left;vertical-align:top}tr:nth-child(even){background:#fff8e9}a{color:#623473}td{overflow-wrap:anywhere}</style><h1>Iron ecosystem compatibility build plan</h1><p>Forge 1.20.1 • 9 December 2026 • One Arcane Horizons product</p>'''
    page+='<p>'+esc(plan['counts'])+'</p><ul>'+''.join('<li>'+esc(x)+'</li>' for x in plan['limitations'])+'</ul><h2>Build waves and acceptance</h2>'+sections
    page+='<h2>Complete retained research backlog</h2><p>Search names, mod IDs, schools, orbs, books, versions or requirements. Entries remain pending until tested; similar titles may refer to the same project.</p><input id="q" aria-label="Search compatibility backlog" placeholder="Search everything…"><p id="count"></p><table><thead><tr>'+''.join('<th>'+x+'</th>' for x in ['Evidence source','Project / identity','Version evidence','Content lead','Constraints / next audit','Status / links'])+'</tr></thead><tbody>'+table+'</tbody></table><script>const rows=[...document.querySelectorAll("tbody tr")],q=document.getElementById("q"),c=document.getElementById("count");function update(){let n=0;const s=q.value.toLowerCase();rows.forEach(r=>{r.hidden=!r.textContent.toLowerCase().includes(s);if(!r.hidden)n++});c.textContent=n+" / "+rows.length+" evidence rows"}q.addEventListener("input",update);update()</script></html>'
    (OUT/'PLAN.html').write_text(page,encoding='utf-8')
    assert page.count('<tr>')==expected+1
    assert len(json.loads((OUT/'PLAN.json').read_text(encoding='utf-8'))['entries'])==expected
    with (OUT/'TARGETS.csv').open(encoding='utf-8-sig',newline='') as f:assert sum(1 for _ in csv.reader(f))==expected+1
    print(json.dumps(plan['counts']));print('Validated: every input retained; unique source keys; HTML / JSON / CSV row parity. No addon files modified.')

if __name__=='__main__':main()
