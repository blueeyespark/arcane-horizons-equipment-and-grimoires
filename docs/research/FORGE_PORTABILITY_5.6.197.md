# Authoritative native orb balancing

The production bridge and adaptive upgrade limits now agree on orb ownership: the live Iron datapack registry is authoritative. A stale entry left in the process-wide backwards compatibility cache no longer contributes to the current world's upgrade ceiling. This fixes the case where a removed datapack orb continued to affect balance after refresh.

Before registry discovery, and when a modern registry is unavailable, the benchmark uses the baseline. Registry refresh rebuilds the benchmark rather than accumulating values. Non-finite native amounts do not contribute to strength benchmarking. Actual native orb definitions, equipment data, attribute operations and foreign caches are never rewritten by this calculation.

Two product regressions inject an exaggerated cache-only orb and verify that live limits stay unchanged, then verify a missing-registry refresh clears prior state. Tests restore their fixture cache and bridge state in finally blocks.

Full mod support still requires Iron 3.15.0 or newer. The historical shared container/orb backend is unchanged; passing its isolated probes does not certify the full mod on Iron 3.4. Packs 5 and 6 remain native addon development targets without the full mod.

Artwork, storage layout, protocol 88 and storage schema 3 are unchanged. Curated automated fixture coverage, six-pack metadata integrity, actual client startup, spell effects and multiplayer acceptance are separate checks. The latter live checks remain pending.
