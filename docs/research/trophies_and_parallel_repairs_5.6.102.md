# Trophy Cabinet and parallel repair pass — 5.6.102

Starts original #24's trophy collection, not completion of customization. Three agents implemented the cabinet, repaired field matching, and independently reviewed shop/persistence behavior and salvage arithmetic; root integrated entry points, networking, barter correlation and compact contract/preview layout.

## Trophy Cabinet

Master Grimoire > Build Planning > CONTRACTS > TROPHIES.

Six cosmetic records: Researcher (any completed accepted contract), Spell Scholar (CAST_VARIETY), Field Researcher (FIELDWORK), Expeditioner (FIELD_EXPEDITION), Equipment Scholar (WORN_EQUIPMENT), Fabricator (CRAFTED_ITEMS). These are derived from retained, exact completed accepted records for the server sender in world-owned contract data. Cosmetic labels explain the corresponding objective; custom authored contracts of those objective types can qualify. Claiming a currency reward is not required. Paused/removed definitions retain their accepted completion proof. Inactive, partial, corrupt over-target, and payment-receipt-only rows do not prove completion.

No currency, items, mastery, selected title, cover, display block, power or service unlock is granted. No new storage authority is introduced: the cabinet reads retained contract records. Book NBT and the rolling ledger cannot award trophies; a copied book does not transfer player/world completion. If detailed progress is damaged or unsupported, the cabinet does not manufacture proof from a payment receipt. This is not an immutable lifetime achievement ledger independent of its evidence.

Server requests authorize an owned book and use sender identity, bounded six-row immutable snapshots, sanitized author text, throttling and exact request UUIDs. The client consumes successful requests and invalidates timed-out/closed requests. Locked versus earned cards include full hover explanations. A pure layout model fits one/two columns, separate paging/status lines and width-fitted controls; cards are hidden with a space hint if the panel is too short. Mathematical layout checks do not substitute for actual rendering acceptance.

## Concrete repairs

- **Field matching:** choose the nearest compatible site only after target spell/item/provider/tag and per-site radius checks. An incompatible nearer site no longer swallows evidence intended for another eligible site. Equal distances use stable UUID order, and mismatched definition/objective pairs are rejected.
- **Actor/event guards:** dead/spectator/bookless actors cannot supply spell, item or defense field evidence. Already-cancelled death/pickup callbacks are ignored. Existing foreign encounter exclusions remain, with locale-stable normalization. Pickup observations still use the existing pre-insertion Forge event; this is not claimed as proof of how much entered inventory, or protection from a later handler cancelling the event.
- **Barter replies:** exact book/profession/request UUIDs travel on market snapshot request/reply packets. Success and timeout invalidate the outstanding UUID. Unsolicited purchase/restock updates keep a zero UUID for the ordinary market screen but cannot confirm a dedicated preview. Superseded/duplicate/late responses cannot restore its confirmation. This is a read-only preview; checkout remains independently token/payment/stock validated.
- **Salvage arithmetic:** widen saved provenance application counts to long before multiplying/summing, retaining the existing nonnegative +100 provenance cap and ordinary salvage behavior. Extreme counts cannot wrap into a negative bonus. Quote calculations remain read-only.
- **Compact boards:** contract cards clear footer controls, page/status lines are separated and three controls fit narrow panels. Mouse-wheel paging invalidates drawn-row bindings. The barter footer uses the same width-fitted geometry. Very short contract panels show a GUI-space hint instead of overlapping cards.

Protocol **42** requires matching clients/server. Contract storage remains **7**; no storage migration, normal villager changes, native-progression bypass or save-file edits are introduced here.

## Verification and acceptance

Final unchanged source built/reobfuscated and passed **540/540 required GameTests twice**. Forty-five new cases: 21 trophy/evidence/packet/layout, 13 field matching/actor/event, four salvage overflow, four exact barter correlation and three compact contract geometry. Both Gradle invocations exited successfully. Independent integration review found no introduced request-wire/correlation or footer-geometry issues; this is a scoped review, not proof of absence of all defects.

Installed/hash-verified in magic test, Yay Test Pack and Magic Play Test, exactly one active Arcane Horizons jar per profile. SHA-256: `0787D00DA0E7E7E9E1AD62977A418AC64A80C5B8867579DE9050CA135C5C8105`. Prior jars retained at `disabled_previous_versions/arcane_horizons_equipment_and_grimoires-5.6.101-before-5.6.102.jar.disabled`. Packaged feature/helper/test classes and version metadata verified. No player save files or unrelated mods changed. Both dependency-ID audits passed (Yay: 231 supplied IDs/167 mandatory declarations; stress: 306 IDs/393 declarations), not version/mixin/gameplay certification. Dedicated harness retains Specs/Icy/Echo exclusions.

Full-pack GUI and gameplay acceptance remains pending in Yay Test Pack and Magic Play Test. Manual checks: complete/inspect contracts and trophies, return/reopen/copy/restart, test late preview responses, overlap two sites with different targets, preserve native costs/normal villagers, inspect compact GUI scales and ordinary salvage quotes. Restart Minecraft and use matching clients/server for protocol 42.

Original roadmap after this slice: **14/25 started, 11 not started; none feature-complete**. Future #26 storage and merged unlockable workstations are still queued plans, not part of this delivery.
