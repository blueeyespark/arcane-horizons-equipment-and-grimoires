"""Separate completed checks from remaining work without upgrading evidence claims."""
import html,json,re
from pathlib import Path
from run_compatibility_profile import ROOT,source_hash

OUT=ROOT/'docs/compatibility/iron-content-plan-2026-12-09'

def main():
    plan=json.loads((OUT/'PLAN.json').read_text(encoding='utf-8'))
    current=source_hash();completed=[]
    for p in sorted((ROOT/'build/compatibility-runs').glob('yay-47.4.10-iron-3.15.6-*/RESULT.json'),reverse=True):
        r=json.loads(p.read_text(encoding='utf-8'))
        if r.get('passed') and r.get('reported_pass_counts')==[127]:
            completed.append(dict(id='shared-absorption-march2',scope='Native container authority; strongest-tier deduplication; removed-ID rejection; empty-source progression regression',version='Iron 3.15.6 / Forge 47.4.10',evidence=str(p),source_sha256=r.get('source_sha256'),current_source=r.get('source_sha256')==current,status='127 native checks passed'));break
    oqs=[]
    for p in sorted((ROOT/'build/iron-content-batch-1').glob('oqs-fixture-*/RESULT.json'),reverse=True):
        r=json.loads(p.read_text(encoding='utf-8'))
        if r.get('passed') and r.get('expected_tests')==130:
            completed.append(dict(id='order-quarter-1.0.4-content',scope='Enabled registered spell exact-tier absorption; dynamic school and native orb metadata',version='Order Quarter 1.0.4 / Iron 3.16.3 / Forge 47.4.10',evidence=str(p),source_sha256=r.get('source_sha256'),current_source=r.get('source_sha256')==current,status='130 checks passed; fixture excludes foreign bundled development tests'))
            oqs=['Casting/resource costs and echo mastery','Native loot and acquisition','Book equipment and slot rules','Save/relog and multiplayer','Client visuals','Other addon releases'];break
    accepted=set()
    for provider,expected,version,scope in [
        ('ars',130,'Ars Nouveau Spellbooks 1.0.4 / Ars 4.12.7','Multiple glyph recipe absorption, native payload loadout restoration, save data and empty proxy rejection'),
        ('fungus',129,'Spore Spells 1.7.1 / Spore 2.2.0j','Enabled spell exact-tier absorption, persistence, school and source-book acceptance')]:
        for p in sorted((ROOT/'build/iron-content-batch-2').glob(provider+'-*/RESULT.json'),reverse=True):
            r=json.loads(p.read_text(encoding='utf-8'))
            if r.get('passed') and r.get('expected_tests')==expected:
                valid=r.get('source_sha256')==current
                completed.append(dict(id=provider+'-content',scope=scope,version=version+' / Iron 3.16.3 / Forge 47.4.10',evidence=str(p),source_sha256=r.get('source_sha256'),current_source=valid,status=str(expected)+' checks passed'))
                if valid:accepted.add(provider)
                break
    profiles=(ROOT/'src/main/java/com/blueeyespark/schoolequipment/compat/CompatibilityIntegrationProfiles.java').read_text(encoding='utf-8')
    existing=set(re.findall(r'Map.entry\("([^"]+)"',profiles))
    queue=[]
    for row in plan['entries']:
        lane='Existing policy implementation: exact-version acceptance review' if row['identity'] in existing else 'Implementation / acceptance work queued'
        if row['identity']=='order_quarter_spell' and oqs:lane='Content checks completed; remaining behavior acceptance only'
        queue.append(dict(key=row['key'],name=row['name'],identity=row['identity'],versions=row['versions'],lane=lane,evidence=row['notes'],sources=row['urls']))
    result=dict(source_sha256=current,completed_scopes=completed,active_priority=[
        dict(mod_id='order_quarter_spell',version='1.0.4',remaining=oqs or ['Isolated content fixture acceptance']),
        dict(mod_id='ff_fungus',version='1.7.1',remaining=([] if 'fungus' in accepted else ['Isolated Iron 3.16.3+ and Spore dependency fixture','School, spell and book acceptance'])+['Native casting, summon behavior and multiplayer acceptance']),
        dict(mod_id='somakespells',version='1.0.9',remaining=['Verify checksum against original upstream archive; installed filename includes fixaltar','Iron 3.16.2+ dependencies and optional-parent matrix','Spells, book and orb acceptance']),
        dict(mod_id='ars_nouveau_spellbooks',version='1.0.4',remaining=([] if 'ars' in accepted else ['Ars 4.12.7+ payload and loadout fixture'])+['Native source costs, casting, inscription, progression and client visuals acceptance'])],
        known_targets=queue,notes=['Completed scopes are omitted from active priority tasks but retained with receipts.', 'An existing source profile is not runtime certification; do not rebuild it merely because the addon is rediscovered.', 'Public/local rows overlap. Fully compatible addon status requires all relevant behavior checks, not just metadata presence.', 'No foreign archives modified or packs updated.'])
    (OUT/'BUILD_QUEUE.json').write_text(json.dumps(result,indent=2,ensure_ascii=False),encoding='utf-8')
    e=lambda s:html.escape(str(s),quote=True)
    page='<!doctype html><html lang="en"><meta charset="utf-8"><title>Iron compatibility build queue</title><style>body{font:16px system-ui;max-width:1200px;margin:2rem auto;background:#f4ecd8;color:#302632}article,details{padding:1rem;background:#fff9eb;margin:1rem 0;border-left:4px solid #93689b}h1,h2{color:#553363}input{padding:.7rem;width:90%}.item{padding:.8rem;border-bottom:1px solid #ccb88b}</style><h1>Active compatibility build queue</h1><p>Completed checks stay in the history below. Remaining tasks are version-specific.</p>'
    for r in result['active_priority']:page+='<article><h2>'+e(r['mod_id'])+' '+e(r['version'])+'</h2><ul>'+''.join('<li>'+e(s)+'</li>' for s in r['remaining'])+'</ul></article>'
    page+='<details><summary>Completed check history ('+str(len(completed))+')</summary>'+''.join('<p><b>'+e(r['scope'])+'</b><br>'+e(r['version'])+'<br>'+e(r['status'])+'<br>'+('Current source verified' if r.get('current_source') else 'Previous source verified; current build regression pending')+'</p>' for r in completed)+'</details><h2>All retained targets</h2><input id="q" placeholder="Search targets, versions and existing implementations" aria-label="Search build queue"><div id="items">'
    page+=''.join('<div class="item"><b>'+e(r['name'])+'</b> '+e(r['identity'])+' '+e(r['versions'])+'<br>'+e(r['lane'])+'<br>'+e(r['evidence'])+'</div>' for r in queue)
    page+='</div><script>document.getElementById("q").addEventListener("input",function(){const s=this.value.toLowerCase();document.querySelectorAll(".item").forEach(r=>r.hidden=!r.textContent.toLowerCase().includes(s))})</script></html>'
    (OUT/'BUILD_QUEUE.html').write_text(page,encoding='utf-8')
    assert len(queue)==len(plan['entries'])
    print(json.dumps(dict(completed_scopes=len(completed),retained_source_rows=len(queue),priority_addons=4)))

if __name__=='__main__':main()
