import io,json,tempfile,unittest,zipfile
from pathlib import Path
from check_pack_versions import evaluate,maven_probe,scan

def record(id="addon",version="1",dependencies=None,depth=0,jar=None):
 return dict(id=id,version=version,dependencies=dependencies or [],depth=depth,jar=jar or id+".jar")
def dep(id,range="[0,)",mandatory=True,side="BOTH"):
 return dict(modId=id,versionRange=range,mandatory=mandatory,side=side)
def accepting(pairs):return ["true"]*len(pairs)
class PreflightTests(unittest.TestCase):
 def test_omitted_range_rejects_present_optional_dependency_like_forge(self):
  requirement=dict(modId="jei",mandatory=False,side="CLIENT")
  rows=[record(dependencies=[requirement]),record("jei","15.75.0.244")]
  result=evaluate(rows,"47.4.28","1.20.1","client")
  self.assertEqual(len(result["declared_conflicts"]),1)
  self.assertEqual(result["declared_conflicts"][0]["range"],"")
  absent=evaluate(rows[:1],"47.4.28","1.20.1","client")
  self.assertTrue(absent["declared_constraints_satisfied"])
 def test_native_maven_boundaries_qualifiers_and_unions(self):
  pairs=[("[47.4.10,48)","47.4.10"),("[47.4.10,48)","47.4.0"),("[47.4.10,48)","48"),("[1.0,2)","1.10"),("[1.0,2)","1.0-beta"),("(,1.0],[1.2,)","1.1"),("[1.0]","1.0")]
  self.assertEqual(maven_probe(pairs),["true","false","false","true","false","false","true"])
 def test_present_optional_wrong_version_is_a_conflict(self):
  r=evaluate([record(dependencies=[dep("other","[2,)",False)]),record("other","1")],"47.4.10","1.20.1","both",probe=lambda p:["false"])
  self.assertEqual(len(r["declared_conflicts"]),1)
 def test_absent_optional_is_not_an_error(self):
  r=evaluate([record(dependencies=[dep("other",mandatory=False)])],"47.4.10","1.20.1","both",probe=accepting)
  self.assertTrue(r["declared_constraints_satisfied"])
 def test_missing_required_and_duplicate_top_level_are_reported(self):
  r=evaluate([record(dependencies=[dep("missing")]),record(jar="duplicate.jar")],"47.4.10","1.20.1","both",probe=accepting)
  self.assertEqual(len(r["declared_conflicts"]),2)
 def test_nested_versions_are_uncertain_not_guessed(self):
  r=evaluate([record(dependencies=[dep("lib")]),record("lib","1",depth=1),record("lib","2",depth=1)],"47.4.10","1.20.1","both",probe=accepting)
  self.assertEqual(len(r["unresolved"]),1);self.assertFalse(r["declared_conflicts"])
 def test_side_specific_requirement_skipped_only_on_opposite_side(self):
  rows=[record(dependencies=[dep("client_only",side="CLIENT")])]
  self.assertTrue(evaluate(rows,"47.4.10","1.20.1","server",probe=accepting)["declared_constraints_satisfied"])
  self.assertFalse(evaluate(rows,"47.4.10","1.20.1","client",probe=accepting)["declared_constraints_satisfied"])
 def test_manifest_version_and_declared_nested_archive_are_read_without_loading_code(self):
  with tempfile.TemporaryDirectory() as tmp:
   inner=io.BytesIO()
   with zipfile.ZipFile(inner,"w") as z:z.writestr("META-INF/mods.toml",'[[mods]]\nmodId="lib"\nversion="2"\n')
   with zipfile.ZipFile(Path(tmp)/"addon.jar","w") as z:
    z.writestr("META-INF/mods.toml",'[[mods]]\nmodId="addon"\nversion="${file.jarVersion}"\n');z.writestr("META-INF/MANIFEST.MF","Manifest-Version: 1.0\nImplementation-Version: 1.2.3\n")
    z.writestr("META-INF/jarjar/metadata.json",json.dumps({"jars":[{"path":"META-INF/jarjar/lib.jar"}]}));z.writestr("META-INF/jarjar/lib.jar",inner.getvalue())
   rows,warnings,count=scan(Path(tmp));self.assertEqual(count,1);self.assertFalse(warnings);self.assertEqual([(r["id"],r["version"],r["depth"]) for r in rows],[("addon","1.2.3",0),("lib","2",1)])
 def test_unexpanded_version_does_not_receive_false_pass(self):
  r=evaluate([record(dependencies=[dep("other")]),record("other","${unknown}")],"47.4.10","1.20.1","both",probe=accepting)
  self.assertFalse(r["declared_constraints_satisfied"]);self.assertEqual(len(r["unresolved"]),1)
if __name__=="__main__":unittest.main()
