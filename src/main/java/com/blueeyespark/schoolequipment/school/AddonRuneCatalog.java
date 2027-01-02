package com.blueeyespark.schoolequipment.school;

import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import java.util.List;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/** Exact, optional provider identities audited against the locked New Magic pack.
 * A profile is usable only when BOTH its actual school and item are registered.
 * No third-party classes, copied assets, or foreign registry changes.
 */
public final class AddonRuneCatalog {
    public record Profile(ResourceLocation school, ResourceLocation rune) {
        public boolean loaded() {
            return SchoolRegistry.REGISTRY.get().containsKey(school)
                && ForgeRegistries.ITEMS.containsKey(rune);
        }
        public ItemStack stack() {
            return loaded() ? new ItemStack(ForgeRegistries.ITEMS.getValue(rune)) : ItemStack.EMPTY;
        }
    }
    private static Profile pair(String school,String rune) {
        return new Profile(new ResourceLocation(school),new ResourceLocation(rune));
    }
    private static final List<Profile> PROFILES=List.of(
        pair("ashen_grimoire:occult", "ashen_grimoire:occult_rune"),
        pair("cataclysm_spellbooks:abyssal", "cataclysm_spellbooks:abyssal_rune"),
        pair("cataclysm_spellbooks:technomancy", "cataclysm_spellbooks:technomancy_rune"),
        pair("cursed_school:cursed", "cursed_school:cursed_rune"),
        pair("cursespells:curse", "cursespells:curse_rune"),
        pair("echo_spellbooks:echo", "echo_spellbooks:echo_rune"),
        pair("esoteric_spell:esoteric", "esoteric_spell:esoteric_rune"),
        pair("iss_magicfromtheeast:spirit", "iss_magicfromtheeast:spirit_rune"),
        pair("iss_magicfromtheeast:symmetry", "iss_magicfromtheeast:symmetry_rune"),
        pair("bigeater_magic:glutton", "bigeater_magic:glutton_rune"),
        pair("order_quarter_spell:order_quarter", "order_quarter_spell:order_quarter_rune"),
        pair("pure_spellbook_and_things:pure", "pure_spellbook_and_things:pure_rune"),
        pair("somakespells:aqua", "somakespells:aqua_rune"),
        pair("wind_spellbooks:wind", "wind_spellbooks:wind_rune")
    );
    private AddonRuneCatalog() {}
    public static List<Profile> profiles() { return PROFILES; }
    public static List<Profile> loaded() { return PROFILES.stream().filter(Profile::loaded).toList(); }
    public static Optional<Profile> bySchool(ResourceLocation id) {
        return PROFILES.stream().filter(p -> p.school().equals(id)).findFirst();
    }
    public static Optional<Profile> byRune(ResourceLocation id) {
        return PROFILES.stream().filter(p -> p.rune().equals(id)).findFirst();
    }
    public static ItemStack runeForSchool(ResourceLocation id) {
        return bySchool(id).map(Profile::stack).orElse(ItemStack.EMPTY);
    }
    public static boolean supports(ResourceLocation id) {
        return bySchool(id).filter(Profile::loaded).isPresent();
    }
}
