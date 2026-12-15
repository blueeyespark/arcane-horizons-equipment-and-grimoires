# New Magic Mod Pack - expanded runtime repair 0.7.0

Minecraft **1.20.1**, Forge **47.4.28**, Iron's Spells **3.16.4**, IronsLib
**2.4.0**. This build retains the owner's expanded addon roster and supplies its
missing dependencies. Restart CurseForge before launching the updated profile
so it reloads the new Forge selection.

Patchouli is updated to 85 and Hazen's watered-down edition to 1.1.2 for the new
Soul Mysticism and Recolor requirements. Lodestone, LDLib, Photon, Vampirism,
Occultism, SmartBrainLib and Modonomicon complete the required partner bundle.
Older replaced archives are backed up under `pack-backups/runtime-repair-*`.
Player saves, existing mod configs and custom controls are preserved.

Arcane Horizons Gateway 15 contains cooperative Star Guardian/Apothic armor and
Iron Spell Soul mana-cost hooks, Bookbinder's JEI API adapter, a Spirit Mediumship
renderer fallback, Osmium's single-attribute curio adapter, manuscript recipe IDs
that distinguish addon school namespaces, and cooperative Origin/Fortune scroll
rarity tooltips. The original addon
archives and their normal configuration files are not patched by these hooks.

The optional medieval equipment rule remains available through the operator
commands `/arcane-medieval status`, `/arcane-medieval on` and
`/arcane-medieval off`. This pack's own defaultconfig enables it for new worlds;
existing worlds retain their own server setting. Saved items are preserved.

Iron remains the main magic system. Collect scrolls and earn Grimoire access;
loading an addon does not mean every spell is learned or every rune attunement
has been implemented. The mod list is an expanded development roster. Actual
casts, summoned-entity rendering, balance, saved-world migration, multiplayer and
world-generation coverage still require playtesting after startup.

Thaumic Skyfall's Iron integration 2.0.3 has an upstream resource-pack metadata
warning. Forge allows proceeding to the main menu; the original archive is kept
intact. This warning is separate from the repaired dependency loading failures.

The expanded Iron recipe catalogue can take several minutes to index in JEI
after entering a world. The client can appear unresponsive during that step.
JEI startup performance remains a follow-up optimization; let indexing finish.
