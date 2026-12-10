package com.blueeyespark.schoolequipment.compat.magic;

import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Optional bridge contract for magic systems that do not use Iron's native spell registry. */
public interface MagicProvider {
   String id();
   boolean available();
   boolean owns(ResourceLocation spellId);
   Optional<ImportedSpell> read(ItemStack source);
   default java.util.List<ImportedSpell> readAll(ItemStack source) { return read(source).stream().toList(); }
   /** A proxy without its native program is not a usable inscription. */
   default boolean requiresPayload(ResourceLocation ironSpellId) { return false; }
   String displayName(ResourceLocation spellId, ItemStack payload);
   boolean validForPage(ResourceLocation spellId, ResourceLocation schoolId);
   default ResourceLocation icon(ResourceLocation spellId, ItemStack payload) { return null; }

   default boolean canCastNatively() { return false; }
   /** Return true only after the native implementation confirms success, not merely after requesting/starting a cast.
    * Providers own native costs, cooldowns and failure recovery; AH cannot roll back arbitrary provider side effects. */
   default boolean cast(Player player, InteractionHand hand, ItemStack master, ResourceLocation spellId) { return false; }
   default ResourceLocation ironProxy(ItemStack payload) { return null; }
   default boolean restoreProxyPayload(ItemStack master, int slot, ItemStack payload) { return false; }

   record ImportedSpell(ResourceLocation id, ResourceLocation school, int level, String name,
                        ItemStack payload, ResourceLocation ironProxy) {}
}
