# Native spell research compatibility — development repair

This work is not a new installed release. The existing 5.6.203 test-profile jars remain unchanged.

The full-source historical audit found a native method rename: Iron 3.4 uses `AbstractSpell.needsLearning()`, while newer versions use `requiresLearning()`. `NativeSpellLearning` now selects the installed native method and invokes it on the actual spell. Addon overrides remain authoritative, requirements are evaluated each time, and unreadable requirements throw rather than grant access. The stable native `isLearned(Player)` checks remain in place.

Twelve product call sites now use this adapter: acquisition descriptions, the barter/shop catalog, Insight pricing, build planning, spell purchase and upgrade packets, and archive controls. School metadata is informational and is never substituted for the per-spell research hook.

Regression fixtures execute against the real native API families. They check changing addon overrides and rejected provider failures. Current source-matched evidence is recorded in `build/native-learning-compatibility-progress.json` by `tools/record_learning_compatibility_progress.py` after validation.

Validated on November 9, 2026:

| Native target | Verification | Result |
| --- | --- | --- |
| Iron 3.16.3 / Forge 47.4.10 | Expanded curated addon content fixture | 1,836 / 1,836 passed |
| Iron 3.15.0 / Forge 47.4.0 | Core portability fixture | 30 / 30 passed |
| Iron 3.4.0 / Forge 47.2.20 | Shared backend only | 15 / 15 passed |
| Iron 3.4.0.11 / Forge 47.4.0 | Shared backend only | 15 / 15 passed |

The main fixture source fingerprint is `7a513dbb249f84399a8807f77cb4bf928687232123f464db237de6758d00eb72`. The historical backend fingerprint is `4e2d142ded0115a957b258ec382fb541c62483c2ce5d116063232d9109a20f6a`.

The repeated full-source Iron 3.4.0 compile audit confirms all twelve missing learning-method diagnostics are gone. Total compiler diagnostics dropped from 384 to 372; the remaining output includes 203 product diagnostics across 19 product files, plus test-fixture diagnostics. Many cascade from the same missing native upgrade classes, so these numbers are not counts of independent bugs. The full historical source still does not compile.

## Remaining full-mod blockers

- Historical spellbook and armor constructors differ from the modern API. Preserve native item inheritance, equipment bonuses, properties and lectern behavior when adapting these.
- Historical upgrade types, upgrade data and attribute containers differ. Shared metadata/count adapters alone do not make the full upgrade writer, appraisal, equipment planning and UI portable.
- Historical full-source compilation must pass before installing the complete mod into packs 5 and 6. Backend-only test success is not full-mod support.
- All six full client packs still require gameplay and multiplayer acceptance. Curated GameTests do not certify every combination of installed mods or future addon versions.

The supported full-mod minimum has not been lowered. No native addon registrations, research permissions or pack contents were changed by this repair.
