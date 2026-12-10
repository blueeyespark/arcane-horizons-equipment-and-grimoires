# Shared enchanting workstation repair

Reviewed November 18, 2026 against the original quarantined MundoMagis 1.0.2 and More Magic 1.1.1 classes. The shared repair is implemented in source and undergoing acceptance; neither quarantined group is restored by this document.

MundoMagis registers `wizard_poi` with every enchanting-table block state. Its two wizard profession predicates compare the held POI **value identity** with `WIZARD_POI.get()`. A second registered POI with different identity will therefore not satisfy either predicate merely because it uses the same block states.

More Magic checks the default block state's existing POI before registration. When one exists, it logs an error and continues without assigning `ProfessionPoiType.poiType`. Its mage profession predicate explicitly rejects that null holder. Suppressing the log or duplicate registration does not restore the profession.

The repair must address both registration and profession predicates. Do not register the same POI object twice under different keys, silently discard block states, loosen every profession's predicate, or alter vanilla workstation ownership globally.

Required acceptance:

1. Test each provider alone, then both registration orders with both original providers present.
2. Preserve each registered profession, original trades, sounds and POI definitions. Any canonical workstation alias must be restricted to reviewed providers and the exact supported enchanting-table states.
3. Ensure every More Magic holder is initialized before its profession predicates can be used.
4. Check real job acquisition, existing-worker job retention, physical workstation access, restocking and workstation removal. Verify workers cannot acquire an unrelated workstation.
5. Check native villager POI tickets and job-site memories; shared compatibility must not grant multiple workers one occupied ticket.
6. Verify unchanged vanilla job sites and unrelated modded professions, then the book's copied-trade identity and stock behavior separately.
7. Preserve original addon hashes, run the shared six native fixtures, and test each affected full-pack inventory before removing quarantine entries.

Original class evidence: `build/addon-backports/poi-review/ru/bananus/mundomagis/common/registry/VillagerRegistry.class` and `moremagic/init/MoreMagicModVillagerProfessions.class`. The earlier combined fire-render conflict also remains a separate acceptance requirement.

## Implemented architecture and current evidence

`SharedEnchantingWorkstation` and `arcane_horizons_shared_workstation.js` preserve both registered POI definitions and the first native block-state owner. Reviewed aliases recognize that owner while its native ticket pool remains authoritative. More Magic registers its own definition and initializes its holder even when Mundo registered first. Unrelated duplicates still take Forge's original failure path.

An additional pre-callback collision was found: native `PoiType` is a record, and Forge rejects structurally equal values under distinct keys. `ReviewedWorkstationIdentity` scopes identity equality to the two marked, exact reviewed definitions only when both providers are present. Standalone providers retain native equality. Saved alias holders normalize to the canonical owner while preserving their recorded occupied-ticket count.

Native checks cover both callback registration orders, actual profession assignment for both UUID choices, existing-job retention, native occupied tickets, work/restock invocation and job-site removal. They do **not** certify automatic daily work schedules or existing-user saves.

Evidence so far:

- `build/shared-workstation/SCRIPT_CHECKS.json`: both actual Forge script engines, seven original classes, unrelated-method preservation, idempotence and unsupported-signature controls.
- `build/compatibility-runs/content-47.4.10-1795015830585803000/RESULT.json`: 1,860 primary fixture tests passed before the additional Mundo server repair; a new exact-source matrix is required.
- `build/shared-workstation/real-providers/more-1795016150824601500/RESULT.json`: original More Magic alone, 48 native tests passed.
- `build/shared-workstation/real-providers/mundo-1795016520063502800/RESULT.json`: original Mundo alone, 48 native tests passed after the server repair.
- `build/mundo-server/RESULT.json`: original wand bytecode verified through both Forge engines. The original tooltip body is unchanged and now marked CLIENT for native AFTER-phase side cleaning. Wand input reads its actual player's sneak state instead of loading client-only `Screen` on a server. All other wand instructions are preserved.

Earlier failed original-provider attempts remain as evidence. They exposed a real Mundo common-wand reference to `LocalPlayer`; subsequent bridge attempts also revealed Forge's coremod sandbox restrictions. The final bridge uses supported ASM APIs, without direct loader-class access.

Both original providers together passed 48 tests in `build/shared-workstation/real-providers/both-1795016609731365200/RESULT.json`. The exact-source six-family matrix also passed: 1,860 + 48 + 48 + 48 + 31 + 31 = **2,066** tests, source `5ecd9cda37fa003c92466e17f6ed02b357965eaedb2b7e47f5ad4b22d78997f6`.

Release 5.6.216-dev is installed in all six profiles. Installed parity passed with 1,122 identical non-test files, 153 identical resources and zero unexpected differences. The primary original-Mundo full client trial passed title and fresh-world setup in 335 seconds, and its original jar is restored. Remaining per-pack acceptance/restoration progresses through build/shared-workstation/client-trials/QUEUE.json. Gameplay, existing saves, multiplayer and automatic daily scheduling remain unverified.

## Original design notes (superseded by implementation above)

Keep the native block-state-to-POI map authoritative and preserve its single ticket pool. A narrowly scoped alias between the two reviewed enchanting-table providers could let both professions recognize that canonical workstation. This is a proposal, not implemented behavior.

If MundoMagis registers first, More Magic's existing-POI branch must assign the existing holder before it skips creating a second mapping. If More Magic registers first, MundoMagis must retain its own registry definition without replacing the canonical mapping; its acquisition and held-job predicates would need to recognize the reviewed canonical holder as well as its original identity. Only fully matching supported block-state sets and native ticket/range policies qualify. Unrelated duplicates must retain their original failure behavior.

Check original data/tag references before deciding whether both POI registry keys must always be present. Test stored job-site memories after reloading with the other registration order, not only newly spawned workers. Do not assume a successful registration or predicate check proves native work/restock schedules.
