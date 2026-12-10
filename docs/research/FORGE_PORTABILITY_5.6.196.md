# Native orb discovery across Iron API families

The production Iron bridge now uses `NativeOrbCatalog` to read the installed native orb registry. Newer Iron uses its dynamic datapack registry; Iron 3.4 uses the original `UpgradeType.UPGRADE_REGISTRY`, including addon registrations. No enum list, orb IDs, numerical bonuses or item data are invented. A missing modern datapack registry returns no IDs rather than substituting a potentially stale legacy compatibility cache.

The shared reader has no direct imports of modern-only Iron orb classes. It returns detached immutable identity sets and leaves native registrations untouched. Modern balance refresh continues to receive the real modern registry. The old family cannot enter that modern callback.

Two production regressions compare every native datapack identity with both discovery and the product bridge, check immutable results and missing-registry behavior. Two historical probe tests compare against the actual old registry and check that discovery cannot change its registrations. Combined with existing container tests, the historical probe now has seven required tests.

This is orb **discovery**, not a full historical orb/equipment backport. Six modern native classes remain absent in Iron 3.4 and other methods still require adaptation. Arcane Horizons continues to require Iron 3.15.0 or newer. Packs 5-6 remain historical addon development targets without the full mod.

The six local pack assignments are preserved. Packs 1-4 receive the tested current release; native addon jars and Forge selections are unchanged by this release. Setup integrity and full-pack client startup remain separate evidence: isolated core/content/backend tests do not certify the complete client packs or native nested-library negotiation.

Artwork, storage layout, protocol 88 and storage schema 3 remain unchanged. Live visual, actual addon spell-effect and multiplayer acceptance are pending.
