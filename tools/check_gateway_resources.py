"""Check recovered Gateway art hashes and the 1.20.1 biome/dimension resource contract."""
from pathlib import Path
import hashlib,json
ROOT=Path(__file__).resolve().parents[1]
def main():
    resources=ROOT/'src/main/resources'
    provenance=json.loads((ROOT/'docs/gateway/recovered-assets-12.8.1.json').read_text(encoding='utf8'))
    for name,expected in provenance['files'].items():
        actual=hashlib.sha256((resources/name).read_bytes()).hexdigest()
        if actual!=expected:raise ValueError('Recovered resource changed without provenance review: '+name)
    namespace=resources/'data/school_equipment_complements'
    expected={'pyromancer_highlands','frozen_dominion','storm_peaks','radiant_lands','crimson_expanse','arcane_plains','astral_frontier','verdant_wilds','forbidden_wastes'}
    biomes=list((namespace/'worldgen/biome').glob('*.json'))
    if {p.stem for p in biomes}!=expected:raise ValueError('Nine recovered biome identities changed')
    for path in biomes:
        biome=json.loads(path.read_text(encoding='utf8'))
        if not isinstance(biome.get('carvers'),dict) or not isinstance(biome['carvers'].get('air'),list):
            raise ValueError('1.20.1 biome carvers must be an object with air: '+path.name)
        if any('minecraft:trees_dark_forest' in step for step in biome['features']):
            raise ValueError('Invalid 1.20.1 tree feature: '+path.name)
    realm=json.loads((namespace/'dimension/forgotten_realm.json').read_text())
    if {entry['biome'].split(':')[1] for entry in realm['generator']['biome_source']['biomes']}!=expected:
        raise ValueError('Realm biome source does not include all nine biomes')
    print(f"Gateway resources valid: {len(biomes)} biomes and {len(provenance['files'])} preserved recovered resources.")
if __name__=='__main__':main()
