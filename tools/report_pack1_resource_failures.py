"""Keep content reload failures visible even when the native new-world screen opens."""
from pathlib import Path
from collections import Counter
import argparse,datetime,json,re
from run_compatibility_profile import ROOT

def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('probe',type=Path)
    parser.add_argument('--date',type=datetime.date.fromisoformat,default=datetime.date.today())
    options=parser.parse_args();probe=options.probe.resolve()
    assert probe.is_relative_to((ROOT/'build/production-client-probes').resolve())
    result=json.loads((probe/'RESULT.json').read_text());assert result['pack']==1
    lines=(probe/'console.log').read_text(encoding='utf-8',errors='replace').splitlines()
    patterns={'recipes':'Parsing error loading recipe ',
        'advancements':'Parsing error loading custom advancement ',
        'tags':"Couldn't load tag ",
        'other_json_parse_messages':"Couldn't parse ",
        'other_failed_load_messages':'Failed to load '}
    failures={key:[line for line in lines if pattern in line] for key,pattern in patterns.items()}
    namespaces={key:dict(Counter(line.split(pattern,1)[1].split(':',1)[0] for line in failures[key])) for key,pattern in patterns.items() if key in ('recipes','advancements','tags')}
    record=dict(date=options.date.isoformat(),probe=str(probe.relative_to(ROOT)),result=result['status'],
        content_clean=False,failures=failures,namespaces=namespaces,
        scope='Counts are observed log messages from this exact isolated reload. Additional parse/load messages can overlap and are not summed into unique broken assets. Screen acceptance does not certify loaded content.')
    out=ROOT/'build/current-compatibility-review';out.mkdir(parents=True,exist_ok=True)
    (out/'PACK1_RESOURCE_LOAD_FAILURES.json').write_text(json.dumps(record,indent=2)+'\n')
    text=['# Pack 1 resource load review — '+options.date.strftime('%B %d, %Y'),'',
        'The native fresh-world setup screen opens, but content loading is **not clean**. These addon data failures remain compatibility work. Existing saves were not opened or modified.','',
        '| Category | Observed error messages |','| --- | ---: |']
    for key in patterns:text.append(f'| {key.replace("_"," ")} | {len(failures[key])} |')
    text+=['','Other parse/load categories can overlap; do not add them into a unique asset total.','',
        '## Recipe failure namespaces','', '| Namespace | Recipes |','| --- | ---: |']
    for name,count in sorted(namespaces['recipes'].items(),key=lambda row:(-row[1],row[0])):text.append(f'| {name} | {count} |')
    text+=['','## Repair boundaries','',
        '- Missing optional dependencies or removed items require version routing, explicit optional conditions or author-supported migrations. Arbitrary substitute ingredients would change progression.',
        '- Galosphere and Elden Ring advancement schema differences need narrow 1.20.1 conversions that preserve tags versus exact item predicates.',
        '- The two Create/Galosphere cooking migrations already have native RecipeManager checks; this does not repair every other stale silver reference.',
        '- Missing serializers, invalid loot/function JSON and missing registry objects must remain reported until their actual native reload passes. Suppressing logs is not a repair.','',
        f'Evidence: `{probe.relative_to(ROOT)}/RESULT.json`; exact messages: `build/current-compatibility-review/PACK1_RESOURCE_LOAD_FAILURES.json`.','']
    (ROOT/'docs/compatibility/PACK1_RESOURCE_LOAD_REVIEW.md').write_text('\n'.join(text),encoding='utf-8')
    print(json.dumps({key:len(rows) for key,rows in failures.items()}))

if __name__=='__main__':main()
