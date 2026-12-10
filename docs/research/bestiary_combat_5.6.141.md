# Confirmed Bestiary combat evidence - 5.6.141

Original #19 now includes confirmed combat observations for supported native Iron spell sources, in addition to frozen study-time readings. Core implementation status becomes **18 built / 7 partial**, subject to the same live acceptance limitations as the other built systems. Unsupported providers and universal species-wide damage conclusions are not claimed.

## Player flow

Study a living enemy through Chapters > Discovery > Observed Bestiary. Carry the identified Master Grimoire while using a supported native damaging spell against that specimen. REFRESH the Bestiary to read its separate COMBAT EVIDENCE section.

Each first confirmed specimen/school hit retains the native spell/school, native engine coefficient at the hit, final damage-event amount, actual net health lost and game tick. Study-time traits/readings remain frozen. The native coefficient comes from the verified API, never from dividing arbitrary damage numbers. Actual health loss establishes a real hit; other mechanics can influence damage, so the coefficient is presented as accompanying native engine evidence rather than an exhaustive explanation of final damage. Actual Iron API regression fixtures demonstrate lower health loss for an otherwise matched resistant target and retain native vulnerability hits.

Supported attribution is a registered native spell sourced directly to the living non-spectator book owner, or their loaded owned projectile. Unknown AOE entities, non-native sources, players, friendly targets and synthetic training targets are not inferred. Projectiles legitimately discarded after impact can confirm if their original identity, level and owner remain verifiable. Changed ownership or unloaded/replaced sources cannot.

## Confirmation and storage

- Damage events only propose evidence. Server-end confirmation checks actual positive health loss reconciled against final event damage and remaining health, late cancellation, elapsed ticks, dimension, native identities, original carried book and unchanged study revision.
- Multiple damage proposals against the same victim before confirmation make attribution ambiguous and reject the evidence. Healing, mismatched health loss, book loss, logout and changed study ownership/state cannot create proof.
- Evidence requires a prior player-owned specimen study. First specimen/school proof is retained without overwriting it; 64 records/player and 2048 owners are bounded. Reading does not create owners. No mastery, contracts, native progression, items or rewards are granted.
- Combat evidence is private overworld SavedData, format 1, separate from Bestiary format 2. Strict schemas, IDs, floats, chronology bounds and duplicate keys preserve unsupported/corrupt storage read-only. Snapshots expose only records matching that player's currently retained studies. Explicitly removing a type also forgets its combat records; pending hits cannot resurrect removed studies.
- Protocol 68 adds bounded proof rows and combat availability to the existing correlated snapshot. A combined maximum fixture (64 types, 512 specimens, 1024 study readings, 64 combat records and maximum-length IDs) round-trips within 320 KiB. Existing study-reading transport clipping remains explicit and never modifies saved samples. Client requests still contain no alleged combat evidence.
- The Bestiary now caches wrapped report text by snapshot, selected entry, width and relevant status, invalidating it on rebuild/reset. Large specimen reports no longer rebuild their full text every frame. Live performance/visual acceptance remains pending.

## Verification

The integration suite passed **1395/1395**, then **1399/1399** with discarded-projectile, ownership, removal and combined payload coverage. Final native API run passed **1400/1400** required tests (`build/verification-5.6.141-native-final.log`). It covers actual native resistance/vulnerability damage paths, confirmed health loss, no immediate proposal credit, unstudied targets, cancellation, healing, mixed damage, book loss/logout, revision changes, mismatched health loss, repeated-school retention, private storage/reload, corruption/future data preservation, bounds and packet validation.

The only subsequent source change caches client-side report wrapping; final packaging compiles it without repeating the unchanged server behavior suite. No live Minecraft clients were restarted and no player saves were modified by installation work. Final packaging succeeded, exit 0 (`build/package-5.6.141-final.log`). Inspected jar metadata and updated production classes. SHA-256: `BC81C3B4D533ACC5EB5D9D198DC1A83BA807BBDE2E672AD08DA1767C867A7493`. Installed and hash-verified in Magic Test, Yay Test Pack and Magic Play Test: exactly one active 5.6.141 jar with a verified `disabled_previous_versions/arcane_horizons_equipment_and_grimoires-5.6.140-before-5.6.141.jar.disabled` backup in each. Installer: `tools/install_5_6_141.ps1`. Restart clients and use matching protocol-68 servers. Full-pack visual/input and real multiplayer acceptance remain pending; #26/#27 remain queued.
