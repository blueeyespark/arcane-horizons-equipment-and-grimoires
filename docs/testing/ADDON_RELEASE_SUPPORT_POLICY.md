# Forge 1.20.1 addon release support

The target is older and newer Iron's Spellbooks addon releases, across the six Forge test profiles. Support is recorded per actual combination, rather than inferred from the Minecraft version or an author's dependency range.

For each release, retain its mod ID, archive hash, Forge version, Iron version, library dependencies, native API capabilities, startup evidence, and gameplay results. The generated [release inventory](IRON_ADDON_VERSION_MATRIX.md) identifies local releases but does not certify them.

Use registered schools, spells, books, and upgrades where native APIs support discovery. Select optional integration paths by the actual API surface; isolate references to classes absent in older releases. A changed internal class or signature requires a separately verified adapter. Do not invent missing spell content, bypass native progression, remove required hooks, or report a metadata match as working integration.

A downgrade check must include opening the book, registry discovery, actual casting and mastery recording, equipment/orb behavior, saving and reloading, and missing-content handling in a disposable world copy. Never downgrade the user's original world to test it. Missing entries must not be silently converted into different spells or items.

Local patched addon archives are separate from the distributable Arcane Horizons mod. A successful local patch does not prove that installing Arcane Horizons alone repairs an upstream conflict. Record this distinction until a distributable, version-selected bridge has itself passed the same checks.

Startup success, gameplay success, multiplayer success, and cross-version save safety remain separate acceptance states. Unknown combinations remain unverified until tested.

## Downgrade data-retention repair

Source review on November 12 found that `RequestGrimoireSnapshotPacket` invokes `GrimoireRepairService.repair` on ordinary book snapshot requests. The repair currently removes a learned spell and its purchase ledger whenever the current providers cannot validate it; `pruneDiscoveries` similarly removes unavailable discovery references. A missing spell after an addon downgrade can therefore be treated as corrupt data on normal book opening. Keeping an empty optional-provider page does not preserve its removed inscriptions or purchase history. The existing optional-page regression only asserts the page and active school survive, so it does not cover this loss.

November 12 source repair: ordinary refresh now retains positive learned levels and purchase records, including unavailable or temporarily disabled providers. Discovery cleanup removes malformed/duplicate/sentinel IDs rather than treating registry absence as corruption. Automatic circle repair keeps owned dormant references in saved order; the live view excludes them and packs supported entries for native casting. If a provider returns, retained references can become live again. An explicit player loadout edit still writes the requested current loadout. Existing native casting code caps effective levels against the current native maximum while the saved investment remains intact.

The shared regression repeats repair, materialization, and NBT round trips, asserting ownership, receipts, discoveries, favourites, dormant reference order, removal of malformed/duplicate entries, no live casting gaps, no unavailable native spells, and effective native level caps. All six native fixtures passed on the same source: 1,850 expanded-content tests, three 44-test portable suites, and two 27-test historical suites (2,036 total). Results and unchanged source hash are recorded in `build/six-pack-native-port-progress.json`. Modern and Iron 3.4 `5.6.207-dev` candidates also passed packaging and native-hook checks; artifact hashes are recorded in `build/native-port-candidates.json`. They are not installed. Full-pack production startup remains a separate gate.

This prevents future deletion; it does not reconstruct records already erased by an older build. A full two-process addon-removal/reinstallation gameplay round trip remains separate from the synthetic missing-ID/save-reload regression. The installed 5.6.206-dev jars remain unchanged until a new candidate is verified and deployed.
