# Arcane Horizons — Complete Known Planning Inventory & Sync Protocol

**Recorded 2026-12-12.** This document captures additional *recoverable* design decisions, work-in-progress details, and other project references from discussions with the owner. It complements [FUTURE_PLANS.md](FUTURE_PLANS.md), [GATEWAY_HANDOFF_2026-12-12.md](GATEWAY_HANDOFF_2026-12-12.md), the root [ROADMAP.md](../../ROADMAP.md), [AGENTS.md](../../AGENTS.md), and existing dated testing evidence.

**Scope and honesty:** This is not a raw export of every private chat, nor proof that binaries/art/source were uploaded. Avoid inventing exact names, recipes, implementations or test outcomes. **The Git repository is the shared truth only for *committed* content.** Future chat ideas do not sync automatically; an explicit commit is required.

## A. Confirmed Equipment & Grimoires product directions

### Existing mod / integrations
- Forge **Minecraft 1.20.1**; shared product identity and native Iron API support as documented in existing repo configuration. Do not rewrite dependency versions based on this summary.
- An original magical equipment and Grimoire/Index/research system building on **Iron's Spells 'n Spellbooks**.
- Existing **Master Grimoire** and **Arcane Horizons Index** should become more powerful, polished and useful as long-term progression develops. Keep some Index discoveries secret in player-facing marketing/changelogs.
- Earlier working version reference **5.1.0** and usable **VT7** 3D book visual test: user wanted VT7 as the basis for main, making the book look like Iron's Spells' physical tome rather than a flat 2D model. Attention points: book poses in hand/inventory, reusing source textures, brightness, and inventory icon placement. **Historical wishes, not a claim that current 5.6.x branch lacks these features; inspect current sources and tests first.**
- Earlier shrine/repetitive ritual feedback: turn isolated repetition into meaningful discovery, structure encounters and recognizable gameplay loops.
- **Forgotten Chapel** concept pre-dates the Gateway test series and remains part of the world/progression goals: large library; multiple buildings; all-school loot; discoverable placement; combat rooms/spawners; trial-enhanced zombies, zombies, skeletons and sword-using skeletons.

### Equipment and upgrade direction
- Future original equipment categories: **armors, weapons, shields, tools, Elytra, horse armor, materials and sets**, each requiring proper models, recipes, balances and actual progression.
- **Master Staff** ritual upgrades with **socketable elemental gems** and school-distinct magical properties, pending final requirements.
- Earlier discussions considered **Upgrade Orbs** across schools; old desired behavior: per-school power stacking up to a bounded cap and resistance milestone, while non-school mana/protection bonuses follow different rules. A historical proposal specified **50% corresponding school resistance when the school upgrade reaches +100%**, and **up to +350% mana/protection** without the school-specific 50% reward. **Do not implement these historical figures blindly**—current orb balance/caps and native Iron systems in repo may supersede them. Confirm owner approval and tests before changing live formulas.
- Some historical spell requests (separate Iron-Spells-expansion track) included renamed **Necromatic Wrath → Army of Darkness**, expanded summoning, and named magic-school pinnacle spells. Preserve as context, not automatically approved Equipment & Grimoires scope.
- Preserve compatibility with optional magic schools/addons (historically Aqua and Wind ideas). Native registered school identities are the source of truth; do not assume every addon is installed.
- **Arcane Storage** and workshop are owner-approved active features in this repository per root roadmap. Historical desire: storage compatibility with both **Applied Energistics 2 (AE2)** and **Refined Storage (RS)**, appropriate inventory/accessibility/quality parity rather than mock interfaces. Current implementation/test status must be checked in the source.

## B. Gateway ritual and actual travel: non-negotiable acceptance
- **Integrated into this same Equipment & Grimoires mod**, not a standalone Gateway project.
- Nine-school circle, nine correctly placed runestone altars, intentional subtle color around rune item symbols, clean outer markings, legible dense and connected inner geometry, **central light opening**. Recover Test 10.5 runestone block look if later test art drifted.
- Keep no strange square-shaped interior voids, random white specks, disconnected star points or accidental line truncations.
- Circle art is an **in-game texture/asset requirement**, not fulfilled by a generated picture in chat.
- Gateway must activate *and teleport* to **Forgotten Realm**, be server-authoritative and survive server restarts, support safe arrival/return and validate conditions in real world.
- Forgotten Realm: **nine magical biomes**, their actual registry/terrain generation, a cohesive identity and meaningful structures, lore, resources, encounters, sanctuary trials, future bosses and magical exploration.
- **Nine Sanctuary Trials**, **Grand Convergence**, Eldritch Rune/Tower gate, forbidden knowledge, and full mastery progression are future feature threads, not guaranteed completed functions.
- The previously named nine magic schools: Fire, Ice, Lightning, Holy, Blood, Evocation, Ender, Nature, Eldritch. If live native registry/addons differ, record the exact mapping instead of inventing IDs.
- Official modpack and possible expansion dimensions remain longer-term; no release date promised.

## C. Visual/design references and historical artifacts

Archive the *provenance* of assets before relying on them. Known file titles from chat/library (not necessarily checked into GitHub):
- **Arcane-Horizons-Gateway-Test-12.3-Nine-Ornate-Ritual-Altars.jar**
- **Arcane-Horizons-Gateway-Test-12.4-Convergence-Heart.jar**
- **Arcane-Horizons-Gateway-Test-12.5-Portal-Ritual-Testing.jar**
- **Arcane-Horizons-Gateway-Test-12.6-Forgotten-Realm-Travel-Preview.jar**
- **Arcane-Horizons-Gateway-Test-12.7-Forgotten-Realm-Nine-Biomes-Glyph-Fix.jar**
- **Arcane-Horizons-Gateway-Test-12.8-Complete-Ritual-Circle-Forgotten-Realm.jar** (a chat-delivered artifact; confirm current accessibility, contents, mod metadata and build provenance independently)
- Images include **Gateway-Test-12.4-Center-Medallion-Preview.png**, **gateway_12_7_after_glyph_preview.png**, **Gateway-Test-12.8-Complete-Ritual-Circle-Preview.png**, and the owner screenshot showing a blank-square-like interior. These are visual evidence/reference, not a substitute for packed mod resources.

**Recovery checklist:** acquire actual files; compare archive hashes and internal assets; find/edit source and resource paths; reproduce compilation with project Gradle; build one candidate; verify mod ID and dimensions; launch and run the in-world portal/return tests. Never claim any of this has occurred until it has.

## D. Related owner projects — KEEP SEPARATE unless explicitly merged

The owner has many Arcane Horizons/Minecraft concepts. Record them to avoid losing ideas, **not** as a blanket instruction to merge their source or features into Equipment & Grimoires:

| Historical idea | Known purpose / state |
|---|---|
| **Industrial Butchery** | Mekanism × Butchery production chain (breeder → slaughter → bleeding → processing → cold storage → smoking/freezers); blood reuse, DNA modules and tool integration; future Alex's Mobs support. |
| **Trim Effects Upgrade** | Sculkrite/Warden and other armor trims; effects, compatibility, overlay fixes, and rare armor-tier support. |
| **Iron Spells Missing Books & Armor** | Spell schools/books/armor, pinnacle spells, upgrade orb rules and add-on compatibility; may overlap concepts but **is a different planned mod**. |
| **Iron Spells Storage** | AE2/RS-quality storage integration concept; distinguish from storage work now inside this repository. |
| **Food Integration** | Harmonize Farmer's Delight/Pam's/Croptopia/Butchery. |
| **Portal System / Dimension Aggregator** | Generic replaceable Nether/End portal/dimension modules, unlocks and portable return; historically placed on hold. **Different from the built-in Forgotten Realm Gateway.** |
| **Builder's Realm** | Safe/resettable resource dimension, stone-brick portal, guidance when mod removal leaves orphaned dimension; previously described as finished. |
| **Sky/Stone/Ocean Block Framework** | Optional world-type toggles. |
| **Lucky Block** | Large risk/reward events in 1.20.1. |
| **Echoes of the Ancients / Ancient Builders Lore** | Structure-driven environmental storytelling about the Ancient Builders. |
| **Rising of the Shield Hero** | Canon-inspired legendary weapons/Waves, many unlockable weapon types, multi-season/manga research, earlier 0.1.0 test goal. |
| **Anime Multiverse** | SAO/Bofuri/Slime dimensions and modular transport concepts. |
| **Lava-Water** | Cobblestone → deepslate variation idea. |
| **Mechanical Repair Station** | Arcane Horizons branding/rename and regression repair, separate from Equipment & Grimoires. |

These are **historical records**; status may have changed. Verify individual project Git repos/builds before work. Do not copy copyrighted third-party assets or invent rights.

## E. Shared ChatGPT ↔ VS Code/Codex workflow

1. On every new session, read repository **AGENTS.md**, **ROADMAP.md**, **docs/gateway/FUTURE_PLANS.md**, **docs/gateway/GATEWAY_HANDOFF_2026-12-12.md**, and **this inventory**.
2. For every new owner-approved idea, create/update a dated decision entry; keep *proposed vs approved vs active vs built vs tested vs released* separate.
3. For an actual implementation, identify source branch, commit SHA, changed files, exact build profile/dependency versions, test evidence and next open issues.
4. In VS Code: pull the latest upstream changes before editing and push commits/PRs after edits. In ChatGPT: fetch latest GitHub files before advising/committing. Resolve conflicts rather than force pushing.
5. **Never claim chat, GitHub and local code synchronize automatically.** The same file on two computers can diverge if one side does not pull/push.
6. Do not use generated preview art to assert that model textures were packaged. Store source images under version control only when properly exported, sized, permission-cleared, and intended as project assets.
7. Preserve earlier content, provenance, backups and explicit deferrals. Do not replace original user decisions with assumptions.
8. **Release gate:** no new public CurseForge upload or software license change without explicit owner approval.

## F. Known gaps (not silently filled)
- This document has not captured every old chat message, screenshot, design draft, exact geometry coordinate, source tree, recipe, biome registry, lore chapter or binary. Additional recoverable items should be added as located.
- The exact complete named list of Forgotten Realm biomes and detailed sanctuary mechanics is not available in the present record. Recover from earlier source/JARs, not guesses.
- Latest Gateway Java source and asset integration status in this repository must be checked before any claims of test readiness.
- Future decisions need explicit updates here: **there is no automatic cross-conversation GitHub commit service**.

## Updates
- **2026-12-12:** Added comprehensive known-plan inventory and collaboration rules, explicitly distinguishing product-scope Gateway from separate Minecraft mod ideas.

- **2026-12-12, Gateway 13 integration:** Owner selected safe Gateway travel and
  return before new world content. The recovered nine biome IDs, editable code,
  853 preserved resource hashes, test scope and next acceptance are now recorded
  in `BUILD_13_HANDOFF.md` and `BUILD_13_VERIFICATION.json` on the implementation
  branch. Earlier statements that only plans exist describe the prior main
  state; they do not supersede this dated integration record.

- **2026-12-12, full conversation follow-up:** Added
  [book/storage/ritual/compatibility decisions](CONVERSATION_DECISIONS_2026-12-12.md)
  from the recoverable owner messages, including both addon attunement paths,
  repeated qualifying books, eleven core rune offerings versus nine base
  schools, utility-buff rationale, separate reverse navigation, single-storage
  direction and the Done/Started/New integration queue requirement. Gateway 13
  was installed into the owner-selected regular SMP edit profile, not GPT edit;
  deployment evidence is separate from pending live acceptance.

- **2026-12-12, official-pack direction becomes active development:** Owner
  requested starting `new magic mod pack` as the intended end-goal experience:
  Minecraft 1.20.1, medieval/fantasy theme, Iron's Spells primary, compatible
  addons allowed, and room to evolve through playtesting. This supersedes the
  earlier implication that pack development must wait for every future mod
  system to be finished. The first 57-mod foundation, exact lock, player guide,
  installed receipt, current checks and future queue are in
  [modpack/new-magic](../../modpack/new-magic/README.md). It remains development;
  no public pack publication or blanket addon acceptance is implied.

- **2027-01-01–02:** Current owner decision supersedes prior live dimension travel as new development. See [Convergence and addon rune handoff](CONVERGENCE_HANDOFF_2027-01-01.md) and [recovered pinnacle/gear backlog](../equipment/PINNACLE_AND_EQUIPMENT_BACKLOG.md). Older entries remain history.

- **2027-01-01–02: Master knowledge index.** See [SEC / Arcane Horizons magic development master idea index](../MAGIC_IDEA_INDEX.md), including recovered historical armor, spells, trials, living library and book recall ideas, current ritual and rune audit, Overworld direction, and archived dimension concepts. This index supersedes older active-travel instructions while preserving their history.

- **Owner-confirmed SEC rebrand lineage:** School Equipment Complements (SEC) is the original name of Arcane Horizons: Equipment & Grimoires, not a separate mod. Preserve SEC's recovered 1.1.0–4.0.0 Alpha 5 records under [SEC pre-rebrand archive](https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/tree/5c7334d586d46a04b672509f18dabf864a64be08/docs/history/sec-pre-rebrand). Earlier wording about separate proposal tracks does not imply a separate SEC product.
