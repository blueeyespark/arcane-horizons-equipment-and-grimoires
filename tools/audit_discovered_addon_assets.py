"""Review staged addons' own model references; external resources are not assumed missing."""
from pathlib import Path
import json,zipfile

ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'build/addon-discovery-2026-11-12'


def main():
    rows=json.loads((OUT/'STAGED_CANDIDATES.json').read_text())
    reports=[]
    for row in rows:
        path=OUT/'staged'/row['slug']/row['file']
        findings=[];errors=[];models=0
        with zipfile.ZipFile(path) as jar:
            names=set(jar.namelist())
            own={n.split('/')[1] for n in names if n.startswith('assets/') and len(n.split('/'))>2}
            # Addons can override a base game's assets without owning its entire namespace.
            # Vanilla and native Iron model parents/textures are supplied by their providers.
            own-= {'minecraft','forge','irons_spellbooks'}
            for name in sorted(names):
                if not name.startswith('assets/') or '/models/' not in name or not name.endswith('.json'):continue
                models+=1
                try:
                    definition=json.loads(jar.read(name))
                    if not isinstance(definition,dict):raise ValueError('Model root is not an object')
                except (ValueError,UnicodeError) as error:
                    errors.append(dict(path=name,reason=str(error)));continue
                refs=[('parent',definition.get('parent'))]
                textures=definition.get('textures',{})
                if isinstance(textures,dict):refs.extend(('texture',v) for v in textures.values())
                for kind,value in refs:
                    if not isinstance(value,str) or ':' not in value or value.startswith('#'):continue
                    namespace,resource=value.split(':',1)
                    if namespace not in own:continue
                    expected=f'assets/{namespace}/'+('models/'+resource+'.json' if kind=='parent' else 'textures/'+resource+'.png')
                    if expected not in names:findings.append(dict(source=name,kind=kind,reference=value,expected=expected))
        reports.append(dict(slug=row['slug'],file=row['file'],models_inspected=models,
                            unresolved_own_resource_references=findings,parse_errors=errors,
                            scope='Archive-only review; resource packs and runtime loaders may supply alternatives.'))
    (OUT/'MODEL_ASSET_REVIEW.json').write_text(json.dumps(reports,indent=2)+'\n')
    print(json.dumps(dict(archives=len(reports),models=sum(r['models_inspected'] for r in reports),
                          unresolved_references=sum(len(r['unresolved_own_resource_references']) for r in reports),
                          parse_errors=sum(len(r['parse_errors']) for r in reports))))


if __name__=='__main__':main()
