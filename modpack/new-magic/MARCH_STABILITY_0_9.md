# March target: New Magic Mod Pack 0.9

Minecraft 1.20.1, Forge 47.4.28, Iron Spells 3.16.4 and IronsLib 2.4.0. This is the March end-goal pack; other reference profiles remain unchanged.

## Reported crashes and repairs

- December 15 12:21 FML: five addons required Forge 47.4.16?47.4.22 while launcher used 47.4.10. Both the profile loader and the matching CurseForge agent cache entry now select the installed 47.4.28 runtime. Shared repair preserves every other profile record and backs up both local files.
- December 15 13:32 / 13:34 server: Magic Team 2.3.1 calls `com.gabri.babel.core.util.BabelTeamSupport`, but Babel Core was absent. Add official Babel Core 2.0.0; verified its archive contains the exact required class. Preserve Magic Team and Acolyte.
- December 15 13:50 client: rendering a Restrictions manuscript with `SchoolId: origin_and_finality:finality` crashes because its display style has no text colour. Arcane Horizons owns a guarded optional transform of the one `Objects.requireNonNull` call in `SchoolContainer.getSchoolColour()I`. Preserve existing colours and use neutral white only when absent. Research rules, school identities and provider archives are unchanged.

## Owner additions retained

Adv's Spells Arts, Alshanex Familiars 4.1.2, FamiliarsLib 1.11, Goety Iron Twilight, Homo Sapiens Dormant Magic, Hyper and Hiei's Shenanigans 1.1.2, Iron's Pockets, ISS Ponder, Scrollkeeper's Satchel, Somake Spells 1.1.0. Familiars 4.1.2 explicitly requires library 1.11. Superseded Familiars 4.1.0, library 1.9 and Somake 1.0.9 are backed up outside active mods.

## Preservation and acceptance

Keep original addon jars. Native compatibility belongs inside Arcane Horizons. Preserve saves, custom controls and existing world configuration. The five-item medieval rule remains reversible. Historical reports remain under `history/`.

Native colour and policy regression, native 127-test suite, full-pack client results, exact hashes and installation state are recorded in `VERIFICATION.json`. A metadata scan alone cannot establish runtime compatibility. Multiplayer, long-session performance, addon spell/AI combinations, structures and saved-world migration still require gameplay acceptance. Prior 0.8 had 55 optional recipe parse failures and slow JEI setup; retain those as follow-up until measured again.

Wind attunement during creation and afterward remains issue #5. Gateway safe return, shared grimoire/storage/orb progression, Forgotten Realm terrain, academy/sanctuary trials and future world content remain in CURRENT_PROGRESS.md; this crash repair does not mark those pending gameplay checks complete.

## Full-pack follow-up measured on this snapshot

The current client reports the same 55 optional recipe diagnostics as 0.8. Somake 1.1.0 cannot reflect the production `attributeModifiers` field for several optional Born in Chaos effect adjustments; the errors are caught, but those adjustments are not verified. Thaumic Strike 2.0.3 retains its nonfatal ResourcePackInfo warning. Keep both addons installed and track repairs separately. JEI indexing remains expensive; a live thread sample shows active recipe collection rather than establishing a deadlock. Final timings and screen checks belong in VERIFICATION.json.

A full disk blocked handoff packaging. Evicted only 673 redundant workspace staging copies (3,443,738,143 bytes), after proving each hash is retained in the installed roster or previous full handoff archive. No player files, installed mods, backups or prior handoff archives were removed.
