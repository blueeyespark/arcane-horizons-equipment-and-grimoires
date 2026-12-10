package com.blueeyespark.schoolequipment.compat;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Optional, reflection-only bridge for Electroblob's Wizardry Redux.
 * Wizardry spells are not Iron spells and must never be sent through Iron's
 * SpellRegistry. Keeping the API behind reflection preserves optional loading. */
public final class WizardryGrimoireCompatibility {
   public static final String MOD_ID = "ebwizardry";
   private static final String REGISTRY_UTILS = "com.binaris.wizardry.api.content.util.RegistryUtils";
   private static final String WAND_ITEM = "com.binaris.wizardry.content.item.WandItem";
   private static final Logger LOGGER = LoggerFactory.getLogger("Arcane Horizons/Wizardry");

   private WizardryGrimoireCompatibility() {}

   public static Optional<ExternalSpell> read(ItemStack source) {
      if (source == null || source.isEmpty() || !ModList.get().isLoaded(MOD_ID)) return Optional.empty();
      try {
         Class<?> utils = Class.forName(REGISTRY_UTILS);
         Object spell = utils.getMethod("getSpell", ItemStack.class).invoke(null, source);
         if (spell == null) return Optional.empty();
         ResourceLocation id = resource(spell, "getLocation");
         Object element = spell.getClass().getMethod("getElement").invoke(spell);
         ResourceLocation elementId = resource(element, "getLocation");
         Object tier = spell.getClass().getMethod("getTier").invoke(spell);
         int level = Math.max(1, ((Number)tier.getClass().getMethod("getLevel").invoke(tier)).intValue() + 1);
         // Wizardry returns its sentinel NONE spell for blank or unreadable
         // scrolls. Archiving that sentinel created the visible "None" entry
         // and a casting slot that could never fire.
         if (id == null || "none".equalsIgnoreCase(id.getPath()) || "empty".equalsIgnoreCase(id.getPath())) return Optional.empty();
         ResourceLocation page = elementId == null
            ? new ResourceLocation(MOD_ID, "arcane")
            : new ResourceLocation(MOD_ID, elementId.getPath());
         return Optional.of(new ExternalSpell(id, page, level, displayName(id)));
      } catch (ReflectiveOperationException | LinkageError ignored) {
         return Optional.empty();
      }
   }

   public static boolean owns(ResourceLocation spell) {
      return spell != null && MOD_ID.equals(spell.getNamespace());
   }

   public static boolean isWand(ItemStack stack) {
      if (stack == null || stack.isEmpty() || !ModList.get().isLoaded(MOD_ID)) return false;
      try { return Class.forName(WAND_ITEM).isInstance(stack.getItem()); }
      catch (ReflectiveOperationException | LinkageError ignored) { return false; }
   }

   /** Installs the Grimoire's selected inscription into Wizardry's real wand
    * container. The wand then owns targeting, charge behavior, projectiles,
    * cooldown and animation exactly as Wizardry expects. */
   public static boolean writeToWand(ItemStack wand, ResourceLocation id) {
      if (!isWand(wand) || !owns(id)) return false;
      try {
         Class<?> utils = Class.forName(REGISTRY_UTILS);
         net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
         String spellKey = (String)utils.getField("SPELL_KEY").get(null);
         tag.putString(spellKey, id.toString());
         Object spell = utils.getMethod("getSpellFromNbt", net.minecraft.nbt.CompoundTag.class).invoke(null, tag);
         if (spell == null || !id.equals(resource(spell, "getLocation"))) return false;
         Class<?> spellClass = Class.forName("com.binaris.wizardry.api.content.spell.Spell");
         utils.getMethod("setSpell", ItemStack.class, spellClass).invoke(null, wand, spell);
         return true;
      } catch (ReflectiveOperationException | LinkageError problem) {
         LOGGER.error("Could not install {} in Wizardry wand", id, problem);
         return false;
      }
   }

   /** Supplies the active class loadout through Wizardry's genuine multi-spell
    * storage. The Codex owns this array while equipped: changing class replaces
    * the old class rather than accumulating stale spells. Wizardry remains
    * solely responsible for selection, rendering and casting behavior. */
   public static boolean syncWandLoadout(ItemStack wand, Collection<ResourceLocation> supplied) {
      if (!isWand(wand) || supplied == null) return false;
      try {
         Class<?> helper = Class.forName("com.binaris.wizardry.api.content.util.CastItemDataHelper");
         Class<?> spellClass = Class.forName("com.binaris.wizardry.api.content.spell.Spell");
         Class<?> utils = Class.forName(REGISTRY_UTILS);
         @SuppressWarnings("unchecked") List<Object> existing = (List<Object>)helper.getMethod("getSpells", ItemStack.class).invoke(null, wand);
         Object current = helper.getMethod("getCurrentSpell", ItemStack.class).invoke(null, wand);
         int capacity = ((Number)wand.getItem().getClass().getMethod("getSpellSlotCount", ItemStack.class).invoke(wand.getItem(), wand)).intValue();
         List<Object> desired = new ArrayList<>();
         for (ResourceLocation id : supplied) {
            Object spell = spellFromId(utils, id);
            if (spell != null && desired.stream().noneMatch(value -> id.equals(safeResource(value)))) desired.add(spell);
            if (desired.size() >= capacity) break;
         }
         List<ResourceLocation> before = existing.stream().map(WizardryGrimoireCompatibility::safeResource).filter(java.util.Objects::nonNull).limit(capacity).toList();
         List<ResourceLocation> after = desired.stream().map(WizardryGrimoireCompatibility::safeResource).filter(java.util.Objects::nonNull).toList();
         if (before.equals(after)) return false;
         helper.getMethod("setSpells", ItemStack.class, Collection.class).invoke(null, wand, desired);
         if (current != null && after.contains(safeResource(current)))
            helper.getMethod("setCurrentSpell", ItemStack.class, spellClass).invoke(null, wand, current);
         return true;
      } catch (ReflectiveOperationException | LinkageError problem) {
         LOGGER.error("Could not synchronize the Grimoire loadout with Wizardry's wand array", problem);
         return false;
      }
   }

   private static Object spellFromId(Class<?> utils, ResourceLocation id) throws ReflectiveOperationException {
      net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
      tag.putString((String)utils.getField("SPELL_KEY").get(null), id.toString());
      Object spell = utils.getMethod("getSpellFromNbt", net.minecraft.nbt.CompoundTag.class).invoke(null, tag);
      return id.equals(safeResource(spell)) ? spell : null;
   }

   private static ResourceLocation safeResource(Object spell) {
      try { return resource(spell, "getLocation"); }
      catch (ReflectiveOperationException ignored) { return null; }
   }

   /** Casts a stored Wizardry spell through its native spell implementation.
    * The Master Grimoire pays the native spell's cost from Iron mana and uses
    * the native cooldown. This avoids free casts while retaining Wizardry's
    * own projectiles, effects, targeting and addon behavior. */
   public static boolean cast(Player player, InteractionHand hand, ItemStack master, ResourceLocation id) {
      if (player == null || !owns(id) || !ModList.get().isLoaded(MOD_ID)) return false;
      try {
         Class<?> utils = Class.forName(REGISTRY_UTILS);
         net.minecraft.nbt.CompoundTag spellTag = new net.minecraft.nbt.CompoundTag();
         // Wizardry does not use the literal key "Spell" here.  The old bridge
         // consequently resolved every catalog entry to its NONE sentinel.
         String spellKey = (String)utils.getField("SPELL_KEY").get(null);
         spellTag.putString(spellKey, id.toString());
         Object spell = utils.getMethod("getSpellFromNbt", net.minecraft.nbt.CompoundTag.class).invoke(null, spellTag);
         if (spell == null) return false;
         ResourceLocation resolved = resource(spell, "getLocation");
         if (!id.equals(resolved)) {
            LOGGER.warn("Refusing Wizardry cast: requested {} but registry resolved {}", id, resolved);
            return false;
         }
         int manaCost = Math.max(0, ((Number)spell.getClass().getMethod("getCost").invoke(spell)).intValue());
         // Resolve metadata before any native effect or mana debit. A missing cooldown API
         // must not turn an already executed cast into a reported failure.
         int cooldown = Math.max(0, ((Number)spell.getClass().getMethod("getCooldown").invoke(spell)).intValue());
         MagicData magic = MagicData.getPlayerMagicData(player);
         if (!player.getAbilities().instabuild && magic.getMana() < manaCost) {
            player.displayClientMessage(Component.literal("Not enough mana for " + displayName(id)), true);
            return false;
         }
         Class<?> modifiersClass = Class.forName("com.binaris.wizardry.api.content.spell.internal.SpellModifiers");
         Object modifiers = modifiersClass.getConstructor().newInstance();
         Class<?> contextClass = Class.forName("com.binaris.wizardry.api.content.spell.internal.PlayerCastContext");
         Object context = contextClass.getConstructor(net.minecraft.world.level.Level.class, Player.class,
            InteractionHand.class, int.class, modifiersClass).newInstance(player.level(), player, hand, 0, modifiers);
         Method cast = spell.getClass().getMethod("cast", contextClass);
         boolean success = Boolean.TRUE.equals(cast.invoke(spell, context));
         if (success && !player.getAbilities().instabuild) magic.setMana(Math.max(0, magic.getMana() - manaCost));
         if (success) {
            if (cooldown > 0) player.getCooldowns().addCooldown(master.getItem(), cooldown);
         }
         return success;
      } catch (ReflectiveOperationException | LinkageError problem) {
         LOGGER.error("Wizardry cast bridge failed for {}", id, problem);
         return false;
      }
   }

   public static String displayName(ResourceLocation id) {
      if (!owns(id)) return fallbackName(id);
      try {
         String key = "spell." + id.getNamespace() + "." + id.getPath();
         Component translated = Component.translatable(key);
         String value = translated.getString();
         return value.equals(key) || value.isBlank() ? fallbackName(id) : value;
      } catch (Throwable ignored) {
         return fallbackName(id);
      }
   }

   private static ResourceLocation resource(Object owner, String method) throws ReflectiveOperationException {
      if (owner == null) return null;
      Object value = owner.getClass().getMethod(method).invoke(owner);
      return value instanceof ResourceLocation id ? id : null;
   }

   private static String fallbackName(ResourceLocation id) {
      if (id == null) return "Unknown Wizardry Spell";
      String[] words = id.getPath().replace('-', '_').split("_");
      StringBuilder result = new StringBuilder();
      for (String word : words) if (!word.isEmpty()) {
         if (!result.isEmpty()) result.append(' ');
         result.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
      }
      return result.toString();
   }

   public record ExternalSpell(ResourceLocation id, ResourceLocation school, int level, String name) {}
}
