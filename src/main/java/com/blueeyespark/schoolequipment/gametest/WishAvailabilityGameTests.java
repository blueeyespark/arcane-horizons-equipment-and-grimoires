package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class WishAvailabilityGameTests{
   private static final ResourceLocation JOB=ResourceLocation.tryParse("minecraft:librarian"), ITEM=ResourceLocation.tryParse("minecraft:bookshelf");
   private static VillagerInsightMarket.Entry offer(ResourceLocation job,int uses){return new VillagerInsightMarket.Entry(job,1,0,UUID.randomUUID(),new ItemStack(Items.BOOKSHELF),new ItemStack(Items.EMERALD),ItemStack.EMPTY,100,4,uses,2,0);}
   @GameTest(template="empty") public static void openingAndRepeatedSnapshotsDoNotSpamNotices(GameTestHelper h){
      var tracker=new WishAvailabilityTracker();tracker.setWanted(List.of(ITEM));
      h.assertTrue(tracker.observe(JOB,List.of(offer(JOB,0))).isEmpty() && tracker.observe(JOB,List.of(offer(JOB,0))).isEmpty(),"First view or unchanged stock fabricated a restock");h.succeed();
   }
   @GameTest(template="empty") public static void unavailableToAvailableProducesOneObservedNotice(GameTestHelper h){
      var tracker=new WishAvailabilityTracker();tracker.setWanted(List.of(ITEM));tracker.observe(JOB,List.of(offer(JOB,4)));
      h.assertTrue(tracker.observe(JOB,List.of(offer(JOB,0))).equals(List.of(ITEM)) && tracker.observe(JOB,List.of(offer(JOB,0))).isEmpty(),"Observed restock was missed or repeated");h.succeed();
   }
   @GameTest(template="empty") public static void anotherAvailableRowPreventsFalseSelloutNotices(GameTestHelper h){
      var tracker=new WishAvailabilityTracker();tracker.setWanted(List.of(ITEM));tracker.observe(JOB,List.of(offer(JOB,0),offer(JOB,4)));
      h.assertTrue(tracker.observe(JOB,List.of(offer(JOB,4),offer(JOB,0))).isEmpty(),"Switching the available row announced a false restock");h.succeed();
   }
   @GameTest(template="empty") public static void changingWishlistResetsBaselineAndRemovedWishesStaySilent(GameTestHelper h){
      var tracker=new WishAvailabilityTracker();tracker.setWanted(List.of(ITEM));tracker.observe(JOB,List.of(offer(JOB,4)));tracker.setWanted(List.of());
      h.assertTrue(tracker.observe(JOB,List.of(offer(JOB,0))).isEmpty(),"Removed wish still notified");
      tracker.setWanted(List.of(ITEM));h.assertTrue(tracker.observe(JOB,List.of(offer(JOB,0))).isEmpty(),"New wishlist baseline was called a restock");h.succeed();
   }
   @GameTest(template="empty") public static void unchangedWishlistSnapshotPreservesAvailabilityHistory(GameTestHelper h){
      var tracker=new WishAvailabilityTracker();tracker.setWanted(List.of(ITEM));tracker.observe(JOB,List.of(offer(JOB,4)));tracker.setWanted(List.of(ITEM));
      h.assertTrue(tracker.observe(JOB,List.of(offer(JOB,0))).equals(List.of(ITEM)),"Unchanged wishlist refresh discarded the observed baseline");h.succeed();
   }
   @GameTest(template="empty") public static void professionScopesAndUnwantedOutputsCannotInventNotices(GameTestHelper h){
      var other=ResourceLocation.tryParse("minecraft:farmer");var tracker=new WishAvailabilityTracker();tracker.setWanted(List.of(ITEM));tracker.observe(JOB,List.of());
      h.assertTrue(tracker.observe(JOB,List.of(offer(other,0))).isEmpty() && tracker.observe(other,List.of(offer(other,0))).isEmpty()
         && tracker.observe(JOB,List.of(offer(JOB,0))).equals(List.of(ITEM)),"Profession snapshots contaminated one another");h.succeed();
   }
}
