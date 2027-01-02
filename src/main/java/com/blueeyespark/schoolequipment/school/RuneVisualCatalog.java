package com.blueeyespark.schoolequipment.school;

import com.blueeyespark.schoolequipment.recipe.GrimoireConvergenceRitual;
import java.util.List;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/** Visual eligibility is deliberately independent of school attunement.
 * Provider item tags are live (including nested tags and datapack additions).
 * Genuine non-school rune items can light an unbound stone, but never
 * unlock a school or satisfy additional convergence ingredients.
 */
public final class RuneVisualCatalog {
    private static final ResourceLocation BLANK = new ResourceLocation("irons_spellbooks","blank_rune");
    private static final ResourceLocation ELDRITCH = new ResourceLocation("school_equipment_complements","eldritch_rune");
    private static final List<TagKey<Item>> RUNE_TAGS = List.of(
        tag("irons_spellbooks:inscribed_rune"),
        tag("botania:runes"),
        tag("stones:runes/major"),
        tag("stones:runes/minor"),
        tag("stones:runes/milestone")
    );
    // Native registered utility runes with provider recipe/item evidence,
    // not a fabricated Iron school. No filename/path heuristic for eligibility.
    private static final Set<ResourceLocation> UTILITY = Set.of(
        new ResourceLocation("dacxirons","wither_rune"),
        new ResourceLocation("origin_and_finality","flight_rune")
    );
    private RuneVisualCatalog() {}
    private static TagKey<Item> tag(String id) {
        return TagKey.create(ForgeRegistries.ITEMS.getRegistryKey(),new ResourceLocation(id));
    }
    public static boolean isBlank(ItemStack stack) {
        return BLANK.equals(ForgeRegistries.ITEMS.getKey(stack.getItem()));
    }
    private static boolean isProviderRuneGroup(TagKey<Item> tag) {
        String path=tag.location().getPath();
        return path.equals("runes") || path.equals("inscribed_rune") || path.equals("inscribed_runes")
                || path.startsWith("runes/");
    }
    public static boolean isRune(ItemStack stack) {
        if (stack.isEmpty()) return false;
        var id=ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id==null || BLANK.equals(id)) return false;
        return ELDRITCH.equals(id) || GrimoireConvergenceRitual.CORE_RUNES.contains(id)
            || AddonRuneCatalog.byRune(id).isPresent() || UTILITY.contains(id)
            || RUNE_TAGS.stream().anyMatch(stack::is)
            || stack.getTags().anyMatch(RuneVisualCatalog::isProviderRuneGroup);
    }
    public static List<ItemStack> loadedRunes() {
        return ForgeRegistries.ITEMS.getKeys().stream().sorted(java.util.Comparator.comparing(ResourceLocation::toString))
            .map(id -> new ItemStack(ForgeRegistries.ITEMS.getValue(id)))
            .filter(RuneVisualCatalog::isRune).toList();
    }
}
