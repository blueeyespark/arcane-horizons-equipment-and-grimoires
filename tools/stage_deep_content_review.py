"""Stage a second author-file review without changing installed addons or prior trial inputs."""
import json
from concurrent.futures import ThreadPoolExecutor
from stage_content_addon_refresh import OUT,stage

FILES=[
    ('kaelos-gems','kaelos-gems-apotheosis-addon',9278607,'kaelos_gems-1.3.0.jar'),
    ('iron-nouveau','irons-nouveau',9470021,'irons-nouveau-0.17.46-mc1.20.1-forge.jar'),
    ('eclipse-arcana','eclipse-arcana-irons-spells-addon',9612915,'eclipse_arcana-1.20.1-1.5.1.jar'),
    ('blue-skies-spellbooks','blue-skies-spellbooks-irons-spells-n-spellbooks',9585936,'bsspellbooks-1.0.0-beta.jar'),
]

def main():
    specs=[(slug,file,f'https://edge.forgecdn.net/files/{fid//1000}/{fid%1000}/{file}',{},
        f'https://www.curseforge.com/minecraft/mc-mods/{project}/files/{fid}',None,
        'Exact author Forge 1.20.1 CurseForge file listing/CDN') for slug,project,fid,file in FILES]
    def safe(spec):
        try:return stage(spec)
        except Exception as error:return dict(slug=spec[0],error=str(error),installed=False,runtime_verified=False)
    with ThreadPoolExecutor(max_workers=3) as pool:rows=list(pool.map(safe,specs))
    (OUT/'DEEP_CONTENT_CANDIDATES.json').write_text(json.dumps(rows,indent=2)+'\n')
    print(json.dumps([dict(slug=r['slug'],mods=r.get('mods'),spell_subclasses=len(r.get('spell_subclasses',[])),
        books=len(r.get('spellbook_subclasses',[])),error=r.get('error')) for r in rows],indent=2))

if __name__=='__main__':main()
