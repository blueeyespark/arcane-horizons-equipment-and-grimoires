# Reference addon build and native rule handoff

December 14, 2026. Installed pack **0.6.0-reference-addons**, Minecraft 1.20.1,
Forge 47.4.10, Iron 3.15.6, IronsLib 1.0.2. Arcane Horizons is now the shared
**5.1.0-gateway.14-dev** build. No public release or PR merge is performed.

The owner requested all matching Iron addons from the Clockwork edits through
Yay Test, keeping spells, schools, books and magical content within a medieval
theme. Guns and advanced industrial bridges are excluded. Cataclysm's fantasy
content stays; an optional native equipment rule disables its four configured
advanced player weapons. Both settings are available without editing provider
jars/configs. This supersedes the temporary scripting prototype, which is not
installed or exported.

The actual scan inspected 2,701 active jars in all 13 reference profiles,
including embedded archives and data-only integrations. It found 213 distinct
Iron-reference hashes, not 213 approved content addons. The original catalog
contains 196 review rows and 175 collected published archives, including support
and excluded roles. The saved research matrix accounts for all 301 source rows
plus 13 workspace supplements. These counts describe different evidence sets.

The installed roster has **115 archives and 33 Iron content addons**. Relative
to 0.5.0, it adds 18 original archives (14 Iron content addons, one magic-material
addon and three libraries) and replaces our own Gateway 13 with Gateway 14.
Every retained third-party archive is unchanged. Gateway 13 is backed up at the
path in `INSTALLATION.json`. Original-addon files are not patched or bundled into
our mod. The Majo 1.2.0 malformed sword item/tag reference is corrected by our
own resource override and explicit optional load order; upstream data stays intact.

The equipment rule defaults off in the standalone mod and on for this pack's
new worlds through our own defaultconfig. Existing worlds use the operator
commands or their own server config. See `MEDIEVAL_EQUIPMENT_RULE.md`. Network
protocol 102 requires the new owner jar on both clients and servers. Other
workspace profiles remain references and are not updated by this installation.

Validation: **185 tests** (one native on/off integration test, 127 existing modern
checks, 46 historical checks, 11 Gateway checks), dependency/resource validation,
304 declared version checks, and zero direct Iron findings across all 33 content
addon originals. Production Forge ran the exact 104 server/common archives,
resolved all four Cataclysm equipment IDs, toggled off/on, generated Overworld
and a loaded Forgotten Realm chunk, saved and exited 0. No recipe, tag, registry
or advancement errors remained. Exact receipts/hashes are in `VERIFICATION.json`.

The local `.mrpack` contains official third-party download references plus our
owner jar, default configuration and player instructions. It is not a CurseForge
import ZIP or a published release. Installed and export hashes were checked.

## Held and next work

- `REFERENCE_ADDON_BUILD_PLAN.md` retains every original/reference row with its
  done, started, new, excluded or held gate. Newer-Iron requirements are not met
  by silently upgrading this runtime. Partner magic/combat systems require their
  own complete bundle and survival progression review.
- Elemental Synergies 1.0.4 requires undeclared FamiliarsLib and TravelOptics
  attributes. Covenant of the Seven 1.0.3 has four missing addon-orb ingredients.
  Interlace 0.3.7 has undeclared Goety/Iron Restrictions data dependencies.
  Their failed candidate evidence is retained in `REFERENCE_COMPOSITION_GATES.json`.
- Frozen Dominion, ADV Spell Arts and other native/API gaps remain held. No
  historical foreign-archive patch is restored to bypass a gate.
- Wind ritual mapping remains future work in GitHub issue #5. Addon installation
  does not establish rune attunement. Preserve the base/third-ring ritual design
  and scroll learning; do not auto-unlock the spell catalog.
- Test client creative/JEI refresh, actual casts and summons, school/rune routes,
  multiplayer, survival balance, performance and saved-world migration next.
- The broader March roadmap remains Forgotten Realm terrain/structures first,
  then original gear, with safe Gateway travel and return preserved. Earlier
  book/storage/ritual decisions stay in the shared plans and parent PR #7.
