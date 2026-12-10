"""Read-only inspection of Grimoire counters and research from Minecraft NBT."""
import gzip
import io
import json
import struct
import sys
from pathlib import Path


class NbtReader:
    def __init__(self, data):
        self.stream = io.BytesIO(data)

    def number(self, fmt):
        return struct.unpack('>' + fmt, self.stream.read(struct.calcsize('>' + fmt)))[0]

    def string(self):
        return self.stream.read(self.number('H')).decode('utf-8', errors='replace')

    def payload(self, kind):
        if kind in (1, 2, 3, 4, 5, 6):
            return self.number({1: 'b', 2: 'h', 3: 'i', 4: 'q', 5: 'f', 6: 'd'}[kind])
        if kind == 7:
            return self.stream.read(self.number('i')).hex()
        if kind == 8:
            return self.string()
        if kind == 9:
            element = self.number('B')
            return [self.payload(element) for _ in range(self.number('i'))]
        if kind == 10:
            result = {}
            while True:
                element = self.number('B')
                if not element:
                    return result
                name = self.string()
                result[name] = self.payload(element)
        if kind in (11, 12):
            return [self.number('i' if kind == 11 else 'q') for _ in range(self.number('i'))]
        raise ValueError(f'Unknown NBT type: {kind}')

    def root(self):
        kind = self.number('B')
        self.string()
        return self.payload(kind)


def inspect(value, path='root'):
    if isinstance(value, dict):
        book = value.get('SEC_MasterGrimoire')
        if isinstance(book, dict):
            pages = {}
            for school, page in book.get('Pages', {}).items():
                pages[school] = {'learned': len(page.get('LearnedSpells', {})),
                    'casts': page.get('Casts', {}), 'active': page.get('ActiveLoadout', [])}
            print(json.dumps({'path': path, 'bookId': book.get('BookId'),
                'revision': book.get('Revision'), 'activeSchool': book.get('ActiveSchool'),
                'studyProgress': book.get('InsightCastProgress'), 'pages': pages}))
        if value.get('Action') in ('spell_cast', 'spell_discovered'):
            print(json.dumps({'path': path, 'event': value}))
        if 'StacksHandler' in value:
            print(json.dumps({'path': path, 'curiosSlot': value.get('Identifier'),
                'items': [{key: item.get(key) for key in ('id', 'Slot')}
                    for item in value.get('StacksHandler', {}).get('Stacks', {}).get('Items', [])]}))
        if 'Inventory' in value and isinstance(value['Inventory'], list):
            print(json.dumps({'path': path, 'inventory': [{key: item.get(key) for key in ('id', 'Slot')}
                for item in value['Inventory']]}))
        for key in value:
            if 'selection' in key.lower() or key.lower() in ('castsource', 'castingequipmentslot'):
                print(json.dumps({'path': path, key: value[key]}))
        for key, child in value.items():
            inspect(child, f'{path}.{key}')
    elif isinstance(value, list):
        for index, child in enumerate(value):
            inspect(child, f'{path}[{index}]')


for argument in sys.argv[1:]:
    file = Path(argument)
    raw = file.read_bytes()
    data = gzip.decompress(raw) if raw[:2] == b'\x1f\x8b' else raw
    print('FILE=' + str(file))
    inspect(NbtReader(data).root())
