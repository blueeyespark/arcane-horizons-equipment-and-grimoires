# Relic Appraisal: first playable slice (5.6.90)

Roadmap #9 begins inside **Build Planning > INSPECT an item > APPRAISE**. This replaces the DETAILS label, retaining its target ID, durability, enchantments and planning limits. NEXT VARIANT chooses among the base example and distinct owned item-tag variants; the owned variant is read from a server-side copy of inventory/functional equipment.

## Evidence shown

- A current **one-item** exchange-return or salvage estimate using the existing transaction quote rules. A sixteen-item result is not sixteen full transaction refunds. Base examples withhold estimates rather than pretending the player owns a returnable item.
- Receipt interpretation: canonical stackable receipts retain per-item return value but not original order/source identity; legacy/nonstackable data is described as local evidence, not a complete acquisition chain. No receipt means native acquisition history is unknown, not that the item was never traded or crafted.
- Actual installed orb definition IDs/counts, separate from the latest (at most 32) retained AH provenance checkpoints. Historical counts are never added to active investment. No retained history is not proof the item was never upgraded.
- Explicit unsupported scope: foreign affixes, set effects, spell storage and progression are not decoded. Standard slot comparisons and independent orb-capacity routes remain on their own tabs, not a fabricated total-power score.

The report is a snapshot, not a sale approval. Equipped gear must be moved to normal inventory/offhand before eligible Reclaim transactions; checkout revalidates item identity, fingerprint, value and book capacity. Appraisal never consumes/moves gear, changes Insight, applies upgrades, repairs items, normalizes receipts or edits player saves. Shop > Reclaim remains the transaction surface.

## Repair and bounds

The shared inspector previously accepted a non-compound upgrade root/map as empty data through NBT's default compound accessors. It now rejects those structures instead of claiming fresh capacity. Missing definitions and invalid counts remain unresolved. More than 256 saved orb definitions rejects inspection before native upgrade decoding. A long-precision preflight rejects totals beyond the native integer range, preventing overflow from becoming a fresh budget. References/data are not removed or rewritten.

Appraisal limits historical records to 32 and displayed installed definitions to 32, bounds descriptive lines to 384 characters, strips embedded formatting/control text, and uses the existing bounded server report packet. No raw foreign NBT is sent. Provider failures produce unavailable evidence, not invented stats. Protocol remains 33 and contract storage 5; no wire/save fields are added.

## Polish and acceptance

The inspector now matches the planning workspace's parchment filter and framed purple/gold buttons, highlights the selected tab, disables unavailable page buttons, limits wheel scrolling to the report area, and exposes clipped status text on hover.

Manual acceptance in both full packs: plan an ordinary block, equipment, an Insight purchase and an upgraded item; inspect APPRAISE and use NEXT VARIANT; compare quote with Reclaim, without selling unless intended; compare installed versus historical counts; refresh after gear changes; filter/search/page and change GUI scale. Unknown provider data should stay unchanged and visibly unresolved. No actual client rendering/full-pack gameplay certification is implied by headless tests.

Roadmap: **7/25 started, 18 not started; none declared feature-complete**. This is a first appraisal slice for planned items, not a universal hand-held-item appraisal tool or complete cross-mod property decoder.

## Final verification and deployment (2026-10-22)

The final source built/reobfuscated and passed **296/296 required GameTests on two fresh dedicated-server launches**. Earlier intermediate builds passed 294 and 295 tests before the final bounds/overflow coverage was added. Thirteen new appraisal/guard tests supplement the previous 283. Packaged appraisal, inspector, screen and test classes plus version metadata were inspected. SHA-256: `51B87F6CF72865B7485CB0BB87EA71E7CD74EFC07D08FAC3BBD2646B5A43FA07`.

Installed/hash-verified **5.6.90** in Magic Test, Yay Test Pack and Magic Play Test, exactly one active Equipment & Grimoires jar per profile. Previous release preserved in each profile at `disabled_previous_versions/arcane_horizons_equipment_and_grimoires-5.6.89-before-5.6.90.jar.disabled`. No player saves or unrelated mods were modified during deployment. Both dependency-ID audits passed: Yay 231 IDs / 167 mandatory declarations; Magic Play 306 IDs / 393. These audits are not version/mixin/gameplay certification. The dedicated harness retains its documented Specs/Icy/Echo exclusions and unrelated Iron's Botany loot-modifier warnings.

Restart matching clients/server to load the release. Actual client appearance, GUI-scale acceptance and full-pack gameplay remain pending; follow the manual checks above.
