# Buyback exclusions

Ordinary eligible items receive a fixed baseline of 1 Insight per item. Equipment salvage and recognized purchase refunds use their existing rules. Refund rounding to zero does not fall back to ordinary salvage. Cross-mod crafting transformations are not analyzed for economic profitability.

To exclude additional items, add this file to your datapack:
`data/school_equipment_complements/tags/items/buyback_excluded.json`

```json
{"replace": false, "values": ["minecraft:diamond"]}
```

Reload server datapacks and refresh the shop before checking new quotes. The server rechecks eligibility during sale even if a client row is stale. As of 5.6.191 the bundled tag includes exact reviewed vanilla operator IDs and optional Numismatics coin/card IDs; protected books and Insight crystals remain excluded independently. Additions should keep replace=false to retain those defaults. This tag changes Buyback eligibility only, not native trades or progression.
