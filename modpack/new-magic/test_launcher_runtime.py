"""Focused guards for editing one profile inside a shared launcher cache."""
import json,tempfile,unittest
from pathlib import Path
from repair_launcher_runtime import patch_agent_cache,atomic_write

class LauncherRepairChecks(unittest.TestCase):
 def setUp(self):
  self.profile=Path('build/launcher-fixture').resolve();self.loader={'forgeVersion':'47.4.28'}
  self.target={'guid':'target','installPath':str(self.profile),'baseModLoader':{'forgeVersion':'47.4.10'},'keep':{'unicode':'é','custom':[42,True]}}
  self.other={'guid':'other','installPath':str(self.profile.parent/'other'),'baseModLoader':{'forgeVersion':'47.4.10'},'literal':'target'}
 def test_other_record_bytes_and_target_fields_survive(self):
  prefix=b'\xef\xbb\xbf [\r\n'+json.dumps(self.other).encode()+b',\r\n'
  suffix=b',\r\n'+json.dumps(self.other).encode()+b'\r\n] '
  raw=prefix+json.dumps(self.target).encode()+suffix
  repaired,details=patch_agent_cache(raw,'target',self.profile,self.loader)
  self.assertTrue(repaired.startswith(prefix) and repaired.endswith(suffix))
  data=json.loads(repaired.decode('utf-8-sig'));self.assertEqual(data[1]['keep'],self.target['keep']);self.assertEqual(data[1]['baseModLoader'],self.loader)
  self.assertEqual(details['other_cache_records_unchanged'],2)
 def test_duplicate_guid_is_rejected(self):
  with self.assertRaises(ValueError):patch_agent_cache(json.dumps([self.target,self.target]).encode(),'target',self.profile,self.loader)
 def test_missing_guid_is_rejected(self):
  with self.assertRaises(ValueError):patch_agent_cache(json.dumps([self.other]).encode(),'target',self.profile,self.loader)
 def test_mismatched_profile_path_is_rejected(self):
  with self.assertRaises(ValueError):patch_agent_cache(json.dumps([self.target]).encode(),'target',self.profile/'wrong',self.loader)
 def test_unknown_schema_is_rejected(self):
  with self.assertRaises(ValueError):patch_agent_cache(b'{}','target',self.profile,self.loader)
 def test_pending_file_blocks_overwrite(self):
  build=Path('build').resolve();build.mkdir(exist_ok=True)
  with tempfile.TemporaryDirectory(prefix='launcher-guard-',dir=build) as name:
   root=Path(name).resolve();self.assertTrue(root.is_relative_to(build));path=root/'profile.json';path.write_bytes(b'original');pending=root/'profile.json.forge-repair.pending';pending.write_bytes(b'inspect')
   with self.assertRaises(RuntimeError):atomic_write(path,b'replacement')
   self.assertEqual(path.read_bytes(),b'original');self.assertEqual(pending.read_bytes(),b'inspect')

if __name__=='__main__':unittest.main()
