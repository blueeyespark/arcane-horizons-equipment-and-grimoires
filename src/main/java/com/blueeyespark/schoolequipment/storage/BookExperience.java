package com.blueeyespark.schoolequipment.storage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;

/** Native pickup preserves Mending and Forge XP-pickup hooks, including cancellation. */
public final class BookExperience {
   public static void award(ServerPlayer player,int amount){if(amount>0)ExperienceOrb.award(player.serverLevel(),player.position(),amount);}
   private BookExperience(){}
}
