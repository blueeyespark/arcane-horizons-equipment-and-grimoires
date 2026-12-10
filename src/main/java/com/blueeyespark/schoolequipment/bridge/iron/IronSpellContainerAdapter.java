package com.blueeyespark.schoolequipment.bridge.iron;

import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import java.util.ArrayList;
import java.util.List;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public final class IronSpellContainerAdapter {
   private IronSpellContainerAdapter() {
   }

   public static boolean hasSpellContainer(ItemStack stack) {
      if (stack == null || stack.isEmpty()) return false;
      try {
         if (ISpellContainer.isSpellContainer(stack)) return true;
      } catch (Throwable ignored) {
         // Some optional addons throw while probing partially initialized items.
      }
      return !readMetadataSpells(stack).isEmpty();
   }

   public static List<IronSpellSnapshot> read(ItemStack stack) {
      List<IronSpellSnapshot> out = new ArrayList();
      if (stack == null || stack.isEmpty()) return out;
      boolean nativeContainer = false;
      try {
         nativeContainer = ISpellContainer.isSpellContainer(stack);
      } catch (Throwable ignored) {
      }
      if (nativeContainer) {
         try {
            ISpellContainer container = ISpellContainer.get(stack);
            for(Object nativeSlot : container.getActiveSpells()) {
               try {
                  NativeSpellContainers.Entry slot = NativeSpellContainers.entry(nativeSlot);
                  if (slot == null || slot.spell() == null || slot.spell().getSchoolType() == null) continue;
                  ResourceLocation spellId = ResourceLocation.tryParse(slot.spell().getSpellId());
                  ResourceLocation schoolId = slot.spell().getSchoolType().getId();
                  if (spellId != null && schoolId != null)
                     out.add(new IronSpellSnapshot(spellId, schoolId, Math.max(1, slot.level()), slot.locked()));
               } catch (Throwable ignored) {
                  // A malformed addon slot must not hide the other inscriptions in the same source.
               }
            }
         } catch (Throwable ignored) {
            // Treat broken third-party containers as unreadable instead of crashing absorption.
         }
      }
      // Spell Codex and a few other addons replace native scrolls with lightweight
      // page items.  They intentionally do not implement ISpellContainer, but keep
      // the registered Iron's spell id in NBT.  Reading the data generically keeps
      // those addons optional and also works for future page/scroll replacements.
      // Native containers own their inscriptions. Auxiliary NBT may contain
      // cached spell descriptions, targets or old recipes, not learned spells.
      // Even an empty/broken native container must not fall back to those IDs.
      if (!nativeContainer) out.addAll(readMetadataSpells(stack));
      return deduplicate(out);
   }

   private static List<IronSpellSnapshot> readMetadataSpells(ItemStack stack) {
      List<IronSpellSnapshot> out = new ArrayList<>();
      CompoundTag root = stack == null ? null : stack.getTag();
      if (root != null) collectMetadataSpells(root, out, 0, false, root);
      return deduplicate(out);
   }

   private static void collectMetadataSpells(Tag tag, List<IronSpellSnapshot> out, int depth,
                                              boolean spellContext, CompoundTag levelContext) {
      if (tag == null || depth > 12) return;
      if (tag instanceof CompoundTag compound) {
         for (String key : compound.getAllKeys()) {
            Tag value = compound.get(key);
            String normalized = key.toLowerCase(java.util.Locale.ROOT).replace("-", "_");
            boolean keyedSpell = normalized.contains("spell") || normalized.contains("scroll")
               || normalized.contains("inscription") || normalized.contains("ability");
            boolean identityKey = normalized.equals("id") || normalized.equals("name")
               || normalized.equals("resource") || normalized.equals("resource_location");
            if (value instanceof StringTag text && ((keyedSpell
                  && (normalized.contains("id") || normalized.equals("spell")))
                  || (spellContext && identityKey))) {
               addRegisteredSpell(text.getAsString(), compound, out);
            }
            if (value instanceof CompoundTag child)
               collectMetadataSpells(child, out, depth + 1, spellContext || keyedSpell, child);
            else if (value instanceof ListTag)
               collectMetadataSpells(value, out, depth + 1, spellContext || keyedSpell, compound);
         }
      } else if (tag instanceof ListTag list) {
         for (Tag child : list) {
            if (spellContext && child instanceof StringTag text)
               addRegisteredSpell(text.getAsString(), levelContext, out);
            else collectMetadataSpells(child, out, depth + 1, spellContext, levelContext);
         }
      }
   }

   private static void addRegisteredSpell(String rawId, CompoundTag context, List<IronSpellSnapshot> out) {
      ResourceLocation id = ResourceLocation.tryParse(rawId);
      if (id == null) return;
      try {
         AbstractSpell spell = SpellRegistry.getSpell(id);
         if (spell == null || !id.equals(spell.getSpellResource()) || !spell.isEnabled()
               || spell.getSchoolType() == null || spell.getSchoolType().getId() == null) return;
         int level = spell.getMinLevel();
         for (String key : List.of("spell_level", "spellLevel", "level")) {
            if (context.contains(key, Tag.TAG_ANY_NUMERIC)) {
               level = context.getInt(key);
               break;
            }
         }
         level = Math.max(spell.getMinLevel(), Math.min(spell.getMaxLevel(), Math.max(1, level)));
         out.add(new IronSpellSnapshot(id, spell.getSchoolType().getId(), level, false));
      } catch (Throwable ignored) {
         // Optional addon metadata must never be allowed to break the base mod.
      }
   }

   private static List<IronSpellSnapshot> deduplicate(List<IronSpellSnapshot> input) {
      java.util.Map<ResourceLocation, IronSpellSnapshot> strongest = new java.util.LinkedHashMap<>();
      for (IronSpellSnapshot spell : input) {
         IronSpellSnapshot prior = strongest.get(spell.spellId());
         if (prior == null || spell.level() > prior.level()) strongest.put(spell.spellId(), spell);
      }
      // Each inscription is imported/rewarded once at its strongest real tier,
      // independent of the order supplied by an addon container or page list.
      return new ArrayList<>(strongest.values());
   }
}
