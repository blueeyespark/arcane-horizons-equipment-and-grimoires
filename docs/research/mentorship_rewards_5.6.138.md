# Mentorship rewards — 5.6.138

This closes the explicit bounded-reward implementation gap in original #23. Existing Finisher/Marksman lesson consent, private baselines, new matching practical proof, revisions and non-resettable completed citations remain intact.

After completion, the middle action changes from REVIEW to CLAIM +25 (mentor) or CLAIM +15 (student). Hold Shift to claim. The summary shows the player's award; the report explains availability and anti-farming limits. CLAIMED is disabled. Each participant claims independently, with a carried identified Master Grimoire and a living non-spectator actor; a nearby partner is needed for consent/review, not for collecting a previously completed award.

The award is one-time per player, world, role and trial kind. A mentor teaching additional students in the same kind does not get additional payouts. A former student can later earn the distinct mentor award; each kind has independent receipts. With the two current kinds the maximum is 50 for mentoring plus 30 for studying per player/world. Switching books, duplicating a click, reloading or repeating the citation cannot repeat these awards. No native mastery, spells or permissions are granted. Insight updates use the existing economy record and Grimoire sync.

Claims stage book changes and validate balance capacity before committing a receipt. Unsupported book/economy data, wrong items, stale revisions, nonparticipants and incomplete lessons cannot pay. Overflow keeps the reward available. Receipts name a retained completed lesson, its actor, role and kind; malformed, duplicate, forged or future storage is preserved read-only. Like existing contract claims, this is server-thread staged state, not an atomic transaction across a process crash between Minecraft's separate world and player-inventory save files.

Mentorship save format 3 adds strict reward receipts. Version 1/2 lessons migrate retaining consent, baseline, proof and revisions, with no invented receipts. Network protocol 66 adds CLAIM intent and bounded claimed-row IDs to the correlated snapshot. Old constructor overloads remain for source compatibility; clients/servers need matching protocol versions.

Verification: first full regression run passed **1362/1362** tests; final run passed **1364/1364**, exit 0 and BUILD SUCCESSFUL (`build/verification-5.6.138-final.log`). The final run includes student-to-mentor progression and independent lesson-kind receipt cases.

Inspected jar metadata and the updated production classes. SHA-256: `AC7F142A5D874D68C5743C90F8EF00798B2C27D82F5D0BBD2316DA9E95B45F82`. Installed and hash-verified in Magic Test, Yay Test Pack and Magic Play Test; exactly one active 5.6.138 jar and a verified `disabled_previous_versions/arcane_horizons_equipment_and_grimoires-5.6.137-before-5.6.138.jar.disabled` backup in each. Installer: `tools/install_5_6_138.ps1`.

Restart clients and use matching protocol-66 servers. Live two-player and full-pack visual acceptance remain pending; no live clients were restarted or player saves modified.
