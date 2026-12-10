"""Guard against overstating native-only linkage findings."""
import unittest
from audit_six_pack_addon_linkage import resolve_method,class_shape

class NativeLinkageResolutionTests(unittest.TestCase):
    def test_constructors_are_not_inherited(self):
        types={'child':dict(methods=set(),parents=['parent']),
               'parent':dict(methods={('<init>','(I)V'),('cast','()V')},parents=[])}
        self.assertFalse(resolve_method(types,'child','<init>','(I)V'))
        self.assertTrue(resolve_method(types,'child','cast','()V'))

    def test_external_parent_is_unknown_not_rejected(self):
        types={'child':dict(methods=set(),parents=['net/minecraft/SomeParent'])}
        self.assertIsNone(resolve_method(types,'child','inheritedMinecraftMethod','()V'))

    def test_interfaces_and_cycles_terminate(self):
        types={'child':dict(methods=set(),parents=['cycle','iface']),
               'cycle':dict(methods=set(),parents=['child']),
               'iface':dict(methods={('cast','()V')},parents=[])}
        self.assertTrue(resolve_method(types,'child','cast','()V'))
        self.assertFalse(resolve_method(types,'child','notPresent','()V'))

    def test_malformed_class_is_not_evidence(self):
        with self.assertRaises(ValueError):class_shape(b'broken')

if __name__=='__main__':unittest.main()
