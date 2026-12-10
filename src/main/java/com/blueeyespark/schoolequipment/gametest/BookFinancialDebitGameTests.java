package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class BookFinancialDebitGameTests {
   private static ItemStack book(){var b=new ItemStack(ModItems.MASTER_GRIMOIRE.get());GrimoireData.setInsight(b,100);return b;}
   @GameTest(template="empty") public static void futureBookCannotReportSuccessfulDetachedDebit(GameTestHelper h){var b=book();b.getTag().getCompound(GrimoireData.ROOT).putInt("Format",GrimoireData.FORMAT+1);var before=b.save(new CompoundTag());h.assertTrue(!GrimoireData.spendInsight(b,10,"Fixture")&&before.equals(b.save(new CompoundTag()))&&GrimoireData.insight(b)==100,"Future book reported a debit without retaining it");h.succeed();}
   @GameTest(template="empty") public static void malformedPagesCannotReportSuccessfulDetachedDebit(GameTestHelper h){var b=book();b.getTag().getCompound(GrimoireData.ROOT).putString("Pages","invalid");var before=b.save(new CompoundTag());h.assertTrue(!GrimoireData.spendInsight(b,10)&&before.equals(b.save(new CompoundTag())),"Malformed book reported successful detached debit");h.succeed();}
   @GameTest(template="empty") public static void validDebitRetainsActualBalanceAndOneHistoryEntry(GameTestHelper h){var b=book();int old=GrimoireData.insightHistory(b).size();h.assertTrue(GrimoireData.spendInsight(b,10,"Fixture")&&GrimoireData.insight(b)==90&&GrimoireData.insightHistory(b).size()==old+1,"Normal debit or history changed");h.succeed();}
   @GameTest(template="empty") public static void insufficientAndNegativeDebitsRemainNonMutating(GameTestHelper h){var b=book();var before=b.save(new CompoundTag());h.assertTrue(!GrimoireData.spendInsight(b,101)&&!GrimoireData.spendInsight(b,-1)&&before.equals(b.save(new CompoundTag())),"Rejected debit changed state");h.succeed();}
}
