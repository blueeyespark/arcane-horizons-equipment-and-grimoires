# Forgotten Realm — Nine Distinct Sanctuary Foundations

**Status:** Implemented candidate source in `experimental`; native GameTests/CI in progress. Not installed in the owner's New Magic Mod Pack. These are the first nine playable *foundations* challenges, not full dungeons, bosses or a finished Grand Academy.

## Real native-magic progression loop

1. Explore each authored magical biome and locate a real nine-by-nine school sanctuary. Every genuine structure contains its matching Arcane Horizons runestone, pedestal, **four school-palette obelisks**, and a distinct interactable **focus two blocks east of the runestone**. Ordinary Gateway runes, unrelated school accents and invented addon schools do not count.
2. Charge the genuine school runestone with its original supported rune; complete the site's distinctive environmental focus puzzle using vanilla world interactions.
3. While that focus is active, **cast a successfully registered, enabled Iron's Spells spell of the same school** within the charged sanctuary. The server listens to the real native cast event, including compatible addon spells in existing native schools; it does not fabricate a cast or bypass the provider's study requirements. This earns a **five-minute proof for that exact altar and school**.
4. Sneak-interact with the charged runestone using an empty main hand and the proper school offering in the offhand. Successful validation spends one offering in Survival, consumes the proof, grants 30 XP, and saves one player-specific attunement plus internal exploration evidence. No addon spell, scroll or ink is granted, and repeating a trial cannot duplicate rewards.
5. Check all eight public school records via `/arcane_horizons academy trials`. The original Library Wing's flying manuscript normally speaks the public **Eight Foundations**; **only after completing all eight** does that same book reveal `The Ninth Seat` chapters and clues to the Forbidden Wastes.
6. The ninth Eldritch sanctuary only permits a real spell demonstration and offering after **all eight public records** are complete. Optional addon schools do not substitute for those records. Reading secret lore does not unlock Eldritch spells or native progression.

## Nine school-specific focus challenges

| Ancient school | Biome | Physical focus / real interaction | Offering after successful spell |
|---|---|---|---|
| Fire | Pyromancer Highlands | Kindle the **unlit campfire** using ordinary lighting mechanics. | Blaze Powder |
| Ice | Frozen Dominion | Fill the **empty cauldron with powdered snow**. | Packed Ice |
| Lightning | Storm Peaks | Activate the **conductor lever** and cast while it is switched on. | Copper Ingot |
| Holy | Radiant Lands | Light the **candle** beside the rune. | Glowstone Dust |
| Blood | Crimson Expanse | Supply actual **redstone power** to the rune's redstone wire. | Redstone |
| Evocation | Arcane Plains | Insert a book into the **chiseled bookshelf**, then cast. | Lapis Lazuli |
| Ender | Astral Frontier | Hit the **target block with a projectile** and cast during its brief powered state. | Ender Pearl |
| Nature | Verdant Wilds | Fill the **composter** through its vanilla interactions. | Moss Block |
| Eldritch — sealed ninth | Forbidden Wastes | Awaken the **sculk sensor** through a vibration and cast while it is actively listening. Requires all eight public attunements first. | Echo Shard |

Each focus is created **only in new sanctuary worldgen**; no retroactive replacement of existing player buildings or storage. The distinctive obelisk accent is checked server-side; the focus's real vanilla block state is checked at the same moment as a genuine native spell cast. Academy Hall lore books describe both of their associated focus puzzles; the sealed book teaches the ninth without offering shortcuts.

## New optional underground school archives

The nine sanctuaries now have a **first authored subterranean exploration annex**, not merely an outdoor 9×9 altar. In newly generated world terrain where the same **9×9 footprint** has sufficient depth and no groundwater, lava or existing block entities, the sanctuary adds a **9×9 enclosed, school-coloured crypt** beneath the forecourt, with an eight-step navigable descent, two decorated reading niches, subtle lighting and an accessible study chest. The original outdoor runestone, focus, four obelisks and surface ritual remain unchanged.

Every archive has its own **written in-world lore manuscript** and a very small school-appropriate vanilla resource cache. Fire contains *Embers Below*, Ice *Still Waters*, Lightning *Copper Conductors*, Holy *A Candle's Vigil*, Blood *Crimson Circuit*, Evocation *A Scholar's Shelf*, Ender *Between Distances*, Nature *A Living Compost*, and the Eldritch vault *The Sealed Vault*. There are three distinct chamber arrangements, **nine genuinely different school-specific relic exhibits**, and nine corresponding palette/loot/manuscript variants; these are a first exploratory foundation **not yet nine complete combat or boss dungeons**. Each vault also carries a limited amount of **vanilla-only practice equipment** when needed so the puzzle is possible on a remote expedition: Fire/Holy flint and steel, Ice powder-snow bucket, Blood redstone torches, Ender snowballs, or Nature seeds. A player still must actually know and cast the appropriate Iron spell, and the Ninth remains sealed until the original Eight are attuned.

The hidden Eldritch archive's lore may be found by an explorer but does not unlock any third-party spell or bypass the Eight Foundations. If excavation is unsafe because of fluids or an existing tile entity, the vault is **skipped cleanly** and the authentic surface sanctuary still spawns. No retroactive excavation occurs on previously saved worlds; no adjacent chunks or other mod items/recipes/configs are edited.

## Known scope limits and verification

- The authentic nine focuses are much more varied than the original single item-offering loop; **full authored school-specific boss fights, larger multi-room dungeons, advanced school puzzles, and story rewards are still not finished.**
- Exact head Forge CI, headless Gateway GameTests, New Magic's 234-JAR runtime, single-player client, dedicated server, graphics, and saved-world validation are separate acceptance gates. Portable build success is not proof of installed-pack compatibility.
- Run through all nine physical interactions in Survival: verify inactive/active transitions, correct school cast, uncharged or swapped rune rejection, authentic four-tipped sanctuary checks, time-limited proof, correct offering debit, no repeat XP, player-isolated records, respawn, portal return, and Eight Foundations requirement for Eldritch.
- Do not modify any of the **233 other mod JARs**, external configurations, or their research/crafting systems. Dynamic Grimoire addon discovery remains separate from manually authored sanctuaries.

**Current release state:** candidate source only. The installed Gateway17 JAR and the `main`/`release/stable` branches are not replaced.
