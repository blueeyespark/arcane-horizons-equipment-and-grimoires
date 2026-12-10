import unittest
from run_compatibility_profile import evidence
class EvidenceTests(unittest.TestCase):
 def test_completed_expected_suite_passes(self):self.assertTrue(evidence("All 6 required tests passed :)\nBUILD SUCCESSFUL",0,6))
 def test_zero_exit_and_gradle_success_do_not_hide_startup_failure(self):self.assertFalse(evidence("Failed to start the minecraft server\nBUILD SUCCESSFUL",0,6))
 def test_wrong_count_is_not_the_requested_suite(self):self.assertFalse(evidence("All 1 required tests passed\nBUILD SUCCESSFUL",0,6))
 def test_failed_or_replayed_completion_cannot_pass(self):
  self.assertFalse(evidence("All 6 required tests passed\nBUILD SUCCESSFUL",1,6))
  self.assertFalse(evidence("All 6 required tests passed\nAll 6 required tests passed\nBUILD SUCCESSFUL",0,6))
  self.assertFalse(evidence("All 6 required tests passed\n1 required tests failed\nBUILD SUCCESSFUL",0,6))
if __name__=="__main__":unittest.main()
