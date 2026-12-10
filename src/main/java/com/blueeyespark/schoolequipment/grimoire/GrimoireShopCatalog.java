package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.bridge.iron.NativeSpellLearning;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Actual server prices/eligibility, not guesses based on a client's COMMON config. */
public final class GrimoireShopCatalog {
   private GrimoireShopCatalog() {}
   public record Inscription(ResourceLocation school, ResourceLocation spell, int price, String requirement) {}
   public record Snapshot(UUID token, List<GrimoireRelicShop.Offer> relics,
                          List<GrimoireCommissionShop.Offer> commissions, List<Inscription> inscriptions) {
      public Snapshot { relics = List.copyOf(relics); commissions = List.copyOf(commissions); inscriptions = List.copyOf(inscriptions); }
   }

   /** Shared bounded assembler; a screen never switches to a half-received price list. */
   public static final class Assembler {
      private UUID id; private int expected;
      private final java.util.Map<Integer,Snapshot> pages=new java.util.HashMap<>();
      public java.util.Optional<Snapshot> accept(UUID snapshotId,int part,int parts,Snapshot page) {
         if(parts<1||parts>256||part<0||part>=parts)return java.util.Optional.empty();
         if(!snapshotId.equals(id)){id=snapshotId;expected=parts;pages.clear();}
         if(parts!=expected)return java.util.Optional.empty();
         pages.put(part,page);if(pages.size()!=parts)return java.util.Optional.empty();
         List<GrimoireRelicShop.Offer> relics=new ArrayList<>();List<GrimoireCommissionShop.Offer> commissions=new ArrayList<>();
         List<Inscription> inscriptions=new ArrayList<>();
         for(int i=0;i<parts;i++) {
            Snapshot next=pages.get(i);if(next==null||!next.token().equals(page.token()))return java.util.Optional.empty();
            relics.addAll(next.relics());commissions.addAll(next.commissions());inscriptions.addAll(next.inscriptions());
         }
         pages.clear();return java.util.Optional.of(new Snapshot(page.token(),relics,commissions,inscriptions));
      }
   }

   public static Snapshot snapshot(Player player, ItemStack book) {
      if (player.level().isClientSide) throw new IllegalStateException("Shop quotes belong to the server");
      List<Inscription> inscriptions = new ArrayList<>();
      for (var school : GrimoireData.schools(book)) for (var entry : GrimoireCatalog.entries(book, school)) {
         if (entry.learned() || entry.spell() == null) continue;
         try {
            var spell = entry.spell();
            String requirement = NativeSpellLearning.requiresLearning(spell) && !spell.isLearned(player) ? "Complete native spell research first" : "";
            inscriptions.add(new Inscription(school, entry.id(), InsightEconomy.unlockCost(spell), requirement));
         } catch (RuntimeException | LinkageError unavailableProvider) { /* Provider has no safe purchasable quote. */ }
      }
      return new Snapshot(GrimoireShopTransactions.ensureToken(book), GrimoireRelicShop.offers(), GrimoireCommissionShop.offers(), inscriptions);
   }
}
