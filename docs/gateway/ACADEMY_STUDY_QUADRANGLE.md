# Academy Study Quadrangle — finite, persistent campus core

**Status:** experimental source implementation, not installed or production accepted. Extends rather than replaces the Gateway 17 arrival, original central ritual ring and four shared Gateway rooms.

## Four public study rooms

| Hall | Quadrant | Schools | Biome leads |
|---|---|---|---|
| Opposites | NW | Fire and Ice | Pyromancer Highlands, Frozen Dominion |
| Radiance | NE | Lightning and Holy | Storm Peaks, Radiant Lands |
| Invocation | SW | Blood and Evocation | Crimson Expanse, Arcane Plains |
| Paths | SE | Ender and Nature | Astral Frontier, Verdant Wilds |

On a **new saved academy only**, four small rooms are placed at relative +/-8, +/-8 within the already preflighted 39x39 Gateway Ward. Each has a connected public walk, real Arcane Horizons runestones, roof and light, lectern/bookshelf, and a chest with a unique written guide book. They are functional classrooms, **not** full dungeon sanctuaries. The ancient curriculum keeps Eldritch as the hidden ninth; addons are discoverable through the Grimoire but do not receive fake empty rooms.

## Three new specialist Academy wings

The earlier **Grand Library** is now complemented by **three architecturally distinct 9×9 specialist wings** at the same permanent shared Ward anchor. All three occupy the original Gateway room quadrants inside the full 39×39 cleared court, without the rejected infinite sector grid or a separate dimension per player.

| Wing | Quadrant | Theme / legitimate use | Authored field manuscript |
|---|---|---|---|
| Observatory | Northeast (+15,−15) | Light-blue glass observatory roof, astrological amethyst and lightning rod, cartography and lectern stations | *Observatory Field Ledger*: Lightning and Ender research |
| Herbarium | Southwest (−15,+15) | Green skylight, safe edge planting beds, composting and botanical study | *Herbarium Ledger*: Nature, Ice and Holy study |
| Artificer's Workshop | Southeast (+15,+15) | Orange skylight, smithing, brewing and crafting benches | *Artificer's Ledger*: Fire, Holy and Blood experiments |

Each has a manuscript chest and readable original lore; companion items are ordinary vanilla examples and cannot substitute for real Iron-native research. Each specialist wing also has its own persistent **non-lootable flying enchanted manuscript**, whose authored field-ledger pages can be read by right-clicking; the three books join the four Foundation hall manuscripts and the original public Library book for **eight** decorative animated volumes. These displays never transfer loot or real player Grimoire items. The fourth Northwest quadrant remains the **expanded Living Grand Library**; eight schools occupy the four internal shared study pavilions. The original physical Gateway veil is preserved inside every wing. **Critically, the original arrival feet in all four rooms must remain unobstructed**: the Herbarium beds were moved away from the center expressly to protect multiplayer arrival.

The implementation is source code in `experimental`, with dedicated headless Gateway GameTests for all 4 safe feet locations, roof/glass palette, door clearance, real shared veils, authored manuscripts and player modifications staying intact on return. This is a **bounded central Academy campus**, not yet a complete expansive school complex or unique school dungeon network.

## Save and compatibility guarantees

The room builder runs only when GatewayArrival creates a first permanent anchor. Existing saves with anchors never regenerate, replace a player chest, or alter terrain to force new rooms. Each classroom lies outside the central ritual circle and other Gateway chambers. All assets and save changes belong to Arcane Horizons; the other 233 New Magic mod JARs and their configs remain untouched.

## New real-magic progression loop

Gateway -> read school-pair field guide -> explore the appropriate unique biome and charge its authentic sanctuary rune -> cast a real enabled spell of the matching native Iron school near that charged altar -> within five minutes present the matching school-specific vanilla offhand material -> earn one permanent player attunement and 30 XP. Native cast proof is bound to that exact altar and school; repeating the reward is not permitted. The internal Research Ledger records successful attunement as evidence, not a bypass of any third-party unlock. Academy trials command lists the eight public completions and only discloses the ninth once earned.

## Still to build before the owner-ready gameplay test

This is NOT the complete flagship Grand Academy. Remaining content includes a larger authored campus beyond the four specialist wings and study quadrangle, nine substantial unique sanctuary puzzles or encounters, the meaningful sealed-ninth storyline, distinct magical terrain/noise beyond ordinary Overworld defaults, authored addon-school experiences with polished symbols, and balanced native spell/ink/scroll rewards. Keep automated compile/native regression checks throughout development, but defer the owner's full-world playtest and replacing the installed Gateway 17 JAR until feature content and 234-JAR pack integration are ready.
