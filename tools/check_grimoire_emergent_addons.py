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
assert "value.getMaxLevel()" in upgrade, "Upgrades no longer respect provider max level"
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
assert 'ArcaneHorizonsConfig.extendedInkId(rarity)' in materials
assert 'ForgeRegistries.ITEMS.containsKey(id)' in materials
assert 'if (item == Items.AIR) return 0;' in materials
assert 'if (!available(rarity)) return false;' in materials
assert 'case COMMON -> ItemRegistry.INK_COMMON.get();' in materials
assert 'default -> ItemRegistry.INK_COMMON.get();' not in materials, "Unknown rarity became Common Ink"
config=(p/"config/ArcaneHorizonsConfig.java").read_text(encoding="utf8")
assert "EXTENDED_RARITY_RULES" in config, "Missing optional tier tuning"
assert "EXTENDED_RARITY_INKS" in config, "Missing safe provider ink mapping"
assert "public static ResourceLocation extendedInkId(SpellRarity rarity)" in config
assert '"ancient=250,4,4,7"' in config
assert '"divine=500,5,5,9"' in config
assert '"mythic=900,6,6,12"' in config
assert "private static int nativeRarityIndex(SpellRarity rarity)" in config
assert 'Math.min(4, rarity.getValue())' not in config, "Extended rarities were clamped to Legendary"
assert "GrimoireData" in screen, "Current Grimoire screen contract lost"
print("Addon school/level/research/rarity/ink source guards passed; exact client provider tests still needed.")
