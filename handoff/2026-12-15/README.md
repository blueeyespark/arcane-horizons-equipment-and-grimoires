# Actual jars and project handoff — December 15, 2026

[Read the current mod/upgrade progress](../../CURRENT_PROGRESS.md) · [Full mod list](../../modpack/new-magic/MOD_LIST.md) · [Exact pack lock](../../modpack/new-magic/pack.lock.json)

[Open the GitHub development handoff](https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/releases/tag/untagged-e3275efd8e418074a665). These draft assets are available to repository-authorized GitHub accounts. The connected GitHub tool successfully read the draft and all asset metadata.

The complete archive contains **all 227 actual installed jars**, copied from the New Magic Mod Pack mods folder and verified byte-for-byte against the pack lock. It also contains readable inventory/progress snapshots and our pack-authored rule default.

| Download | Size in bytes | Contents |
|---|---:|---|
| [arcane_horizons_equipment_and_grimoires-5.1.0-gateway.15-dev.jar](https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/releases/download/untagged-e3275efd8e418074a665/arcane_horizons_equipment_and_grimoires-5.1.0-gateway.15-dev.jar) | 5637400 | Our current modern-family mod jar, supplied separately |
| [New-Magic-Mod-Pack-0.8.0-medieval-iron-expansion.mrpack](https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/releases/download/untagged-e3275efd8e418074a665/New-Magic-Mod-Pack-0.8.0-medieval-iron-expansion.mrpack) | 5172223 | Portable pack export with our jar and locked provider downloads |
| [New-Magic-0.8.0-ALL-227-ACTUAL-JARS.zip](https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/releases/download/untagged-e3275efd8e418074a665/New-Magic-0.8.0-ALL-227-ACTUAL-JARS.zip) | 1169751119 | Complete actual mods folder: 227 jar files |
| [ACTUAL_JARS.json](https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/releases/download/untagged-e3275efd8e418074a665/ACTUAL_JARS.json) | 223565 | Exact jar names, versions, origins and hashes |
| [MOD_JARS.tsv](https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/releases/download/untagged-e3275efd8e418074a665/MOD_JARS.tsv) | 77020 | Readable 227-jar data sheet |
| [SHA256SUMS.txt](https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/releases/download/untagged-e3275efd8e418074a665/SHA256SUMS.txt) | 526 | Artifact SHA256 checksums |

GitHub’s server-side SHA256 digest matched each uploaded file. [Upload receipt](UPLOAD_RECEIPT.json), [bundle verification](BUNDLE_VERIFICATION.json), [checksums](SHA256SUMS.txt) and [jar inventory](ACTUAL_JARS.json) are readable in this branch.

## Source and plan for ChatGPT

Use branch eature/new-magic-pack-foundation and start at [CURRENT_PROGRESS.md](../../CURRENT_PROGRESS.md). It links the source for equipment/orb upgrades, saved native investment, the Grimoire ritual, attunement, storage/workshop, Gateway travel and native compatibility repairs, with Done/Started/Held status.

The shipped mod source and pack snapshot are at commit 2eec89db1155298a251e11288dde47f3aa6fc432. [Download that source snapshot](https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/archive/2eec89db1155298a251e11288dde47f3aa6fc432.zip). The current handoff adds navigation and artifact receipts to that snapshot.

Runtime: Minecraft 1.20.1 / Forge 47.4.28 / Iron Spells 3.16.4 / IronsLib 2.4.0. Pack 0.8.0 has 227 jars; our jar is Gateway 15 development. Use the matching historical source/build variant for Iron 3.4 targets.

Startup, disposable-world, JEI and inventory acceptance is recorded separately from per-spell, tooltip, recipe, performance and multiplayer work. This is a development handoff.
