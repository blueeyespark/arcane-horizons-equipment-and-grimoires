# Pack 1 compatibility playtest

Use **magic play test** as the primary profile. Restart Minecraft after an update; the running client cannot reload a replaced mod jar. Packs 2–6 use the same Arcane Horizons release with their matching native adapter. The installed version and exact startup evidence are in `PRIMARY_BUILD_AND_DISTRIBUTION.md`.

Use a disposable world for the first pass. Record the Forge version, Iron version, Arcane Horizons version, exact spell/item ID, action and result for failures. Save `logs/latest.log` and any new crash report after reproducing a problem. A screenshot alone rarely identifies an addon/API failure.

## Targeted repairs to exercise

1. **ADV Spell Arts:** exercise Ground Slam and the Hellfist-related ability. Check actual casting, particles, damage and cooldown; the new compatibility bridge preserves the native particle registry objects and shockwave packet.
2. **Power of the Void:** exercise the Thermal Sunder variants. Check particles, area effects and repeated casting. Startup/class loading does not execute these spell bodies.
3. **IAS summons:** exercise Chagrin Sentry, Mob Spirit, Ragno and Spirit Hand where available. Check summoning, following the caster, acquiring the caster's targets, defending the caster, and despawning. Test loss of the owner separately; the native owner callback must stay live.
4. **Magic Team / Apprentice Codex / TempoNotTime:** cast through the normal supported wand/book paths. Check mastery increments once per successful cast, original addon restrictions, cooldowns and tooltip updates. Magic Team and TempoNotTime are restored unchanged in pack 1.
5. **Order Quarter / Tensho:** test both addons' time-stop/pause abilities, natural expiration and resume. Both original scheduled-tick handlers are reachable; interaction semantics still need gameplay acceptance. Include a multiplayer pass later.
6. **Create / Galosphere:** check the two migrated palladium cooking recipes in JEI and native furnaces. This is a narrow cooking migration, not a repair of every resource supplied by these addons.
7. **MundoMagis / More Magic workstations:** in a disposable world, place one enchanting table with unemployed adult villagers nearby. Confirm only one worker reserves that table; use separate tables to exercise both professions where both providers are active. Trade, exhaust an offer, allow normal working hours, and verify restocking. Save/reload with the table occupied, then remove it and verify reservation release. Native fixtures cover assignment, ticket persistence and direct work calls; daily scheduling and live trades still need this pass.
8. **MundoMagis wands:** compare ordinary use and sneaking use, casting restrictions, cooldowns and client tooltips. Repeat on a dedicated server; startup does not establish client/server casting behavior.
9. **Historical Berezka worldgen:** packs 5/6 must reach world creation without unbound start-pool errors. Their native Iron archives lack the newer citadel and ice-spider-den pools; those two extension defaults are explicitly reported as integration needed. They are not replacement empty structures. Modern lanes retain the supported registrations. Custom datapacks supplying only those pools need separate integration.

## Grimoire integration

- Open Archive and Progress, acquire addon spells normally, cast them, then verify spell and school mastery. Native-disabled spells must remain unavailable.
- Check addon schools, native spellbooks and supported learning/upgrade restrictions. A registry census is not proof that every spell or orb is usable.
- Check Index progression, shop purchase/buyback, stack merging, saved loadouts and Build Planning links using addon content.
- Check storage insertion, withdrawal, exact item/NBT preservation, capacity upgrades and workshop transitions from both a carried book and a lectern. Close/reopen and reconnect before claiming persistence passed.

## Known limits

The full addon combination still has unresolved datapack content errors and quarantined compatibility groups. See `../compatibility/PACK1_RESOURCE_LOAD_REVIEW.md`, `DISABLED_MOD_COMPATIBILITY_STATUS.md` and `../compatibility/SIX_PACK_MOD_STATUS.md`. Missing recipes can be content failures even when the world opens. Native fixture checks, original class loading, actual spell behavior, existing saves and multiplayer are distinct acceptance stages.
