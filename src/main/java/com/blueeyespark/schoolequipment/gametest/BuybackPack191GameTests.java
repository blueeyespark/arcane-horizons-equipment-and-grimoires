package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import java.util.*;
import java.nio.file.*;
import com.google.gson.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class BuybackPack191GameTests {
   @GameTest(template="empty") public static void operatorItemsCannotMintInsight(GameTestHelper h){
      for(var item:new Item[]{Items.COMMAND_BLOCK,Items.CHAIN_COMMAND_BLOCK,Items.REPEATING_COMMAND_BLOCK,Items.STRUCTURE_BLOCK,Items.STRUCTURE_VOID,Items.JIGSAW,Items.BARRIER,Items.DEBUG_STICK,Items.LIGHT})
         h.assertTrue(RelicBuybackService.quote(new ItemStack(item))==0,"Operator item acquired an ordinary payout: "+item);
      h.succeed();
   }
   @GameTest(template="empty") public static void excludedItemsCannotBypassThroughPurchaseReceipts(GameTestHelper h){
      var stack=new ItemStack(Items.BARRIER);RelicBuybackService.markPurchase(stack,100,"test");
      h.assertTrue(RelicBuybackService.quote(stack)==0,"Excluded operator item gained a receipt payout");h.succeed();
   }
   @GameTest(template="empty") public static void ordinaryLootAndEquipmentRemainAvailable(GameTestHelper h){
      h.assertTrue(RelicBuybackService.quote(new ItemStack(Items.ROTTEN_FLESH))==1 && RelicBuybackService.quote(new ItemStack(Items.IRON_SWORD))==42,"Pack safety exclusions swallowed ordinary loot or equipment");h.succeed();
   }
   @GameTest(template="empty") public static void optionalForeignExclusionsLoadWithoutTheProvider(GameTestHelper h){
      var tag=net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,new ResourceLocation(ArcaneHorizons.MODID,"buyback_excluded"));
      h.assertTrue(new ItemStack(Items.BARRIER).is(tag),"Exclusion tag did not load with optional provider IDs");
      for(String name:List.of("spur","bevel","sprocket","cog","crown","sun","bank_card","white_id_card")){
         var id=new ResourceLocation("numismatics",name);
         if(BuiltInRegistries.ITEM.containsKey(id))h.assertTrue(new ItemStack(BuiltInRegistries.ITEM.get(id)).is(tag),"Present native currency/card is not excluded: "+id);
      }h.succeed();
   }
   @GameTest(template="empty",timeoutTicks=200) public static void auditEveryLoadedDefaultItemQuote(GameTestHelper h){
      var rows=new ArrayList<Map<String,Object>>();int positive=0,excluded=0,unsupported=0;
      for(var item:BuiltInRegistries.ITEM){
         var id=BuiltInRegistries.ITEM.getKey(item);if(item==Items.AIR)continue;
         Map<String,Object> row=new LinkedHashMap<>();row.put("id",id.toString());row.put("class",item.getClass().getName());
         ItemStack stack;CompoundTag before;
         try{stack=new ItemStack(item);before=stack.save(new CompoundTag());}
         catch(RuntimeException|LinkageError badNativeData){row.put("status","native_default_stack_unavailable");row.put("exception",badNativeData.getClass().getName());rows.add(row);unsupported++;continue;}
         int quote;
         try{quote=RelicBuybackService.quote(stack);}
         catch(RuntimeException|LinkageError badNativeData){row.put("status","provider_quote_unavailable");row.put("exception",badNativeData.getClass().getName());rows.add(row);unsupported++;continue;}
         h.assertTrue(quote>=0,"Negative quote for "+id);
         h.assertTrue(before.equals(stack.save(new CompoundTag())),"Buyback inspection changed item data for "+id);
         row.put("status",quote>0?"quoted":"ineligible");row.put("insight_per_item",quote);row.put("max_stack_size",stack.getMaxStackSize());
         if(quote>0)positive++;else excluded++;rows.add(row);
      }
      Map<String,Object> report=new LinkedHashMap<>();report.put("scope","Loaded GameTest registry default stacks only; not both full client packs or arbitrary NBT variants");report.put("items",rows.size());report.put("quoted",positive);report.put("ineligible",excluded);report.put("unsupported_native_defaults",unsupported);report.put("rows",rows);
      try{Files.writeString(Path.of("buyback-runtime-audit.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report));}
      catch(java.io.IOException e){throw new RuntimeException("Could not retain runtime buyback audit",e);}
      h.assertTrue(!rows.isEmpty()&&positive>0&&excluded>0,"Registry audit did not exercise both eligible and protected items");h.succeed();
   }
}
