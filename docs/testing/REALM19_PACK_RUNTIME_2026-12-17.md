# Realm 19: expanded New Magic pack repair

Current status (December 18): full-pack play check in progress. Installed New Magic remains Realm 18 until the candidate passes its guarded acceptance. This is experimental shared source, not a production release or universal addon certification.

## Exact candidate and scope

- Minecraft 1.20.1, Forge 47.4.28, Iron Spells 3.16.4; 365 active mod archives (nested mod IDs increase the loader's displayed count).
- `arcane_horizons_equipment_and_grimoires-5.1.0-realm.19-dev.jar`, SHA256 `521e99d5bbf5b82bfd95145bf14d81bb786b440290458f6604cbca597450aa0c`.
- Source continues latest reviewed experimental base `625c6e5acfdd305ca738497aae8112bda53c1fca`, with the current physical Master Grimoire reference. All five model/icon/texture resources remain byte-identical to Realm 18. Wind/chalk/Gateway source is retained.
- All compatibility implementation belongs to this shared mod. Foreign jars are unchanged; official Small Ships 2.0.2 replaces its obsolete beta. No active mod is removed. Prior owner-approved inactive Artu/Touhou/DragonMineZ family and rejected Spell Recycling stay outside the active roster.
- Native quest fragmentation requires matching client/server builds; the owned network protocol is 103.

## Repairs retained in shared source

| Area | Behavior and preservation |
|---|---|
| Creative stacks | Compose Runic Skills and Unholyhexcraft policies; native count/packet behavior retained. |
| Casting/input/HUD | Compose 19 native addon classes. Preserve their original handler bodies, independent policies and explicit priority. Pathbound's compact HUD is global. |
| Legacy Curios | Atlas keeps its original modifiers/UUIDs/amounts on the native retained Curio base. |
| Tint/Starfall APIs | Guarded receiver-index correction; SafeFall supplies its tag while native Starfall retains its trajectory, damage and spawn behavior. |
| Projectiles/namespaces | Native Coral Bolt colors, travel registries and packet targets replace obsolete caller names; constructor data is retained. |
| Ink/mana overlay | Native ink constructor delegation and typed overlay operation wrappers preserve original policies. |
| Monster raids | Native Forge enum registration retains all three original mobs and wave counts; runtime ordinals 5/6/7 confirmed. |
| Scroll Forge | Compose Fortune/Moyan filters with Guardian/Research providers; preserve native school foci and original policy methods. |
| Elven structures | Conditional owned resource layer adds only missing `spawn_overrides` to three original jigsaw definitions. |
| Unknown-school catalog | Preserve SigilCast's null school classification in an immutable detached map; retain all spell IDs, tiers, chants and native allocation. No false school aliasing. |
| Rune capacity | Owner-approved native-library expansion preserves original glyph IDs/shapes and grows tiers deterministically with native factories and similarity rejection. No spells are dropped. |
| MineColonies discovery | Index only the temporary seen set. Keep native equality, checked-NBT/wildcard fallback, classification and discovery limits. |
| Large quest sync | Four exact native class hashes gate Architectury's splitter for only FTB quest sync; native codec/receiver retained, fragments carried by a vanilla bundle. |
| YSM/Epic Fight | Leave the nested custom YSM player-renderer pass to YSM; retain Epic's original callback for normal renderers. This is coexistence, not a complete custom-animation bridge. Upstream warning remains visible. |
| Dormant rune index | Only JEI-generated enchantment-book/anvil combinations consult Stones' native activation and `isAllowedOnBooks` flags. Rune items, Runestone upgrades, non-Stones matching, registry contents and gameplay rules are unchanged. Three exact native class hashes gate the book policy. A separately gated grindstone stream filter excludes only dormant reservations, retaining active runes and Amplify regardless of book eligibility. |
| Parallel config registration | Wrap the two private native AutoConfig maps with synchronized maps under an exact class checksum. Preserve all config/serializer/validation/lookup method bodies and null-key/value support. Fixes the observed register-then-lookup loss during parallel Better Combat setup; no config file is edited. |
| Component allocations | Exact Lyra class hash gates two native IdentityHashMap constructors from default to initial capacity zero. Empty tables have 8 rather than 64 slots and grow normally. No component, serialization or item policy is replaced. |

## Verification completed

- Gradle `check build` passes. Project inputs/resources and Gateway assets pass their required validators. Nine reviewed biomes and 853 pinned Gateway assets remain intact.
- **33 original-archive Forge sandbox runs and one separate discovery-index algorithm fixture pass.** Native bytecode checks cover frames, idempotence, preservation of original policies and applicable unsupported/disabled-input controls. The Lyra fixture constructs both original and transformed classes, tests 1,000-key growth plus equal-but-distinct keys, null, removal and clear. Other component/serialization methods are byte-identical.
- **5,000 native rune assignments and gesture matches pass**, plus 25 perturbed samples, global shape/ID uniqueness, original glyph preservation, packed-ID round trips and staged/direct growth parity. These are template tests, not human drawing approval. Native spell-to-rune allocation still depends on the active spell roster; saved-binding migration across different rosters is not certified.
- Full pack previously reached title, fresh-world registry/startup and login. MineColonies discovered 31,593 items. SigilCast compiled **2,512 enabled spells** (Common 683, Uncommon 343, Rare 541, Epic 401, Legendary 544). The Grimoire's separate census reports 132 schools and 2,511 enabled spells because its own filtering differs.
- The native 1,230,214-byte quest sync split into two packets, clearing the preceding invalid-player-data rejection in two attempts. Final rebuilt memory candidate is being retested before installation.

## Intermittent startup and memory investigation

One repeated 8 GiB launch exposed Better Combat registering a client config and immediately failing to find it. Native AutoConfig used shared plain HashMaps during parallel setup. Its guarded initializer now adds synchronized wrappers only; native config and serializer methods remain byte-identical. The original transformed initializer passes 80,000 concurrent publications/readbacks on each map, single compute factory, null, clear, frames, idempotence and unsupported-input tests. Full-pack repeated startup remains a separate acceptance gate.

The 6 GiB and 8 GiB disposable tests filled their heaps during JEI's native anvil recipe simulation. A live sample contained roughly 170,000 anvil recipe objects/946,000 item stacks; the later sample reached about 1.54 million stacks and 2.61 million identity maps. This demonstrates allocation/retention pressure during indexing, not by itself a persistent world leak.

Native Stones logging confirms 103 runes are activated before JEI indexes. Its unused reserved slots inherited broad item matching and a default maximum level of 20, so JEI expanded nonfunctional dormant reservations into large book/anvil combinations. Filtering dormant slots alone did not finish the index. Stones also explicitly returns false from native `isAllowedOnBooks`; JEI's generator had ignored that policy. The final owned guard consults both native flags only for JEI's generated book combinations. Native rune items, Runestone upgrades, attributes and application behavior remain unchanged; no registry entries or mods are removed. No eligibility boolean is cached. Its native JEI body/frame checks and projected native-getter helper checks pass; the latter deliberately avoids exercising Stones' gameplay constructor. Attempt 24 then reached the separate native grindstone generator and exhausted its 8 GiB heap. That generator also enumerated dormant reservations. A separate guard now filters only inactive native RuneEnchantment entries before the grindstone item cross product; active runes and Amplify retain their native grindstone recipes and level limits. Native-class bytecode restoration, frame checks, idempotence and projected getter tests pass for both generators. Attempt 25 at 10 GiB still retained about 3.73 million ItemStacks and 10,464,855 KiB post-GC heap while the native grindstone generator was running. It was stopped without acceptance. Attempt 26 adds construction-local sharing of equal detached grindstone display outputs: count, full serialized NBT/capabilities, native stack matching and bidirectional capability compatibility must agree, with a fresh serialization check rejecting mutated cached values. Native matching, simulation, recipe count, levels and input stacks remain intact. The cache is owned by the temporary native result list and clears when its stream is returned; no global or cross-reload stack cache is added. A probe exercises actual game-stack sharing/isolation and mutation fallback in the disposable client. Full-pack acceptance remains pending.

The owned Lyra change reduces each empty map's table from 64 to 8 references while retaining native map semantics. This is an allocation optimization, not a claim to repair every memory leak. ModernFix 5.26.2 and FerriteCore 6.0.1 remain installed. ModernFix reports reclaiming leaked render buffers. Its default leak repairs remain enabled.

A 12 GiB test subsequently failed native allocation during spawn preparation, before JEI. Its crash report recorded only 1,628 MiB physical memory and 513 MiB pagefile headroom, with a 19,415 MiB process commit. More heap therefore reduced native headroom rather than resolving stability. The current disposable retest uses **10 GiB**, `-XX:+UseStringDeduplication` and summary native-memory tracking. These are test-launcher settings; the actual CurseForge profile has not been edited. Whole-process/native usage exceeds Java heap usage. Compare post-GC world counts and memory across unload/reload before claiming a leak fix or a minimum recommended memory amount. Long-session multiplayer/retention acceptance remains separate.

## Remaining findings and handoff gate

- Player rendering, book/forge screens, save/reload and post-unload memory checks of the final rebuilt candidate are pending.
- **68 unique recipe parse failures** were observed; exact IDs/causes are in `evidence/realm19-pack-runtime/OBSERVED_RECIPE_WARNINGS.json`. Many reference missing optional integrations; others are upstream malformed/obsolete recipes. They are retained as findings, not hidden by disabling mods. No all-recipes/all-spells gameplay claim is made.
- Optional native-API review warnings, model/animation warnings and YSM's upstream incompatibility notice remain. Every spell, custom YSM animation and multiplayer scenario has not been tested.
- The actual-jar draft handoff must be refreshed to this exact accepted candidate, with all 365 archives, source, roster, hashes, installed receipt and measured test limitations. Earlier draft assets/snapshots remain historical until replacement is verified server-side. Do not label them the final candidate.

The raw diagnosis history is retained under `evidence/realm19-pack-runtime/DIAGNOSTIC_HISTORY.md`; the native fixture runner is `tools/check_pack_runtime_adapters.py`. No player saves, account credentials or user controls belong in the GitHub bundle.
