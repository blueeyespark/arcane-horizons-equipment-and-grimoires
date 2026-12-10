# Forge portability ? 5.6.193

Target: where Iron?s Spellbooks supports Minecraft 1.20.1 Forge, Arcane Horizons should have a tested compatible build. This is a support target, not certification for every historical Iron/Forge/addon combination.

## Actual repair

Replaced 58 calls to ResourceLocation.fromNamespaceAndPath across 34 Java files with the equivalent 1.20.1 constructor. Forge 47.2.20 does not expose that newer factory. Identifier values and validation remain the same. No foreign dependency ranges were altered.

The build now has an isolated core runtime, configurable Iron/IronsLib versions and a six-test portability namespace. The runner uses a fresh world, records the exact versions/source hash, and requires the expected completed GameTest count plus successful Gradle completion. Exit zero alone is insufficient.

## Scope

- Forge 47.4.0 / Iron 3.16.3 / IronsLib 2.2.0: all six core checks passed.
- Forge 47.4.0 / Iron 3.15.6 / IronsLib 1.1.0: all six core checks passed; native census 106 enabled spells across nine schools.
- Forge 47.2.20 / Iron 3.16.3 / IronsLib 2.2.0: our source compiles, but native Iron and IronsLib require Forge 47.4.0+. Startup is blocked; no runtime certification.
- Expanded Forge 47.4.10 and 47.4.23 regressions: use the accompanying RESULT.json files for this release?s completed evidence.

Core checks exercise every enabled native spell level through import and exact loadout materialization, missing-provider record recovery, native school synchronization, optional Atlas absence, orb discovery and native attribute limits without mutating equipment/player state. They do not certify client rendering, combat effects, multiplayer or arbitrary optional addons.

## Older Iron releases

Current declared Iron minimum remains 1.20.1-3.15.6. Historical 3.4.x and earlier Forge releases need their own dependency-compatible fixtures and API adapters before that minimum can be lowered. Do not simply relax mods.toml. Official Iron releases: https://modrinth.com/mod/irons-spells-n-spellbooks/versions ; historical 3.4.0: https://modrinth.com/mod/irons-spells-n-spellbooks/version/5N3s3wn6 .

An addon may require a newer or exact Forge version even when Iron itself supports an older one. The full-pack preflight report retains these conflicts. Arcane Horizons must not bypass native requirements or claim that a smaller test fixture certifies the complete user pack.

Protocol 88, storage schema 3 and the existing facing-page visual standard remain unchanged. Legacy test dependencies stay isolated under build/compatibility-libs; no foreign jars are distributed or installed into user profiles.

## Expanded fixture boundaries

The expanded fixture excludes Specs, Icy, Echo and Void Manifestations through explicit runtime flags. Void Manifestations 7.3.0 previously failed dedicated common setup by loading the client HumanoidModel class. These exclusions affect only the isolated regression fixture; installed client packs are not changed. The full Magic Play Test pack still has declared missing/duplicate/dependency conflicts recorded by tools/check_pack_versions.py, including user-selected Covenant 1.0.3 versus Ars n Spells 3.3.7 and exact Forge requirements in Artus Arcana. Passing these fixtures does not resolve those foreign-pack constraints.
