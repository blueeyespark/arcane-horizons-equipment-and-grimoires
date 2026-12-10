package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.bridge.iron.IronSpellContainerAdapter;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

/** One authoritative lookup path for held and Curios-equipped Master Grimoires. */
public final class GrimoireLocator {
   private GrimoireLocator() {}

   public static boolean isMaster(ItemStack stack) {
      return !stack.isEmpty() && stack.is((Item) ModItems.MASTER_GRIMOIRE.get());
   }

   public static Optional<ItemStack> findMaster(Player player) {
      // A book visibly held by the player is the least surprising target.  Older builds
      // preferred Curios, which made the catalog operate on a second equipped copy while
      // the player was looking at the copy in their hand.
      if (isMaster(player.getMainHandItem())) {
         return Optional.of(player.getMainHandItem());
      }
      if (isMaster(player.getOffhandItem())) {
         return Optional.of(player.getOffhandItem());
      }
      Optional<ItemStack> equipped = CuriosApi.getCuriosInventory(player).resolve()
         .flatMap(handler -> handler.findFirstCurio((Item) ModItems.MASTER_GRIMOIRE.get()))
         .map(result -> result.stack());
      if (equipped.isPresent()) return equipped;
      for (ItemStack stack : player.getInventory().items) {
         if (isMaster(stack)) return Optional.of(stack);
      }
      return Optional.empty();
   }

   public static Optional<ItemStack> findMaster(Player player, UUID id) {
      if (matches(player.getMainHandItem(), id)) return Optional.of(player.getMainHandItem());
      if (matches(player.getOffhandItem(), id)) return Optional.of(player.getOffhandItem());
      Optional<ItemStack> equipped = CuriosApi.getCuriosInventory(player).resolve()
         .flatMap(handler -> handler.findCurios(stack -> matches(stack, id)).stream().findFirst())
         .map(result -> result.stack());
      if (equipped.isPresent()) return equipped;
      for (ItemStack stack : player.getInventory().items) {
         if (matches(stack, id)) return Optional.of(stack);
      }
      // Old books had no permanent id. Client and server can derive different temporary ids while
      // inventory NBT is being synchronized, so safely adopt the requested id when there is only
      // one unbound candidate available to this player.
      java.util.List<ItemStack> legacy = new java.util.ArrayList<>();
      CuriosApi.getCuriosInventory(player).resolve().ifPresent(handler -> handler
         .findCurios(stack -> isMaster(stack) && !GrimoireData.hasPersistentBookId(stack))
         .forEach(result -> legacy.add(result.stack())));
      if (isMaster(player.getMainHandItem()) && !GrimoireData.hasPersistentBookId(player.getMainHandItem())
         && !legacy.contains(player.getMainHandItem())) legacy.add(player.getMainHandItem());
      if (isMaster(player.getOffhandItem()) && !GrimoireData.hasPersistentBookId(player.getOffhandItem())
         && !legacy.contains(player.getOffhandItem())) legacy.add(player.getOffhandItem());
      for (ItemStack stack : player.getInventory().items) {
         if (isMaster(stack) && !GrimoireData.hasPersistentBookId(stack) && !legacy.contains(stack)) legacy.add(stack);
      }
      return legacy.size() == 1 ? Optional.of(legacy.get(0)) : Optional.empty();
   }

   private static boolean matches(ItemStack stack, UUID id) {
      return isMaster(stack) && GrimoireData.bookId(stack).equals(id);
   }

   public static Optional<ItemStack> findSource(Player player) {
      // Prefer an actual readable source if the other hand contains a weapon, food, or tool.
      if (!isMaster(player.getMainHandItem()) && IronSpellContainerAdapter.hasSpellContainer(player.getMainHandItem()))
         return Optional.of(player.getMainHandItem());
      if (!isMaster(player.getOffhandItem()) && IronSpellContainerAdapter.hasSpellContainer(player.getOffhandItem()))
         return Optional.of(player.getOffhandItem());
      if (!player.getMainHandItem().isEmpty() && !isMaster(player.getMainHandItem())) {
         return Optional.of(player.getMainHandItem());
      }
      if (!player.getOffhandItem().isEmpty() && !isMaster(player.getOffhandItem())) {
         return Optional.of(player.getOffhandItem());
      }
      return Optional.empty();
   }
}
