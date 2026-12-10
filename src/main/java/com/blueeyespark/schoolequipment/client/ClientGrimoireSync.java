package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import com.blueeyespark.schoolequipment.network.GrimoireSnapshotPacket;
import net.minecraft.client.Minecraft;

public final class ClientGrimoireSync {
   private ClientGrimoireSync() {}

   public static void apply(GrimoireSnapshotPacket snapshot) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null) return;
      ClientIndexAccess.accept(snapshot.indexUnlocked());
      ClientFeatureAccess.accept(snapshot.featureMask(),snapshot.featureRevision());
      GrimoireLocator.findMaster(minecraft.player, snapshot.bookId()).ifPresent(master -> {
         if (snapshot.revision() < GrimoireData.revision(master)) return;
         master.setTag(snapshot.tag() == null ? null : snapshot.tag().copy());
         if (minecraft.screen instanceof MasterGrimoireScreen screen && screen.matches(snapshot.bookId())) {
            // Rebind the screen to the live inventory object. Vanilla slot sync is allowed
            // to replace ItemStack instances, so the object used to open the screen can be stale.
            screen.applySnapshot(master, snapshot.revision());
         } else if (!snapshot.openScreen() && minecraft.screen instanceof CompactLoadoutScreen screen && screen.matches(snapshot.bookId())) {
            screen.acceptSnapshot(master,snapshot.revision());
         } else if (!snapshot.openScreen() && minecraft.screen instanceof CompactShopScreen screen && screen.matches(snapshot.bookId())) {
            screen.acceptSnapshot(master,snapshot.revision());
         } else if (snapshot.openScreen()) {
            minecraft.setScreen(new MasterGrimoireScreen(master));
         }
      });
   }
}
