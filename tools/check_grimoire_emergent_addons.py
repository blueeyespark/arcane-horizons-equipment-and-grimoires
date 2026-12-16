#!/usr/bin/env python3
"""Reject silent hard-coded spell caps, absent addon tier ink fallback and research bypass.
Static guard only; runtime provider acceptance is still mandatory.
"""
from pathlib import Path
p = Path(__file__).resolve().parents[1]/"src/main/java/com/blueeyespark/schoolequipment"
screen=(p/"client/MasterGrimoireScreen.java").read_text(encoding="utf8")
materials=(p/"grimoire/GrimoireUpgradeMaterials.java").read_text(encoding="utf8")
upgrade=(p/"network/UpgradeGrimoireSpellPacket.java").read_text(encoding="utf8")
catalog=(p/"grimoire/GrimoireCatalog.java").read_text(encoding="utf8")
school=(p/"school/SchoolFeatureRegistry.java").read_text(encoding="utf8")
assert "spell.getMaxLevel()" in upgrade, "Upgrades no longer respect provider max level"
assert "NativeSpellLearning.requiresLearning(value)" in upgrade, "Native research precondition removed"
assert "!value.isLearned(context.getSender())" in upgrade, "Native learning bypassed"
assert "GrimoireUpgradeMaterials.has(context.getSender(), targetRarity)" in upgrade, "Tier ink gate removed"
assert "GrimoireUpgradeMaterials.consume(context.getSender(), targetRarity)" in upgrade, "Tier ink not spent"
assert "value.getRarity(current + 1)" in upgrade, "Upgrade costs ignore actual next-level rarity"
assert "SpellRegistry.REGISTRY.get().getValues()" in catalog, "Spell registry stopped being dynamic"
assert "spell.isEnabled()" in catalog, "Disabled spells no longer filtered"
assert "IronSpellBridge.INSTANCE.schools()" in school, "Addon school discovery missing"
for ink in ("mythic", "ancient", "divine"):
    assert ink in materials, ink
assert 'new ResourceLocation("beyond_legendary", name + "_ink")' in materials
assert 'return ForgeRegistries.ITEMS.containsKey(id)' in materials
assert 'if (item == Items.AIR) return 0;' in materials
assert 'if (!available(rarity)) return false;' in materials
assert 'case COMMON -> ItemRegistry.INK_COMMON.get();' in materials
assert 'default -> ItemRegistry.INK_COMMON.get();' not in materials, "Unknown rarity became Common Ink"
assert "GrimoireData" in screen, "Current Grimoire screen contract lost"
print("Addon school/level/research/rarity/ink source guards passed; exact client provider tests still needed.")
