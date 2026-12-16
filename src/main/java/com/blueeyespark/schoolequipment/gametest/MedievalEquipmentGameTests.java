package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.network.MedievalPolicySnapshotPacket;
import com.blueeyespark.schoolequipment.policy.MedievalEquipmentConfig;
import com.blueeyespark.schoolequipment.policy.MedievalEquipmentPolicy;
import io.netty.buffer.Unpooled;
import java.util.*;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Isolated namespace: changes real server config temporarily, never a player world. */
@GameTestHolder("school_equipment_medieval") @PrefixGameTestTemplate(false)
public final class MedievalEquipmentGameTests {
    private MedievalEquipmentGameTests() {}
    @GameTest(template="empty", timeoutTicks=200)
    public static void nativeTogglePreservesRecipesLootAndSavedItems(GameTestHelper helper) {
        boolean previousEnabled = MedievalEquipmentConfig.ENABLED.get();
        List<? extends String> previousItems = List.copyOf(MedievalEquipmentConfig.BLOCKED_ITEMS.get());
        var level = helper.getLevel();
        var player = FakePlayerFactory.getMinecraft(level);
        ItemStack previousHand = player.getMainHandItem().copy();
        var crossbow = new ItemStack(Items.CROSSBOW);
        crossbow.getOrCreateTag().putString("preserved", "original player item");
        var saved = crossbow.save(new net.minecraft.nbt.CompoundTag());
        var crossbowRecipe = new ResourceLocation("minecraft", "crossbow");
        var manager = level.getRecipeManager();
        var slotId = UUID.randomUUID();
        var curioModifier = com.blueeyespark.schoolequipment.compat.OsmiumAttributeCurio.modifiersForSlot(
            net.minecraft.world.entity.ai.attributes.Attributes.LUCK,
            new net.minecraft.world.entity.ai.attributes.AttributeModifier(UUID.randomUUID(), "native curio control", 3.5,
                net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION), slotId)
            .get(net.minecraft.world.entity.ai.attributes.Attributes.LUCK).iterator().next();
        helper.assertTrue(curioModifier.getId().equals(slotId) && curioModifier.getAmount() == 3.5
            && curioModifier.getOperation() == net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION,
            "Osmium curio adapter lost its attribute amount, operation or slot identity");
        helper.assertTrue(new ItemStack(Items.DIAMOND_SWORD).is(net.minecraft.tags.TagKey.create(
            net.minecraft.core.registries.Registries.ITEM, new ResourceLocation("minecraft", "swords"))),
            "Forge sword tag bridge missing for original Majo enchantments");
        helper.assertTrue(new ItemStack(Items.DIAMOND_SWORD).is(net.minecraft.tags.TagKey.create(
            net.minecraft.core.registries.Registries.ITEM, new ResourceLocation("majospellenchantment", "mana_reaper_compatible"))),
            "Majo compatibility tag treats swords as an item instead of a tag");
        try {
            MedievalEquipmentConfig.ENABLED.set(false);
            var originalColour = net.minecraft.network.chat.TextColor.fromRgb(0x123456);
            helper.assertTrue(com.blueeyespark.schoolequipment.compat.RestrictionsRecipeCompatibility.displayColourOrDefault(originalColour) == originalColour,
                "Restrictions colour bridge must preserve provider colours");
            helper.assertTrue(((net.minecraft.network.chat.TextColor) com.blueeyespark.schoolequipment.compat.RestrictionsRecipeCompatibility.displayColourOrDefault(null)).getValue() == 0xFFFFFF,
                "Unstyled addon manuscripts must render with a neutral fallback");
            helper.assertTrue(!com.blueeyespark.schoolequipment.compat.RestrictionsRecipeCompatibility.schoolRecipePath(new ResourceLocation("cursed_school", "curse"))
                .equals(com.blueeyespark.schoolequipment.compat.RestrictionsRecipeCompatibility.schoolRecipePath(new ResourceLocation("cursespells", "curse"))),
                "Different addon schools collided on a manuscript recipe ID");
            helper.assertTrue(com.blueeyespark.schoolequipment.compat.RestrictionsRecipeCompatibility.schoolRecipePath(new ResourceLocation("irons_spellbooks", "fire")).equals("fire"),
                "Core manuscript recipe identity changed");
            var manuscriptId = new ResourceLocation("irons_restrictions", "native_control_manuscript");
            var firstManuscript = manuscript(manuscriptId, Items.PAPER);
            var replacementManuscript = manuscript(manuscriptId, Items.BOOK);
            var isolatedRecipes = new net.minecraft.world.item.crafting.RecipeManager();
            boolean vanillaRejected = false;
            try { isolatedRecipes.replaceRecipes(List.of(firstManuscript, replacementManuscript)); }
            catch (IllegalStateException expected) { vanillaRejected = true; }
            helper.assertTrue(vanillaRejected, "Vanilla duplicate-recipe rejection was weakened");
            com.blueeyespark.schoolequipment.compat.RestrictionsRecipeCompatibility.replaceGenerated(isolatedRecipes, List.of(firstManuscript, replacementManuscript));
            helper.assertTrue(isolatedRecipes.getRecipes().size() == 1 && isolatedRecipes.byKey(manuscriptId).orElseThrow().getResultItem(level.registryAccess()).is(Items.BOOK),
                "Scoped manuscript regeneration did not replace its previous definition");
            var nativeOffer = com.blueeyespark.schoolequipment.grimoire.GrimoireRelicShop.offers().stream()
                .filter(offer -> offer.kind() == com.blueeyespark.schoolequipment.grimoire.GrimoireRelicShop.Kind.WEAPON).findFirst().orElseThrow();
            helper.assertTrue(com.blueeyespark.schoolequipment.grimoire.GrimoireRelicShop.find(nativeOffer.itemId()).isPresent(), "Baseline provider weapon offer unavailable");
            MedievalEquipmentConfig.BLOCKED_ITEMS.set(List.of("minecraft:crossbow", nativeOffer.itemId().toString(), "missing_optional_mod:weapon"));
            helper.assertTrue(manager.byKey(crossbowRecipe).isPresent(), "Native crossbow recipe missing before test");
            helper.assertTrue(!MedievalEquipmentPolicy.isBlocked(crossbow), "Disabled feature blocked item");
            helper.assertTrue(loot(helper).size() == 2, "Disabled feature changed native loot");

            MedievalEquipmentConfig.ENABLED.set(true);
            helper.assertTrue(MedievalEquipmentPolicy.isBlocked(crossbow), "Enabled rule missed configured item");
            helper.assertTrue(!MedievalEquipmentPolicy.isBlocked(new ItemStack(Items.DIAMOND_SWORD)), "Unlisted fantasy control was blocked");
            helper.assertTrue(com.blueeyespark.schoolequipment.grimoire.GrimoireRelicShop.find(nativeOffer.itemId()).isEmpty(), "Cached shop lookup sold blocked equipment");
            helper.assertTrue(com.blueeyespark.schoolequipment.grimoire.GrimoireRelicShop.offers().stream().noneMatch(offer -> offer.itemId().equals(nativeOffer.itemId())), "Shop view exposed blocked equipment");
            helper.assertTrue(manager.byKey(crossbowRecipe).isEmpty(), "Recipe ID lookup bypassed policy");
            helper.assertTrue(com.blueeyespark.schoolequipment.compat.RestrictionsRecipeCompatibility.rawSnapshot(manager).stream().anyMatch(recipe -> recipe.getId().equals(crossbowRecipe)),
                "Recipe regeneration lost an original hidden by the reversible equipment rule");
            helper.assertTrue(manager.getRecipes().stream().noneMatch(MedievalEquipmentPolicy::isRecipeBlocked), "Recipe collection bypassed policy");
            helper.assertTrue(manager.getAllRecipesFor(RecipeType.CRAFTING).stream().noneMatch(MedievalEquipmentPolicy::isRecipeBlocked), "Typed recipe collection bypassed policy");
            var grid = new net.minecraft.world.inventory.TransientCraftingContainer(new net.minecraft.world.inventory.AbstractContainerMenu(null, 0) {
                public net.minecraft.world.item.ItemStack quickMoveStack(net.minecraft.world.entity.player.Player who, int index) { return ItemStack.EMPTY; }
                public boolean stillValid(net.minecraft.world.entity.player.Player player) { return true; }
            }, 3, 3);
            grid.setItem(0, new ItemStack(Items.STICK)); grid.setItem(1, new ItemStack(Items.IRON_INGOT)); grid.setItem(2, new ItemStack(Items.STICK));
            grid.setItem(3, new ItemStack(Items.STRING)); grid.setItem(4, new ItemStack(Items.TRIPWIRE_HOOK)); grid.setItem(5, new ItemStack(Items.STRING));
            grid.setItem(7, new ItemStack(Items.STICK));
            helper.assertTrue(manager.getRecipeFor(RecipeType.CRAFTING, grid, level).isEmpty(), "Crafting lookup bypassed policy");
            helper.assertTrue(manager.getRecipeFor(RecipeType.CRAFTING, grid, level, crossbowRecipe).isEmpty(), "Cached recipe lookup bypassed policy");
            helper.assertTrue(manager.getRecipesFor(RecipeType.CRAFTING, grid, level).isEmpty(), "Crafting list lookup bypassed policy");

            player.setItemInHand(InteractionHand.MAIN_HAND, crossbow);
            var use = new PlayerInteractEvent.RightClickItem(player, InteractionHand.MAIN_HAND);
            MinecraftForge.EVENT_BUS.post(use);
            helper.assertTrue(use.isCanceled(), "Forge right-click guard did not cancel");
            var attack = new AttackEntityEvent(player, player);
            MinecraftForge.EVENT_BUS.post(attack);
            helper.assertTrue(attack.isCanceled(), "Forge attack guard did not cancel");
            var start = new LivingEntityUseItemEvent.Start(player, crossbow, 30);
            MinecraftForge.EVENT_BUS.post(start);
            helper.assertTrue(start.isCanceled(), "Use-start guard did not cancel");

            var drops = new ArrayList<ItemEntity>();
            drops.add(new ItemEntity(level, 0, 80, 0, crossbow.copy()));
            drops.add(new ItemEntity(level, 0, 80, 0, new ItemStack(Items.DIAMOND)));
            MinecraftForge.EVENT_BUS.post(new LivingDropsEvent(new Zombie(level), level.damageSources().generic(), drops, 0, false));
            helper.assertTrue(drops.size() == 1 && drops.get(0).getItem().is(Items.DIAMOND), "Native mob drop filter failed");
            var playerDrops = new ArrayList<ItemEntity>();
            playerDrops.add(new ItemEntity(level, 0, 80, 0, crossbow.copy()));
            MinecraftForge.EVENT_BUS.post(new LivingDropsEvent(player, level.damageSources().generic(), playerDrops, 0, false));
            helper.assertTrue(playerDrops.size() == 1, "Existing player-owned item was deleted");
            var generated = loot(helper);
            helper.assertTrue(generated.size() == 1 && generated.get(0).is(Items.DIAMOND_SWORD), "Registered native global loot modifier failed");
            helper.assertTrue(saved.equals(crossbow.save(new net.minecraft.nbt.CompoundTag())), "Rule rewrote the saved item");

            var buffer = new FriendlyByteBuf(Unpooled.buffer());
            try {
                var message = new MedievalPolicySnapshotPacket(true, List.of(new ResourceLocation("minecraft", "crossbow")));
                MedievalPolicySnapshotPacket.encode(message, buffer);
                helper.assertTrue(message.equals(MedievalPolicySnapshotPacket.decode(buffer)), "Policy snapshot wire roundtrip changed data");
            } finally { buffer.release(); }

            MedievalEquipmentConfig.ENABLED.set(false);
            helper.assertTrue(manager.byKey(crossbowRecipe).isPresent(), "Toggle off did not restore original recipe");
            helper.assertTrue(com.blueeyespark.schoolequipment.grimoire.GrimoireRelicShop.find(nativeOffer.itemId()).isPresent(), "Toggle off did not restore cached shop offer");
            helper.assertTrue(manager.getRecipeFor(RecipeType.CRAFTING, grid, level).isPresent(), "Toggle off did not restore crafting");
            helper.assertTrue(loot(helper).size() == 2, "Toggle off did not restore loot");
            var restored = new PlayerInteractEvent.RightClickItem(player, InteractionHand.MAIN_HAND);
            MinecraftForge.EVENT_BUS.post(restored);
            helper.assertTrue(!restored.isCanceled(), "Toggle off did not restore use");
            helper.succeed();
        } finally {
            player.setItemInHand(InteractionHand.MAIN_HAND, previousHand);
            MedievalEquipmentConfig.BLOCKED_ITEMS.set(previousItems);
            MedievalEquipmentConfig.ENABLED.set(previousEnabled);
        }
    }
    private static net.minecraft.world.item.crafting.ShapelessRecipe manuscript(ResourceLocation id, net.minecraft.world.item.Item result) {
        return new net.minecraft.world.item.crafting.ShapelessRecipe(id, "", net.minecraft.world.item.crafting.CraftingBookCategory.MISC,
            new ItemStack(result), net.minecraft.core.NonNullList.of(net.minecraft.world.item.crafting.Ingredient.EMPTY, net.minecraft.world.item.crafting.Ingredient.of(Items.PAPER)));
    }
    private static it.unimi.dsi.fastutil.objects.ObjectArrayList<ItemStack> loot(GameTestHelper helper) {
        var level = helper.getLevel();
        var params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(net.minecraft.core.BlockPos.ZERO))).create(LootContextParamSets.CHEST);
        return level.getServer().getLootData().getLootTable(new ResourceLocation("school_equipment_complements", "testing/medieval_equipment_policy")).getRandomItems(params);
    }
}
