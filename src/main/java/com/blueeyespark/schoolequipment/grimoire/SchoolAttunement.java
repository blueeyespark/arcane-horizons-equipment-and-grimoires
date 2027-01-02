package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.recipe.GrimoireConvergenceRitual;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import java.util.*;

/** Provider-owned focus tags are the authority. No guessed rune names or foreign item edits. */
public final class SchoolAttunement {
   private SchoolAttunement() {}
   public static boolean accessible(ItemStack book,ResourceLocation school) {
      if(book==null||!book.hasTag()||school==null)return true;
      var root=book.getTag().getCompound(GrimoireData.ROOT);
      if(root.getInt("ConvergenceRitualVersion")<2||GrimoireConvergenceRitual.CORE_SCHOOLS.contains(school))return true;
      // External spell engines have their own acquisition rules, not Iron rune tags.
      if(!SchoolRegistry.REGISTRY.get().containsKey(school))return true;
      return root.getCompound("Pages").getCompound(school.toString()).getBoolean("ConvergenceAttuned");
   }
   public static Optional<ResourceLocation> schoolForRune(ItemStack rune) {
      if(rune.isEmpty())return Optional.empty();
      // Exact native rune identities win over broad or shared focus tags.
      var exact=com.blueeyespark.schoolequipment.school.AddonRuneCatalog.byRune(
            net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(rune.getItem()));
      if(exact.isPresent())return exact.filter(
            com.blueeyespark.schoolequipment.school.AddonRuneCatalog.Profile::loaded)
            .map(com.blueeyespark.schoolequipment.school.AddonRuneCatalog.Profile::school);
      List<ResourceLocation> matches=new ArrayList<>();
      for(var school:SchoolRegistry.REGISTRY.get().getValues()) {
         var id=school.getId();if(GrimoireConvergenceRitual.CORE_SCHOOLS.contains(id)||com.blueeyespark.schoolequipment.school.AddonRuneCatalog.bySchool(id).isPresent())continue;
         try { if(school.isFocus(rune))matches.add(id); }
         catch(RuntimeException|LinkageError unsupportedProvider) { /* No fabricated mapping. */ }
      }
      return matches.size()==1?Optional.of(matches.get(0)):Optional.empty();
   }
   public static void unlock(ItemStack book,ResourceLocation school) {
      GrimoireData.page(book,school).putBoolean("ConvergenceAttuned",true);
      var root=GrimoireData.root(book);var saved=root.getList("RuneAttunedSchools",net.minecraft.nbt.Tag.TAG_STRING);
      if(saved.stream().noneMatch(t->t.getAsString().equals(school.toString())))saved.add(net.minecraft.nbt.StringTag.valueOf(school.toString()));
      root.put("RuneAttunedSchools",saved);
   }
}
