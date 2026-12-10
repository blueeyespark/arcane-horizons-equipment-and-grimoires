# Field Research datapacks

Definitions live at `data/<namespace>/arcane_horizons/field_research/<path>.json`; their ID is
`<namespace>:<path>`. Arcane Horizons supplies `school_equipment_complements:survey` and
`school_equipment_complements:defend` as safe fallbacks. Datapacks can override either one or add
up to 512 definitions.

```json
{
  "objective": "survey",
  "title": "Leyline Cartography",
  "description": "Chart distinct cells around the anomaly.",
  "radius": 18.0,
  "required_progress": 40,
  "lifetime_ticks": 72000,
  "insight_reward": 35
}
```

`objective` is currently `survey` or `defend`. Radius is clamped to 1–256 blocks, progress to
1–100000, lifetime to 0–30 Minecraft days (`0` never expires), and Insight to 0–100000. Text is
bounded as well. Invalid files are logged and ignored without removing the built-in definitions.

Operators may start a definition using its full ID in the existing command:

`/arcane_horizons field start my_pack:leyline_cartography irons_spellbooks:fire 40 60`

Legacy `survey` and `defend` command arguments still resolve to Arcane Horizons' built-ins. Active
sites persist their definition ID; if a datapack later removes it, the matching built-in behavior is
used safely according to the site's persisted objective type.
