# Gateway Ritual / Forgotten Realm — Cross-Session Handoff (2026-12-12)

> **Status:** Design notes and test-build handoff only. This is **not** a claim that Gateway Java source, generated PNG textures, or compiled Gateway JARs are committed to this repository. The Gateway test builds were created as separate artifacts in ChatGPT conversations. **Owner decision (2026-12-11): the Forgotten Realm and gateway belong inside Equipment & Grimoires, not a separate mod.** Existing test JARs are not proof the full gateway sources/resources are checked in.

## Purpose
Keep the Arcane Horizons Gateway discussion accessible to both ChatGPT and VS Code/Codex so that changes made on either side can refer to the same explicit requirements. This is a living specification, not a substitute for source code or gameplay testing.

## Latest test-artifact sequence
- Test 10.5: previous preferred baseline for the ritual's existing blocks; subsequent edits should avoid regressing them.
- Test 12.3: nine ornate ritual altars.
- Test 12.4: convergence heart / central medallion.
- Test 12.5: portal ritual testing.
- Test 12.6: Forgotten Realm travel preview.
- Test 12.7: Forgotten Realm, nine biomes, glyph correction.
- Test 12.8: described in the conversation as a complete ritual-circle / Forgotten Realm test build. **Verify its exact contents against the JAR; do not assume a chat preview image automatically became an in-game texture.**

## Approved visual direction
- The ritual circle should be a detailed *continuous* arcane construction rather than a sparse central motif surrounded by a blank square or four large unconnected voids.
- Preserve the successful outer concentric rings, fine marks and overall layout.
- Preserve the *light/glowing opening at the very center*; it remains the activation focal point.
- Add symmetrical connected arcs, small glyphs, rings, decorative linking strokes and controlled cyan/purple/lavender highlights within the incomplete interior.
- Avoid large square-looking empty patches, accidental truncated connections, distracting random white dots, and overly bare star geometry.
- **Runestone blocks:** revert unnecessary visual changes to the approved 10.5 look; focus edits on the rune-item icon/symbol, its colored halo, and the ritual circle.
- **Runes:** color each school/symbol intentionally; a faint color around the icon is desired, consistent with the appearance and polish of established in-game runes.
- The screenshot of the sparse circle and the subsequent detailed generated reference picture were *design references*; the final texture should remain usable at Minecraft rendering scale, not merely look impressive enlarged.

## Portal test requirements
- Work on Minecraft Java 1.20.1 Forge.
- Activating the completed ritual should route the player to the *Forgotten Realm*, a distinct dimension, not just play an animation.
- The dimension should generate terrain and its intended nine biomes; validate world creation and actual arrival coordinates.
- Ensure a safe landing / non-suffocating arrival, deterministic return path to the original dimension, and sensible handling of blocked or missing portals.
- Activation and teleportation should be server-authoritative; test in single-player and multiplayer.
- Keep a clear distinction between **requested functionality** and **features actually demonstrated by the build**.

## Required acceptance test (in-game)
1. Install *one* Gateway test JAR (remove older duplicates); confirm correct Forge/MC versions and no duplicate mod IDs.
2. Load a fresh test world with logs enabled and check textures on the circle, runestone blocks and rune items at normal zoom.
3. Check that no square-shaped gaps or disconnected inner strokes remain; central focal glow and outer rings must remain intact.
4. Construct the ritual and confirm intended runestone locations and activation conditions.
5. Trigger the gateway; observe feedback, cooldown and teleport timing.
6. Verify the target dimension identifier, terrain, nine biome registrations, safe landing, and persistence after reload.
7. Return to the Overworld; verify coordinates/return anchor and retry after relaunch.
8. Repeat on a dedicated server and inspect errors/warnings. Record game version, Forge version, exact JAR, and crash/log snippet.

## Working agreement / synchronization
- Maintain **this document** and the linked long-term roadmap as shared, version-controlled design intent in this repository.
- Do not treat PNG previews as proof of packed texture assets.
- Integrate the gateway/dimension Java and resource sources into this shared Equipment & Grimoires codebase under its existing product ID and normal Forge build, then verify reproducible builds before calling the sources 'synced'.
- Record future modifications as dated decisions, open problems and validated results. Do not overwrite approved features while fixing adjacent art.
- Do not substitute generated JARs or preview pictures for editable source code; retain test build provenance and pack integration notes.
- **Resolved:** Equipment & Grimoires is the owner-designated home. Gateway is an integrated feature, not a new separately published mod. See [the future-features roadmap](FUTURE_PLANS.md).
