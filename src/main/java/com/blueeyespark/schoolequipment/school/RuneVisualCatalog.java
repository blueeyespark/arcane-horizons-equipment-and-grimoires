package com.blueeyespark.schoolequipment.school;

import com.blueeyespark.schoolequipment.recipe.GrimoireConvergenceRitual;
import java.util.List;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/** Only actual Iron's Spells inscribed runes, audited Iron school providers,
 * and our own Eldritch rune. Other mods' rune tags are not opt-ins. */
public final class RuneVisualCatalog {
    private static final ResourceLocation BLANK = new ResourceLocation("irons_spellbooks","blank_rune");
    private static final ResourceLocation ELDRITCH = new ResourceLocation("school_equipment_complements","eldritch_rune");
    private static final TagKey<Item> IRON_RUNES = tag("irons_spellbooks:inscribed_rune");
    // Native registered utility runes with provider recipe/item evidence,
    // not a fabricated Iron school. No filename/path heuristic for eligibility.
    private static final Set<ResourceLocation> UTILITY = Set.of(
        new ResourceLocation("dacxirons","wither_rune")
    );
    private RuneVisualCatalog() {}
    private static TagKey<Item> tag(String id) {
        return TagKey.create(ForgeRegistries.ITEMS.getRegistryKey(),new ResourceLocation(id));
    }
    public static boolean isBlank(ItemStack stack) {
        return BLANK.equals(ForgeRegistries.ITEMS.getKey(stack.getItem()));
    }
    public static boolean isRune(ItemStack stack) {
        if (stack.isEmpty()) return false;
        var id=ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id==null || BLANK.equals(id)) return false;
        return ELDRITCH.equals(id) || GrimoireConvergenceRitual.CORE_RUNES.contains(id)
            || AddonRuneCatalog.byRune(id).filter(AddonRuneCatalog.Profile::loaded).isPresent() || UTILITY.contains(id)
            || stack.is(IRON_RUNES);
    }
    public static List<ItemStack> loadedRunes() {
        return ForgeRegistries.ITEMS.getKeys().stream().sorted(java.util.Comparator.comparing(ResourceLocation::toString))
            .map(id -> new ItemStack(ForgeRegistries.ITEMS.getValue(id)))
            .filter(RuneVisualCatalog::isRune).toList();
    }
}
