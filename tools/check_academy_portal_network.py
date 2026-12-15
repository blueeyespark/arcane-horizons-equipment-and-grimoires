#!/usr/bin/env python3
"""Static contracts for shared Gateway links and safe navigation.
Does not substitute for Forge GameTests or two-player save/reload testing.
"""
from pathlib import Path
root=Path(__file__).resolve().parents[1]/"src/main/java/com/blueeyespark/schoolequipment"
link=(root/"gateway/AcademyPortalLinks.java").read_text()
travel=(root/"gateway/GatewayDimensionTravel.java").read_text()
veil=(root/"gateway/GatewayManaRitual.java").read_text()
cmd=(root/"command/AcademyCommands.java").read_text()
sectors=(root/"gateway/LivingAcademySectors.java").read_text()
for token in (
    "extends SavedData", "entranceChambers", "discoveredOverworldExits",
    "public static GateId identify", "java.util.ArrayDeque<BlockPos>",
    "seen.size()<=128", "public boolean assignIfAbsent", "setDirty()",
    "public boolean rememberExit", "putLong(\"feet\",feet.asLong())",
):
    assert token in link, token
assert "GatewayDimensionTravel.onPortalCollision(player, pos)" in veil
assert "public static void onPortalCollision(ServerPlayer player, BlockPos touchedVeil)" in travel
assert "AcademyPortalLinks.get(realm)" in travel
assert "links.assigned(gate.source())" in travel
assert "links.assignIfAbsent(gate.source(), resolved.proposedChamberId())" in travel
assert travel.index("if (player.serverLevel() != realm) return;") < travel.index("links.assignIfAbsent")
assert "existingChamber" not in travel, "Per-player room choice must not control source portal routing"
assert "public static boolean recallToAcademy(ServerPlayer player)" in travel
assert "public static void requestReturnHome(ServerPlayer player)" in travel
assert "leaveViaDiscoveredPortal" in travel
assert "links.rememberExit(gate.source(),landing)" in travel
assert travel.index("if(player.serverLevel()!=world) return;") < travel.index("links.rememberExit")
assert "findSafe(world,target)" in travel
for command in ('"recall"','"leave"','"links"'):
    assert f"Commands.literal({command})" in cmd, command
assert "GatewayRunestones.GATEWAY_VEIL.get().defaultBlockState()" in sectors
assert "Forgotten Crypt" in sectors
sigil=(root/"gateway/AcademyRecallSigilItem.java").read_text()
registry=(root/"gateway/GatewayRunestones.java").read_text()
resources=Path(__file__).resolve().parents[1]/"src/main/resources"
assert 'public final class AcademyRecallSigilItem extends Item' in sigil
assert 'GatewayDimensionTravel.recallToAcademy(server)' in sigil
assert 'ACADEMY_RECALL_SIGIL = ITEMS.register("academy_recall_sigil"' in registry
import json
recipe=json.loads((resources/"data/school_equipment_complements/recipes/academy_recall_sigil.json").read_text())
model=json.loads((resources/"assets/school_equipment_complements/models/item/academy_recall_sigil.json").read_text())
lang=json.loads((resources/"assets/school_equipment_complements/lang/en_us.json").read_text())
assert recipe["result"]["item"]=="school_equipment_complements:academy_recall_sigil"
assert model["parent"]=="minecraft:item/generated"
assert lang["item.school_equipment_complements.academy_recall_sigil"]=="Academy Recall Sigil"

print("Portal identity, shared destination persistence, safe recall, discovered exit contracts passed.")
