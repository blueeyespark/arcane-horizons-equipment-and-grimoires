# New Magic Mod Pack: December 17 startup repair

Status: **365 installed jars; startup still blocked. No gameplay acceptance.**

The actual profile originally contained 361 jars. All retained same-name jars match the baseline SHA256. Realm 18 is preserved byte-for-byte: `arcane-horizons-5.1.0-realm.18-dev-EXPERIMENTAL.jar`, SHA256 `2e3ca0ed8a9fd45ccab9183d87643d5445ff8ee13691c93a2986164063b7f454`. Do not replace it with Gateway 17 from the older 234-jar lock. Current experimental source HEAD contains later work; it is not verified as this binary's exact source. No owner mod was rebuilt here.

## Owner decisions applied

- Artu's Arcana and Touhou Spell Danmaku are backed up and inactive for future work.
- Spell Recycling is removed from the active pack and rejected as a future candidate by the owner. Its original remains only in the transaction recovery backup.
- Keep Epic Fight and Better Combat. DragonMineZ is backed up/inactive because its player attack redirects conflict with Better Combat. Its required dependents `dmz_spellbooks` and `dmzspellbooksfix` are also inactive. `dnmmod` is a different mod and remains installed.
- Keep the remaining mods, including Runic Skills and Unholyhexcraft, active while their remaining conflict is investigated.

## Official dependency repairs installed

Added YSM 2.6.5, Cosmetic Armor Reworked v1a, Pehkui 3.8.2, Blatium 0.9, Chilib 1.4.0, Forgotten Gods 1.5.1, Health Limit Fix 1.0.0, AAA Particles 2.2.3, Runic Skills 2.4.8 and Mezz Config 0.7.4. Replaced JEI 15.20 with 15.75.0.244, AzureLib 3.1.20 with 3.2.14, and Star Guardians 1.0.6 with official 1.0.8. Meet Your Fight uses official 1.6.0 because installed Moyan Superior Sorcery 1.2 declares an exact version requirement; the previous 1.6.2 is backed up. Mezz Config is an upstream beta required by current JEI. Youkai 2.7.3 was inspected but not installed because it cannot satisfy Touhou's 2.8.0 requirement.

Foreign archives are unmodified. Saves, controls and profile configurations were not edited. Originals are in the profile's `arcane-pack-backups/2026-12-17-startup-repair` directory. Installation checked the exact 361-jar baseline first and all 365 installed hashes afterward.

## Runtime evidence and remaining blocker

Isolated offline Java 17 client, Forge 47.4.28, copied pack configuration/resources, no player saves. Only this owned test client was launched. Star Guardians 1.0.6 failed `PlayerAttackMixin`; official 1.0.8 passed that crash point. The next startup fails:

```text
@ModifyConstant conflict: runicskills.mixins.json:MixPackMulePacketListener
runicskills$creativeLimit ... already redirected by
unholyhexcraft.mixins.json:CreativeSlotStackLimitMixin
unholyhexcraft$boostCreativeCountLimit
Critical injection failure: runicskills$creativeLimit ... (0/1) succeeded
```

Both modify the creative-slot packet stack limit. Runic Skills 2.4.8 and Unholyhexcraft 1.2.7 are the newest official matching files checked. Neither inspected injection provides a simple configuration escape. Do not patch third-party jars, suppress required injections globally, or remove either mod without the owner's direction. Next work is a verified shared compatibility adapter that composes both stack rules and preserves count serialization, client/server inventory, creative packet validation and duplication prevention. Exact-original acceptance and full-pack startup are required before claiming a fix. Gameplay, JEI browsing, combat and multiplayer testing remain pending.

Static preflight checks 1,193 constraints: zero definite declared conflicts, 123 unresolved (primarily nested/version selection), two metadata encoding warnings. This is not a runtime pass. Corrected the scanner's missing-versionRange default to Forge's empty range; nine tests pass, including native Maven verification of the Spell Recycling failure. Historical 255/138 test counts do not certify this Realm 18 roster.

## Collaboration handoff

`installed-roster.json` is the current installed checksum inventory, including additions and retired files. `acquired_dependencies.json` records official download provenance and whether upstream hashes were available. `final_preflight.json` records the bounded static scan. The older canonical pack.lock remains historical until runtime acceptance; use this snapshot for the actual current roster. Shared theme remains Minecraft 1.20.1, Iron's Spells primary, magical/medieval content. Preserve ritual progression, learned scrolls, Wind/third-ring future work, current book visuals, orb investment, storage and persistent Gateway return decisions from the existing plans.

All 365 actual installed jars and the roster/progress snapshot are uploaded in the [draft development handoff](https://github.com/blueeyespark/arcane-horizons-equipment-and-grimoires/releases/tag/untagged-94b36a43c83d7b7dc35b). All uploaded asset hashes were verified against GitHub SHA256 digests. Extract all three independently readable jar ZIPs into one folder for the complete roster. This remains a blocked diagnostic build, not a production release.
