package com.blueeyespark.schoolequipment.storage;

import java.util.List;
import net.minecraft.world.item.Items;

/** Shared catalogue for prerequisite milestones and explicit payment alternatives. */
public final class BookUnlockRules {
   public enum Payment { ITEMS, INSIGHT }
   public static final int INDEX_SPELLS=10, INDEX_MASTERS=4, INDEX_RANK=5;
   public record Rule(String prerequisite,int insight,List<BookServices.Cost> items){public Rule{items=List.copyOf(items);}}
   public static Rule rule(BookServices.Service service){return switch(service){
      case VAULT->new Rule("INDEX",200,List.of(new BookServices.Cost(Items.CHEST,1),new BookServices.Cost(Items.AMETHYST_SHARD,8)));
      case CRAFTING->new Rule("VAULT",150,List.of(new BookServices.Cost(Items.CRAFTING_TABLE,1),new BookServices.Cost(Items.IRON_INGOT,4),new BookServices.Cost(Items.AMETHYST_SHARD,4)));
      case SMITHING->new Rule("CRAFTING",400,List.of(new BookServices.Cost(Items.SMITHING_TABLE,1),new BookServices.Cost(Items.IRON_INGOT,8),new BookServices.Cost(Items.AMETHYST_SHARD,8)));
      case ANVIL->new Rule("CRAFTING",400,List.of(new BookServices.Cost(Items.ANVIL,1),new BookServices.Cost(Items.IRON_INGOT,8),new BookServices.Cost(Items.AMETHYST_SHARD,8)));
   };}
   /** The Index itself is enforced by IndexAccess; these are the subsequent service dependencies. */
   public static boolean prerequisiteMet(BookServices.Service service,boolean vault,boolean crafting){return switch(rule(service).prerequisite()){
      case "INDEX"->true;case "VAULT"->vault;case "CRAFTING"->crafting;default->false;
   };}
   public static BookServices.Service prerequisiteService(BookServices.Service service){
      return switch(rule(service).prerequisite()){
         case "VAULT"->BookServices.Service.VAULT;case "CRAFTING"->BookServices.Service.CRAFTING;default->null;
      };
   }
   private BookUnlockRules(){}
}
