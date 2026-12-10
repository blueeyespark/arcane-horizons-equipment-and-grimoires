# Owned gear appraisal picker - 5.6.106

Continues original #9 Relic Appraisal. The original roadmap remains 14/25 started, eleven not started, none feature-complete. #26 storage/workstations remain queued.

## Player flow and limits

Relic Ledger > APPRAISE GEAR opens a searchable server-produced inventory/functional-Curios picker. Select a specific row to open the existing comparison, orb-route, appraisal and acquisition report. This direct mode has no saved plan and cannot save upgrade goals or invoke shop actions. Existing held appraisal remains supported internally.

A bounded catalog retains server-only exact item copies and stable source addresses under a short-lived player/book token. Inspection resolves the current source and requires an exact item/count/tag match. Inventory moves, changed damage/enchantments/counts, vanished slots, another player's token, a replaced catalog, expiry and backward time reject the request instead of changing the selected item. Return to the picker and refresh when unavailable. Equal indistinguishable replacements in the same address cannot be distinguished as physical objects; this is a snapshot-state check, not an item identity/provenance guarantee.

Catalog selections expire after 200 game ticks, or immediately when a new catalog replaces them. Moving the source book away from its captured address also requires a new catalog. These are short-lived server sessions, not persisted item storage.

Up to 41 native inventory slots and 256 functional Curios slots are scanned, with at most 128 visible nonempty rows. Counts above 1,000,000 are omitted with a provider warning, not clamped into misleading quantities. Cosmetic Curios, nested bags/containers and external storage are not traversed. Partial/provider-failed scans have explicit notices; combined safety flags fit the wire's 192-character limit. No inventory reservation, equipping, storage, movement, payment or upgrade is performed. Provider report APIs receive disposable copies.

Curios items can be appraised, but generic standard equipment-slot comparisons still do not simulate Curios attributes, set bonuses, conditional effects, spells or final character statistics. Native progression/crafting rules and ordinary villagers are unchanged. Protocol 46; no persisted schema change.

## Full-pack acceptance still required

In both Yay Test Pack and Magic Play Test: open APPRAISE GEAR, search inventory/armor/offhand/functional-Curios rows, select upgraded/damaged/refundable variants and confirm correct report source/count and one-item quotes. Move/change a selected item, refresh its report and confirm rejection; return and refresh the picker to inspect again. Verify cosmetic slots/nested contents are absent, old tokens expire, copied books reveal only the current player's gear and no items/NBT/currency change. Check GUI scales, long names, paging/search and provider failures. Dedicated tests and dependency-ID audits do not replace real client/gameplay acceptance.

## Verification and delivery

Three agents built backend, packets and UI; root integrated registration/protocol, reviewed state/authority boundaries and caught notice truncation and strict-row test assumptions before final verification. Initial source passed 707/707 required tests. Two actual functional-Curios integration cases were then added; final unchanged source passed **709/709 required GameTests twice** (16:53:44 and 16:55:39 execution-host log timestamps), both Gradle processes exited 0. Added 39 tests: 20 catalog/report, 16 packet and three layout cases. Includes exact count/tag/address changes, source book movement, player/token separation, expiry/rollback, combined safety notices and actual functional-versus-cosmetic Curios behavior.

Dedicated harness flags remain `-PincludeSpecs=false -PincludeIcy=false -PincludeEcho=false`. Optional-provider warnings and negative-fixture exceptions remain expected; this is not a full-pack launch or GUI certification. Both dependency-ID audits passed: Yay 154 top-level/155 nested jars, 231 IDs/167 mandatory declarations; stress 283 top-level/149 nested jars, 306 IDs/393 declarations. ID presence is not version/mixin/gameplay certification.

Inspected packaged catalog/screen/layout/packet/test classes and verified version metadata. Installed/hash-verified one active 5.6.106 jar in magic test, Yay Test Pack and Magic Play Test. SHA-256: `E48DC69FCDE36E2DC67647CBDA83AEF1A7A3F9B7B552AA5B5DECDAE1CE278DB9`. Each profile retains a hash-verified `disabled_previous_versions/arcane_horizons_equipment_and_grimoires-5.6.105-before-5.6.106.jar.disabled` backup. No production saves or unrelated mods were edited. Restart clients; matching remote servers require a separate update to protocol 46. Original 25 are not declared complete.
