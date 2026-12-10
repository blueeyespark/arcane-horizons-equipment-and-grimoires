# Barter Planner: first playable slice (5.6.91)

Start roadmap **#15** through **Insight Shop > Villager Market > click a row's text/details**. The icon still shows the native result tooltip; the existing TRADE ITEMS and Insight buttons remain the only checkout controls. The new parchment/purple/gold planner shows one transaction, not an automatically purchased batch.

## Evidence and authority

The planner displays original input A/B quantities with allocated and missing counts, result and remaining stock, and the whole-trade Insight price/balance/shortfall or items-only policy. Original inputs and Insight remain alternatives, not combined charges. Both alternatives share the existing stock.

The selected profession/tier/slot/token is rechecked through the existing server market-snapshot request. A missing/replaced token is explicitly stale; even an identical result in the same slot is not silently selected. A request timeout is not treated as confirmation. REFRESH rechecks the server offer; normal book refresh can initialize/restock book-owned state under the existing schedule. It does not change ordinary villagers.

Inventory quantities are a **local, synchronized-inventory preview**, updated every ten client ticks, not new server-authoritative inventory reports. They cover inventory and offhand only, excluding worn armor, Curios, containers and remote storage, matching native book checkout. Stock/prices are server snapshots, not reservations or guarantees. Return to the market to trade; checkout revalidates identity, stock, inputs/payment and token. This page never spends Insight, consumes/transfers items, grants results or auto-selects a replacement.

## Shared input matching

Preview and checkout now use `BarterInputs.plan`. Exclusive A-only/B-only stacks are allocated first, then shared matches, with each available unit counted once. This preserves scarce NBT-specific inputs instead of letting generic inputs consume them first. Each deficit describes this allocation, not an independent count of all matching items. Required tag predicates retain the existing NBT-subset comparison semantics; base-ID matches alone may be insufficient.

Checkout derives a fresh plan on the server thread and commits only a fully satisfied plan. It never trusts client allocation data; no new client allocation packet exists. Partial allocations are display evidence only and cannot be partially committed. Master Grimoires and worn armor slots remain protected. Provider damage checks receive copies rather than live stacks; unsafe matching declines without consuming anything. Client-side commit calls are rejected.

## Additional market repairs

- Market buttons and planner links resolve painted rows, not a freshly recomputed filter index. Snapshot/search/profession/init changes clear bindings; query and scroll position are checked again before resolving a row.
- Result-name search now normalizes case consistently. Previously lowercase phrases containing spaces could miss capitalized display names even though ID searches worked. Unsafe name hooks fall back to registry IDs.
- Existing offer snapshots are reused; protocol remains 33 and contract storage remains 5. No new persistent data or native villager changes.

Twelve new regressions cover missing quantities, shared supplies, NBT-specific reservation/mismatch, main/offhand versus armor, protected books, immutable/invalid plans, preview/commit parity, same-result token replacement, stale painted pages, case-insensitive multiword names and packet-preserved identity/costs.

Roadmap becomes **8/25 started, 17 not started; none declared feature-complete**. This is a one-offer barter preview, not a multi-trade shopping list, remote-storage integration, reservation system or universal cross-mod barter solver.

Manual acceptance in Yay Test Pack and Magic Play Test: click row text, compare missing inputs with actual checkout, test both overlapping and named/tagged costs, move supplies between inventory/offhand/worn/container slots, refresh near restock or after purchasing elsewhere, confirm stale offers do not retarget, try a multiword result-name search, and review paging/return behavior at normal GUI scales. Actual client/full-pack acceptance remains separate from dedicated tests and dependency-ID checks.

## Final verification and installation (2026-10-22)

Final source built/reobfuscated and passed **308/308 required GameTests on two fresh dedicated-server launches**, including twelve new barter/selection/search regressions. Packaged planner, allocation, selection and test classes plus version metadata were inspected. SHA-256: `04697FA30A8DD8CA4F1BAA669E938529483F3312BA3F28E876F3DB7C1B30306D`.

Installed/hash-verified **5.6.91** in Magic Test, Yay Test Pack and Magic Play Test, exactly one active Equipment & Grimoires jar per profile. Each previous jar is recoverable at `disabled_previous_versions/arcane_horizons_equipment_and_grimoires-5.6.90-before-5.6.91.jar.disabled`. No player saves or unrelated mods were changed during deployment.

Both dependency-ID audits passed: Yay 231 IDs / 167 mandatory declarations; Magic Play 306 IDs / 393. They do not certify dependency versions, mixins, gameplay or actual rendering. The dedicated harness retains its documented Specs/Icy/Echo exclusions and unrelated Iron's Botany loot-modifier warnings. Restart matching clients/server. Full-pack and client visual acceptance remain pending.
