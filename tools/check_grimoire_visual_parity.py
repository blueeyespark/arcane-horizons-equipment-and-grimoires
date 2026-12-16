"""Require the latest owner-reference visuals and renderer in a packaged candidate."""
import argparse,hashlib,json,zipfile
from pathlib import Path

def main():
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('--jar',type=Path,required=True);p.add_argument('--reference',type=Path,required=True);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
 expected=json.loads(Path('modpack/new-magic/GPT_LATEST_MODEL_INPUT.json').read_text())
 assert hashlib.sha256(a.reference.read_bytes()).hexdigest()==expected['reference_sha256'],'Reference changed: inspect newest source before proceeding'
 with zipfile.ZipFile(a.jar) as z,zipfile.ZipFile(a.reference) as reference:
  for row in expected['restored_assets']:
   raw=z.read(row['path']);assert raw==reference.read(row['path']),row['path'];assert hashlib.sha256(raw).hexdigest()==row['sha256']
  renderer='com/blueeyespark/schoolequipment/client/GrimoireCurioClientSetup.class';assert renderer in z.namelist()
  assert b'SpellBookCurioRenderer' in z.read(renderer)
  wrapper=json.loads(z.read('assets/school_equipment_complements/models/item/master_grimoire.json'));assert wrapper['loader']=='forge:separate_transforms'
  physical=json.loads(z.read('assets/school_equipment_complements/models/item/master_grimoire_model.json'));assert len(physical['elements'])==4
  assert b'AH_RESTRICTIONS_COLOUR_ADAPTER_APPLIED' in z.read('coremods/arcane_horizons_client_integrations.js')
  assert 'com/blueeyespark/schoolequipment/compat/SharedAddonBootstrap.class' in z.namelist()
 report=dict(reference=expected['reference_filename'],reference_sha256=expected['reference_sha256'],candidate=a.jar.name,candidate_sha256=hashlib.sha256(a.jar.read_bytes()).hexdigest(),exact_visual_assets=5,native_equipped_renderer=True,crash_repairs_retained=True,passed=True,live_visual_acceptance='Requires restart and graphical acceptance; exact archive parity is separate.')
 assert a.out.resolve().is_relative_to(Path('build').resolve());a.out.parent.mkdir(parents=True,exist_ok=True);a.out.write_text(json.dumps(report,indent=2)+'\n');print(json.dumps(report,indent=2))
if __name__=='__main__':main()
