# Forge 1.20.1 play-test expansion

Goal: cover the Forge/Iron's Spellbooks combinations used by useful spell, school, orb, book and equipment addons. A successful dependency-range check is a candidate for testing, not a runtime compatibility claim.

## First six profiles

| Profile | Forge | Iron's Spellbooks | Role |
| --- | --- | --- | --- |
| Magic Play Test | 47.4.10 | 3.16.3 | Main current-content baseline; retains addons requiring exactly this Forge build. |
| Magic Play Test 2 | 47.4.28 | 3.16.3 | Newer Forge comparison; select matching addon releases. |
| Magic Play Test 3 | 47.4.0 | 3.15.6 | Earlier modern API and matching addons. |
| Magic Play Test 4 | 47.4.0 | 3.15.0 | Current Arcane Horizons minimum Iron API. |
| Magic Play Test 5 | 47.4.0 | 3.4.0.11 | Historical API development target; full Arcane Horizons support pending. |
| Magic Play Test 6 | 47.2.20 | 3.4.0 | Historical API development target; only the shared container backend has passed its isolated tests. |

These are proposed assignments. This work does not change launcher settings or populate empty profiles. The previous read-only inventory found profiles 2-6 empty and configured for Forge 47.4.28.

## When to add more packs

- Add an exact-build profile when an addon requires a Forge version that existing profiles cannot use.
- Add a historical Iron profile when an addon supplies useful content unavailable in the currently tested Iron family.
- Use a separate isolated pack when two desirable addons conflict. The objective is compatibility with each valid combination; conflicting native requirements cannot be fixed by claiming they work together.
- Keep a minimal core pack and a content stress pack for each supported API family. A failure in the large pack must be reproducible in the smallest relevant combination.
- Test intermediate Forge builds at a discovered dependency or API boundary. Passing the endpoints does not certify every intermediate build.

The eventual coverage goal is every Forge 1.20.1 release on which a selected native Iron/addon combination is valid. Start with the six profiles above, then run an automated per-build sweep of valid combinations. Maintain each result separately as untested, dependency-ineligible, startup-failed, server-verified, or client/multiplayer-verified. An ineligible combination is not a supported combination; no third-party minimum should be relaxed just to fill a matrix cell. Separate launcher packs are useful for reproducible gameplay tests, while an isolated test directory per Forge build can provide the wider automated sweep without hundreds of manually maintained packs.

Forge 47.4.23 is a useful additional comparison because the existing test runner already has an expanded fixture for it. Add 47.3.x or 47.1.x packs after identifying an Iron release and useful addon set that permits that target. Do not select an arbitrary old Forge with a newer Iron jar whose native requirements exclude it.

## Acceptance for each pack

1. Record exact Minecraft, Forge, Java, Iron, library and addon versions plus jar hashes.
2. Check required and present optional dependencies, duplicate IDs and native version ranges without modifying third-party metadata.
3. Require completed server tests, not just a successful Gradle exit. Test native spell discovery, schools, source absorption, exact spell levels, loadout materialization, mastery persistence, orb discovery and non-mutating shop inspection.
4. Check the client: Archive/Progress/Index navigation, tooltips, rendering, storage, workspaces and lectern interaction.
5. Cast actual addon spells and check effects, mana, cooldowns and mastery. Registry tests alone do not establish gameplay compatibility.
6. Check two-player ownership, permissions, save/reload and item preservation before calling a pack fully verified.

## Existing evidence and limits

The installed-content scan identified 156 top-level Iron-dependent candidates, including libraries and integrations. Their declared Forge/Iron ranges admit all 156 at Forge 47.4.10 / Iron 3.16.3 and 155 at Forge 47.4.28 / Iron 3.16.3. These numbers exclude other dependencies and runtime conflicts. Artus Arcana 0.6.0 declares exactly Forge 47.4.10.

The historical Iron 3.4 container probe is deliberately separate from the full mod. Other native orb and equipment APIs still require adaptation; do not lower the full mod's Iron minimum on the strength of that probe.

References: local CONTENT_FORGE_COHORTS.json/CSV and PACK_MATRIX.json under build/multi-pack-195; [official Forge 1.20.1 releases](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html).
