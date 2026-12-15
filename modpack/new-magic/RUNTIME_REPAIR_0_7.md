# Expanded runtime repair — 0.7.0

The owner approved upgrading New Magic Mod Pack while keeping the expanded
addon roster. Minecraft stays on 1.20.1. This is a development pack, not a public
release. Other reference profiles and the shared default/Yay dependency pins
remain unchanged.

## Runtime and original inputs

- Forge 47.4.28, Iron's Spells 3.16.4, IronsLib 2.4.0.
- Patchouli 85 and Hazen's watered-down edition 1.1.2 satisfy the additional
  Soul Mysticism and Recolor requirements.
- Lodestone, LDLib, Photon, Vampirism, Occultism, SmartBrainLib and Modonomicon
  supply missing required libraries and partners.
- The owner's 205-archive input snapshot becomes 212 archives: five replaced
  versions and seven additional dependencies. All content addon identities are
  retained; retained filenames preserve their original bytes.
- All third-party inputs use checksum-verified published originals. The lock
  records exact URLs and hashes. No foreign jar or normal provider config is
  patched. The guarded installer backs up retired versions and launcher metadata.

## Repairs inside the shared Arcane Horizons source

Gateway 15 adds exact, guarded optional-provider adapters:

- Star Guardian armor penetration composes with Apothic Attributes.
- Iron Spell Soul mana cost composes with Star Guardian's casting hook.
- Origin and Finality scroll rarity composes with Fortune Spells; original
  special-rarity policies remain in their handlers and fallback calls compose.
- Bookbinder's Almanac's subtype interpreters bridge to the installed JEI API.
- Spirit Mediumship selects Cataclysm's available renderer implementation.
- Osmium's attribute curios retain their original attribute amounts and use the
  Curios slot UUID so separate equipped slots have distinct modifiers.
- Iron Restrictions manuscript IDs preserve addon school namespaces, allowing
  identically named schools from different addons. Its recipe rebuild reads an
  unfiltered snapshot so the reversible medieval rule can restore hidden recipes.
  Unrelated duplicate recipe IDs still fail instead of being silently discarded.

Unsupported transform shapes are left untouched and logged. The test tooling
checks exact original inputs, bytecode frames, idempotence and negative controls.
Actual client loading is a separate acceptance gate.

## Evidence and pending work

See `VERIFICATION.json` for the exact built-source hash, artifact hash, native
test results and client acceptance scope; see `INSTALLATION.json` for delivery.
The prior 0.6 receipts and lock are preserved under `history/0.6.0-reference-addons`.
The 13-reference-pack scan and its Done/Started/New research tables remain dated
research snapshots, not proof that every newly added spell or rune is accepted.

The original 40 loading failures were dependency/version errors. Raw static
analysis also reports ambiguous nested Curios/LDLib alternatives; Forge's actual
JarSelector chooses the matching top-level versions. Those alternatives are not
40 remaining runtime loading errors.

Thaumic Skyfall's Iron integration 2.0.3 emits one nonfatal resource-pack metadata
warning. Keep its official jar intact and use Forge's Proceed to main menu button.
Gameplay casts, entity rendering, balance, saved-world migration, multiplayer and
complete world-generation coverage still need playtesting. Installation alone
does not imply all compatibility or Grimoire rune routes are finished.

The expanded catalogue causes multi-minute Iron JEI recipe registration on world
entry. Thread inspection showed active Arcane Anvil recipe enumeration, rather
than a loading-dependency failure. Preserve this as a performance follow-up.
