# Field Expedition — first original #16 slice (5.6.101)

This starts Expedition Chains with one ordered personal chain on the existing contract board. It is **not** automatic adventure generation, a configurable arbitrary quest graph, a new combat encounter, or completion of system #16.

## Player flow

Master Grimoire > Build Planning > CONTRACTS > Field Expedition > ACCEPT. After accepting, participate in actual completion transitions of these default site definitions, in order:

1. `school_equipment_complements:survey` with SURVEY objective.
2. `school_equipment_complements:cast` with CAST objective.
3. `school_equipment_complements:defend` with DEFEND objective.

The status shows the next stage, and the hover explanation lists the order and creation limits. Progress is player/world-owned. Each stage retains its actual site UUID, definition ID and completion tick. The same site cannot be reused, even under another definition; early/out-of-order completions are ignored, not banked. Same-tick transitions may count in actual server call order. Missing/wrong objective IDs cannot pretend to be one of these default stages.

Only recorded contributors count, including offline contributors when the site really completes. Completion from reward collection, proximity, inventory possession, historical ledger replay or mere site contribution is not a checkpoint. A participant can accept before an already-active site's completion; only the completion must occur after acceptance. Operator completion of an active site still counts its existing contributors and is not represented as proof of natural combat success. Old completed sites are not replayed.

After all three stages, Shift-click CLAIM for one 60 Insight reward per player/world. Existing site completion rewards remain separate. No mastery rank, native discovery, items, or foreign progression are granted. Existing normal-save/copy/reload receipt protections are not cross-file crash-atomic delivery; restore matching world/player backups together.

## Site availability and manual acceptance

The chain does not create sites. An operator must supply suitable existing Field Research activities. For testing at the current position, examples are:

```text
/arcane_horizons field start survey irons_spellbooks:fire 3 60
/arcane_horizons field start cast irons_spellbooks:fire 3 60
/arcane_horizons field start defend irons_spellbooks:fire 3 60
```

These commands require operator permission. Choose separate sensible locations and perform the normal matching activities in stage order; use Field Notes to inspect actual site progress and MY MAP for sites to which you have contributed. Survey progress follows existing survey semantics; no new location/encounter validation is claimed here. Test participation versus bystanders, offline completion, early Defense completion, restart after Survey, book copies, explicit one-time claims, expired sites, and GUI scales in Yay Test Pack and Magic Play Test.

## Author support and persistence

Shipped definition: `data/school_equipment_complements/arcane_horizons/contracts/field_expedition.json`. `objective: field_expedition` requires target 3 and an empty/omitted subject. The first version has fixed default stages; a `steps` array/custom graph is not supported. Authors may change reward/text/revision under the existing rule snapshot and pause/resume policy. Changing semantic terms or removing the definition retains progress but pauses observation/claims.

Contract storage version 7 preserves existing version-1–6 records and payment receipts. Expedition progress is reconstructed from a bounded, ordered valid checkpoint prefix, not the saved scalar count. Duplicate site UUIDs, backwards/pre-acceptance timestamps, absent timestamps and wrong stage definitions stop recovery at the valid prefix; wrong-typed or oversized checkpoint lists recover no stage. Paid receipts are independent and are not reset by damaged progress. Future versions remain preserved read-only. Protocol 41 requires matching clients/server; downgrade only with corresponding backups.

## Deadline repair

Active-site queries exclude overdue sites immediately. Contribution, explicit completion/cancellation and stage editing check the deadline at the mutation boundary, transition overdue active sites to EXPIRED and reject the mutation. They cannot finish or advance during the gap before the once-per-second expiry sweep. Completed-site reward collection and sites without an expiry are unchanged.

## Verification

Twenty-three new GameTests cover ordered/early/duplicate/exact-ID evidence, valid-prefix recovery, timestamps, immutable snapshots, real offline participant transitions versus bystanders, generic reward rejection, counter tampering, rule bounds, pause/reload/resume, one-time claims, wire snapshots, old/future storage and deadline-gap mutations. Initial intermediate source passed 492/492; final unchanged source passed **495/495 required GameTests twice**, both builds exited successfully. Packaged checkpoint/test classes, shipped contract JSON and version metadata were inspected.

Installed and SHA-256 verified in all three local profiles: magic test, Yay Test Pack and Magic Play Test. Exactly one active Arcane Horizons jar per profile; recoverable 5.6.100 backups are at `disabled_previous_versions/arcane_horizons_equipment_and_grimoires-5.6.100-before-5.6.101.jar.disabled`. New SHA-256: `81F39B71FAC71F274D9D6E4CDE85DB27A1DEBE79AF1A2F3082CC634DC71DEFC0`. No player saves or unrelated mods modified. Both larger-pack dependency-ID audits passed (Yay: 231 IDs/167 mandatory declarations; stress: 306 IDs/393 declarations), not version/mixin/gameplay certification. Dedicated harness retains Specs/Icy/Echo exclusions.

Full-pack GUI/native gameplay acceptance remains pending. Original roadmap after this slice: 13/25 started, 12 not started; none feature-complete. Future #26 storage and its merged unlockable workstations remain unimplemented plans. Restart Minecraft and use matching clients/server for protocol 41.
