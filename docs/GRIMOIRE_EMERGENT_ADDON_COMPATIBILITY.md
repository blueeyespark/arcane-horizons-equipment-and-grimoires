# Master Grimoire — emergent addon compatibility acceptance

**Owner evidence, December 15/16:** Two actual Forge 1.20.1 screenshots show the Master Grimoire displaying **Lightning / Dark Lightning**, tier **15 of 15**, and an addon **Finality / Finality Bolt**, tier **14 of 18**. The UI displays a real equipped spell, namespace-aware school tabs, discovered inscription and native-research gate. Treat these as **observed compatibility**, not proof that every mod is supported.

## Cross-addon rule

This is intentionally **one dynamically registered Master Grimoire**, not a hard-coded list of nine schools or a static maximum spell tier of 10.

- Discover school IDs through Iron's native school/spell registry, and only mark supported abilities when their actual provider is available; SchoolFeatureRegistry.discovered() is not a promise every school has custom runestone/chalk art.
- Per-spell max level, live level rarity, mana, cooldown, visible name and availability must come from the spell's actual provider. Preserve legal level 15 and 18 spells; never clamp them to a made-up modwide cap.
- Native learning/Spell Codex restrictions must be upheld on the **server**, not only displayed as red text in the UI. The owner observed **Complete native research first** for Finality; don't make Insight a bypass.
- Maintain scroll and spellbook absorption, recorded provenance, discovered/learned distinction and saved NBT for optional addons, including missing addon/provider later.
- Keep extra rarity ink real. Beyond Legendary advertises optional registered beyond_legendary:mythic_ink, beyond_legendary:ancient_ink, beyond_legendary:divine_ink. **Never charge Common Ink as a fallback for an extended or unrecognized rarity.** Look up the actual registry item, fail closed when absent, and test each configured tier. Current config uses five native tier multipliers; a separate future extended balancing table is still required.
- Rarity and level are separate concepts: *Legendary* shown with level 18 does not prove the spell uses *Divine* rarity.
- Don't rely on spell-name string matching for new schools; use namespaced IDs. An addon may introduce an entirely new school or just spells inside a base school.
- Worldgen/Chalk/Academy addon support should be capability-based rather than automatically generating empty rooms for every installed magic mod.

## Release checks

1. New vanilla/Iron-only profile: core eight public schools + forbidden Eldritch; no missing optional classes.
2. Current 234-JAR New Magic: record all registered schools and enabled spells, actual spell max, displayed rarity, candidates for scroll/ink, and exclusion/blacklist policy.
3. Reproduce **Dark Lightning 15/15** and **Finality Bolt 14/18** screen states, real cast/use and survival research upgrade without any unintended currency or ink bypass.
4. Test extra inks with Beyond Legendary present and absent, and when Mythic/Ancient/Divine tiers are disabled in its config. No fallback to Common Ink, no ghost item ID, no absent-mod classloading error.
5. Confirm old book items, enchantments, progression, and research persist after relog and after removing an *optional* provider (no destructive NBT stripping).
6. Test both single player and dedicated multiplayer. A screenshot only demonstrates the current client view.

**Status:** source-level optional ink guard added on PR #22; runtime validation of Beyond Legendary tier injection and the 234-JAR roster remains required before release.
