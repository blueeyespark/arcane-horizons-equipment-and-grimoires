package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.BookMarketReputation;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class BookMarketReputationGameTests {
   private static final UUID A=new UUID(53,1),B=new UUID(53,2),TOKEN=new UUID(53,3),ZERO=new UUID(0,0);
   private static CompoundTag owner(UUID id,int points,long window,UUID...tokens){
      var row=new CompoundTag();row.putUUID("Player",id);row.putInt("Points",points);row.putLong("Window",window);
      var list=new ListTag();for(UUID token:tokens)list.add(NbtUtils.createUUID(token));row.put("Tokens",list);return row;
   }
   private static CompoundTag root(CompoundTag...owners){
      var root=new CompoundTag();root.putInt("Version",1);var list=new ListTag();for(var owner:owners)list.add(owner);root.put("Players",list);return root;
   }
   private static BookMarketReputation recorded(){var data=new BookMarketReputation();data.recordPurchase(A,TOKEN,100);return data;}
   private static void rejects(GameTestHelper h,Runnable action){boolean rejected=false;try{action.run();}catch(RuntimeException expected){rejected=true;}h.assertTrue(rejected,"Invalid reputation price/view accepted");}
   private static void preserved(GameTestHelper h,CompoundTag root){
      var expected=root.copy();var data=BookMarketReputation.load(root);
      h.assertTrue(data.readOnly()&&data.view(A,100).readOnly()&&data.view(A,100).points()==0&&data.view(A,100).discountPercent()==0&&data.view(A,100).remaining()==0&&!data.recordPurchase(A,TOKEN,100)&&data.save(new CompoundTag()).equals(expected),"Unsupported reputation was exposed or rewritten");
   }
   @GameTest(template="empty") public static void freshReputationViewDoesNotAllocateOwners(GameTestHelper h){
      var data=new BookMarketReputation();var before=data.save(new CompoundTag());var view=data.view(A,100);
      h.assertTrue(view.points()==0&&view.earnedToday()==0&&view.remaining()==4&&view.discountPercent()==0&&view.rank().equals("Newcomer")&&!view.readOnly()&&before.equals(data.save(new CompoundTag()))&&!data.isDirty(),"Read-only view initialized mutable reputation");h.succeed();
   }
   @GameTest(template="empty") public static void reputationDiscountThresholdsAreBounded(GameTestHelper h){
      int[] points={0,9,10,29,30,59,60,100};int[] percent={0,0,1,1,2,2,3,3};String[] ranks={"Newcomer","Newcomer","Regular","Regular","Trusted","Trusted","Patron","Patron"};
      for(int i=0;i<points.length;i++){var v=BookMarketReputation.load(root(owner(A,points[i],0))).view(A,0);h.assertTrue(v.points()==points[i]&&v.discountPercent()==percent[i]&&v.rank().equals(ranks[i])&&v.remaining()==(points[i]==100?0:4),"Reputation rank/discount boundary changed");}h.succeed();
   }
   @GameTest(template="empty") public static void reputationDiscountRoundsDownAndCannotBecomeFree(GameTestHelper h){
      h.assertTrue(BookMarketReputation.discount(0,3)==0&&BookMarketReputation.discount(1,3)==1&&BookMarketReputation.discount(33,3)==33&&BookMarketReputation.discount(34,3)==33&&BookMarketReputation.discount(100,3)==97&&BookMarketReputation.discount(Integer.MAX_VALUE,3)==2083059138&&BookMarketReputation.discount(Integer.MAX_VALUE,0)==Integer.MAX_VALUE,"Discount overflowed, rounded reduction up or created free goods");h.succeed();
   }
   @GameTest(template="empty") public static void reputationDiscountRejectsInvalidTerms(GameTestHelper h){
      rejects(h,()->BookMarketReputation.discount(-1,0));rejects(h,()->BookMarketReputation.discount(100,-1));rejects(h,()->BookMarketReputation.discount(100,4));h.succeed();
   }
   @GameTest(template="empty") public static void reputationBelongsToPurchasingPlayer(GameTestHelper h){
      var data=recorded();h.assertTrue(data.view(A,100).points()==1&&data.view(A,100).earnedToday()==1&&data.view(B,100).points()==0&&data.recordPurchase(B,TOKEN,100)&&data.view(B,100).points()==1,"Offer-token dedup or progress crossed player ownership");h.succeed();
   }
   @GameTest(template="empty") public static void repeatOfferCannotFarmReputationOrDirtyData(GameTestHelper h){
      var data=recorded();data.setDirty(false);var before=data.save(new CompoundTag());
      h.assertTrue(!data.recordPurchase(A,TOKEN,200)&&data.view(A,200).points()==1&&data.view(A,200).remaining()==3&&!data.isDirty()&&before.equals(data.save(new CompoundTag())),"Repeated offer earned reputation or mutated quota");h.succeed();
   }
   @GameTest(template="empty") public static void fourDailyOffersCapReputationWithoutEvictingReceipts(GameTestHelper h){
      var data=new BookMarketReputation();for(int i=0;i<4;i++)h.assertTrue(data.recordPurchase(A,new UUID(60,i+1),100),"Valid unique daily purchase rejected");data.setDirty(false);var before=data.save(new CompoundTag());
      h.assertTrue(!data.recordPurchase(A,UUID.randomUUID(),100)&&data.view(A,100).points()==4&&data.view(A,100).earnedToday()==4&&data.view(A,100).remaining()==0&&!data.isDirty()&&before.equals(data.save(new CompoundTag())),"Fifth daily purchase bypassed bounded quota");h.succeed();
   }
   @GameTest(template="empty") public static void rollbackCannotRefreshReputationQuota(GameTestHelper h){
      var data=new BookMarketReputation();for(int i=0;i<4;i++)data.recordPurchase(A,new UUID(61,i+1),48000);var before=data.save(new CompoundTag());
      h.assertTrue(data.view(A,1).remaining()==0&&!data.recordPurchase(A,UUID.randomUUID(),1)&&before.equals(data.save(new CompoundTag())),"World-time rollback reset earned quota");h.succeed();
   }
   @GameTest(template="empty") public static void newGameDayResetsOnlyDailyReputationEvidence(GameTestHelper h){
      var data=recorded();var before=data.save(new CompoundTag());var view=data.view(A,24000);
      h.assertTrue(view.points()==1&&view.earnedToday()==0&&view.remaining()==4&&before.equals(data.save(new CompoundTag())),"Next-day preview mutated data or reset earned points");
      h.assertTrue(data.recordPurchase(A,TOKEN,24000)&&data.view(A,24000).points()==2&&data.view(A,24000).earnedToday()==1&&data.view(A,1).remaining()==3,"New-day successful purchase was lost or rollback reset new quota");h.succeed();
   }
   @GameTest(template="empty") public static void maximumReputationCannotConsumeMoreDailyQuota(GameTestHelper h){
      var data=BookMarketReputation.load(root(owner(A,99,0)));h.assertTrue(data.recordPurchase(A,TOKEN,100)&&data.view(A,100).points()==100&&data.view(A,100).remaining()==0,"Reputation could not reach bounded maximum");
      var before=data.save(new CompoundTag());data.setDirty(false);h.assertTrue(!data.recordPurchase(A,UUID.randomUUID(),24000)&&data.view(A,24000).earnedToday()==0&&!data.isDirty()&&before.equals(data.save(new CompoundTag())),"Capped owner consumed quota or reset persisted receipts");h.succeed();
   }
   @GameTest(template="empty") public static void reputationRoundTripRetainsProgressAndDedup(GameTestHelper h){
      var data=recorded();var root=data.save(new CompoundTag());var restored=BookMarketReputation.load(root);root.getList("Players",Tag.TAG_COMPOUND).getCompound(0).putInt("Points",100);
      h.assertTrue(!restored.readOnly()&&restored.view(A,100).equals(data.view(A,100))&&!restored.recordPurchase(A,TOKEN,100)&&restored.save(new CompoundTag()).equals(data.save(new CompoundTag())),"Reload lost reputation/quota or aliased caller NBT");h.succeed();
   }
   @GameTest(template="empty") public static void invalidReputationActorsAndTokensCannotAllocateOwners(GameTestHelper h){
      var data=new BookMarketReputation();var before=data.save(new CompoundTag());
      h.assertTrue(!data.recordPurchase(null,TOKEN,100)&&!data.recordPurchase(A,null,100)&&!data.recordPurchase(ZERO,TOKEN,100)&&!data.recordPurchase(A,ZERO,100)&&!data.recordPurchase(A,TOKEN,-1)&&before.equals(data.save(new CompoundTag()))&&!data.isDirty()&&data.view(A,-1).readOnly()&&data.view(null,0).readOnly(),"Invalid record allocated or exposed mutable state");h.succeed();
   }
   @GameTest(template="empty") public static void reputationOwnerCapacityIsAtomic(GameTestHelper h){
      var root=root();var owners=root.getList("Players",Tag.TAG_COMPOUND);for(int i=0;i<2048;i++)owners.add(owner(new UUID(63,i+1),0,0));var data=BookMarketReputation.load(root);var before=data.save(new CompoundTag());
      h.assertTrue(!data.readOnly()&&!data.recordPurchase(A,TOKEN,100)&&before.equals(data.save(new CompoundTag()))&&data.recordPurchase(new UUID(63,1),TOKEN,100),"Owner cap partially allocated data or blocked existing owners");h.succeed();
   }
   @GameTest(template="empty") public static void unsupportedReputationVersionAndExtraRootFieldsArePreserved(GameTestHelper h){
      var root=recorded().save(new CompoundTag());root.putInt("Version",2);preserved(h,root);root=recorded().save(new CompoundTag());root.putInt("Extra",1);preserved(h,root);h.succeed();
   }
   @GameTest(template="empty") public static void wrongReputationRootAndOwnerTypesArePreserved(GameTestHelper h){
      var root=recorded().save(new CompoundTag());root.putString("Players","not owners");preserved(h,root);root=recorded().save(new CompoundTag());root.getList("Players",Tag.TAG_COMPOUND).getCompound(0).putLong("Points",1);preserved(h,root);root=recorded().save(new CompoundTag());root.getList("Players",Tag.TAG_COMPOUND).getCompound(0).putInt("Window",0);preserved(h,root);root=recorded().save(new CompoundTag());root.getList("Players",Tag.TAG_COMPOUND).getCompound(0).putString("Tokens","not tokens");preserved(h,root);h.succeed();
   }
   @GameTest(template="empty") public static void reputationPointWindowAndTokenBoundsArePreserved(GameTestHelper h){
      for(int points:new int[]{-1,101})preserved(h,root(owner(A,points,0)));preserved(h,root(owner(A,1,-1)));
      preserved(h,root(owner(A,0,0,TOKEN)));preserved(h,root(owner(A,5,0,new UUID(64,1),new UUID(64,2),new UUID(64,3),new UUID(64,4),new UUID(64,5))));h.succeed();
   }
   @GameTest(template="empty") public static void duplicateAndInvalidReputationUuidsArePreserved(GameTestHelper h){
      preserved(h,root(owner(ZERO,1,0,TOKEN)));preserved(h,root(owner(A,1,0,ZERO)));preserved(h,root(owner(A,2,0,TOKEN,TOKEN)));preserved(h,root(owner(A,0,0),owner(A,0,0)));
      var owner=owner(A,1,0);owner.getList("Tokens",Tag.TAG_INT_ARRAY).add(new IntArrayTag(new int[]{1,2}));preserved(h,root(owner));h.succeed();
   }
   @GameTest(template="empty") public static void oversizedReputationOwnersAndUnknownOwnerFieldsArePreserved(GameTestHelper h){
      var root=root();var owners=root.getList("Players",Tag.TAG_COMPOUND);for(int i=0;i<2049;i++)owners.add(owner(new UUID(65,i+1),0,0));preserved(h,root);
      var owner=owner(A,0,0);owner.putInt("Unknown",1);preserved(h,root(owner));h.succeed();
   }
   @GameTest(template="empty") public static void readonlyReputationDoesNotAliasInputOrSaveOutput(GameTestHelper h){
      var root=recorded().save(new CompoundTag());root.putInt("Version",2);var expected=root.copy();var data=BookMarketReputation.load(root);root.putInt("CallerMutation",1);data.save(new CompoundTag()).putInt("OutputMutation",1);
      h.assertTrue(data.save(new CompoundTag()).equals(expected)&&data.view(A,100).rank().equals("Unavailable"),"Read-only reputation changed its preserved root");h.succeed();
   }
   @GameTest(template="empty") public static void reputationViewsRejectUnverifiedOrInconsistentBenefits(GameTestHelper h){
      rejects(h,()->new BookMarketReputation.View(0,0,4,3,"Patron",false));rejects(h,()->new BookMarketReputation.View(10,0,4,1,"Newcomer",false));rejects(h,()->new BookMarketReputation.View(1,2,2,0,"Newcomer",false));rejects(h,()->new BookMarketReputation.View(100,0,4,3,"Patron",false));rejects(h,()->new BookMarketReputation.View(0,0,4,0,"Unavailable",true));h.succeed();
   }
}
