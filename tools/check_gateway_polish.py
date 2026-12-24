#!/usr/bin/env python3
"""Gameplay polish safety contracts for the development branch.

These checks run before expensive Forge compilation. Real Forge GameTests
still exercise the behavior; do not mistake source checks for a playtest.
"""
from pathlib import Path

root = Path(__file__).resolve().parents[1]
gateway = (root / "src/main/java/com/blueeyespark/schoolequipment/gateway/GatewayRunestones.java").read_text()
chalk = (root / "src/main/java/com/blueeyespark/schoolequipment/gateway/ArcaneChalkItem.java").read_text()
client = (root / "src/main/java/com/blueeyespark/schoolequipment/gateway/GatewayVisualClient.java").read_text()
ritual = (root / "src/main/java/com/blueeyespark/schoolequipment/gateway/GatewayManaRitual.java").read_text()
assert "canResetPortal(player2, level, center)" in ritual, "Reset can mutate protected areas"
assert ritual.count("canResetPortal(player2, level, center)") >= 2, "Activation must also check protection before mana use"
assert "caster == null || caster.serverLevel() != level2" in ritual, "Portal can open after ritual caster disconnects"
assert "!canResetPortal(caster, level2, center)" in ritual, "Portal ignores claim changes during six-second animation"
assert ritual.index("The Gateway ritual cannot create a portal") < ritual.index("data.setMana("), "Do not charge mana for denied build"
assert "!player.mayInteract(level, focus)" in ritual
assert "!player.mayInteract(level, pos)" in ritual
assert "event.setCancellationResult(InteractionResult.FAIL)" in ritual
assert "attuneOnlyClicked(level, pos, state)" in gateway, "Runestone charging no longer targets only the clicked altar"
assert "!player.mayInteract(level, pos)" in gateway
assert "!player.mayUseItemAt(pos, hit.getDirection(), held)" in gateway
assert gateway.index("You cannot attune a runestone") < gateway.index("held.shrink(1)"), "Runestones must authorize before spending the offering"
assert "for (int dx = -24; dx <= 24" not in gateway, "Unbounded rune scanning or free neighbor attunement returned"
assert "held.shrink(1)" in gateway, "Survival rune offering must still cost a valid rune"
assert "supportsGeometricStroke(selectedSchoolId(stack))" in chalk, "Addon geometry could silently fall back to Fire"
assert "if (prior.equals(mark)) return InteractionResult.CONSUME;" in chalk, "Repeated identical chalk writing wastes durability"
assert "RegisterColorHandlersEvent.Item" in client, "Held chalk school-color handler disappeared"
assert "RegisterColorHandlersEvent.Block" in client, "Floor chalk school-color handler disappeared"
print("PASS: bounded rune offerings, addon ink safety, no-op chalk protection and paired item/floor tints.")
