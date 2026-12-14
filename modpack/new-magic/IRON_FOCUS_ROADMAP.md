# Iron-first pack: full inventory review and next work

Owner clarification, December 14: **focus on every Iron's Spells addon that fits
the medieval fantasy pack**. Other magic may be considered later. Do not confuse
standalone magic, an industrial/gun bridge, a library or a research lead with a
verified Iron content addon. Iron remains the central casting/progression API.

## Full inventory accounting

[ALL_IRON_ADDON_REVIEW.md](ALL_IRON_ADDON_REVIEW.md), its CSV and evidence JSON
account for every **301 saved source records** plus **12 current workspace
supplements**, using metadata from the six magic playtest profiles, Magic Test,
the two Clockwork edit profiles and Yay. These are source rows, **not 313 unique
mods or accepted integrations**. Aliases, old versions, original URLs, unmatched
research leads and outstanding gates are retained. A source/version match never
equates a newer release with the tested lock. The explicit reference order picks
one metadata record per mod ID; historical versions still need their own tests.

The report separates installed inputs, candidates needing original verification,
newer-runtime gates, required partners/libraries, recorded repairs, progression
design review, optional client/tooling, non-Iron support and out-of-theme content.
Unconfirmed leads are not counted as established Iron addons. This is complete
accounting of the saved list and inspected workspace, not a claim that every
addon on the internet has been found or tested.

## Current 0.5.0 selection

From the existing records, add these direct Iron addons:

| Addon | Exact version | Required next player checks |
|---|---|---|
| Eclipse Arcana | 1.2.0 | New schools, spell acquisition/effects and rune attunement |
| Order Quarter Spell | 1.0.4 | Temporal spells, time/echo cleanup, multiplayer and rune attunement |
| Universal Spell | 1.0.4 | Acquisition, utility spell behavior and balance |
| Hyper 'N Hiei's Shenanigans | 1.0.1 | Actual spellbook/casting behavior and balance |
| Pact Arcana | 1.0.0 | Pact benefits/constraints, persistence and balance |
| Ice and Fire: Spellbooks | 2.3.2 | Dragon spellbooks, summons/effects and rewards |

The sixth addon requires the original **Ice and Fire 2.1.13 beta 5** and
**Citadel 2.6.3**. Ice and Fire is a fantasy encounter/material provider, not an
additional spell-progression replacement. It also repairs the previously missed
undeclared dragon-item requirements in Draconic Spells 1.6. The new selection adds
eight archives to the 90-archive profile and retires one incompatible archive,
giving **97 active archives**. The retained core stays Minecraft 1.20.1 / Forge
47.4.10 / Iron 3.15.6 / IronsLib 1.0.2 / our exact Gateway 13 development jar.

## Corrections found by the deeper review

- **Draconic Spells 1.6:** its metadata did not require Ice and Fire, but tags
  reference dragon hearts. The incomplete set generated four tag errors that
  propagated into Iron's school-focus/lootable-focus tags. Adding the verified
  provider repairs the data graph without editing foreign jars/tags. See
  `DRACONIC_PARTNER_REPAIR.json` for the captured earlier failures and final check.
- **Frozen Dominion Spells 1.0.4:** an earlier inclusion was insufficiently
  checked. Its Frost Shackles animation methods reference two fields absent from
  Iron 3.15.6. Startup did not exercise those lazy methods. It is now held and
  moved into a checksum-preserved profile backup. No provider jar is patched,
  no player world is opened or rewritten, and its original remains available for
  a future supported runtime/restoration test. See the pre-retirement and final
  installed-symbol review receipts. Existing worlds with its content need a
  deliberate migration/restoration decision before claiming save acceptance.
- **Validation:** the smoke helper now rejects tag/registry-data and advancement
  failures in addition to recipe/fatal errors. Unknown missing-attribute entity
  diagnostics also fail. The only reviewed diagnostic exceptions are two
  non-living Cataclysm beam implementations, guarded by the exact original pair's
  hashes in `PROJECTILE_DIAGNOSTICS.json`. No generic missing-attribute exemption
  is used. Their actual effects and boss gameplay remain unaccepted.

The complete installed content-addon scan is
`INSTALLED_IRON_SYMBOL_REVIEW.json`; direct native symbols are separate from
runtime adapters, other-provider APIs, individual casts and graphical acceptance.

## Next batches, keeping all suitable Iron addons in view

1. **Finish acceptance of the current roster:** player client, real scroll/book
   acquisition, actual casts, school recognition, both rune-attunement paths,
   pact/time cleanup, boss rewards, long sessions and multiplayer. Wind issue #5
   remains explicitly deferred; addon presence does not close it.
2. **Screen remaining direct content candidates:** ADV's Spell Arts, Elemental
   Reactions, Apex Arcana, Interlace SpellWeaves, Spirit Mediumship and other
   exact candidates in the report. Some alter power scaling or visual direction;
   metadata clearance is not permission to skip those reviews. Elder Tales needs
   verified original provenance first. Known Frozen/Icy/Overlord/Illage repair
   gates remain distinct from this queue.
3. **Plan a tested newer Iron runtime lane:** Alshanex's Familiars, Apprentice's
   Codex, Artificer's Almanac, Chronomancy, Cursed School, Curse Spells, Core
   Accessories, Wizard Companion/Help, XzcNox, Ender Staves, Tempest, Magic from
   the East and other recorded versions require newer Iron/IronsLib. Do not
   silently replace current pins. Verify our shared source/adapters, native
   fixtures, all selected original dependencies and client/server behavior in an
   isolated candidate pack before migration. Review compatible older upstream
   releases separately if available; do not lower declared floors.
4. **Review partner bundles deliberately:** Aether/Twilight integrations,
   Occultism/Ashen Grimoire, Goety, Ars bridges, Galosphere/Deeper and Darker,
   Modular Golems and similar fantasy partners stay on the list. Add partner
   systems only for a coherent Iron-facing acquisition/reward route; other magic
   systems are later scope rather than today's priority.
5. **Preserve progression policy:** class/skill/rarity/learning overhauls, no-book
   casting, free concentration removal and cheap end-game recipe alternatives
   need design review. Do not bypass scroll absorption, ritual costs, rune gates
   or our end-game book just because an addon loads.

Gun-magazine casting, Create/industrial bridges and EMC economy are outside the
current theme. Voice/camera/HUD integrations remain optional. Keep the broader
March plan synchronized: Forgotten Realm terrain and structures first, original
equipment next, with rewarding mage/warrior/hybrid routes. No public release or
blanket gameplay certification is made here.
