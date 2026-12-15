#!/usr/bin/env python3
"""Gateway capital migration + addon extension contract (static; runtime pending)."""
from pathlib import Path

root=Path(__file__).resolve().parents[1]
java=root/"src/main/java/com/blueeyespark/schoolequipment"
ward=(java/"gateway/AcademyGatewayWard.java").read_text()
arrival=(java/"gateway/GatewayArrival.java").read_text()
travel=(java/"gateway/GatewayDimensionTravel.java").read_text()
catalog=(java/"gateway/AcademyAddonExtensions.java").read_text()
mod=(java/"ArcaneHorizons.java").read_text()

for name in ("library_gate","observatory_gate","garden_gate","workshop_gate"):
    assert f'new Chamber("{name}"' in ward, name
assert 'GatewayRunestones.GATEWAY_VEIL' in ward
assert 'public static boolean canBuild' in ward
assert 'level.getWorldBorder().isWithinBounds(p)' in ward
assert 'AcademyGatewayWard.CHAMBERS' in arrival
assert 'AcademyGatewayWard.canBuild(realm, center)' in arrival
assert 'AcademyGatewayWard.build(realm, center)' in arrival
assert 'data.academyLayoutVersion = 1' in arrival
assert 'tag.putInt("AcademyLayoutVersion", academyLayoutVersion)' in arrival
assert 'data.academyLayoutVersion = tag.getInt("AcademyLayoutVersion")' in arrival
assert 'if (data.academyLayoutVersion < 1)' in arrival
assert 'if (data.center != null)' in arrival
assert 'return null;' in arrival.split('if (data.center != null)',1)[1].split('for (int attempt',1)[0]
assert 'GatewayDimensionTravel.safeFeet(realm, candidate)' in arrival
assert 'if (assignedChamberId != null && !assignedChamberId.isBlank())' in arrival
assert 'return new Arrival(publicFeet, null, true)' in arrival
assert 'resolved = GatewayArrival.resolveForPlayer' in travel
assert 'AssignedGatewayChamberId' in travel
assert 'if (player.serverLevel() != realm) return;' in travel
assert travel.index('if (player.serverLevel() != realm) return;') < travel.index('links.assignIfAbsent(gate.source(), resolved.proposedChamberId())')
assert 'AcademyPortalLinks.get(realm)' in travel
assert 'AcademyPortalLinks.identify(player.serverLevel(), touchedVeil)' in travel
assert 'data.put("return", ticket);' in travel
assert 'data.remove("return")' in travel
assert 'data.remove("cooldown")' in travel

assert 'SimpleJsonResourceReloadListener' in catalog
assert 'MAX = 256' in catalog
assert 'SchoolFeatureRegistry.find(extension.school()).isEmpty()' in catalog
assert 'ModList.get().isLoaded(extension.requiredMod())' in catalog
assert 'not generated' in catalog
for kind in ("ACADEMY_STUDIO","SECRET_ROOM","ACADEMY_DUNGEON","TRIAL_CHAMBER","UNDERCROFT"):
    assert kind in catalog, kind
assert 'event.addListener(com.blueeyespark.schoolequipment.gateway.AcademyAddonExtensions.INSTANCE)' in mod
commands=(java/"command/AcademyCommands.java").read_text()
assert 'Commands.literal("academy")' in commands
assert 'Commands.literal("chamber")' in commands
assert 'Commands.literal("addons")' in commands
assert 'GatewayDimensionTravel.assignedChamber(player)' in commands
assert 'AcademyCommands.register(event)' in mod
print("Academy chamber/save safety and addon extension catalog source contracts passed.")
