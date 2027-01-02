#!/usr/bin/env python3
"""The Great Eight first expedition static source contracts (not a runtime proof)."""
from pathlib import Path
p=Path(__file__).resolve().parents[1]
root=p/"src/main/java/com/blueeyespark/schoolequipment/gateway"
journal=(root/"ForgottenAcademyJournals.java").read_text()
outpost=(root/"ForgottenAcademySettlementFeature.java").read_text()
catacombs=(root/"ForgottenAcademyCatacombs.java").read_text()
assert 'Items.WRITTEN_BOOK' in journal
assert 'Component.Serializer.toJson' in journal
assert 'public static ItemStack libraryNotice()' in journal
assert 'public static ItemStack buriedJournal()' in journal
for school in ("Fire","Ice","Lightning","Holy","Blood","Evocation","Ender","Nature"):
    assert school in journal, school
assert 'Veiled Athenaeum' in journal
assert 'Night of Severance' in journal
assert 'The records conflict' in journal
assert 'Arcane Chalk' in journal
assert 'northern line' in journal
assert 'GatewayRunestones.ARCANE_CHALK.get()' in outpost
assert 'ForgottenAcademyJournals.libraryNotice()' in outpost
assert 'ForgottenAcademyJournals.buriedJournal()' in catacombs
assert 'new ResourceLocation' in catacombs or 'new net.minecraft.resources.ResourceLocation' in catacombs
assert '"irons_spellbooks","common_ink"' in catacombs
assert 'commonInk!=Items.AIR' in catacombs
assert 'center.offset(2, 0, -8)' in outpost
assert 'origin.offset(-2, -8, 5)' in catacombs
assert 'ForgottenAcademyCatacombs.generate(world, center)' in outpost
assert 'Blocks.FLOWERING_AZALEA' in outpost
encounter=(root/"ForgottenAcademyEncounter.java").read_text()
assert 'irons_spellbooks","necromancer' in encounter
assert "SpawnerBlockEntity" in encounter
assert 'SpawnData' in encounter and 'SpawnCount' in encounter
assert 'MaxNearbyEntities' in encounter
assert 'EntityType.SKELETON' in encounter
assert 'ForgottenAcademyEncounter.placeArchiveGuardian' in catacombs
assert 'origin.offset(-2,-8,8)' in catacombs
assert 'origin.offset(2,-8,9)' in catacombs
assert 'origin.offset(-4,-6,7)' in catacombs
assert 'origin.offset(4,-6,10)' in catacombs
assert 'ForgeRegistries.ENTITY_TYPES.containsKey(NECROMANCER)' in encounter
print("Focused Great Eight -> garden -> underground Ninth School clues are wired.")
