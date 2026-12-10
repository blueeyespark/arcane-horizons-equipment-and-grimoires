"""Check packaged vanilla Mixin selector names against the actual production Minecraft jar.
Usage: python tools/verify_production_mixins.py MOD_JAR MINECRAFT_SRG_JAR
This is a static selector/linkage audit, not a full production client launch.
"""
import json
import struct
import sys
import zipfile

class Reader:
    def __init__(self, data):
        self.data, self.offset = data, 0
    def read(self, size):
        result = self.data[self.offset:self.offset+size]
        self.offset += size
        if len(result) != size:
            raise ValueError('Truncated class')
        return result
    def u1(self): return self.read(1)[0]
    def u2(self): return struct.unpack('>H', self.read(2))[0]
    def u4(self): return struct.unpack('>I', self.read(4))[0]

def parse_class(data):
    reader = Reader(data)
    if reader.u4() != 0xCAFEBABE:
        raise ValueError('Class header')
    reader.read(4)
    pool = [None] * reader.u2()
    index = 1
    while index < len(pool):
        tag = reader.u1()
        if tag == 1: pool[index] = reader.read(reader.u2()).decode('utf-8', errors='replace')
        elif tag == 3: pool[index] = struct.unpack('>i', reader.read(4))[0]
        elif tag in (4,): reader.read(4)
        elif tag in (5,6): reader.read(8); index += 1
        elif tag in (7,8,16,19,20): pool[index] = (tag, reader.u2())
        elif tag in (9,10,11,12,17,18): pool[index] = (tag, reader.u2(), reader.u2())
        elif tag == 15: reader.read(3)
        else: raise ValueError('Constant pool tag ' + str(tag))
        index += 1
    def element(r):
        kind = chr(r.u1())
        if kind in 'BCDFIJSZsc': return pool[r.u2()]
        if kind == 'e': return (pool[r.u2()], pool[r.u2()])
        if kind == '@': return annotation(r)
        if kind == '[': return [element(r) for _ in range(r.u2())]
        raise ValueError('Annotation element ' + kind)
    def annotation(r):
        name = pool[r.u2()]
        values = {}
        for _ in range(r.u2()):
            key = pool[r.u2()]
            values[key] = element(r)
        return (name, values)
    def attributes(r):
        annotations = []
        for _ in range(r.u2()):
            name = pool[r.u2()]
            payload = r.read(r.u4())
            if name in ('RuntimeVisibleAnnotations','RuntimeInvisibleAnnotations'):
                nested = Reader(payload)
                annotations.extend(annotation(nested) for _ in range(nested.u2()))
        return annotations
    reader.read(6)
    reader.read(2 * reader.u2())
    for _ in range(reader.u2()):
        reader.read(6); attributes(reader)
    methods = []
    for _ in range(reader.u2()):
        reader.u2(); name, descriptor = pool[reader.u2()], pool[reader.u2()]
        methods.append((name, descriptor, attributes(reader)))
    annotations = attributes(reader)
    references = []
    for entry in pool:
        if isinstance(entry, tuple) and entry[0] in (10,11):
            owner = pool[pool[entry[1]][1]]
            _, name_index, descriptor_index = pool[entry[2]]
            references.append((owner, pool[name_index], pool[descriptor_index]))
    return annotations, methods, references

def verify(mod_path, minecraft_path):
    failures, checked, links = [], 0, 0
    with zipfile.ZipFile(mod_path) as mod, zipfile.ZipFile(minecraft_path) as minecraft:
        configuration = json.loads(mod.read('school_equipment_complements.mixins.json'))
        package = configuration['package'].replace('.', '/')
        cache = {}
        def target_methods(owner):
            if owner not in cache:
                cache[owner] = parse_class(minecraft.read(owner + '.class'))[1]
            return cache[owner]
        for short in configuration.get('mixins', []) + configuration.get('client', []):
            path = package + '/' + short.replace('.', '/') + '.class'
            annotations, methods, references = parse_class(mod.read(path))
            targets = []
            for annotation_name, values in annotations:
                if annotation_name.endswith('/Mixin;'):
                    targets.extend(values.get('value', []))
                    targets.extend(values.get('targets', []))
            owners = [target.strip('L;').replace('.', '/') for target in targets]
            owners = [owner for owner in owners if owner.startswith('net/minecraft/')]
            for owner in owners:
                production = {(name, descriptor) for name, descriptor, _ in target_methods(owner)}
                for callback, _, callback_annotations in methods:
                    for annotation_name, values in callback_annotations:
                        selectors = values.get('method')
                        if not selectors: continue
                        if isinstance(selectors, str): selectors = [selectors]
                        matched = []
                        for selector in selectors:
                            name, sep, args = selector.partition('(')
                            matched.extend((n,d) for n,d in production if n == name and (not sep or d == '(' + args))
                        checked += 1
                        if not matched:
                            failures.append(short + '.' + callback + ': no production target for ' + repr(selectors))
                        else:
                            print('PASS', short + '.' + callback, '->', ', '.join(name+desc for name,desc in matched))
                for referenced_owner, name, descriptor in references:
                    if referenced_owner != owner: continue
                    links += 1
                    if (name, descriptor) not in production:
                        failures.append(short + ': unresolved production call ' + referenced_owner + '.' + name + descriptor)
        if failures:
            for failure in failures: print('FAIL', failure)
            raise SystemExit(1)
        if checked == 0: raise SystemExit('No vanilla selectors checked')
        print(f'Passed: {checked} packaged vanilla selectors and {links} direct target calls. Full client startup still requires live acceptance.')

if __name__ == '__main__':
    if len(sys.argv) != 3: raise SystemExit(__doc__)
    verify(sys.argv[1], sys.argv[2])
