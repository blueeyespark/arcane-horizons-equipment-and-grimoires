"""Verify the missing reference-map repair against original addon and six native targets.

No foreign archives are modified. Static linkage is not proof of camera behavior.
"""
from pathlib import Path
import hashlib
import json
import zipfile
from run_compatibility_profile import ROOT, PROFILES, source_hash
from run_six_native_port_profiles import PROFILES_FOR_PACKS
from verify_production_mixins import parse_class

RESOURCE = 'shoulder_surfing_irons_spells_integration.mixins.refmap.json'
MIXIN = 'mod/shoulder_surfing/irons_spells_integration/mixin/ScrollMixin'


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def main():
    original = ROOT.parents[2] / 'magic play test/mods/shoulder_surfing_irons_spells_integration-0.0.8-mc1.20.1-forge.jar'
    resource = ROOT / 'src/main/resources' / RESOURCE
    with zipfile.ZipFile(original) as addon:
        config = json.loads(addon.read('shoulder_surfing_irons_spells_integration.mixins.json'))
        assert config['refmap'] == RESOURCE and RESOURCE not in addon.namelist()
        authored = json.loads(addon.read('shoulder_surfing_irons_spells_integration.refmap.json'))
        assert json.loads(resource.read_text()) == authored, 'Preserve the author-provided mapping exactly'
        _, methods, _ = parse_class(addon.read(MIXIN + '.class'))
        handler = next(m for m in methods if m[0] == 'onUse')
        inject = next(v for n, v in handler[2] if n.endswith('/Inject;'))
        assert inject['method'] == ['use']
    selector = authored['mappings'][MIXIN]['use']
    assert authored['data']['searge'][MIXIN]['use'] == selector
    owner, method = selector.split(';', 1)
    owner = owner.removeprefix('L')
    name, desc = method.split('(', 1)
    rows = []
    for pack, profile in enumerate(PROFILES_FOR_PACKS, 1):
        spec = PROFILES[profile]
        folders = [ROOT.parent, ROOT.parents[2] / 'magic play test/mods', ROOT / 'build/compatibility-libs']
        native = next(p / ('irons_spellbooks-' + spec['iron'] + '.jar') for p in folders
                      if (p / ('irons_spellbooks-' + spec['iron'] + '.jar')).is_file())
        with zipfile.ZipFile(native) as jar:
            _, native_methods, _ = parse_class(jar.read(owner + '.class'))
        assert (name, '(' + desc) in {(n, d) for n, d, _ in native_methods}, (pack, selector)
        rows.append(dict(pack=pack, iron=spec['iron'], native_sha256=sha(native), selector=selector))
    out = ROOT / 'build/shoulder-scroll-refmap'
    out.mkdir(parents=True, exist_ok=True)
    result = dict(source_sha256=source_hash(), original_addon_sha256=sha(original), resource=RESOURCE,
                  resource_sha256=sha(resource), native_targets=rows,
                  scope='Original missing-path and native selector linkage checks; runtime injection and camera gameplay pending.')
    (out / 'STATIC_CHECKS.json').write_text(json.dumps(result, indent=2) + '\n')
    print('PASS: original refmap alias, original handler, and six native Scroll targets; foreign jars unchanged.')


if __name__ == '__main__':
    main()
