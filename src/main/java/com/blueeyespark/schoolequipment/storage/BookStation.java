package com.blueeyespark.schoolequipment.storage;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
/** Append-only station IDs. Each entry opens a real functioning workspace. */
public enum BookStation {
   ENCHANTING("Enchanting",Items.ENCHANTING_TABLE,"Native enchantments, enchanting fuels, XP and nearby bookshelf power."),
   CARTOGRAPHY("Cartography",Items.CARTOGRAPHY_TABLE,"Scale, lock and copy maps with native materials and map data."),
   LOOM("Loom",Items.LOOM,"Weave banners using native dyes and registered banner patterns."),
   BLAST_FURNACE("Blast Furnace",Items.BLAST_FURNACE,"Persistent blasting recipes. Fuel burns at the native double-speed rate."),
   SMOKER("Smoker",Items.SMOKER,"Persistent smoking recipes. Fuel burns at the native double-speed rate."),
   BREWING("Brewing",Items.BREWING_STAND,"Persistent brewing using Forge brewing recipes, blaze powder and real ingredients."),
   CAMPFIRE("Campfire",Items.CAMPFIRE,"Cook one input at a time using native campfire recipes, without fuel."),
   COMPOSTER("Composter",Items.COMPOSTER,"Compost registered compostable items into bone meal using native chances.");
   private final String title,description;private final Item icon;
   BookStation(String title,Item icon,String description){this.title=title;this.icon=icon;this.description=description;}
   public String title(){return title;}public Item icon(){return icon;}public String description(){return description;}
   public IndexFeature feature(){return IndexFeature.valueOf(name());}
   public boolean allowed(Player actor,UUID book){return BookServices.allowed(actor,book,BookServices.Service.CRAFTING)&&IndexFeatureAccess.get((net.minecraft.server.level.ServerLevel)actor.level()).owned(actor.getUUID(),feature());}
   public static BookStation button(int id){int n=id-16;return n>=0&&n<values().length?values()[n]:null;}
}
