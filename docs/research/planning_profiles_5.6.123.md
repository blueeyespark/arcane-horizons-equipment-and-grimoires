# Planning and saved casting profiles — 2026-10-25

The screenshot shows eight profiles but only four visible chips, with overflow delegated to a command and deletion hidden behind Shift-click. This pass replaces that incomplete flow with native book controls. Atlas's section/list selection and Almanac's separate content/actions remain presentation references; all implementation and book furniture are original.

## Using saved casting profiles

Open Casting Loadout. The previous/next arrows below SAVED CASTING PROFILES show profiles 1–4, 5–8 and 9–12 as applicable. The range shows the current subset and total. Click a profile card to apply its still-valid spells/class. Click its X, then CONFIRM DELETE in the header to remove that saved profile, or CANCEL. Shift-click is no longer a hidden delete shortcut. Deleting a snapshot does not unequip the active casting circle, refund spells, consume items or remove other profiles. Save Current retains the current class and equipped spells.

Client actions bind to the rendered profile UUID and book revision; server mutations recheck living/non-spectator actor, carried book, supported profile data and exact current revision. Successful save/delete changes the revision so the same request cannot repeat. Protocol rises to 60 because the existing profile packet now carries revision. Clients and remote servers need matching builds.

## Planning polish

Build Planning uses MANAGE PLAN to reveal settings, with named NEW PLAN, RENAME, CAPTURE GEAR and PIN/UNPIN controls. DELETE PLAN changes to CONFIRM DELETE; a second click for the same plan/revision is needed. Switching plans, leaving settings or receiving updated state cancels the intent. Existing server plan revision checks remain authoritative. Creation/deletion returns to the target list; controls requiring an existing plan are disabled when no plan is selected. Planning remains reference-only and grants or equips nothing.

## Bugs repaired

- Saving a partially filled casting circle constructed an immutable profile list from ten positions containing nulls. It failed instead of saving fewer than ten spells. Profiles now capture the actual non-null equipped list, matching the existing packed-circle behavior and saved schema.
- Profile inspection initialized fresh NBT; malformed rows were skipped and later writes could erase them. Reads now remain read-only. Unknown fields/types, duplicates, bounds failures and future formats withhold the profile list and reject mutations while retaining raw data. Removed providers remain syntactically valid references. Existing valid unversioned saves remain supported.
- Four-profile clipping made later entries unreachable through the GUI. Shared page bounds now cover all twelve, retain final partial pages and clamp after deletion.

Validation includes fresh/read-only preservation, all-profile paging, partial-circle saving, deleting one profile while preserving active/unrelated data, malformed/future data, missing-provider references, stable-name updates/capacity and packet validation. Final verification/deployment evidence follows after testing. Interactive GUI, controller/keyboard and real multiplayer acceptance in both full packs remains pending. The original 25 systems remain started, not declared feature-complete; storage/services #26/#27 remain queued.

Final combined build exited 0 with **1254/1254 required GameTests passed**, after the initial new fixtures exposed the partial-loadout null failure and the real save path was repaired. Logs: `build/verification-5.6.123.log`, `run-game-tests/logs/latest.log`. Client code compiled; these tests do not establish visual/keyboard acceptance. Dependency declarations are unchanged from the earlier two-pack ID-presence audits.

Installed and hash-verified in Magic Test, Yay Test Pack and Magic Play Test. Active SHA-256: `740C2786B94E03CA2396A501D6E79E1A49A6AC2C28B2E2D7AC13B06A358BAB1D`. Each previous jar is retained at `disabled_previous_versions/arcane_horizons_equipment_and_grimoires-5.6.122-before-5.6.123.jar.disabled`, hash `48AAA0787BBC97911672DCF58DB227BD2860C6C8AE98AC563806A3E53B6AB84A`. Release metadata/new classes were inspected before installation. Restart clients; separately update remote servers to matching protocol 60.
