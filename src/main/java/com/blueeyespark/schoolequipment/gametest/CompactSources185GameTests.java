package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID) @PrefixGameTestTemplate(false)
public final class CompactSources185GameTests {
   @GameTest(template="empty") public static void provenSourceRetainsEveryTaughtSpellWithoutDuplicateRows(GameTestHelper h){
      Map<ResourceLocation,List<AbstractSpell>> schools=new HashMap<>();
      for(var spell:SpellRegistry.REGISTRY.get().getValues())if(spell.isEnabled()&&GrimoireCatalog.schoolId(spell)!=null)schools.computeIfAbsent(GrimoireCatalog.schoolId(spell),k->new ArrayList<>()).add(spell);
      var group=schools.entrySet().stream().filter(e->e.getValue().size()>8).findFirst().orElseThrow();
      var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());var school=group.getKey();var sources=new ListTag();
      for(var spell:group.getValue()){
         GrimoireData.learnNaturalSpell(book,school,spell.getSpellResource(),1);
         var source=new CompoundTag();source.putString("SourceItem","minecraft:paper");var ids=new ListTag();ids.add(StringTag.valueOf(spell.getSpellResource().toString()));source.put("Spells",ids);sources.add(source);sources.add(source.copy());
      }
      GrimoireData.page(book,school).put("Sources",sources);var before=book.getTag().copy();var rows=SourceLibraryCatalog.rows(book,school);
      h.assertTrue(rows.size()==1,"Repeated provenance created duplicate source rows");h.assertTrue(rows.get(0).spells().size()==group.getValue().size(),"Source reader omitted later taught inscriptions");
      h.assertTrue(book.getTag().equals(before),"Reading source catalog changed book data");h.succeed();
   }
   @GameTest(template="empty") public static void learnedSpellDoesNotFabricateAbsorbedSource(GameTestHelper h){
      var spell=SpellRegistry.REGISTRY.get().getValues().stream().filter(s->s.isEnabled()&&GrimoireCatalog.schoolId(s)!=null).findFirst().orElseThrow();
      var book=new ItemStack(ModItems.MASTER_GRIMOIRE.get());var school=GrimoireCatalog.schoolId(spell);GrimoireData.learnNaturalSpell(book,school,spell.getSpellResource(),1);
      h.assertTrue(SourceLibraryCatalog.rows(book,school).isEmpty(),"Learned inscription fabricated physical provenance");
      h.assertTrue(SourceLibraryCatalog.rows(book,null).isEmpty(),"Missing school returned unrelated provenance");h.succeed();
   }
}
