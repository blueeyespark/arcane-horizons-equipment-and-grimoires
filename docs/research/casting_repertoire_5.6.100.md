# Casting Repertoire and contract response repairs — 5.6.100

Continues original #2 Research Contracts and #25 author-defined objectives. This is a distinct-casting exercise, **not completion of #3 Practical Mastery Trials**: no healing, damage, targeting, defensive success or mastery-rank award is inferred.

## Player flow

Master Grimoire > Build Planning > CONTRACTS > Casting Repertoire > ACCEPT. After acceptance, successfully cast three different spells through the Master Grimoire. Iron cast/discovery callbacks attributed to the Master count; successful direct native-provider casts count. Repeat casts, failed attempts, external events, field-contribution bookkeeping and discovery-only grants do not increase variety. Spell IDs include their namespace; different levels of one spell are not different identities.

Completion records one transition. Shift-click CLAIM explicitly pays 30 Insight once per player/world. Copying or replacing the book and ordinary save/reload cannot repeat that payout. Native casting requirements/costs remain authoritative. Original Iron-only practice contracts are unchanged. Historical casts are not reconstructed or replayed. Unsupported/uninstrumented provider paths remain unsupported.

## Persistence and safety

- Contract storage version 6 retains existing version-1–5 progress and payment receipts. Exact retained distinct-spell evidence determines loaded variety counts, not an editable scalar count alone. Unsupported future versions remain preserved read-only.
- Protocol 40 requires matching client/server builds because the objective enum has a new value. Downgrading after migration requires restoring matching world/player backups.
- The contract screen consumes a successful response UUID and clears timed-out requests. A wrong-book, superseded, duplicate or expired response cannot reactivate an old view. Resizing a successfully loaded screen no longer sends an unnecessary refresh.
- Existing normal-save one-time receipt protections do not imply cross-file crash-atomic reward delivery; Minecraft world/player files must be backed up together.

## Acceptance

Targeted dedicated regressions cover success eligibility, exact identities, repeated callbacks, timestamps, filters, persistence, old-format migration, bounded completion, one-time rewards and packet correlation. Sixteen new regressions include the real ledger hook and actual datapack reload listener. Final unchanged source passed **472/472 required GameTests twice**, both Gradle builds exited successfully. Earlier intermediate source passed 469/469 once.

Installed and SHA-256 verified in all three profiles: magic test, Yay Test Pack and Magic Play Test. Exactly one active Arcane Horizons jar per profile; previous 5.6.99 jars retained under `disabled_previous_versions/arcane_horizons_equipment_and_grimoires-5.6.99-before-5.6.100.jar.disabled`. New jar SHA-256: `60E9A880F6B51189BFF06AD43DD8914EF6565C6800E5A34AE1E60BA34D9D5C0A`. Both larger-pack dependency-ID audits passed (Yay: 231 IDs/167 mandatory declarations; stress: 306 IDs/393 declarations); these are ID checks, not version/mixin/gameplay certification. Dedicated tests exclude Specs/Icy/Echo as in the established harness. No save files or unrelated mods changed.

Full-pack GUI/native-provider gameplay acceptance remains pending in Yay Test Pack and Magic Play Test. Original roadmap remains 12/25 started, 13 not started, none feature-complete. Future #26 storage includes the merged unlockable workstation proposal; no storage/workstations are activated here.
