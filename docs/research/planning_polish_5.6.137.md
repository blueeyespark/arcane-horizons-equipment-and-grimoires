# 5.6.137 — Connected planning polish

This delivery finishes and connects the two partial planning helpers left by the interrupted next-five work. It does not declare all five or all original 25 complete. No additional agents were started.

## Player flow

Overview / Casting Loadout → Build Planning → select a saved plan → PREVIEW.

The preview uses the existing parchment reader style, chapter heading, earned accent, search, scrolling and page controls. OWNED uses one unique owned metadata variant of each item; BASE EXAMPLES uses explicitly hypothetical registered base items. Both list the plan's item, spell and exact-orb goals together, with current goal observations and routes. Returning refreshes the parent plan instead of retaining stale ownership counts.

Standard equipment roles are inferred from native armor slots, a unique current role, or a single modifier-bearing standard slot. Slot conflicts and ambiguous/missing owned copies suppress combined numeric totals. Replacing multiple selected slots removes outgoing modifiers first, retains unchanged slots and other live modifiers, applies native attribute arithmetic/clamps, and rejects unresolved values or UUID collisions. Items without an unambiguous standard role stay visible as goals and are excluded from numeric simulation.

Planning → item INSPECT now includes a native anvil route for saved exact-orb goals: remaining applications, exact-definition reagent deficits in main inventory, deterministic application order and a copied output check for every supported step. The native menu gets an isolated inventory and copied input stacks; no result is taken, XP spent, inventory delivered or equipment changed. Native XP is zero only for the locally audited Iron 1.20.1-3.16.3 orb path; unknown versions do not inherit that claim. Native station, reagent metadata, permissions and external patches remain authoritative. The bounded route is guidance, not a READY or automatic crafting promise.

## Safeguards / limits

- Read-only requests identify an actually carried book, saved plan and revision. No client inventory, item NBT, modifier values or requirements are accepted.
- Replies require matching book/request/plan/revision and scenario. Server inspection is throttled; the preview has a matching local cooldown and ignores stale replies.
- Bounded report lines, packet counts, owned variants, native steps and modifier arithmetic. Protocol advances from 64 to 65 for the new packet pair. Existing save formats remain unchanged.
- Build Planning still stores base references. Persistent exact-variant/slot selection, conditional sets and Curios effect recalculation are not implemented by this preview. Spell goals are learning/level requirements, not simulated combat interactions. Existing per-target routes and MATERIALS remain accessible.

## Next-five status against the original request

| System | This delivery / remaining work |
| --- | --- |
| #5 Notebook interactions | Existing sequence observations and annotations retained. No mechanical interaction adapter was completed in this delivery. |
| #6 Build Planning | Unified goals and conservative multi-slot standard-attribute preview connected and tested. Persistent variant/slot assignments and conditional/Curios simulation remain outside this implementation. Live page acceptance remains pending. |
| #8 Upgrade Routes | Native copied-output sequence and exact reagent/XP guidance connected and tested. This does not execute crafting or certify arbitrary provider paths. Live full-pack/native-menu acceptance remains pending. |
| #19 Observed Bestiary | Existing sampled native traits retained. Stored demonstrated magical weakness/resistance evidence remains unfinished. |
| #23 Mentorship | Existing consented Finisher/Marksman lessons retained. Bounded reward gameplay remains unfinished. |

The older scope audit contains optional extensions as well as original requirements. Optional private arenas, offline market scanning, external waypoints, full editors and foreign artifact support must not silently become new mandatory scope. Conversely, helpers or passing server tests alone do not certify original gameplay or live visual acceptance. #26 storage and #27 portable services remain queued.

## Verification

First regression run: **1349/1349** required tests passed. Final run: **1351/1351** required tests passed, exit 0 and BUILD SUCCESSFUL (`build/verification-5.6.137-final.log`). The final run includes explicit two-slot native arithmetic and cross-slot incoming UUID collision cases. Tests also cover missing/ambiguous variants, all-goal presentation, stale plans, request/reply correlation, hostile wire counts, native output, exact reagent deficits, version-specific XP, wrong reagents and read-only inventory/equipment/XP behavior.

Inspected jar metadata and all new production classes. SHA-256: `301AD4D1CB0BF7D4785D2118B25E40873446065B57704EB607AB9D9063DEF486`. Installed and hash-verified in Magic Test, Yay Test Pack and Magic Play Test with exactly one active 5.6.137 jar per profile. Each prior 5.6.136 jar is retained and hash-verified under `disabled_previous_versions/arcane_horizons_equipment_and_grimoires-5.6.136-before-5.6.137.jar.disabled`. Installer: `tools/install_5_6_137.ps1`.

Restart clients and use matching protocol-65 servers to load this build. Real client visual/input acceptance, full stress-pack behavior and multiplayer acceptance remain pending. No live client was restarted or player save modified.
