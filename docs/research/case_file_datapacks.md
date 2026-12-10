# Arcane Case File datapacks

Put JSON definitions at `data/<namespace>/arcane_horizons/case_files/<name>.json` in a normal server datapack. The case ID is `<namespace>:<name>`. Run `/reload`, then REFRESH Case Files. The server sends current bounded definitions; clients do not need a duplicate datapack.

```json
{
  "title": "A practical investigation",
  "question": "Can your research and observations support this conclusion?",
  "revision": 1,
  "steps": [
    {
      "kind": "contract",
      "subject": "school_equipment_complements:marksman_citation",
      "instruction": "Cite completed Spell Marksman proof on the contract board."
    },
    {
      "kind": "creature_types",
      "target": 2,
      "instruction": "Study two different creature types in your own Bestiary."
    }
  ]
}
```

A case has one to four ordered evidence steps. Supported kinds are `contract` (one actor-owned currently available accepted/completed contract, exact `subject`, target 1), `creature_types` (the actor's distinct recorded Bestiary types), and `specimens` (the actor's distinct recorded specimen UUIDs). Non-contract steps must omit `subject` or use an empty string. Their target is an integer from 1 through 64. Target defaults to 1. Contract references can use the existing unnamespaced built-ins (`practice`, `discoveries`, `fieldwork`) or canonical namespaced IDs. Case files do not infer that a referenced contract exists; unavailable evidence simply cannot advance the step.

Title is plain text up to 64 characters, question up to 256 and each instruction up to 192. Revision defaults to 1 and must be a positive integer. Counts/revisions cannot be strings, booleans or fractions. Unknown root/step fields, unsupported evidence kinds, formatting/control text, commands, rewards, coordinates and alleged unlocks are rejected instead of silently ignored. Files are isolated: an invalid case does not remove other valid cases.

The three existing built-ins are reserved and cannot be replaced by these files: `school_equipment_complements:field_safety_dossier`, `school_equipment_complements:spell_research_dossier`, and `school_equipment_complements:practical_field_dossier`. They retain their original rules. The shipped `school_equipment_complements:applied_research_dossier` is an authored four-step example loaded through this listener and can be replaced by normal datapack resource priority.

The live catalog contains at most 16 cases including reserved built-ins. At most 128 author files are considered in namespaced-ID order; diagnostics are plain and bounded to 32 lines of 192 characters. Published catalogs are immutable and replaced atomically after reload. Empty reloads remove current authored rules while keeping the reserved built-ins.

Accepting a case freezes its complete definition in the private saved dossier. Changing/removing any accepted rule (including wording or revision) archives that frozen case and pauses edits, preserving its original proof and closure across save/reload. Restoring the exact definition restores availability. No catalog reload clears saved progress or rewrites citations. Case save/wire shape remains unchanged.

REVIEW reads the actor's own authoritative contract/Bestiary records; a case cannot supply its own evidence, grant spells/mastery/Insight, populate the Bestiary or execute commands. CLOSE only retains a completed dossier. The author format does not yet support alternative evidence branches, clue graphs, conditional endings, world-generated investigations, direct trial evidence or case rewards. These remain original #20/#25 scope rather than implied features.
