# Active integration repairs, November 17

These findings are separate from the 24 quarantined addon copies in ten remaining repair groups. Removing a warning is not proof of gameplay compatibility.

## Shoulder Surfing / Iron scroll use

Original `shoulder_surfing_irons_spells_integration-0.0.8-mc1.20.1-forge.jar` declares `shoulder_surfing_irons_spells_integration.mixins.refmap.json`, but contains only `shoulder_surfing_irons_spells_integration.refmap.json`. Its `ScrollMixin.onUse` requests the Mojmap `use` selector. Production native Scroll uses `m_7203_`, so the missing reference map prevents injection.

The shared product supplies the missing resource path with the original author's exact JSON mapping. It does not edit the foreign archive, change its handler body, lower injection requirements, or add a second callback. `tools/check_shoulder_scroll_refmap.py` verifies the original packaging defect and exact use-method descriptor against all six selected native Iron archives.

Runtime acceptance must include an actually transformed Scroll export checked with `tools/compatibility/VerifyShoulderScroll.java`: the native use method must invoke the original handler exactly once, and that handler must retain the original camera callback. Existing pre-repair exports are negative controls. Camera behavior in a live world remains a separate test, including inspection of the author's original side check.

The original handler returns when `Level.isClientSide()` is true, then calls the client camera helper otherwise. `onUseScrollItem()` delegates to `lookAtCrosshairTargetIfShoulderSurfing()`. This side check has been preserved, not certified as correct. Exercise scroll use on an integrated server and a remote dedicated server before claiming camera behavior compatibility; callback reachability alone cannot establish it.

**214 result:** all 2,048 native fixture tests passed, both native artifacts passed packaged checks, and the exact pack-1 runtime reached title and fresh-world setup in 482 seconds. Its exported Scroll passes the original callback reachability verifier; the 212 broken export is rejected. `build/shoulder-scroll-refmap/ACCEPTANCE.json` records the exact inventory and scope. Release 214 is installed across all six profiles with zero unexpected product differences. Full-pack startup for packs 2–6 and live camera behavior remain pending.

## Esoteric / Iron Restrictions imbued slots

Esoteric 1.3.71's `AbstractSpellImbuedCompatMixin` has priority 500. Its null-safe `SpellSlot.getSpell` wrapper targets `irons_Restrictions$isSpellImbued`, a helper merged by Iron Restrictions 1.4.0 at priority 1000. Mixin rejects injection into the higher-priority merged method. The original Restrictions helper iterates `ISpellContainer.getAllSpells()` and dereferences each slot without a null check. Esoteric's wrapper returns null for null slots and otherwise delegates to the original operation.

No repair is claimed yet. Any priority/order or call-site composition repair needs a native transformed AbstractSpell proof plus null-slot and valid-slot behavior checks. Keeping `require=0`, suppressing the warning, or removing the wrapper would leave the null-slot failure unresolved. Other Restrictions learning/rarity policies must remain intact.
