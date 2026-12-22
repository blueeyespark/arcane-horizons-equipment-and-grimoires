# New Magic: pack direction and component control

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
| Full385-jar magic/combat acceptance | Started | Representative casting, combat, new Tetra items, Grimoire absorption/page controls and reload. |
| Remaining combat/input/animation overlap | Started: individual feature audit | Choose per-feature ownership from actual conflicts; do not disable whole mods speculatively. |
| Mana/progression alignment | Existing systems; further pack balance new | Measure orb-equipped costs, ritual unlocks and retained absorbed spells. |
| Mob/world difficulty alignment | New | Review natural spawns, bosses and addon conversions individually; preserve existing/summoned entities. |
| Slice-of-life additions | Deferred by owner | Magic/combat baseline first. |
| Actual profile installation and refreshed GitHub jars | Pending play acceptance | Guarded installation, inventory/hash parity and verified binary handoff. |

Previous attempt45 reached a fresh world, finished JEI indexing, ran a user-driven world session, saved and exited0. Its453 world FPS samples had median33 (range0–76); this is evidence of playability problems, not a smoothness pass. It does not replace our remaining controlled feature checks. The actual `new magic mod pack` profile remains the383-jar Realm18 snapshot; the repaired385-jar candidate is isolated until acceptance. The existing remote handoff is older and must not be described as current.

December22 roster update: five owner-provided biome/tree/structure jars were added after attempt45. Every prior actual archive is unchanged. TerraBlender3.0.1.10 and the current Forge/GeckoLib satisfy their declared requirements; full world-generation acceptance is pending attempt47. Attempt46 was closed during loading to incorporate these additions, with no world open.
