package com.blueeyespark.schoolequipment.grimoire;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.blueeyespark.schoolequipment.compat.AdaptiveBalanceProfile;
import com.blueeyespark.schoolequipment.bridge.iron.GrimoireCastingAdapter;
import com.blueeyespark.schoolequipment.config.ArcaneHorizonsConfig;
import com.blueeyespark.schoolequipment.compat.magic.MagicProviderRegistry;
import com.blueeyespark.schoolequipment.upgrade.OrbUpgrades;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import com.blueeyespark.schoolequipment.bridge.iron.NativeSpellBook;
import com.blueeyespark.schoolequipment.bridge.iron.SpellbookBonus;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import com.blueeyespark.schoolequipment.network.GrimoireSync;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.SlotContext;

public class MasterGrimoireItem extends NativeSpellBook {
   private static final UUID ADAPTIVE_POWER_ID = UUID.fromString("3593de0d-43ec-4908-b8ea-789d92c8c001");
   private static final UUID ADAPTIVE_MANA_ID = UUID.fromString("3593de0d-43ec-4908-b8ea-789d92c8c002");
   private static final UUID ADAPTIVE_COOLDOWN_ID = UUID.fromString("3593de0d-43ec-4908-b8ea-789d92c8c003");
   private static final UUID ADAPTIVE_REGEN_ID = UUID.fromString("3593de0d-43ec-4908-b8ea-789d92c8c004");
   private static final UUID ADAPTIVE_CAST_ID = UUID.fromString("3593de0d-43ec-4908-b8ea-789d92c8c005");
   private static final UUID ADAPTIVE_RESIST_ID = UUID.fromString("3593de0d-43ec-4908-b8ea-789d92c8c006");

   /** Iron's native lectern path uses the open BookModel instead of the held-item sprite. */
   @Override public java.util.Optional<ResourceLocation> simpleTextureOverride(ItemStack stack){
      return java.util.Optional.of(new ResourceLocation("minecraft","textures/entity/enchanting_table_book.png"));
   }

   public MasterGrimoireItem(Item.Properties p) {
      super(10, p.stacksTo(1).fireResistant());
      this.withSpellbookBonuses(new SpellbookBonus[]{new SpellbookBonus(AttributeRegistry.SPELL_POWER, 0.5D, Operation.MULTIPLY_BASE), new SpellbookBonus(AttributeRegistry.MAX_MANA, 450.0D, Operation.ADDITION), new SpellbookBonus(AttributeRegistry.COOLDOWN_REDUCTION, 0.2D, Operation.MULTIPLY_BASE), new SpellbookBonus(AttributeRegistry.MANA_REGEN, 0.2D, Operation.MULTIPLY_BASE), new SpellbookBonus(AttributeRegistry.CAST_TIME_REDUCTION, 0.15D, Operation.MULTIPLY_BASE), new SpellbookBonus(AttributeRegistry.SPELL_RESIST, 0.15D, Operation.MULTIPLY_BASE)});
   }

   /** Match the live pack instead of hard-coding one addon. Iron's top +300
    * mana book yields our +450 baseline; a +500 addon book yields +700, and
    * exceptionally strong packs are bounded at +850. Optional addons remain
    * optional and a broken item is ignored rather than breaking this book. */
   @Override
   public Multimap<Attribute, AttributeModifier> getAttributeModifiers(SlotContext context, UUID uuid, ItemStack stack) {
      UUID soulbound = GrimoireSoulbind.boundOwner(stack);
      // Do not provide passive Curios combat bonuses to a thief carrying
      // another scholar's soulbound book. No external equipment is modified.
      if (soulbound != null && (context.entity() == null || !soulbound.equals(context.entity().getUUID())))
         return ImmutableMultimap.of();
      Multimap<Attribute, AttributeModifier> base = super.getAttributeModifiers(context, uuid, stack);
      AdaptiveBalanceProfile.MasterStats stats = AdaptiveBalanceProfile.masterStats(context, uuid, this);
      ImmutableMultimap.Builder<Attribute, AttributeModifier> result = ImmutableMultimap.builder();
      // Replace the six Master Grimoire baseline modifiers as one coherent
      // tier. Orb modifiers are applied separately and continue to stack.
      for (Map.Entry<Attribute, AttributeModifier> entry : base.entries()) {
         Attribute attribute = entry.getKey();
         if (attribute != AttributeRegistry.SPELL_POWER.get()
               && attribute != AttributeRegistry.MAX_MANA.get()
               && attribute != AttributeRegistry.COOLDOWN_REDUCTION.get()
               && attribute != AttributeRegistry.MANA_REGEN.get()
               && attribute != AttributeRegistry.CAST_TIME_REDUCTION.get()
               && attribute != AttributeRegistry.SPELL_RESIST.get()) {
            result.put(attribute, entry.getValue());
         }
      }
      result.put(AttributeRegistry.SPELL_POWER.get(), new AttributeModifier(
         ADAPTIVE_POWER_ID, "Arcane Horizons adaptive spell power", stats.spellPower(), Operation.MULTIPLY_BASE));
      result.put(AttributeRegistry.MAX_MANA.get(), new AttributeModifier(
         ADAPTIVE_MANA_ID, "Arcane Horizons adaptive mana", stats.mana(), Operation.ADDITION));
      result.put(AttributeRegistry.COOLDOWN_REDUCTION.get(), new AttributeModifier(
         ADAPTIVE_COOLDOWN_ID, "Arcane Horizons adaptive cooldown", stats.cooldown(), Operation.MULTIPLY_BASE));
      result.put(AttributeRegistry.MANA_REGEN.get(), new AttributeModifier(
         ADAPTIVE_REGEN_ID, "Arcane Horizons adaptive mana regeneration", stats.manaRegen(), Operation.MULTIPLY_BASE));
      result.put(AttributeRegistry.CAST_TIME_REDUCTION.get(), new AttributeModifier(
         ADAPTIVE_CAST_ID, "Arcane Horizons adaptive cast time", stats.castTime(), Operation.MULTIPLY_BASE));
      result.put(AttributeRegistry.SPELL_RESIST.get(), new AttributeModifier(
         ADAPTIVE_RESIST_ID, "Arcane Horizons adaptive spell resistance", stats.spellResist(), Operation.MULTIPLY_BASE));
      // OrbUpgrades.effective appends Convergence after all ordinary caps.
      // Do not duplicate it here; Iron's attribute event applies that single
      // above-balancer bonus to every supported equipment item.
      return result.build();
   }

   @Override
   public void inventoryTick(ItemStack stack, Level level, net.minecraft.world.entity.Entity entity, int slot, boolean selected) {
      super.inventoryTick(stack, level, entity, slot, selected);
      // Give every physical book a permanent identity as soon as the server sees it.
      // NBT-derived temporary ids collide for identical books and change as the archive changes.
      if (!level.isClientSide && !GrimoireData.hasPersistentBookId(stack)) {
         GrimoireData.persistBookId(stack, java.util.UUID.randomUUID());
      }
      if (!level.isClientSide && GrimoireData.repairLegacyImports(stack)) {
         GrimoireCastingAdapter.materialize(stack);
         GrimoireData.touch(stack);
         if (entity instanceof ServerPlayer serverPlayer) GrimoireSync.send(serverPlayer, stack, false);
      }
      // Inventory and Curios synchronization can replace Iron's spell-container
      // tag after our archive snapshot arrives. Heal only a detected mismatch.
      if (!level.isClientSide && entity.tickCount % 20 == 0
            && GrimoireCastingAdapter.needsMaterialization(stack)) {
         GrimoireCastingAdapter.materialize(stack);
         if (entity instanceof ServerPlayer serverPlayer) GrimoireSync.send(serverPlayer, stack, false);
      }
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      UUID soulbound = GrimoireSoulbind.boundOwner(stack);
      if (soulbound != null && !soulbound.equals(player.getUUID())) {
         if (!level.isClientSide) player.displayClientMessage(Component.literal(
             "This Master Grimoire is soulbound to another scholar. You cannot open or cast through it.")
             .withStyle(ChatFormatting.RED), true);
         return InteractionResultHolder.fail(stack);
      }
      if (!level.isClientSide && !GrimoireData.hasPersistentBookId(stack)) {
         GrimoireData.persistBookId(stack, java.util.UUID.randomUUID());
      }
      if (!player.isShiftKeyDown()) {
         ResourceLocation active = GrimoireData.activeSchool(stack);
         if (active != null) {
            ResourceLocation selected = GrimoireData.selectedNativeSpell(stack, active);
            if (selected != null) {
               if (!level.isClientSide) {
                  boolean cast = MagicProviderRegistry.cast(player, hand, stack, selected);
                  if (cast) {
                     GrimoireData.recordCast(stack, active, selected);
                     GrimoireData.touch(stack);
                     if (player instanceof ServerPlayer serverPlayer) {
                        com.blueeyespark.schoolequipment.research.ResearchLedger.record(serverPlayer,
                           com.blueeyespark.schoolequipment.research.ResearchLedger.Domain.CASTING,
                           "native_spell_cast", selected, 1, "Native provider confirmed cast through Master Grimoire; hand=" + hand);
                        com.blueeyespark.schoolequipment.research.FieldResearchEvents.spellAction(serverPlayer, selected, false);
                        GrimoireSync.send(serverPlayer, stack, false);
                     }
                  }
                  return cast ? InteractionResultHolder.success(stack) : InteractionResultHolder.fail(stack);
               }
               return InteractionResultHolder.success(stack);
            }
         }
         GrimoireCastingAdapter.materialize(stack);
         return super.use(level, player, hand);
      } else {
         InteractionHand otherHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
         ItemStack source = player.getItemInHand(otherHand);
         if (!source.isEmpty()) {
            if (source.getItem() instanceof MasterGrimoireItem) {
               if (!level.isClientSide) {
                  player.displayClientMessage(Component.literal("A Master Grimoire cannot bind another Master Grimoire.").withStyle(ChatFormatting.RED), true);
               }

               return InteractionResultHolder.fail(stack);
            } else {
               return !level.isClientSide && !bindBook(stack, source, player) ? InteractionResultHolder.fail(stack) : InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
            }
         } else {
            List<ResourceLocation> pages = new ArrayList(GrimoireData.schools(stack));
            if (!pages.isEmpty()) {
               if (!level.isClientSide) {
                  cyclePage(stack, player);
               }

               return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
            } else {
               return InteractionResultHolder.pass(stack);
            }
         }
      }
   }

   public static boolean cyclePage(ItemStack stack, Player player) {return cyclePage(stack,player,1);}
   public static boolean cyclePage(ItemStack stack, Player player,int direction) {
      if(direction!=1&&direction!=-1)return false;
      ResourceLocation next = GrimoireData.schoolAtOffset(stack, GrimoireData.activeSchool(stack), direction);
      if (next == null) {
         player.displayClientMessage(Component.literal("The Master Grimoire has no school pages yet.").withStyle(ChatFormatting.RED), true);
         return false;
      } else {
         if (!GrimoireCastingAdapter.activateSchool(stack, next)) return false;
         GrimoireData.touch(stack);
         player.displayClientMessage(Component.literal("Master Grimoire: ").append(schoolName(next)).withStyle(ChatFormatting.AQUA), true);
         return true;
      }
   }

   public static boolean bindBook(ItemStack master, ItemStack source, Player player) {
      if (source.getItem() instanceof MasterGrimoireItem) {
         return false;
      } else {
         // Preserve one permanent identity before successful absorption changes legacy NBT-derived identity.
         java.util.UUID stableBookId = GrimoireData.bookId(master);
         GrimoireBindingTransaction.Preview preview = GrimoireBindingTransaction.preview(master, source);
         if (!preview.success()) {
            String message = switch (preview.reason()) {
               case "school_locked" -> "Attune that addon school with its rune in the third ritual ring first.";
               case "duplicate_source" -> "That exact spell source is already archived.";
               case "no_progress" -> "Those inscriptions are not stronger than the ones already archived.";
               default -> "That held item is not a spellbook or spell scroll with readable inscriptions.";
            };
            player.displayClientMessage(Component.literal(message).withStyle(ChatFormatting.RED), true);
            return false;
         } else {
            GrimoireData.persistBookId(preview.result(), stableBookId);
            master.setTag(preview.result().getTag() == null ? null : preview.result().getTag().copy());

            GrimoireCastingAdapter.materialize(master);
            GrimoireData.touch(master);
            if (!player.getAbilities().instabuild) {
               source.shrink(1);
            }

            if (player instanceof ServerPlayer serverPlayer) GrimoireSync.send(serverPlayer, master, false);

            player.displayClientMessage(Component.literal("Absorbed source: " + preview.discovered() + " learned, " + preview.upgraded() + " upgraded, +" + preview.insight() + " repeat Insight. Absorbed spells are ready to equip and cast.").withStyle(ChatFormatting.GREEN), false);
            String toast = preview.insight() > 0 ? "Absorbed: +" + preview.insight() + " Insight"
               : preview.discovered() > 0 ? "Learned " + preview.discovered() + " spell" + (preview.discovered() == 1 ? "" : "s")
               : preview.upgraded() > 0 ? "Upgraded " + preview.upgraded() + " spell" + (preview.upgraded() == 1 ? "" : "s")
               : "Source absorbed";
            player.displayClientMessage(Component.literal(toast).withStyle(ChatFormatting.GREEN), true);
            return true;
         }
      }
   }

   public static void showMissingSource(Player player) {
      player.displayClientMessage(Component.literal("Hold the spellbook or scroll you want the equipped Master Grimoire to absorb.").withStyle(ChatFormatting.RED), true);
   }

   public static void showMissingEquippedMaster(Player player) {
      player.displayClientMessage(Component.literal("Equip the Master Grimoire in the spellbook slot first.").withStyle(ChatFormatting.RED), true);
   }

   @Override
   public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
      int pages = GrimoireData.schools(stack).size();
      int spells = 0;

      for(ResourceLocation school : GrimoireData.schools(stack)) {
         spells += GrimoireData.learnedSpells(stack, school).size();
      }

      lines.add(Component.translatable("tooltip.school_equipment_complements.master_grimoire.pages", new Object[]{pages}).withStyle(ChatFormatting.AQUA));
      lines.add(Component.translatable("tooltip.school_equipment_complements.master_grimoire.spells", new Object[]{spells}).withStyle(ChatFormatting.LIGHT_PURPLE));
      lines.add(Component.literal("Arcane Insight: " + GrimoireData.insight(stack)).withStyle(ChatFormatting.LIGHT_PURPLE));
      if (GrimoireSoulbind.boundOwner(stack) != null) {
         lines.add(Component.literal("Soulbound Master Grimoire - protected against unauthorized use.")
               .withStyle(ChatFormatting.GOLD));
         lines.add(Component.literal("Its scholar may recall or release the bond.")
               .withStyle(ChatFormatting.GRAY));
      } else {
         lines.add(Component.literal("Not soulbound - hold and use /arcane_horizons grimoire bind.")
               .withStyle(ChatFormatting.DARK_GRAY));
      }
      lines.add(Component.literal("Addon schools: attune their runes in the third ritual ring.").withStyle(ChatFormatting.GRAY));
      ResourceLocation active = GrimoireData.activeSchool(stack);
      if (active != null) {
         lines.add(Component.translatable("tooltip.school_equipment_complements.master_grimoire.active", new Object[]{schoolName(active)}).withStyle(ChatFormatting.GOLD));
         var entries = GrimoireCatalog.entries(stack, active);
         long revealed = entries.stream().filter(GrimoireCatalog.Entry::discovered).count();
         long castable = entries.stream().filter(GrimoireCatalog.Entry::learned).count();
         lines.add(Component.translatable("tooltip.school_equipment_complements.master_grimoire.catalog", revealed, castable, entries.size()).withStyle(ChatFormatting.AQUA));
         int casts = GrimoireData.schoolCasts(stack, active);
         int rank = GrimoireData.masteryRank(casts);
         int next = GrimoireData.nextMasteryThreshold(casts);
         Component progress = next < 0
            ? Component.translatable("tooltip.school_equipment_complements.master_grimoire.mastery_max", rank, casts)
            : Component.translatable("tooltip.school_equipment_complements.master_grimoire.mastery", rank, casts, next);
         lines.add(progress.copy().withStyle(ChatFormatting.LIGHT_PURPLE));
      }

   }

   private static Component schoolName(ResourceLocation id) {
      SchoolType school = SchoolRegistry.getSchool(id);
      return school == null ? Component.literal(id.toString()) : school.getDisplayName().copy();
   }

   private static int availableSpells(ItemStack master, ResourceLocation schoolId) {
      return GrimoireCatalog.entries(master, schoolId).size();
   }
}
