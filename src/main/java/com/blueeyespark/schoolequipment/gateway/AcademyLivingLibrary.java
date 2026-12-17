package com.blueeyespark.schoolequipment.gateway;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;

/**
 * Animated, visual-only enchanted volumes. The rendered book is an ItemDisplay,
 * NOT a dropped ItemEntity or a real Master Grimoire; it cannot be picked up,
 * traded, stolen, duplicated or used to bypass anybody's book progression.
 * No existing bookshelf inventories or foreign mod items are moved.
 */
public final class AcademyLivingLibrary {
    private static final String TAG = "arcane_horizons_living_library";
    private static final String HALL = "ArcaneHorizonsLibraryHall";
    private static final String REQUEST_UNTIL = "ArcaneHorizonsLibraryRequestedUntil";
    private static final String REQUEST_READER = "ArcaneHorizonsLibraryRequestedBy";
    private static final int REQUEST_TICKS = 400;
    private static final int PERIOD = 160;

    private AcademyLivingLibrary() {}

    /** Minecraft 1.20.1's ItemDisplay.setItemStack is package-private.
     * Use its vanilla entity NBT load path rather than reflection, Access
     * Transformers, a mixin or editing any foreign jar.
     */
    private static void setRenderedBook(Display.ItemDisplay display, ItemStack stack) {
        net.minecraft.nbt.CompoundTag tag = display.saveWithoutId(new net.minecraft.nbt.CompoundTag());
        tag.put("item", stack.save(new net.minecraft.nbt.CompoundTag()));
        display.load(tag);
    }

    /** Runs once, as part of first-visit Academy construction. */
    public static void spawnDisplay(ServerLevel level, BlockPos origin, AcademyStudyPavilions.Pavilion hall) {
        Display.ItemDisplay book = EntityType.ITEM_DISPLAY.create(level);
        if (book == null) return;
        setRenderedBook(book, new ItemStack(Items.ENCHANTED_BOOK));
        book.setNoGravity(true);
        book.setInvulnerable(true);
        book.addTag(TAG);
        book.getPersistentData().putString(HALL, hall.name());
        book.setPos(origin.getX() + hall.x() - 1.1D + 0.5D,
                    origin.getY() + 2.2D,
                    origin.getZ() + hall.z() + 0.5D);
        level.addFreshEntity(book);
    }

    /** The original library Gateway wing has its own wandering codex. */
    public static void spawnLibraryGate(ServerLevel level, BlockPos origin) {
        Display.ItemDisplay book = EntityType.ITEM_DISPLAY.create(level);
        if (book == null) return;
        setRenderedBook(book, new ItemStack(Items.WRITTEN_BOOK));
        book.setNoGravity(true);
        book.setInvulnerable(true);
        book.addTag(TAG);
        book.getPersistentData().putString(HALL, "library_gate");
        book.setPos(origin.getX() - 15D + 0.5D - 1.15D,
                    origin.getY() + 2.1D, origin.getZ() - 15D + 0.5D - 0.5D);
        level.addFreshEntity(book);
    }

    /** Ask one existing decorative study book to visit its reading desk.
     * A school name identifies an authored hall, not a fabricated addon room.
     * The book remains a non-pickup display and is NEVER put into inventories.
     */
    public static boolean request(net.minecraft.server.level.ServerPlayer reader, String school) {
        if (!reader.serverLevel().dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM))
            return false;
        ServerLevel level = reader.serverLevel();
        BlockPos origin = GatewayArrival.existingAcademyOrigin(level);
        if (origin == null || reader.distanceToSqr(
                origin.getX() + 0.5D, origin.getY() + 1.5D, origin.getZ() + 0.5D) > 48D * 48D)
            return false;
        AcademyStudyPavilions.Pavilion room = AcademyStudyPavilions.PAVILIONS.stream()
            .filter(p -> school.equals(p.first()) || school.equals(p.second()))
            .findFirst().orElse(null);
        if (room == null) return false;
        var displays = level.getEntitiesOfClass(Display.ItemDisplay.class,
            new AABB(origin).inflate(20D, 8D, 20D),
            item -> item.getTags().contains(TAG)
                && room.name().equals(item.getPersistentData().getString(HALL)));
        if (displays.size() != 1) return false;
        Display.ItemDisplay book = displays.get(0);
        var data = book.getPersistentData();
        if (data.getLong(REQUEST_UNTIL) > level.getGameTime()
            && data.hasUUID(REQUEST_READER)
            && !reader.getUUID().equals(data.getUUID(REQUEST_READER)))
            return false; // Other students have a short exclusive reading session.
        data.putLong(REQUEST_UNTIL, level.getGameTime() + REQUEST_TICKS);
        data.putUUID(REQUEST_READER, reader.getUUID());
        reader.sendSystemMessage(net.minecraft.network.chat.Component.literal(
            "The " + room.name() + " manuscript leaves its shelf for the reading desk. "
                + "Find the authored guide in the hall's library chest."));
        return true;
    }

    /**
     * Every three ticks, only when a player is near the saved Academy. Static
     * book displays use the normal world entity save format and survive reload.
     * The flight follows an arc shelf -> aisle -> opposite shelf and pauses at
     * the endpoints rather than leaving its classroom footprint.
     */
    public static void levelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END
                || !(event.level instanceof ServerLevel level)
                || !level.dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM)
                || level.getGameTime() % 3L != 0L
                || level.players().isEmpty()) return;
        BlockPos origin = GatewayArrival.existingAcademyOrigin(level);
        if (origin == null || level.players().stream().noneMatch(p ->
                p.distanceToSqr(origin.getX() + 0.5D, origin.getY() + 2D, origin.getZ() + 0.5D) < 2304D))
            return;
        var displays = level.getEntitiesOfClass(Display.ItemDisplay.class,
                new AABB(origin).inflate(20D, 8D, 20D), book -> book.getTags().contains(TAG));
        for (Display.ItemDisplay book : displays) {
            String name = book.getPersistentData().getString(HALL);
            AcademyStudyPavilions.Pavilion room = "library_gate".equals(name)
                ? new AcademyStudyPavilions.Pavilion(-15, -15, "", "", "library_gate")
                : AcademyStudyPavilions.PAVILIONS.stream()
                    .filter(h -> h.name().equals(name)).findFirst().orElse(null);
            if (room == null) continue;
            double phase = ((level.getGameTime() + room.x() * 17L + room.z() * 11L) % PERIOD + PERIOD) % PERIOD;
            double horizontal;
            if (phase < 25) horizontal = 0D;
            else if (phase < 80) horizontal = (phase - 25D) / 55D;
            else if (phase < 105) horizontal = 1D;
            else horizontal = 1D - (phase - 105D) / 55D;
            double eased = horizontal * horizontal * (3D - 2D * horizontal);
            double x = origin.getX() + room.x() + 0.5D - 1.15D + eased * 2.3D;
            double y = origin.getY() + 2.15D + Math.sin(Math.PI * horizontal) * 0.75D;
            double z = origin.getZ() + room.z() + 0.5D
                + ("library_gate".equals(name) ? -0.5D : 0.25D);
            long requestedUntil = book.getPersistentData().getLong(REQUEST_UNTIL);
            if (requestedUntil > level.getGameTime() && !"library_gate".equals(name)) {
                // A visual manuscript waits at the real lectern, but the
                // readable authored book stays in its chest. No duplicate.
                x = origin.getX() + room.x() - 0.15D;
                y = origin.getY() + 2.45D
                    + Math.sin(level.getGameTime() / 9.0D) * 0.09D;
                z = origin.getZ() + room.z() + 1.2D;
            }
            book.setPos(x, y, z);
            book.setYRot((float)(horizontal * 160D - 75D));
            // Subtle real-time enchantment dust as the codex leaves the shelf.
            // Only five displays and one particle per moving book per 12 ticks.
            // No new mobs, expensive paths or foreign-mod rendering hooks.
            if (phase > 25 && phase < 80 && level.getGameTime() % 12L == 0L) {
                level.sendParticles(net.minecraft.core.particles.ParticleTypes.ENCHANT,
                    x, y + 0.15D, z, 1, 0.08D, 0.12D, 0.08D, 0.0D);
            }
            // Quiet chime only when a book begins its outward flight; server-
            // side audible near the Academy, never in a player inventory.
            if (phase == 27) {
                level.playSound(null, book.blockPosition(),
                    net.minecraft.sounds.SoundEvents.ENCHANTMENT_TABLE_USE,
                    net.minecraft.sounds.SoundSource.BLOCKS, 0.12F, 1.25F);
            }
        }
    }
}
