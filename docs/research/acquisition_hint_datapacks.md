# Pack-author acquisition hints (5.6.87)

Put JSON files at `data/<namespace>/arcane_horizons/acquisition_hints/<name>.json` in a server datapack. Run `/reload`, then REFRESH in Build Planning > INSPECT > ACQUIRE. The file's resource ID is displayed as the hint source. Clients receive rendered text through the server report and do not need the datapack. Use matching mod releases; protocol remains 33, with no new storage format.

```json
{
  "item": "example_mod:relic",
  "kind": "research",
  "title": "Check the provider's research guide",
  "text": "Complete the native research described by your pack's guide before pursuing this item. Verify the actual requirements with that provider.",
  "requires": ["example_mod"]
}
```

The example is a placeholder, not a claim about an installed mod. Replace it with your pack's actual item and evidence-backed guidance. Hints are descriptive AUTHOR guidance, **not verified availability**, active native villager offers, known world locations, drop probabilities, crafting checks or progression unlocks. They do not modify recipes, villagers, drops, inventory or player knowledge. There are no commands, executable actions, rewards, prices, automatic links or click-to-unlock behaviors.

Schema:

- `item`: valid resource ID with a nonempty path, at most 192 characters. Fully qualified IDs are recommended. Parsing validates syntax, not installation; the live equipment report only opens installed planned item references.
- `title`: nonblank string, at most 64 characters.
- `text`: nonblank single-paragraph string, at most 384 characters.
- `kind`: optional `guide` (default), `research`, `exploration`, `loot` or `trade`, case-insensitive. This is a label, not an integration adapter.
- `requires`: optional array of at most eight distinct lowercase Forge mod IDs, each matching `[a-z][a-z0-9_]{1,63}`. A hint is shown only if every listed mod is loaded. Mod presence does not certify its version, gameplay, location availability or that its progression is complete.

Unknown fields are rejected, including `command`, `reward`, `unlock`, `price` and `url`. Fields are not coerced from numbers/booleans into strings. Newlines, tabs, ISO controls, Unicode format controls and Minecraft section-sign formatting are rejected. Use plain text. Invalid files are skipped with bounded server-log diagnostics; they do not disable other valid hints.

Limits: 256 accepted hints globally, six per item and 1024 input files validated per reload, processed in stable file-resource-ID order. Conditions are applied at display time, so inactive conditional hints still consume catalog/per-item capacity. Diagnostic output is capped at 32 messages of at most 512 characters. At most 13 author lines appear for an item: one authority disclaimer and two lines per hint. Reload replaces the immutable catalog atomically; removed definitions do not linger in books. No paid/progression state is stored in hints.

The report remains capped at 128 lines of 512 characters. If combined recipe/hint/shop text exceeds the cap, the first native overview lines, author provenance, shop hint and final native scope/limit notices are retained; omitted middle recipe details are marked. Hints are not allowed to silently push the report's authority warnings off the end.

The shipped hint for `school_equipment_complements:master_grimoire` points to its native universal recipe and required source-book tiers in the recipe browser. Third-party exploration, research, loot and trading hints must be supplied and verified by the pack author; none are invented from item names.

This extends #25 Modpack Author Toolkit and #1 Acquisition Planner, not completion of either system or certification of Yay Test Pack/Magic Play Test gameplay.
