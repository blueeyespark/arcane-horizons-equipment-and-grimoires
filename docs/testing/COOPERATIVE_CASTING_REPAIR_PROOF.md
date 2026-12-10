# Cooperative casting repair proof

Apprentice Codex 1.0.0, Magic Team 2.3.1 and TempoNotTime 1.4.1 have an isolated pack-1 startup pass with Arcane Horizons 5.6.208-dev and a separate focused native composition check. Exact production archive hashes match across these two evidence runs. This is a local repair proof, not an installed restoration or completed shared runtime integration.

Five conflicting handlers were converted to cooperative operation wrappers. Only four existing class entries differ across the three proof archives; all resource entries and original methods remain. The Codex tooltip helper remains unchanged because it does not directly call the native fallback.

## Evidence

- Bytecode stack/type checks passed for 2,949 classes and 26,559 methods across the proof archives.
- Original native handler branches and exception cleanup scopes remain, including the Codex spellgun and Magic Team casting scopes.
- The prior title-screen startup passed in 375 seconds on Forge 47.4.10 / Iron 3.16.3. The focused casting/tooltip class-load check completed separately in 231 seconds; it does not count as a second startup pass.
- 1 later full-startup trial(s) timed out without confirmation. Those runs remain incomplete and are not counted as crashes or passes.
- Actual transformed Iron call graphs retain both addons' handlers in the cast, cooldown-check and active-spell tooltip entry points. This is checked from client exports, not substitute classes.

## Still required

The repair must move into the shared product before it can be considered a finished Arcane Horizons bridge. Do not publish these three proof archives as separate mod forks.

Functional tests must cover normal casts, commands, spellguns, quickcast cartridges, elemental bows, Tempo charge mode, simultaneous cooldown-bypass states, failure/exception cleanup, tooltips and multiplayer. Handler reachability does not prove the resulting policy is correct in every state.

No installed profile or saved world was changed. None of the 26 disabled copies is counted as restored by this proof. The other five Forge/Iron environments remain separate acceptance targets.

Evidence: `build\disabled-compatibility-status\casting-proof\ACCEPTANCE.json`.
