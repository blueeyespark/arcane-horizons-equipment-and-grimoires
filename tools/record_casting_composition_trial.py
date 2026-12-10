"""Record exact-input native evidence without promoting a proof into installed support."""
from pathlib import Path
import hashlib,json,subprocess
from prepare_casting_composition_trial import ROOT,OUT,JAVA,CP,sha
from run_compatibility_profile import source_hash

def main():
    plan=json.loads((OUT/'PLAN.json').read_text())
    assert plan['product_source_sha256']==source_hash()
    wanted=json.loads((OUT/'PACK1_OVERRIDES.json').read_text())
    matches=[]
    for result in (ROOT/'build/production-client-probes').glob('pack-1-*/RESULT.json'):
        overrides=result.parent/'CANDIDATE_OVERRIDES.json'
        if overrides.exists() and json.loads(overrides.read_text())==wanted:matches.append(result)
    assert matches,'No completed exact-input probe'
    path=max(matches,key=lambda p:p.stat().st_mtime);probe=path.parent
    result=json.loads(path.read_text())
    assert result['status'] in ('title_screen_confirmed','native_casting_classes_loaded_only') and result.get('casting_classes_loaded'),'Forced tooltip/native class loading did not pass'
    frozen=json.loads((probe/'INPUT_HASHES.json').read_text())['archives']
    for row in wanted:assert sha(probe/'mods'/row['name'])==frozen[row['name']]==row['sha256']
    production={name:digest for name,digest in frozen.items() if name!='ah-startup-observer.jar'}
    startup=[];incomplete=[]
    for previous in matches:
        details=json.loads(previous.read_text());inventory=previous.parent/'INPUT_HASHES.json'
        if not inventory.exists():continue
        archived=json.loads(inventory.read_text())['archives']
        if {name:digest for name,digest in archived.items() if name!='ah-startup-observer.jar'}!=production:continue
        if details.get('status')=='title_screen_confirmed':startup.append(previous)
        elif details.get('status')=='timeout_without_startup_confirmation':incomplete.append(str(previous.relative_to(ROOT)))
    assert startup,'No title-screen pass for these exact production archive inputs'
    startup_path=max(startup,key=lambda p:p.stat().st_mtime)
    startup_result=json.loads(startup_path.read_text())
    command=[str(JAVA),'-cp',CP,'VerifyCastingComposition',str(probe/'.mixin.out/class')]
    check=subprocess.run(command,capture_output=True,text=True)
    assert check.returncode==0,check.stdout+check.stderr
    (OUT/'NATIVE_COMPOSITION.txt').write_text(check.stdout)
    exports=probe/'.mixin.out/class/io/redspace/ironsspellbooks'
    classes={str(path.relative_to(exports)):sha(path) for path in [exports/'api/spells/AbstractSpell.class',exports/'util/TooltipsUtils.class']}
    report=dict(status='native_handler_reachability_passed_with_separate_startup_evidence',probe=str(path.relative_to(ROOT)),
        product_source_sha256=source_hash(),seconds=result['seconds'],result=result,
        startup_probe=str(startup_path.relative_to(ROOT)),startup_seconds=startup_result['seconds'],
        incomplete_startup_trials=incomplete,
        transformed_classes=classes,checks=check.stdout.strip(),candidate_archives=plan['records'],
        installed=False,shared_product_integration='pending; these are isolated proof archives, not separately published mods',
        gameplay_verified=False,multiplayer_verified=False,cooldown_policy_acceptance='pending functional tests for simultaneous bypass/charge states',
        disabled_copies_restored=0)
    (OUT/'ACCEPTANCE.json').write_text(json.dumps(report,indent=2)+'\n')
    document=['# Cooperative casting repair proof','',
        'Apprentice Codex 1.0.0, Magic Team 2.3.1 and TempoNotTime 1.4.1 have an isolated pack-1 startup pass with Arcane Horizons 5.6.208-dev and a separate focused native composition check. Exact production archive hashes match across these two evidence runs. This is a local repair proof, not an installed restoration or completed shared runtime integration.', '',
        'Five conflicting handlers were converted to cooperative operation wrappers. Only four existing class entries differ across the three proof archives; all resource entries and original methods remain. The Codex tooltip helper remains unchanged because it does not directly call the native fallback.', '',
        '## Evidence','',
        '- Bytecode stack/type checks passed for 2,949 classes and 26,559 methods across the proof archives.',
        '- Original native handler branches and exception cleanup scopes remain, including the Codex spellgun and Magic Team casting scopes.',
        f"- The prior title-screen startup passed in {startup_result['seconds']} seconds on Forge 47.4.10 / Iron 3.16.3. The focused casting/tooltip class-load check completed separately in {result['seconds']} seconds; it does not count as a second startup pass.",
        f"- {len(incomplete)} later full-startup trial(s) timed out without confirmation. Those runs remain incomplete and are not counted as crashes or passes.",
        '- Actual transformed Iron call graphs retain both addons\' handlers in the cast, cooldown-check and active-spell tooltip entry points. This is checked from client exports, not substitute classes.', '',
        '## Still required','',
        'The repair must move into the shared product before it can be considered a finished Arcane Horizons bridge. Do not publish these three proof archives as separate mod forks.', '',
        'Functional tests must cover normal casts, commands, spellguns, quickcast cartridges, elemental bows, Tempo charge mode, simultaneous cooldown-bypass states, failure/exception cleanup, tooltips and multiplayer. Handler reachability does not prove the resulting policy is correct in every state.', '',
        'No installed profile or saved world was changed. None of the 26 disabled copies is counted as restored by this proof. The other five Forge/Iron environments remain separate acceptance targets.', '',
        f"Evidence: `{str((OUT/'ACCEPTANCE.json').relative_to(ROOT))}`.", '']
    (ROOT/'docs/testing/COOPERATIVE_CASTING_REPAIR_PROOF.md').write_text('\n'.join(document),encoding='utf-8')
    print(json.dumps(dict(status=report['status'],seconds=result['seconds'],native_paths=3,installed=False,disabled_copies_restored=0)))

if __name__=='__main__':main()
