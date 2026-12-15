#!/usr/bin/env python3
"""Static safety contract for Living Academy sector playtest, not an in-game proof."""
from pathlib import Path
p=Path(__file__).resolve().parents[1]
root=p/"src/main/java/com/blueeyespark/schoolequipment"
sectors=(root/"gateway/LivingAcademySectors.java").read_text()
explore=(root/"gateway/LivingAcademyExploration.java").read_text()
commands=(root/"command/AcademyCommands.java").read_text()
arrival=(root/"gateway/GatewayArrival.java").read_text()
assert 'extends SavedData' in sectors
assert 'arcane_horizons_living_academy_sectors_v1' in sectors
assert 'LIMIT = 48' in sectors
assert 'if (built.contains(key))' in sectors
assert 'if (!emptySite(level, center))' in sectors
assert 'if (parent == null || !clearConnector' in sectors
assert 'level.getWorldBorder().isWithinBounds' in sectors
assert 'if(!state.is(Blocks.STONE_BRICKS) && !state.is(Blocks.PURPLE_STAINED_GLASS))' in sectors
assert 'setDirty()' in sectors
assert 'built.add(key)' in sectors
assert 'Cherry Courtyard' in sectors and 'Grand Library' in sectors
assert 'Forgotten Crypt' in sectors and 'Fire Foundry' in sectors
assert 'Blocks.CHERRY_LEAVES' in sectors and 'Blocks.FLOWERING_AZALEA' in sectors
assert 'built.size() % 5 == 0' in sectors
assert 'Blocks.ROOTED_DIRT' in sectors and 'Blocks.WATER.defaultBlockState()' in sectors
assert 'int start=(parent[0]==0 && parent[1]==0)?17:9;' in sectors
assert 'step==17 && Math.abs(cross)<=1' in sectors

assert 'private static boolean clearConnector' in sectors
assert 'private static void buildConnector' in sectors
assert 'public Result expandNear' in sectors
assert '@Mod.EventBusSubscriber' in explore
assert 'TickEvent.PlayerTickEvent' in explore
assert 'GatewayDimensionTravel.FORGOTTEN_REALM' in explore
assert 'existingAcademyOrigin' in explore and 'existingAcademyOrigin' in arrival
assert 'if (player.tickCount % 60 != 0)' in explore
assert 'Commands.literal("sectors")' in commands
assert 'Commands.literal("expand").requires(s -> s.hasPermission(2))' in commands
assert 'LivingAcademySectors.get(level).expand(level,origin)' in commands
print("Living Academy static safety, generation and commands contracts passed.")
