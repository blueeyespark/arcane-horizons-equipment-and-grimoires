# New Magic: pack direction and component control

**December23 current checkpoint:** [Owner-authorized installed387-jar playtest handoff](NEW_MAGIC_PLAYTEST_HANDOFF_2026-12-23.md). Candidate54 completed startup, user play, saving and exit0; controlled gameplay and measured performance remain pending. Earlier dated statuses below are historical.

Owner direction, December22: this is a coherent medieval/fantasy modpack, with Iron's Spells as the main magic system. Arcane Horizons supplies shared progression and controls which reviewed addon features participate. Keep the content; resolve conflicting behavior without editing provider archives. Finish magic/combat playability before adding slice-of-life content. Loading-speed optimization remains deferred.

## Pack rules

- Iron's Spells supplies casting, mana, schools, spells and books. Arcane Horizons' Master Grimoire, rune rituals, absorption, orb upgrades and research connect those systems. Unlocking a school must not automatically teach its spells.
- Epic Fight and Better Combat remain installed. Review overlapping input, attacks, mob conversion and animation integrations individually; an addon dependency is not permission to make every feature compulsory.
- Preserve medieval/fantasy bosses and exploration. The existing optional medieval-equipment server policy controls selected modern weapons without altering Cataclysm files or deleting saved equipment.
- Keep server authority and reversible rules. Default newly introduced component selections to upstream behavior until the pack's chosen policy has been tested. Mandatory crash repairs remain separate from optional balance rules.
- Keep the approved physical Grimoire assets together. Use exact archive/hash evidence; version names alone do not identify the latest working model.

## Implemented controls

Server file: `school_equipment_complements-pack-server.toml`, in each world's `serverconfig` directory. Put an intentionally chosen template in `defaultconfigs` for new worlds; this build does not silently impose a new combat balance.

Operator permission2 is required for all `/arcane_horizons pack` commands:

| Command | Effect |
|---|---|
| `status` | Report configured selections and whether the reviewed DAC adapter is available. |
| `dac-replacements false` | Preserve original mobs on future joins rather than converting them to EpicFied variants. |
| `dac-replacements true` | Restore upstream replacement rules, still respecting per-mob exceptions. |
| `dac-original <original_entity_id> true` | Preserve this exact original mob; other mob conversions remain native. |
| `dac-original <original_entity_id> false` | Remove that exception. |
| `spell-block <spell_id> true` | Cancel that exact player's Iron pre-cast event; retain learned data and items. |
| `spell-block <spell_id> false` | Restore the spell's normal casting rules. |

Changes persist in our server file. DAC selections apply to future entity joins, including reloading original entities; they do not convert or delete existing EpicFied entities. Native initialization of EpicFied mobs and every other event handler remain unchanged. This is a reviewed DAC2.0.1 component, not a universal Epic Fight compatibility switch. Other mods' cancellations are not undone. Spell restrictions cover players using Iron's cancellable event, not NPCs or addon paths that bypass it. Configuration edits cannot unload an already applied mixin; new early integration choices need separate restart-aware adapters.

The invalid-key repair covers16 exact reviewed classes across Epic Fight20.14.17, Nightfall3.4.2, Iron's Spells3.16.4 and Iron's Lib2.4.0. It treats unassigned/out-of-range keyboard codes as released, preserving valid native GLFW calls and key assignments. This addresses an observed78,724 `Invalid key -1` reports; a measured in-world improvement is still pending. It does not suppress logging globally or certify all animation integrations.

## Work tracking

| Area | State | Acceptance still needed |
|---|---|---|
| Existing shared loading/API repairs | Done: candidate native checks and previous world entry | Retain original-archive checks for updated inputs. |
| Reviewed DAC replacement selection | Implemented; native-body reversal and policy fixtures pass | In-world per-mob selection, persisted setting, and re-enable. |
| Exact player spell controls | Implemented; build passes | Actual cast denied/restored and operator permission checks. |
| Invalid keyboard polling | Implemented;16 native-class fixtures pass | Confirm repeated invalid-key messages disappear during play. |
| Full387-jar magic/combat acceptance | Started | Representative casting, combat, new Tetra items, Grimoire absorption/page controls and reload. |
| Remaining combat/input/animation overlap | Started: individual feature audit | Choose per-feature ownership from actual conflicts; do not disable whole mods speculatively. |
| Mana/progression alignment | Existing systems; further pack balance new | Measure orb-equipped costs, ritual unlocks and retained absorbed spells. |
| Mob/world difficulty alignment | New | Review natural spawns, bosses and addon conversions individually; preserve existing/summoned entities. |
| Slice-of-life additions | Deferred by owner | Magic/combat baseline first. |
| Actual profile installation and refreshed GitHub jars | Pending play acceptance | Guarded installation, inventory/hash parity and verified binary handoff. |

Previous attempt45 reached a fresh world, finished JEI indexing, ran a user-driven world session, saved and exited0. Its453 world FPS samples had median33 (range0–76); this is evidence of playability problems, not a smoothness pass. It does not replace our remaining controlled feature checks. The actual `new magic mod pack` profile remains the385-jar Realm18 snapshot; the repaired387-jar candidate is isolated until acceptance. The existing remote handoff is older and must not be described as current.

December22 roster update: five owner-provided biome/tree/structure jars were added after attempt45. Every prior actual archive is unchanged. TerraBlender3.0.1.10 and the current Forge/GeckoLib satisfy their declared requirements; full world-generation acceptance is pending attempt47. Attempt46 was closed during loading to incorporate these additions, with no world open.

Current native registry census (attempt47):139 schools,2,584 enabled spells from101 namespaces,860 candidate books/containers and131 registered orb types. These are discovered entries, not individual functional tests. The [component inventory](../../modpack/new-magic/INTEGRATION_COMPONENTS.md) identifies206 archives with direct magic/combat API references, including23 referencing Epic Fight. Configuration-class names and mixin configurations are review candidates, not automatic disable rules.

Live47 review: initial character setup involved Origins, Runic Classes, Class Enhancement and a voice-chat guide. Multiple persisted bindings share H/V/R; [the input review](../../modpack/new-magic/INPUT_REVIEW.json) records exact names. Conditional actions may legitimately share a key, so these are audit candidates rather than automatic disable targets. Next control work should make onboarding/progression participation selectable and assign context-aware input ownership. Mouse5/Mouse4 page controls and deliberate player bindings must remain intact. The47 input gate failed despite16 direct guards; the additional reviewed native InputConstants guard passes its focused fixture, and current client50 acceptance is pending.

Native server regression now passes operator permissions, per-mob/global reversal, real Iron pre-cast cancellation/restoration and preservation of another policy's cancellation. Scope: isolated Forge47.4.10/Iron3.15.6 core fixture, not the full387-jar dedicated server. The four focused control/input fixtures also pass, including the exact production Minecraft1.20.1 InputConstants keyboard method. Current artifact SHA256 is4520d538cff41c277969ea1c3b4dc474be9384feb12c5f309f6f3a6c7622cabc; full client50 acceptance is pending.

Owner freeze confirmed: include Baubley Heart Canisters1.2.0 and Colorful Hearts4.3.16, then hold further acquisition until this baseline is stable. Actual owner profile385 jars / disposable candidate387. These health additions satisfy their declared dependencies; their live heart-rendering and gameplay acceptance remain part of candidate50. Native gameplay/input controls are inside Arcane Horizons; no provider jar was edited.

Controlled session50: the owner explicitly handed us sole control after49 entered Contract Maid’s configuration preview. Session50 uses a new survival world, a normal nonzero offline test identity and the exact frozen387-jar roster. Initial recipe indexing is still running; no completed gameplay or final binary handoff is claimed.

Session50 outcome: recipe initialization completed in28.55 minutes. Human, Classless and Civilian setup reached live survival play, the heart display rendered, operator status responded, and the native keyboard guard recorded zero `Invalid key -1` messages. The run then failed after a real player death: Tempo Not Time1.4.1 queried its capability on a player already marked `removed=KILLED`. Combat damage, absorption and reload did not pass. See [session evidence](evidence/realm19-pack-runtime/ATTEMPT50_SESSION.json).

Candidate51 adds a reviewed class-hash-gated guard only at Tempo's player-tick entry. Removed players skip that handler; live cooldowns, accounting, cloning and synchronization remain byte-identical. It does not revive capabilities or substitute empty cooldown state. Five focused native/data fixtures pass, including full original Tempo class reversal and executable branch checks. The isolated Forge server fixture passes real live/removed player lifecycle and existing operator/pre-cast controls; it does not load Tempo or certify full-pack multiplayer. Current artifact SHA256 is `d97ad4ebdb8ed830d5ce9bfadad3dcabe98952dd1504de8dcfc8d168b370c12f`. The exact387-jar client is relaunching for continued controlled acceptance, including death/respawn. Actual installation and new binary handoff remain pending.

Owner clarification: keep the mods and their content; the medieval/magic theme is not an arbitrary cap on the number of mods. Resolve conflicting features individually. The forced player model is part of the combat issue. Candidate51 ended with exit0 before its JEI completion marker; no new gameplay pass is inferred from that exit.

Candidate52 retains all387 archives and adds an owned, reversible player-presentation preference. `school_equipment_complements-client.toml` controls `packPresentation.nativeCombatPlayerModels` (default true when the reviewed YSM/Epic Fight adapter is available). `/arcane_client player-model native` prefers ordinary player models and hands; `provider` restores provider rendering preferences; `status` reports availability. It does not alter YSM configuration, stored model choices, menus, projectile/vehicle models or other content. Four exact native classes/six model and hand checks are wrapped, with all-or-none input-hash discovery. The native warning remains visible; custom animations are not certified. Six focused fixtures pass, including real Forge preference restoration and byte-exact reversal; the dedicated core fixture also passes. Current artifact SHA256 is `526149b94aeab93daf6ebb739c4840eb756fa8f0e07408a9a3b55a0cdd16a87a`. Full visual/combat/death-respawn/book acceptance is pending candidate52; actual installation and refreshed GitHub source/jars remain gated on that acceptance.

Session52 stopped during initial indexing with native Windows DOS1455 (insufficient commit/pagefile capacity), before gameplay. Four model adapters and the Tempo guard were active, with zero invalid-key reports. Provider client/server config hashes were unchanged. Native tracking showed8.35GiB committed versus roughly15.14GiB process private memory before a failed3.59GiB heap expansion; the untracked difference is not attributed to a mod or certified as a leak. No provider archive, application or global Windows setting was changed to hide the failure. See [session52 evidence](evidence/realm19-pack-runtime/ATTEMPT52_SESSION.json).

The owner agreed to close unused apps for the controlled test; available commit increased by about2.6GiB. Session53 now retries the SAME526149b9 artifact and387-jar roster. In the meantime, a stronger [native Tempo server regression](evidence/realm19-pack-runtime/TEMPO_NATIVE_SERVER_CHECK.json) passed with Iron3.16.4/Tempo1.4.1: original missing-capability failure reproduced, guarded native END tick returns, capabilities stay invalidated and retained native data remains unchanged. A child-loaded production-script-transformed manager handles development remapping without relaxing production hash checks. This is still not full-pack gameplay or multiplayer acceptance. The normal-profile production rebuild has identical archive member bytes to the canonical526149b9 jar; only archive metadata differs, so the canonical candidate and hash remain authoritative.

Session53 completed indexing in21.40 minutes with no Windows allocation failure or invalid-key reports, then exposed a SECOND removed-player path: Starguardian's equipment tick called `MagicData.getMana`, entering Tempo's reserve-reporting mixin after capabilities were invalidated. The first tick guard remained active. Candidate54 adds a class-hash-gated early return only from that reviewed Tempo injector when its bound player is removed. Iron's underlying getter and other providers' callbacks remain untouched; live reserve calculations, callback cancellation and reentrancy cleanup remain native. There is no fabricated cooldown state or capability revival, and Starguardian is retained. Seven focused fixtures pass; two native lifecycle cases pass, including original/guarded live callback comparison and removed-player uncanceled getter fallback. See [session53](evidence/realm19-pack-runtime/ATTEMPT53_SESSION.json) and [native regression](evidence/realm19-pack-runtime/TEMPO_NATIVE_SERVER_CHECK.json). Current artifact SHA256 is `5603dc2e370ef60f196145ded009db762b6765fe6c6b2d134b9ad057ff38b008`; exact387-jar client54 acceptance is starting. Normal-model visuals, combat, absorption, respawn and reload remain pending; the actual profile and binary handoff are still unchanged.
