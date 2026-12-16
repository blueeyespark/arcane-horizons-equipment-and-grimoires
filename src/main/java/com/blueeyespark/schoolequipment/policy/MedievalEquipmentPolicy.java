package com.blueeyespark.schoolequipment.policy;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.network.ArcaneHorizonsNetwork;
import com.blueeyespark.schoolequipment.network.MedievalPolicySnapshotPacket;
import com.mojang.brigadier.CommandDispatcher;
import java.util.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.slf4j.LoggerFactory;

/** Conditional runtime rules owned by Arcane Horizons; never edits a provider jar or inventory. */
public final class MedievalEquipmentPolicy {
    public record Snapshot(boolean enabled, Set<ResourceLocation> items) {
        public Snapshot { items = Set.copyOf(items); }
    }
    private static volatile Snapshot clientSnapshot;
    private static final ThreadLocal<Boolean> INSPECTING_RESULT = ThreadLocal.withInitial(() -> false);
    private static final ThreadLocal<Boolean> READING_RECIPE_DATA = ThreadLocal.withInitial(() -> false);
    private static final Map<MinecraftServer, Snapshot> SENT = new WeakHashMap<>();
    private MedievalEquipmentPolicy() {}

    public static void register(IEventBus modBus) {
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, MedievalEquipmentConfig.SPEC, MedievalEquipmentConfig.FILE);
        MedievalEquipmentLootModifier.TYPES.register(modBus);
        MinecraftForge.EVENT_BUS.addListener(MedievalEquipmentPolicy::rightClick);
        MinecraftForge.EVENT_BUS.addListener(MedievalEquipmentPolicy::attack);
        MinecraftForge.EVENT_BUS.addListener(MedievalEquipmentPolicy::startUsing);
        MinecraftForge.EVENT_BUS.addListener(MedievalEquipmentPolicy::drops);
        MinecraftForge.EVENT_BUS.addListener(MedievalEquipmentPolicy::loggedIn);
        MinecraftForge.EVENT_BUS.addListener(MedievalEquipmentPolicy::tick);
        MinecraftForge.EVENT_BUS.addListener((ServerStartedEvent event) -> {
            SENT.remove(event.getServer());
            var snapshot = serverSnapshot();
            long resolved = snapshot.items().stream().filter(ForgeRegistries.ITEMS::containsKey).count();
            LoggerFactory.getLogger("Arcane Horizons").info("Medieval equipment policy: enabled={}, {} configured items resolved; provider files and saved items unchanged", snapshot.enabled(), resolved);
        });
        MinecraftForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> SENT.remove(event.getServer()));
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> commands(event.getDispatcher()));
    }

    public static Snapshot serverSnapshot() {
        if (!MedievalEquipmentConfig.SPEC.isLoaded()) return new Snapshot(false, Set.of());
        var ids = new LinkedHashSet<ResourceLocation>();
        for (String text : MedievalEquipmentConfig.BLOCKED_ITEMS.get()) {
            var id = ResourceLocation.tryParse(text);
            if (id != null && ids.size() < MedievalPolicySnapshotPacket.MAX_ITEMS) ids.add(id);
        }
        return new Snapshot(MedievalEquipmentConfig.ENABLED.get(), ids);
    }
    public static Snapshot effectiveSnapshot() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        Snapshot received = clientSnapshot;
        return received != null && (server == null || !server.isSameThread()) ? received : serverSnapshot();
    }
    public static void receiveClientSnapshot(boolean enabled, Collection<ResourceLocation> ids) {
        clientSnapshot = new Snapshot(enabled, new LinkedHashSet<>(ids));
    }
    public static void clearClientSnapshot() { clientSnapshot = new Snapshot(false, Set.of()); }
    public static boolean isBlocked(ItemStack stack) { return isBlocked(stack, effectiveSnapshot()); }
    public static boolean isBlocked(ItemStack stack, Snapshot rule) {
        return rule.enabled() && stack != null && !stack.isEmpty()
            && rule.items().contains(ForgeRegistries.ITEMS.getKey(stack.getItem()));
    }
    public static boolean isRecipeBlocked(Recipe<?> recipe) {
        if (!effectiveSnapshot().enabled() || INSPECTING_RESULT.get() || READING_RECIPE_DATA.get()) return false;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        RegistryAccess access = server == null ? RegistryAccess.EMPTY : server.registryAccess();
        INSPECTING_RESULT.set(true);
        try { return isBlocked(recipe.getResultItem(access)); }
        catch (RuntimeException | LinkageError unavailableDynamicResult) { return false; }
        finally { INSPECTING_RESULT.remove(); }
    }
    /** A provider rebuilding recipe data must retain originals hidden from player views. */
    public static Collection<Recipe<?>> rawRecipeSnapshot(net.minecraft.world.item.crafting.RecipeManager manager) {
        boolean previous = READING_RECIPE_DATA.get();
        READING_RECIPE_DATA.set(true);
        try { return List.copyOf(manager.getRecipes()); }
        finally { if (previous) READING_RECIPE_DATA.set(true); else READING_RECIPE_DATA.remove(); }
    }
    public static void rightClick(PlayerInteractEvent.RightClickItem event) {
        if (!event.getLevel().isClientSide && isBlocked(event.getItemStack(), serverSnapshot())) event.setCanceled(true);
    }
    public static void attack(AttackEntityEvent event) {
        if (!event.getEntity().level().isClientSide && isBlocked(event.getEntity().getMainHandItem(), serverSnapshot())) event.setCanceled(true);
    }
    public static void startUsing(LivingEntityUseItemEvent.Start event) {
        if (!event.getEntity().level().isClientSide && isBlocked(event.getItem(), serverSnapshot())) event.setCanceled(true);
    }
    public static void drops(LivingDropsEvent event) {
        if (!event.getEntity().level().isClientSide && !(event.getEntity() instanceof Player)) {
            var rule = serverSnapshot();
            event.getDrops().removeIf(drop -> isBlocked(drop.getItem(), rule));
        }
    }
    public static void sync(ServerPlayer player) {
        var rule = serverSnapshot();
        ArcaneHorizonsNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
            new MedievalPolicySnapshotPacket(rule.enabled(), List.copyOf(rule.items())));
    }
    private static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) sync(player);
    }
    private static void refresh(ServerPlayer player) {
        sync(player);
        // Login while enabled sends a filtered recipe list. Send the current
        // list again on changes so disabling the rule restores those recipes.
        player.connection.send(new ClientboundUpdateRecipesPacket(player.server.getRecipeManager().getRecipes()));
    }
    private static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || server.getTickCount() % 20 != 0) return;
        var rule = serverSnapshot();
        if (!rule.equals(SENT.put(server, rule))) for (ServerPlayer player : server.getPlayerList().getPlayers()) refresh(player);
    }
    private static void commands(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("arcane-medieval").requires(source -> source.hasPermission(2))
            .then(Commands.literal("status").executes(context -> report(context.getSource())))
            .then(Commands.literal("on").executes(context -> toggle(context.getSource(), true)))
            .then(Commands.literal("off").executes(context -> toggle(context.getSource(), false))));
    }
    private static int toggle(CommandSourceStack source, boolean enabled) {
        MedievalEquipmentConfig.ENABLED.set(enabled);
        MedievalEquipmentConfig.SPEC.save();
        SENT.put(source.getServer(), serverSnapshot());
        for (ServerPlayer player : source.getServer().getPlayerList().getPlayers()) refresh(player);
        return report(source);
    }
    private static int report(CommandSourceStack source) {
        var rule = serverSnapshot();
        source.sendSuccess(() -> Component.literal("Medieval equipment rule: " + (rule.enabled() ? "ON" : "OFF")
            + ". " + rule.items().size() + " configured items. Reopen crafting menus after changing it; existing items are preserved."), false);
        return 1;
    }
}
