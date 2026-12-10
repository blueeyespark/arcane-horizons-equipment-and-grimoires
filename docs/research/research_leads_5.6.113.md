# Rumors and research leads

Original #17 begins with authored clues uncovered by completed research contracts. Open Field Notes > MY MAP > LEADS, then REFRESH. The server checks only your own accepted, completed, currently supported contract records. Three shipped notes connect Grimoire Practice to field notes, New Spell Research to build planning, and Field Researcher to expedition contracts. Existing verified retained completions can qualify when you first open the board; old cast history is not reconstructed. No rewards need to be claimed to read a qualifying clue.

The board sends only discovered clues, supports ALL / UNREAD / PINNED and search, and shows each full note in a scrollable reader. PREV/NEXT choose a different clue; scroll inside the body to read long content at compact GUI scales. MARK READ and PIN/UNPIN update only personal organization. Up to eight of your thirty-two retained clues may be pinned. OPEN navigates to the suggested book section; it does not accept contracts, generate sites, reveal coordinates, grant items or bypass native research. Operator-created field sites remain required for existing field contracts.

Clues are author guidance, not proof that a hidden location was scanned or that a spell interaction works. Each discovered note freezes its original title, clue, source-contract reference, rule revision and destination. If current author rules disappear or change, the saved note remains readable as archived guidance, with OPEN disabled. A revised definition does not overwrite or regrant that ID. Ownership is player/world-based, so swapping or copying books does not reveal another player's clues. There are no automatic chat messages.

Discovery runs only on refresh using authoritative actor-owned contract rows; read/pin edits use an exact current lead revision and identifier. Invalid source contracts cannot reveal new notes, while existing independently saved leads remain readable and organizable. Unsupported lead data is preserved read-only. Bounds cover players, records, pins, text, catalogs, diagnostics and packets. Returning from a suggested section refreshes leads; opening either map child clears old pending map requests so returning fetches current map evidence.

Related repair: unsupported contract saves could retain some decoded owner records before a later invalid record stopped loading. Those partial rows are now withheld from all completion observers. The contract board receives an explicit unavailable flag, suppresses confirmed counts/actions, and keeps the original save. Trophies do not infer completion or change a selected title from unsupported evidence; an explicit clear remains possible when cosmetic storage itself is supported. This does not change contract schema or erase saved payment receipts.

Lead schema 1 is independent of contracts, cosmetics and other research data. Protocol 53 adds lead packets and the explicit unavailable contract-board flag; clients and server must match. Datapack authors can add up to 32 definitions under `data/<namespace>/arcane_horizons/leads/<id>.json`:

```json
{
  "title": "A note in the margins",
  "clue": "Review field notes for available operator-created research sites.",
  "requires_contract": "practice",
  "revision": 1,
  "destination": "field_notes"
}
```

Titles are 1-64 plain characters and clues 1-256. Contract references must exactly match the stored contract ID: built-ins use `practice`, `discoveries` and `fieldwork`; custom contracts use their full namespaced ID. Destinations are `contracts`, `field_notes` or `build_planning`. Unknown fields, unsafe text, malformed IDs and fractional/nonpositive revisions are rejected. Reload replaces the current catalog; invalid files get bounded diagnostics without hiding valid definitions. The loader processes at most 128 sorted files, retaining at most 32 valid rules. This slice does not provide automatic rumors from loot, villagers, biomes, mobs or hidden structures, nor a journal of verified world locations.

Verification (2026-10-24): the final build/reobfuscation and dedicated-server run passed **1035/1035 required GameTests**, including 54 new lead storage/parser/listener/packet/layout and contract-observation safety checks. The earlier integrated source passed 1033 tests; the final run includes explicit unavailable contract snapshots and navigation refresh repairs, and exited with Gradle success. Packaged version metadata, three shipped lead JSON files and new UI/storage/network/test classes were inspected. The harness retains its Specs/Icy/Echo exclusions. Dependency-ID audits passed for Yay Test Pack (231 supplied IDs, 167 mandatory declarations) and Magic Play Test (306 IDs, 393 declarations); these do not certify versions, mixins or gameplay.

Installed/hash-verified **5.6.113** in Magic Test, Yay Test Pack and Magic Play Test, one active jar per profile. SHA-256: `FE524AFD9399E25DDBB58C77BDECBB9D7CF69EC5421F6D0364A57A322C22E95F`. Prior jars remain at `disabled_previous_versions/arcane_horizons_equipment_and_grimoires-5.6.112-before-5.6.113.jar.disabled`. No player saves or unrelated mods were modified. Restart clients; update remote servers separately to the matching protocol-53 build. Progress is 17/25 started, eight unstarted, none feature-complete. #26 storage/workstations remain queued. Full-pack GUI/gameplay acceptance remains pending.

Manual acceptance in both full packs: accept and complete Grimoire Practice, open LEADS and REFRESH, read the unlocked clue, pin it, then use OPEN. Confirm another player sees no private note and incomplete/paused contracts reveal nothing. Return from My Places or a lead destination and check that the map/lead list refreshes. Save/restart, review read/pinned state, and change/remove a test lead definition through a disposable datapack to verify archived retention and disabled navigation. Test compact scrolling, search, all filters, stale edits and copied books. Do not corrupt live saves; unsupported-data cases use isolated regression fixtures.
