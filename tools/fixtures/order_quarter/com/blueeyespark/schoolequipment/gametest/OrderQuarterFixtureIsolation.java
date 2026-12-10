package com.blueeyespark.schoolequipment.gametest;

import net.minecraftforge.event.RegisterGameTestsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.gametest.GameTestHolder;
import org.objectweb.asm.Type;

/** Fixture-only: the production addon bundles SRG-named BeforeBatch annotation
 * members which cannot execute in an official-mappings developer test runtime.
 * Keep its actual gameplay classes/resources intact; run only our declared tests.
 * This class is outside the product source set unless the opt-in init script runs.
 */
@Mod.EventBusSubscriber(modid="school_equipment_complements",bus=Mod.EventBusSubscriber.Bus.MOD)
public final class OrderQuarterFixtureIsolation {
 @SubscribeEvent public static void ownTestNamespace(RegisterGameTestsEvent event) {
  var holder=Type.getType(GameTestHolder.class);
  for(var scan:ModList.get().getAllScanData()) {
   scan.getAnnotations().removeIf(a->holder.equals(a.annotationType())
    &&a.clazz().getClassName().startsWith("com.inolia_zaicek.order_quarter_spell."));
  }
 }
}
