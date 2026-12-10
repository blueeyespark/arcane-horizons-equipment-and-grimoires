"""Verify the storage restock package delta preserves existing compatibility code."""
import hashlib
import json
import zipfile
import subprocess
from pathlib import Path
from run_compatibility_profile import ROOT, source_hash


def read(path):
    return json.loads(path.read_text(encoding='utf-8-sig'))


def contents(artifact):
    path = Path(artifact['artifact'])
    assert hashlib.sha256(path.read_bytes()).hexdigest() == artifact['sha256']
    with zipfile.ZipFile(path) as jar:
        assert jar.testzip() is None
        return {name: jar.read(name) for name in jar.namelist()
                if not name.endswith('/') and '/gametest/' not in name}


def main():
    directory = ROOT / 'build/storage-restock-222'
    old = read(directory / 'BASELINE_PRODUCT.json')
    new = read(ROOT / 'build/native-port-candidates.json')
    assert old['version'] == '5.6.221-dev' and new['version'] == '5.6.222-dev'
    assert new['source_sha256'] == source_hash()
    prefix = 'com/blueeyespark/schoolequipment/'
    allowed = {prefix + name + '.class' for name in [
        'storage/BookArchiveData', 'storage/ArchiveMenu',
        'network/ArchiveRequestPacket$Action', 'network/ArcaneHorizonsNetwork',
        'client/BookArchiveScreen', 'client/ArchiveSidePanels']}
    metadata = {'META-INF/MANIFEST.MF', 'META-INF/mods.toml', 'pack.mcmeta'}
    added = {prefix + 'storage/BookArchiveData$Withdrawal.class'}
    debug_only = {prefix + name + '.class' for name in [
        'network/ArchiveRequestPacket', 'storage/ArchiveMenu$InventoryTransfer']}
    javap = next((Path.home() / '.gradle/jdks').glob('*/jdk-17*/bin/javap.exe'))
    rows = []
    for family in ['modern', 'iron34']:
        before = contents(next(a for a in old['artifacts'] if a['family'] == family))
        after = contents(next(a for a in new['artifacts'] if a['family'] == family))
        assert not before.keys() - after.keys(), 'Existing production entry removed'
        assert after.keys() - before.keys() == added, 'Unexpected production entry added'
        changed = {name for name in before if before[name] != after[name]}
        assert changed <= allowed | metadata | debug_only, sorted(changed - allowed - metadata - debug_only)
        debug_checks = []
        for name in sorted(changed & debug_only):
            dumps = []
            for label, entries in [('221', before), ('222', after)]:
                exported = directory / 'review' / family / label / Path(name).name
                exported.parent.mkdir(parents=True, exist_ok=True)
                exported.write_bytes(entries[name])
                result = subprocess.run([str(javap), '-p', '-c', '-s', str(exported)], capture_output=True, text=True, check=True)
                dumps.append(result.stdout)
            assert dumps[0] == dumps[1], 'Unexpected executable change: ' + name
            debug_checks.append(dict(path=name, descriptors_and_instructions_sha256=hashlib.sha256(dumps[0].encode()).hexdigest()))
        assert allowed <= changed, sorted(allowed - changed)
        resources = [name for name in before if name.startswith(('assets/', 'data/', 'coremods/'))]
        assert all(before[name] == after[name] for name in resources)
        rows.append(dict(family=family, changed=sorted(changed), added=sorted(added), debug_only_checks=debug_checks,
                         preserved_assets_data_and_coremod_files=len(resources)))
    report = dict(version=new['version'], source_sha256=source_hash(), families=rows,
                  scope='Exact storage/protocol/client class delta; all other production entries preserved. Live GUI and multiplayer pending.')
    (directory / 'RELEASE_SCOPE.json').write_text(json.dumps(report, indent=2) + '\n', encoding='utf-8')
    print(json.dumps(report, indent=2))


if __name__ == '__main__':
    main()
