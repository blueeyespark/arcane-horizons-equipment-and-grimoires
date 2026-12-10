package com.blueeyespark.schoolequipment.registry;

import com.blueeyespark.schoolequipment.grimoire.MasterGrimoireItem;
import com.blueeyespark.schoolequipment.item.AccessorySlotUpgradeItem;
import com.blueeyespark.schoolequipment.item.ArcaneInsightCrystalItem;
import com.blueeyespark.schoolequipment.item.EldritchArmorItem;
import com.blueeyespark.schoolequipment.item.SchoolSpellBook;
import com.blueeyespark.schoolequipment.item.StormboundCodexItem;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import java.util.List;

public final class ModItems {
   public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "school_equipment_complements");
   public static final RegistryObject<Item> STORMBOUND_CODEX = ITEMS.register("stormbound_codex", StormboundCodexItem::new);
   public static final RegistryObject<Item> FORBIDDEN_GRIMOIRE = ITEMS.register("forbidden_grimoire", () -> new SchoolSpellBook(AttributeRegistry.ELDRITCH_SPELL_POWER, 12, 0.1D, 200.0D));
   public static final RegistryObject<Item> ELDRITCH_HELMET = ITEMS.register("eldritch_helmet", () -> new EldritchArmorItem(Type.HELMET));
   public static final RegistryObject<Item> ELDRITCH_CHESTPLATE = ITEMS.register("eldritch_chestplate", () -> new EldritchArmorItem(Type.CHESTPLATE));
   public static final RegistryObject<Item> ELDRITCH_LEGGINGS = ITEMS.register("eldritch_leggings", () -> new EldritchArmorItem(Type.LEGGINGS));
   public static final RegistryObject<Item> ELDRITCH_BOOTS = ITEMS.register("eldritch_boots", () -> new EldritchArmorItem(Type.BOOTS));
   public static final RegistryObject<Item> ACCESSORY_SLOT_UPGRADE = ITEMS.register("accessory_slot_upgrade", AccessorySlotUpgradeItem::new);
   public static final RegistryObject<Item> MASTER_GRIMOIRE = ITEMS.register("master_grimoire", () -> new MasterGrimoireItem((new Item.Properties()).rarity(Rarity.EPIC)));
   /** Existing worlds keep this id as the entry 25-Insight denomination. */
   public static final RegistryObject<Item> ARCANE_INSIGHT_CRYSTAL = ITEMS.register("arcane_insight_crystal", () -> new ArcaneInsightCrystalItem(25, "Faceted", Rarity.RARE));
   public static final RegistryObject<Item> REFINED_INSIGHT_CRYSTAL = ITEMS.register("refined_insight_crystal", () -> new ArcaneInsightCrystalItem(50, "Refined", Rarity.EPIC));
   public static final RegistryObject<Item> PRISMATIC_INSIGHT_CRYSTAL = ITEMS.register("prismatic_insight_crystal", () -> new ArcaneInsightCrystalItem(75, "Prismatic", Rarity.EPIC));
   public static final RegistryObject<Item> SOVEREIGN_INSIGHT_CRYSTAL = ITEMS.register("sovereign_insight_crystal", () -> new ArcaneInsightCrystalItem(100, "Sovereign", Rarity.EPIC));
   public static final RegistryObject<Item> EXALTED_INSIGHT_CRYSTAL = ITEMS.register("exalted_insight_crystal", () -> new ArcaneInsightCrystalItem(125, "Exalted", Rarity.EPIC));
   public static final RegistryObject<Item> ASCENDANT_INSIGHT_CRYSTAL = ITEMS.register("ascendant_insight_crystal", () -> new ArcaneInsightCrystalItem(150, "Ascendant", Rarity.EPIC));
   public static final RegistryObject<Item> MYTHIC_INSIGHT_CRYSTAL = ITEMS.register("mythic_insight_crystal", () -> new ArcaneInsightCrystalItem(175, "Mythic", Rarity.EPIC));
   public static final RegistryObject<Item> IMPERIAL_INSIGHT_CRYSTAL = ITEMS.register("imperial_insight_crystal", () -> new ArcaneInsightCrystalItem(200, "Imperial", Rarity.EPIC));
   public static final RegistryObject<Item> EMPYREAN_INSIGHT_CRYSTAL = ITEMS.register("empyrean_insight_crystal", () -> new ArcaneInsightCrystalItem(225, "Empyrean", Rarity.EPIC));
   public static final RegistryObject<Item> CELESTIAL_INSIGHT_CRYSTAL = ITEMS.register("celestial_insight_crystal", () -> new ArcaneInsightCrystalItem(250, "Celestial", Rarity.EPIC));
   public static final RegistryObject<Item> ASTRAL_INSIGHT_CRYSTAL = ITEMS.register("astral_insight_crystal", () -> new ArcaneInsightCrystalItem(275, "Astral", Rarity.EPIC));
   public static final RegistryObject<Item> TRANSCENDENT_INSIGHT_CRYSTAL = ITEMS.register("transcendent_insight_crystal", () -> new ArcaneInsightCrystalItem(300, "Transcendent", Rarity.EPIC));

   /** Canonical low-to-high denomination order used by every UI and inventory listing. */
   public static final List<RegistryObject<Item>> INSIGHT_CRYSTALS = List.of(
      ARCANE_INSIGHT_CRYSTAL, REFINED_INSIGHT_CRYSTAL, PRISMATIC_INSIGHT_CRYSTAL,
      SOVEREIGN_INSIGHT_CRYSTAL, EXALTED_INSIGHT_CRYSTAL, ASCENDANT_INSIGHT_CRYSTAL,
      MYTHIC_INSIGHT_CRYSTAL, IMPERIAL_INSIGHT_CRYSTAL, EMPYREAN_INSIGHT_CRYSTAL,
      CELESTIAL_INSIGHT_CRYSTAL, ASTRAL_INSIGHT_CRYSTAL, TRANSCENDENT_INSIGHT_CRYSTAL);
}
