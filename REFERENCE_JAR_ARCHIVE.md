# New Magic — frozen reference JAR archive (December 23, 2026)

**Reference branch:** `archive/new-magic-jar-reference-2026-12-23`  
**Source snapshot:** `2eda023919b738ef9e4a50ded29630b3a2f74552`  
**Pack:** `modpack/new-magic/pack.lock.json` — version 0.12.0-realm19-development, Minecraft 1.20.1, Forge 47.4.28, Iron's Spells 3.16.4, **387 JARs**.

## Where the actual JARs are

The **387 original mod JAR bytes are retained in three ZIP assets** on a verified GitHub *draft development release*, not duplicated in the Git tree. GitHub's normal git blobs are an unsafe location for >2 GB of vendor archives, and this branch cannot make the existing release assets immutable. Keep the release and its asset IDs/digests intact.

Reference release: https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/releases/tag/untagged-5c171c806d1345b145e6

| Asset | Release asset ID | SHA-256 |
|---|---:|---|
| new-magic-realm19-387-jars-part-01.zip | 931683999 | `1a7703fa2b76c1c08c41f4d718e6385e3feb7765346603cd48038d5a5bcd1335` |
| new-magic-realm19-387-jars-part-02.zip | 931687673 | `cb8960eaf6a6a886e693820cecea1bcf101f932854808202ee40fe31d86e6064` |
| new-magic-realm19-387-jars-part-03.zip | 931691463 | `63cd2a8b22ff1bc983b40c9f37d87d26f33f565f8e108715be2965e786e0b932` |
| current-roster-and-progress-2026-12-23.zip | 931693793 | `efae4f66fd10becff18e40dc8ef615f58c927d4648a63bb4b02970ca220e5cd0` |
| arcane_horizons_equipment_and_grimoires-5.1.0-realm.19-dev-5603dc2e.jar | 931693900 | `5603dc2e370ef60f196145ded009db762b6765fe6c6b2d134b9ad057ff38b008` |

All five asset IDs and SHA-256 digests above came from `modpack/new-magic/GITHUB_HANDOFF_2026-12-23.json`; the release API presently lists each as **uploaded**. The release also retains three older 365-JAR ZIP assets and prior Arcane Horizons versions for comparison. The current 387 individual filenames and original JAR digests are frozen into `modpack/new-magic/pack.lock.json` on this branch, so future VS Code additions do not rewrite this reference list.

## Rules for future ideas and compatibility reviews

1. **Read only.** Inspect original classes, registry identifiers, model layouts, recipes, gameplay systems, and compatibility metadata; do not modify, embed, redistribute elsewhere, or ship someone else's mod code or assets inside Arcane Horizons.
2. Use the manifest's `filename`, `mods[].modId`, and `sha256` when selecting a candidate. Inspect its actual JAR before asserting that it registers a *new school*, item, spell, ink, rune, or API.
3. Favor original Arcane Horizons artwork/design and graceful, optional integration. Third-party JAR changes are forbidden.
4. The fixed original nine runestones remain part of the Forgotten Realm story. The **Wind** runestone has an independently inspected source JAR; other addon stones need evidence.
5. Release assets are **draft/private** until published. If the release is deleted or access is revoked, this reference branch can still identify all 387 JARs by hash, but it does not reproduce their bytes. Maintain an owner-controlled backup of the ZIPs independently.

## Frozen reference documents

- `modpack/new-magic/pack.lock.json`: all 387 archived JAR records, hashes, dependencies, source URLs where known.
- `modpack/new-magic/GITHUB_HANDOFF_2026-12-23.json`: exact release asset IDs and SHA-256 receipts.
- `modpack/new-magic/MOD_LIST.md`: human-readable inventory.
- `docs/testing/NEW_MAGIC_PLAYTEST_HANDOFF_2026-12-23.md`: successful candidate 54 gameplay entry/save/exit evidence, not exhaustive testing.
- `docs/polish/ACTUAL_JAR_INSPECTION_AND_WIND_RUNE_2026-12-17.md`: original-JAR design comparisons and approved runestone visual parity.

**This branch is a frozen reference and will not be used for feature development.** New implementation stays on `experimental`. Stable and main are not changed.
