# School Feature Parity & Addon Compatibility Policy

**Owner-approved design rule (2026-12-14):** When Arcane Horizons introduces a generic feature for one school of magic, it must offer an equivalent feature for **every applicable school**, including supported addon schools. Do not build a Fire-only system, rune block, glyph, chalk style, research pathway, recipe family, tool, armor infusion or ritual mechanic and quietly forget Ice, Nature, Wind or the others.

This is a **product-wide compatibility policy** for the one Arcane Horizons mod (`school_equipment_complements`) and its shared Java/resources. It applies to every contributor, coding agent, feature branch, pull request and release. It is distinct from the VS Code-maintained modpack curation/bug-fix branch.

## Scope

1. **Core school baseline:** Fire, Ice, Lightning, Holy, Evocation, Ender, Blood, Nature and Eldritch. These nine Gateway-school identities are already represented by legacy runestones. Preserve existing asset IDs, ritual circle artwork, charged blocks and save compatibility.
2. **Supported addon schools:** Any additional Iron's Spells school **actually registered in the chosen runtime** and confirmed supported by Arcane Horizons. Examples may include Wind and other addon-provided schools. Discover identifiers from the runtime registry or reviewed addon metadata; never assume the number or names of schools from a modpack archive count.
3. **Future school additions:** School-agnostic systems must be capable of adding schools without redesigning the feature. Prefer resource-location IDs, data definitions, registries and provider-owned icons to brittle hardcoded arrays, ordinal indexes or exact namespaces. Keep legacy nine-school IDs stable where already serialized.
4. **Purely special content:** Named boss rewards, unique school quests, intentionally school-specific abilities and lore can be exclusive. They are not excuses to leave out generic school support.

## Canonical implementation example: the Grimoire's per-school pages

**Use the book's existing school-page architecture as the pattern for the whole mod.** We already have a concrete example in shared source:

- `GrimoireData.page(book, school)` stores a separate page under the full `ResourceLocation` school ID rather than a numeric school slot; this preserves distinct school progress and avoids collisions between addon namespaces.
- `GrimoireData.schools(book)` enumerates the pages available to a player and checks accessibility. The page list comes from data, rather than an exclusively hand-maintained Fire/Ice list.
- `CompactGrimoireIndexScreen` paginates the available school identities, and `CompactSpellArchiveScreen` switches the selected school, shows its own learned/discovered spells and resolves the school's display name through Iron's `SchoolRegistry`. A school is not supposed to lose access to the archive simply because another school has more spells.
- `CompactIndex182GameTests.schoolPagesStayInsideBookAndClearFooter` includes a pagination regression check that verifies school entries remain reachable across pages. This demonstrates **coverage testing**, not proof that every addon school has been accepted in multiplayer.

**Apply that same data-driven per-school template to all general school-related feature families:**
1. Define one common feature schema and shared behavior.
2. Resolve each applicable school by stable namespaced ID, not array position.
3. Generate or register a complete matching per-school experience: rune block, glyph, chalk marking, appropriate effect, materials/recipe where needed, label, icon, research and progression hook.
4. Present and navigate every supported school consistently, as the book does with separate pages. Missing assets or unsupported mechanics get an explicit status/fallback, never silently disappear.
5. Test paging/discovery/registration coverage, save/reload and gameplay separately. When another compatible addon adds a school, the same pipeline must make it visible without rewriting the shared feature logic.

**Important nuance:** The Grimoire's pages are an *architectural precedent*, not a guarantee that every addon's content already works everywhere. A school's page is created/visible according to actual saved data and attunement/access rules. The whole mod should reuse this design philosophy while independently verifying each added feature.

## The rule: feature families ship together

Whenever a **school-based feature family** is added or modified, the PR must identify its applicable school set and deliver each applicable school's corresponding implementation in that **same change**. Examples:

| Feature family | Parity requirements |
|---|---|
| Runestone blocks | Registration, item, model, texture, charged states, correct rune/catalyst attunement and names for each applicable school |
| Chalk floor glyphs | A recognizable symbol, color, placement/erasing, persistence and ritual validation for every applicable school; line drawing remains school-independent |
| Ritual circles | Recipes, ingredient/energy validation, optional participant roles, feedback and data-defined school requirements; no arbitrary nine-school lock unless genuinely part of that ritual |
| School materials & crafting | Catalyst/gem/reagent, acquisition path, progression and recipes or an explicit, justified mechanic-appropriate alternative |
| Equipment, armor, staffs | School affinities, sockets, bonuses, tooltips and balance rules per applicable school; shared items may expose variants dynamically |
| Grimoire, research & guides | Discovery/translation, progression, search/filter, descriptions and read-only fallback for applicable schools |
| World structures & encounters | School representations and discoverable features across the applicable biome/structure system, with documented exceptions for geographically or narratively exclusive content |

**Parity means equivalent access, identity, and quality**, not identical mechanics or numbers. Fire might damage while Holy heals; both must have complete gameplay paths and comparable care. No copied placeholder art may be advertised as a polished unique rune.

## Addons: discover, adapt and degrade gracefully

- Recognize optional Iron's Spells addon schools by their **namespaced IDs** at runtime; when appropriate, use a documented data-driven school definition containing symbol texture, display name, color, rune/catalyst link, ritual affordances and equipment affinity.
- If the addon supplies an official usable school icon, integrate it by reference with correct permissions and no embedded redistribution. Otherwise provide an Arcane Horizons-owned readable fallback, visibly provisional until a school-specific design is approved.
- Optional addon removal must never prevent loading a world or register missing-block/item references, invalid recipes or silently consume resources. Validate absent/present cases.
- Distinguish **registered**, **rendered**, **craftable**, **attunable**, **ritual-enabled**, **tested**, and **released** states. A school appearing in the modpack's census is NOT proof of rune recipes, chalk behavior or runtime casting compatibility.
- Avoid patching external addon jars, copying external copyrighted assets, depending on a single modpack profile or requiring otherwise optional addons.
- If a newly added addon school has no usable rune item or ritual catalyst, expose a safe selectable school identity first, then develop an Arcane Horizons-owned compatible catalyst/recipe with full testing. Do not invent an item ID or consume a missing item.

## Existing nine-school Gateway contract

- The approved nine runestone blocks and their existing symbol artwork are the baseline. Retain their exact resource locations and historical world compatibility.
- Extensions must not silently change the Gateway's fixed nine-school **story/progression ritual** into a 25-school ritual. A ritual intentionally depicting the original Nine is an allowed **explicit lore-specific exception**.
- **Generic new mechanics** (chalk writing, additional runestone families, equipment affinity, enchanting/research screens, new universal ritual systems) are not allowed to remain nine-only once addon school compatibility is claimed. Build a safe registry/data-driven path rather than mass-generating broken blocks.
- Do not retroactively claim existing prototypes support all installed schools: chalk V1 currently supports nine and its existing small formations are intentionally limited. Addon coverage is active development work, not completed acceptance.

## Pull request acceptance checklist

For every school-related feature, document and review:

- [ ] **Feature family & scope:** which school-agnostic mechanic was added? Why is it general vs a special lore feature?
- [ ] **Coverage matrix:** list all applicable registered schools in the tested environment; for each, identify asset registration, icon/model/texture, behavior, crafting/acquisition, tooltip and appropriate ritual/progression hookup.
- [ ] **Optional addon handling:** confirm absent-addon load; include reviewed addon IDs and exact required version where relevant.
- [ ] **School-by-school tests:** verify references/registrations/resources and, for gameplay, dedicated-server + client interaction, save/reload and multiplayer where appropriate. Show missing/unsupported status explicitly.
- [ ] **Art quality:** use real school glyph identity and color, not one reused anonymous emblem with arbitrary tint; include visual comparison against the approved runes.
- [ ] **Save safety:** maintain legacy registry IDs and serialized data. Validate both new and existing worlds.
- [ ] **Exceptions:** every intentionally absent school must have a written rationale and a player-facing fallback, or remain explicitly **unsupported/blocked**, never silently missing.
- [ ] **Status honesty:** say separately what is implemented, compiled, tested in-game and published. CI passing alone does not prove visual or full-pack compatibility.

A PR is **not feature-complete** for a generic school-based feature until its documented supported set has parity, including resources and behaviors. If parity can't be delivered, split the implementation behind a clearly labeled experimental feature flag or keep the PR a draft; don't silently merge a misleadingly universal feature.

## Suggested engineering validation

- Keep a **single source-of-truth school integration registry** for accepted IDs and optional providers. Avoid divergent Fire/Ice lists duplicated among UI, recipes, runestones, quests and chalk.
- Add static coverage checks for shipped models, textures, translation keys, recipes/loot and block/item IDs; fail checks on missing required resources. Static checks should examine the supported-school coverage manifest and compare it to actual registered schools.
- Add runtime smoke tests that enumerate the registry, verify integration resolution for every recognized school, exercise representative rituals and compare no-addon vs addon-enabled behavior.
- Track known gaps and acceptance evidence per school and per feature. CI checks are a gate, not a substitute for human visual and survival playtests.

## Current development context (not a promise of compatibility)

The separate New Magic Mod Pack development inventory on 2026-12-14 reports **97 active mod archives**, with a dedicated-server census of **25 registered schools and 445 enabled spells**, on Minecraft 1.20.1 / Forge 47.4.10 / Iron's Spells 3.15.6. This inventory can inform testing but is not a verified list of every school-specific asset, provider source or implemented Arcane Horizons integration. Do not use these counts to hardcode school ranges. Check the latest lock and registry each time.

**Ownership:** The owner determines exceptions and release acceptance. VS Code may maintain pack selection and third-party compatibility investigation, but changes to Arcane Horizons' school feature families belong in this project's shared source. This policy applies irrespective of which developer or agent authors the change.
