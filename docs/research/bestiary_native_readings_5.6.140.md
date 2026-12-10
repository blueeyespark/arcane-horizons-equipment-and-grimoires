# Bestiary native response readings - 5.6.140

This advances original #19; it does **not** finish demonstrated combat resistance/vulnerability evidence. Progress remains **17 core implementations built / 8 partial**, including #19.

Chapters > Discovery > Observed Bestiary > STUDY now freezes native traits and available Iron school coefficients for the server's aimed specimen. Values come directly from Iron's `DamageSources.getResist(target, school)` API. The report labels values below one as native resistance, above one as native vulnerability, one as native baseline and zero as a zero native multiplier. These labels describe the configured native engine response at study time, not final combat immunity, measured health-loss ratios or a species-wide conclusion. Other effects/providers can alter actual damage.

Existing aim, range, obstruction, actor and target validation remain. No client evidence or target identity is accepted. No damage is applied and no mastery, spells, items or rewards are granted. Restudying the same specimen preserves its first observation, including its original coefficients. Study a different specimen for a new frozen reading.

Each school is checked twice; changing, unresolved, nonfinite or negative native results are omitted. Inspection is bounded to 256 schools and 32 readings per specimen. Missing native support is explicitly unavailable, never treated as zero resistance. The UI retains per-specimen scrolling and explains the native-versus-combat distinction beside the values.

Bestiary format 2 adds strict immutable defense snapshots. Valid v1 specimens migrate with unknown coefficients, preserving their previous traits and identity. Unknown/future/malformed fields preserve the entire original Bestiary read-only, without exposing partial owners. The old six-argument specimen constructor remains and represents unknown readings.

Protocol 67 appends bounded defense fields to the existing correlated server snapshot. A 1024-reading packet budget retains every specimen and adds explicit omitted counts to transport-only copies; stored readings remain unchanged. The maximum supported canonical-ID fixture with 64 types and 512 specimens round-trips below 256 KiB. Incoming over-budget counts fail before allocating the claimed readings. Native values never arrive in a client request.

Verification: **1384/1384** required server tests passed, exit 0 and BUILD SUCCESSFUL (`build/verification-5.6.140.log`). New coverage includes actual native engine equality, vulnerability labels, unchanged health, unstable/nonfinite callbacks, frozen history, private ownership, v1 migration, strict corrupt-data preservation, wire correlation, maximum packet sizes and unknown-state wording. The only subsequent source change updates in-book help text; final packaging compiles that text without repeating the unchanged behavior suite.

Final packaging succeeded, exit 0 (`build/package-5.6.140-final.log`). Inspected jar metadata and production classes. SHA-256: `011737E2CBC934DF09AC786A14FE241E2EFF28C67D3D435579C0CC275133489E`. Installed and hash-verified in Magic Test, Yay Test Pack and Magic Play Test: exactly one active 5.6.140 jar and a verified `disabled_previous_versions/arcane_horizons_equipment_and_grimoires-5.6.139-before-5.6.140.jar.disabled` backup in each. Installer: `tools/install_5_6_140.ps1`.

Restart clients and use matching protocol-67 servers. No live clients were restarted or player saves modified. Live full-pack visual/input and multiplayer acceptance remain pending. #26/#27 remain queued.
