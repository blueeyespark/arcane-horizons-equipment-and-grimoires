# Grimoire chapter and presentation pass — 2026-10-25

The supplied screenshots show large empty pages, undifferentiated full-width navigation buttons, clipped instructions and a Relic Ledger service/tab collision. This pass addresses those concrete issues and establishes shared presentation for all 28 existing secondary screens. It does not declare the complete original 25-system scope finished.

References: reviewed local Atlas/Almanac architectural scans and inspected the installed Atlas 1.88.0 / Almanac 1.0.1 GUI asset organization. Their chapter-oriented presentation and connected player tasks informed the structure. All new furniture, layout and navigation code is original. No reference assets or private progression data were copied, and neither mod is a new dependency.

## Player flows

- Main Grimoire sidebar CHAPTERS > opens the directory; Contracts also has CHAPTERS. Discovery groups Bestiary, Case Files, Leads and Places. Practice groups Contracts, Trials, Training, Cooperative Research and Mentorship. Collections groups Notebook, Shared Library, Appraisal, Restoration and Trophies. Cards carry vanilla item icons and short descriptions, with paging and two columns at wide supported scales. Existing Build Planning, shop and map entrypoints remain available.
- Every secondary page uses shared book furniture and restrained button rendering, including distinct hover, selected and unavailable states where supplied by the original controls. Wider windows gain an outside reading margin. Transparent map hit targets remain transparent and keep their existing input behavior.
- Empty records show bounded explanatory cards rather than only clipped one-line notices. Build Planning calls the initial action CREATE PLAN, then retains the existing named-plan editor and server-owned save flow.
- Contract cards can be clicked outside the accept/claim action to open a read-only, scrollable frozen report. Hovering provides a short instruction. No claim is performed by the reader. Opening child pages clears pending/painted request state; returning refreshes evidence. Parent Grimoire state/catalog quotes are invalidated after chapter service navigation.
- Relic Appraisal and Restoration now occupy header positions separate from CATALOG/ORBS/ADDONS/CONFLICTS. Hit areas match new positions. Trophies has a safe resize fallback instead of constructing an invalid tiny viewport.

## Verification and remaining work

Protocol remains 59; no packet, save format, reward, item or normal villager behavior changes. New chapter geometry checks cover compact/wide card bounds, paging reachability, column spacing and unusable viewports. Final combined verification and deployment evidence follows below.

This is a broad presentation foundation, not a claim that every page has passed visual acceptance. Check both full packs at multiple GUI scales: directory cards and keyboard focus; return chains; empty and populated lists; long labels; contract details and claims; Ledger tabs and services; trophy fallback; map hit targets; notebook annotations and shared-library actions. Future polish can build individual richer chapter content on this common frame without scattering another set of unrelated screens.

Final combined build exited 0; **1242/1242 required GameTests passed**. Earlier intermediate runs passed before final navigation refresh repairs, and the complete suite was rerun on the final source. New tests exercise chapter geometry and reachability rather than only checking implementation constants. Log: `build/verification-5.6.121.log`; server result: `run-game-tests/logs/latest.log`.

Dependency-ID presence audits passed in Yay Test Pack (154 top-level/155 nested jars; 231 IDs; 167 mandatory declarations) and Magic Play Test (299/156; 322 IDs; 413 declarations). No claim of full client loading, mixin/version compatibility or gameplay acceptance follows from these audits.

Installed and verified in Magic Test, Yay Test Pack and Magic Play Test. Active SHA-256: `3073F29628ABB1637A3F294442E4C92D8738D1B0B03447FB7728D1067021FB0F`. Previous 5.6.120 is preserved in each `disabled_previous_versions/arcane_horizons_equipment_and_grimoires-5.6.120-before-5.6.121.jar.disabled`, hash `7AA85D8777CD244E4B89BA5BE56943048B8DCE102F2F1000CDEA61590818E7C3`. Restart clients to see new presentation; separately update multiplayer servers to the matching release. No live screenshots or interactive visual acceptance were performed by this pass.
