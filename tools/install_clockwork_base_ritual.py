"""Install the verified base-ritual candidate in the explicitly requested Clockwork edit profile."""
from pathlib import Path
import argparse, datetime, hashlib, json, shutil, tomllib, zipfile
from run_compatibility_profile import ROOT, source_hash

PROFILE = Path(r'C:/Users/YOUR_USERNAME/curseforge/minecraft/Instances/1.20.1 Clockwork Server SMP  edit')

def sha(path):
    with path.open('rb') as stream:
        return hashlib.file_digest(stream, 'sha256').hexdigest()

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--apply', action='store_true')
    args = parser.parse_args()
    base = Path(r'C:/Users/YOUR_USERNAME/curseforge/minecraft/Instances').resolve()
    profile = PROFILE.resolve()
    assert profile.parent == base and profile.name == '1.20.1 Clockwork Server SMP  edit'
    mods = (profile/'mods').resolve()
    assert mods.parent == profile and mods.is_dir()
    proof = json.loads((ROOT/'build/grimoire-ritual/CANDIDATE-march10.json').read_text())
    assert proof['version'] == '5.1.0-march.10-dev' and proof['source_sha256'] == source_hash()
    candidate = next(a for a in proof['artifacts'] if a['family'] == 'modern')
    source = Path(candidate['artifact']).resolve()
    assert source.is_relative_to((ROOT/'build/libs').resolve()) and sha(source) == candidate['sha256']
    metadata = json.loads((profile/'minecraftinstance.json').read_text(encoding='utf-8-sig'))
    assert metadata['baseModLoader']['name'] == 'forge-47.4.10'
    before = {p.name: sha(p) for p in mods.glob('*.jar')}
    products = []; native = {}
    for name in before:
        with zipfile.ZipFile(mods/name) as archive:
            if 'META-INF/mods.toml' not in archive.namelist(): continue
            try:
                manifest = tomllib.loads(archive.read('META-INF/mods.toml').decode('utf-8-sig'))
            except (UnicodeError, tomllib.TOMLDecodeError):
                continue
            for mod in manifest.get('mods', []):
                identity = mod.get('modId')
                if identity == 'school_equipment_complements': products.append(name)
                if identity in ('irons_spellbooks', 'irons_lib'):
                    assert identity not in native, 'Duplicate native dependency'
                    native[identity] = mod['version']
    assert native == {'irons_spellbooks': '1.20.1-3.15.6', 'irons_lib': '1.20.1-1.0.2'}
    assert len(products) == 1, 'Expected exactly one existing product archive'
    plan = dict(profile=str(profile), replace=products, install=source.name, sha256=candidate['sha256'], native=native)
    if not args.apply:
        print(json.dumps(plan, indent=2)); return
    old = products[0]
    if old == source.name and before[old] == candidate['sha256']:
        print('Verified candidate already installed'); return
    assert source.name not in before, 'Different archive already occupies candidate filename'
    backup = profile/'arcane-horizons-pack-backups'/('base-ritual-march10-'+datetime.datetime.now().strftime('%Y%m%d-%H%M%S-%f'))
    backup.mkdir(parents=True, exist_ok=False)
    saved = backup/(old+'.disabled')
    shutil.copy2(mods/old, saved)
    assert sha(saved) == before[old]
    destination = mods/source.name
    try:
        shutil.copy2(source, destination)
        assert sha(destination) == candidate['sha256']
        (mods/old).unlink()
        expected = {name: digest for name, digest in before.items() if name != old}
        expected[source.name] = candidate['sha256']
        after = {p.name: sha(p) for p in mods.glob('*.jar')}
        assert after == expected, 'Unexpected installed inventory change'
    except Exception:
        if destination.exists(): destination.unlink()
        if not (mods/old).exists(): shutil.copy2(saved, mods/old)
        raise
    receipt = dict(**plan, installed=True, version=proof['version'], backup=str(saved),
                   foreign_jars_unchanged=True, other_profiles_changed=False,
                   full_pack_acceptance='pending user gameplay test', source_sha256=proof['source_sha256'])
    (ROOT/'build/grimoire-ritual/CLOCKWORK_INSTALL-march10.json').write_text(json.dumps(receipt, indent=2))
    (backup/'INSTALL_RECEIPT.json').write_text(json.dumps(receipt, indent=2))
    shutil.copy2(ROOT/'build/grimoire-ritual/BASE_RITUAL.txt', backup/'BASE_RITUAL.txt')
    print(json.dumps(receipt, indent=2))

if __name__ == '__main__': main()
