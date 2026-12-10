package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.item.EldritchArmorItem;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;

/** Own-artifact repair only. A server quote binds the exact offhand copy, book and research gate. */
public final class ArtifactRestoration {
   public static final UUID NONE=new UUID(0,0);
   public static final long QUOTE_TICKS=600;
   public static final String CONTRACT="school_equipment_complements:equipment_study";
   private static final Map<ServerPlayer,Quote> QUOTES=new WeakHashMap<>();
   private record Quote(UUID bookId,UUID token,ItemStack original,int price,int shards,long tick,ResourceLocation dimension){}
   public record Report(UUID token,ResourceLocation item,String name,int damage,int maximum,int shards,int price,int available,int balance,boolean quoted,String notice){
      public Report {
         Objects.requireNonNull(token);Objects.requireNonNull(item);Objects.requireNonNull(name);Objects.requireNonNull(notice);
         name=ResearchLeads.clean(name,96);notice=ResearchTrophies.clean(notice);
         if(item.getPath().isEmpty()||item.toString().length()>192||damage<0||maximum<0||shards<0||shards>4||price<0||price>1000000||available<0||balance<0
               ||(quoted?(token.equals(NONE)||damage<1||maximum<damage||shards<1||price<1):(!token.equals(NONE)||damage!=0||maximum!=0||shards!=0||price!=0||available!=0||balance!=0)))
            throw new IllegalArgumentException("Invalid restoration report");
      }
   }
   private ArtifactRestoration(){}
   public static Report unavailable(String notice){return new Report(NONE,ResourceLocation.tryParse("minecraft:air"),"",0,0,0,0,0,0,false,notice);}
   public static boolean unlocked(ResearchContracts data,UUID player){
      return !data.readOnly()&&data.rows(player).stream().anyMatch(row->row.id().equals(CONTRACT)&&row.active()&&row.available()
         &&row.definition().objective()==ResearchContracts.Objective.WORN_EQUIPMENT&&row.progress()==row.definition().target());
   }
   public static int shards(int damage,int maximum){if(damage<1||maximum<damage)throw new IllegalArgumentException("Invalid damage");return (int)(((long)damage*4+maximum-1)/maximum);}
   private record Debit(ItemStack stack,int count){}
   private static boolean material(ItemStack stack){
      if(!stack.is(Items.AMETHYST_SHARD)||stack.hasTag()||stack.getCount()<1)return false;
      // Forge capability data lives outside getTag(). Preserve customized shards too.
      // save() alone does not initialize lazy capability providers; inspect both equally.
      ItemStack plain=new ItemStack(Items.AMETHYST_SHARD,stack.getCount());
      stack.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER);
      plain.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER);
      return !stack.hasTag()&&stack.save(new net.minecraft.nbt.CompoundTag()).equals(plain.save(new net.minecraft.nbt.CompoundTag()));
   }
   public static int materials(ServerPlayer player){long total=0;for(int slot=0;slot<36;slot++){var stack=player.getInventory().getItem(slot);if(material(stack))total+=Math.max(0,stack.getCount());}return (int)Math.min(Integer.MAX_VALUE,total);}
   public static Report preview(ServerPlayer player,ItemStack book,UUID bookId,ResearchContracts contracts,long now){
      QUOTES.remove(player);
      try{
         if(now<0||!player.isAlive()||player.isSpectator())return unavailable("Restoration requires a living, non-spectator player.");
         if(!BookFinancialState.supported(book)||book.getCount()!=1)return unavailable("Book financial data is unsupported. No quote or changes are confirmed.");
         if(!unlocked(contracts,player.getUUID()))return unavailable("Complete Equipment Field Study before restoring artifacts. Keep damaged Arcane Horizons armor in your offhand.");
         ItemStack target=player.getOffhandItem();
         if(target.getCount()!=1||!(target.getItem() instanceof EldritchArmorItem)||!target.isDamageableItem()||!target.isDamaged())return unavailable("Place one damaged Arcane Horizons Eldritch armor piece in your offhand. Foreign gear is not supported.");
         if(target.save(new net.minecraft.nbt.CompoundTag()).sizeInBytes()>65536)return unavailable("This artifact carries too much saved data for a bounded restoration quote.");
         int damage=target.getDamageValue(),max=target.getMaxDamage(),shards=shards(damage,max);
         ItemStack original=target.copy(),restored=target.copy();restored.setDamageValue(0);
         long increase=Math.max(0L,(long)RelicBuybackService.quote(restored)-RelicBuybackService.quote(original));
         long cost=Math.max(shards*25L,increase*2+1);
         if(cost>1000000)return unavailable("A safe restoration price cannot be verified for this artifact.");
         UUID token=UUID.randomUUID();QUOTES.put(player,new Quote(bookId,token,original,(int)cost,shards,now,player.level().dimension().location()));
         return new Report(token,BuiltInRegistries.ITEM.getKey(target.getItem()),target.getHoverName().getString(),damage,max,shards,(int)cost,materials(player),GrimoireData.insight(book),true,"Only durability will be restored. Original tags, enchantments, spells, upgrades and repair-cost data are retained.");
      }catch(RuntimeException|LinkageError unsafeProvider){QUOTES.remove(player);return unavailable("Artifact data could not be safely inspected. No restoration quote is confirmed.");}
   }
   public static String restore(ServerPlayer player,ItemStack book,UUID bookId,UUID token,ResearchContracts contracts,long now){
      Quote quote=QUOTES.remove(player); // Every attempted confirmation consumes this ephemeral authorization.
      if(quote==null||!quote.bookId.equals(bookId)||!quote.token.equals(token)||now<quote.tick||now-quote.tick>QUOTE_TICKS||!quote.dimension.equals(player.level().dimension().location()))return "Restoration quote expired or changed. REFRESH; nothing was charged.";
      try{
         if(!player.isAlive()||player.isSpectator()||!BookFinancialState.supported(book)||book.getCount()!=1||!unlocked(contracts,player.getUUID()))return "Restoration requirements changed. Nothing was charged.";
         if(!ItemStack.matches(player.getOffhandItem(),quote.original)||!player.getOffhandItem().save(new net.minecraft.nbt.CompoundTag()).equals(quote.original.save(new net.minecraft.nbt.CompoundTag())))return "The offhand artifact changed. Nothing was charged; REFRESH.";
         if(materials(player)<quote.shards||GrimoireData.insight(book)<quote.price)return "Missing plain Amethyst Shards or Insight. Nothing was charged.";
         ItemStack restored=quote.original.copy();restored.setDamageValue(0);
         long increase=Math.max(0L,(long)RelicBuybackService.quote(restored)-RelicBuybackService.quote(quote.original));
         if(Math.max(quote.shards*25L,increase*2+1)!=quote.price)return "Restoration terms changed. Nothing was charged; REFRESH.";
         List<Debit> debits=new ArrayList<>();int needed=quote.shards;
         for(int slot=0;slot<36&&needed>0;slot++){
            var stack=player.getInventory().getItem(slot);
            if(material(stack)){int used=Math.min(needed,stack.getCount());debits.add(new Debit(stack,used));needed-=used;}
         }
         if(needed!=0)return "Material eligibility changed. Nothing was charged; REFRESH.";
         ItemStack stagedBook=book.copy();
         if(!GrimoireData.spendInsight(stagedBook,quote.price,"Artifact Restoration"))return "Insight payment could not be staged. Nothing was charged.";
         GrimoireData.touch(stagedBook);
         // Own book/armor and plain vanilla inputs only; all provider work finished before commit.
         book.setTag(stagedBook.getTag());
         for(var debit:debits)debit.stack.shrink(debit.count);
         player.getInventory().setItem(40,restored);player.getInventory().setChanged();
      }catch(RuntimeException|LinkageError unsafeProvider){return "Restoration could not be confirmed. Refresh and inspect your inventory before retrying.";}
      // Broadcast is outside the transaction so a UI/provider failure cannot authorize another payment.
      try{player.containerMenu.broadcastChanges();}catch(RuntimeException|LinkageError ignored){}
      return "Artifact restored using "+quote.price+" Insight and "+quote.shards+" plain Amethyst Shard(s).";
   }
}
