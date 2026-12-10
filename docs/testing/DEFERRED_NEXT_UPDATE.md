# Deferred work for the next update

Scope set November 24, 2026: finish the supported build already underway. Deferral preserves the original inputs, findings and recovery files; it does not establish compatibility or authorize enabling failed combinations.

The current baseline is **5.6.228-dev**, one shared product with modern and historical Iron API adapters. The six mirrors, Magic Test and Yay have matching native-family artifacts. Yay is the intended gameplay/tester target and has no recorded historical addon-side patch in its active inventory. The six experimental profiles are not a list of dependencies to copy into Yay.

| Deferred repair | Current state | Resume condition |
| --- | --- | --- |
| AntiMagic 1.0.0 model isolation | Four historically patched copies remain in packs 1-4. Three embedded wing-model classes collide with Icarus names; three caller classes depend on them. | An own-mod isolation bridge preserves both mods' geometry, animation and model identities with original jars. Keep `build/antimagic-model-isolation/INPUTS.json` and prior hashes. Do not bundle copied foreign classes. |
| Geomancy Plus test-loot resource | Magic Test has one resource-only repaired jar. No classes differ. | Verify a conditional resource fix owned by our mod, or establish that the historical edit can be retired without reintroducing a data-load problem. |
| Fantazia | Six copies remain quarantined; partial shared code is packaged. | Original-input client rendering and affected inventories accepted. Packaging alone is insufficient. |
| Dungeons and Minecraft | Two older-version combinations, packs 3/4, remain quarantined. | Actual native statue/particle/API compatibility accepted. |
| Rats and Magic / PandAce | Two combinations, packs 3/4, remain quarantined. | Native animation and particle dependencies accepted. |
| Icy Iron Spell | Two combinations, packs 3/4, remain quarantined. | Spell/raycast API compatibility accepted. |
| Combat Evolution | Pack 6 remains quarantined. | A genuine matching Epic Fight dependency/library combination is verified. Do not lower requirements to force loading. |

These are **13 quarantined copies**, separately from AntiMagic's four active patched copies and the Geomancy resource edit. Working versions in other profiles are not disabled by this scope decision. The exact audit remains `build/shared-compatibility-delivery/AUDIT.json`; this document does not replace its inventory.

The user clarified that **our own Arcane Storage remains active development**. Compatibility deferral does not defer storage/workshop improvements. Automatic recipe-driven ingredient selection, recipe transfer, crafting queues, fluids, external automation and additional workstations are implementation candidates, not completed claims. Preserve the existing vault, terminal, capacity upgrades and supported workspaces as this work proceeds. #26/#27 remain partial until their supported flows are built and verified.

The original 25 systems have supported implementation cores, not a blanket gameplay/visual/multiplayer sign-off. Use `original25_acceptance_checklist.md` under `docs/research/` to distinguish supported behavior from unfinished broader requirements.

## Current finish work

1. Keep the verified shared compatibility migrations and original addon restorations intact.
2. Test the existing archive/mastery, progression, planning, shop and storage flows together.
3. Fix bounded failures within those supported flows; do not expand the provider/version matrix during this pass.
4. Complete client visual, save/reload, item-custody and two-player acceptance using `CURRENT_TESTER_CHECKLIST.md`.
5. Keep matching client/server builds and record the exact pack, Forge, Iron and addon versions for each issue.

No universal Forge/addon-version compatibility claim belongs in this update.
