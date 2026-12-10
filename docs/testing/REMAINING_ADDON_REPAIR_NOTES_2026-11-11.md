# Remaining addon repair notes

These are investigation findings, not completed repairs. Do not mark an addon restored from a static API scan alone.

## Mine and Slash / CGM

The preserved Mine and Slash `SelfDamageNoTiltMixin` redirects damage-event broadcast, damage tilt, knockback, and hurt sound. CGM's `LivingEntityMixin` also redirects `LivingEntity.knockback(DDD)V` inside `hurt`. CGM's redirect changes only knockback strength based on its captured damage source and gun config, then invokes the original knockback with unchanged X/Z.

The first `ModifyArg(index=0)` candidate FAILED actual Pack 1 startup. Mixin 0.8.5 had already replaced the target with Mine and Slash's redirect descriptor: the victim is argument 0 and strength is argument 1. Evidence: `build/production-client-probes/pack-1-1794413742910179100/RESULT.json`. Do not install that artifact.

The revised source adds a conditional plugin extending CGM's original plugin, retaining its Framework checks. With Mine and Slash (`mmorpg`) present it selects a cooperative strength modifier at index 1; otherwise it selects CGM's byte-for-byte original mixin. The existing source capture and strength calculation remain.

November 12: compilation resumed successfully after the earlier approval-review limit. A second isolated startup caught a missing refmap entry for the renamed cooperative mixin. Packaging now duplicates its mappings in both default and searge sections. The corrected candidate passes archive integrity; its 339 classes / 2,094 methods pass stack/type verification. Exported actual LivingEntity confirms the gun strength modifier executes immediately before Mine and Slash's self-damage-aware knockback redirect. Evidence: `build/addon-backports/CGM_MNS_TRANSFORMED_LIVING_ENTITY.txt`. Full startup and gameplay acceptance must still be recorded separately; installed profiles remain unchanged.

Pack 1's corrected combination reached the confirmed title screen in 353 seconds: `build/production-client-probes/pack-1-1794507394209121900/RESULT.json`. Candidate SHA256: `397d1977ee01b8eb7c52bfa6b3e09bb00e23dd21f9d6cd25463aac8d313ba94e`. This is an isolated startup pass, not gameplay acceptance.

November 12 final batch: all six isolated startup probes and native hook-composition checks passed. Packs 1–5 used the cooperative path; Pack 6 used the original path. Evidence: `build/addon-backports/KNOCKBACK_BRIDGE_ACCEPTANCE.json`. The installer requires this evidence, matching verifier/native class hashes, and the complete proposed jar inventory before applying changes. Installation status is recorded separately in each profile manifest and `INSTALLED_STATUS.json`.

Remaining gates: exercise gun/non-gun damage, disabled/enabled gun knockback, configured strength, and self-damage before claiming gameplay correctness. Merely setting `require=0` or removing either hook is not a repair.

## Wizardry Require first-load config race

The first Pack 6 fallback probe failed while Forge and its config watcher corrected `wizardry_require-common.toml` concurrently. The addon defined eight item lists as `List.of("")` although the item validator rejects the blank ID. The targeted candidate changes only those defaults to `List.of()`, retaining valid configured items and all armor/casting switches. The successful rerun starts from a fresh config directory, generates eight real empty lists with unchanged armor/logging defaults, and reaches the title screen in 248 seconds. The failed run remains in the probe history. Evidence: `WIZARDRY_DEFAULTS_NATIVE_CONFIG_CHECK.json` and Pack 6's successful acceptance entry.

Bytecode evidence: `build/addon-backports/CGM-LivingEntityMixin.class.javap.txt` and `Mine_and_Slash-SelfDamageNoTiltMixin.class.javap.txt`.

## Historical Iron API differences

Iron 3.15.0 uses an enum `SpinAttackType`; 3.15.6 uses a record with texture/fullbright state. These cannot be substituted by inventing a two-argument enum constructor. Legendary 0.3.2 fits the 3.15.6 API; 0.1.1 fits 3.15.0 but also needs the two moved Legendary Monsters entity references updated. Legendary 0.2.2 still references a `RaycastBuilder` absent from Iron 3.15.0.

Hazen 1.1.2 requires a GTBC staff API absent from historical lanes. Upstream 1.0.3 has no references to that API and is being tested as an older-content restoration. It does not provide all content from 1.1.2.

## Other unresolved groups

### Enchanting-table profession collision: native behavior reviewed November 12

Mundo Magis `VillagerRegistry.lambda$static$0` creates `wizard_poi` using every enchanting-table block state. Its two wizard profession predicates compare against that exact registered PoiType. More Magic's `registerProfessionPointsOfInterest` checks `PoiTypes.forState` first: when a POI already exists it logs an error and continues without assigning `ProfessionPoiType.poiType`. Its mage predicates explicitly reject a null holder. Therefore skipping duplicate registration alone can avoid an exception while leaving mage job acquisition unusable.

More Magic winning registration first can instead collide with Mundo Magis's unconditional deferred POI registration. Any future shared-workstation bridge must cover both registration orders, populate a usable workstation holder, retain wizard and mage professions and trades, preserve standalone behavior, and verify actual villager job acquisition and restocking. Native Minecraft maps a block state to one POI holder; simply retaining two independent entries for the same state cannot satisfy that invariant. This remains investigation evidence, not a completed repair.

Extracted inspection inputs are under `build/addon-backports/poi-review/`.

- Fantazia competes with healing/render redirects from Chronomancy or Apoli, depending on the profile.
- Magic Team, Tempo Not Time, and Apprentice Codex compete for casting/cooldown hooks.
- Mundo Magis / More Magic claim the same villager workstation block. Both professions and their actual workstation behavior need preservation.
- Recolor Tablet / Protego compete for a fire-render redirect.
- DnM, Beyond Legendary, Rats and Magic, Aether Chronicles, and Icy Iron Spell require specific native APIs absent from older Iron/library releases. Find authentic compatible releases or implement a faithful native port.
- Combat Evolution in Pack 6 lacks its expected Epic Fight API. Supply a genuinely compatible dependency rather than dummy classes.

Earlier version-routing exclusions in profile manifests are separate from the 77 crash-quarantined profile copies in the restoration ledger. Neither list constitutes a promise that every addon release can share every Iron version.
