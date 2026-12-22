package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.policy.PackControlPolicy;
import io.redspace.ironsspellbooks.api.events.SpellPreCastEvent;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Separate real-server fixture; deliberately excluded from product jars. */
@GameTestHolder("school_equipment_packcontrol")
@PrefixGameTestTemplate(false)
public final class PackControlGameTests {
    @GameTest(template = "empty", timeoutTicks = 100)
    public static void operator_rules_and_native_cancellation(GameTestHelper helper) throws Exception {
        var server = helper.getLevel().getServer();
        var dispatcher = server.getCommands().getDispatcher();
        var operator = server.createCommandSourceStack().withPermission(4).withSuppressedOutput();
        var visitor = operator.withPermission(0);
        var pack = dispatcher.getRoot().getChild("arcane_horizons").getChild("pack");
        helper.assertTrue(!pack.canUse(visitor) && pack.canUse(operator), "Pack controls must require operator permission2");
        for (String command : new String[]{"status", "dac-replacements false", "dac-original dungeons_and_combat:bloodymancer_cultist true", "spell-block irons_spellbooks:magic_missile true"}) {
            boolean denied = false;
            try { dispatcher.execute("arcane_horizons pack " + command, visitor); }
            catch (com.mojang.brigadier.exceptions.CommandSyntaxException expected) { denied = true; }
            helper.assertTrue(denied, "Unprivileged control accepted: " + command);
        }
        String flag = "arcanehorizons.compat.dac.selection";
        String before = System.getProperty(flag);
        var original = new ResourceLocation("dungeons_and_combat", "bloodymancer_cultist");
        var other = new ResourceLocation("dungeons_and_combat", "hermit_witch");
        var spell = SpellRegistry.MAGIC_MISSILE_SPELL.get();
        var player = FakePlayerFactory.getMinecraft(helper.getLevel());
        String spellId = spell.getSpellId();
        try {
            // The real full-pack DAC handler is covered separately. This fixture checks our server control path with its reviewed-availability flag.
            System.setProperty(flag, "true");
            helper.assertTrue(dispatcher.execute("arcane_horizons pack status", operator) == 1, "Operator status unavailable");
            helper.assertTrue(dispatcher.execute("arcane_horizons pack dac-original " + original + " true", operator) == 1, "Exact selection failed");
            helper.assertTrue(PackControlPolicy.keepOriginalDacMob(original), "Selected original mob would be replaced");
            helper.assertTrue(!PackControlPolicy.keepOriginalDacMob(other), "Unselected mob was affected");
            dispatcher.execute("arcane_horizons pack dac-original " + original + " false", operator);
            helper.assertTrue(!PackControlPolicy.keepOriginalDacMob(original), "Removing selection did not restore native rules");
            dispatcher.execute("arcane_horizons pack dac-replacements false", operator);
            helper.assertTrue(PackControlPolicy.keepOriginalDacMob(other), "Global replacement opt-out failed");
            dispatcher.execute("arcane_horizons pack dac-replacements true", operator);
            helper.assertTrue(!PackControlPolicy.keepOriginalDacMob(other), "Replacement re-enable failed");
            var allowed = new SpellPreCastEvent(player, spellId, 1, spell.getSchoolType(), CastSource.SPELLBOOK);
            MinecraftForge.EVENT_BUS.post(allowed);
            helper.assertTrue(!allowed.isCanceled(), "Default player cast was changed");
            dispatcher.execute("arcane_horizons pack spell-block " + spellId + " true", operator);
            var blocked = new SpellPreCastEvent(player, spellId, 1, spell.getSchoolType(), CastSource.SPELLBOOK);
            MinecraftForge.EVENT_BUS.post(blocked);
            helper.assertTrue(blocked.isCanceled(), "Selected player spell was not canceled by native pre-cast event");
            dispatcher.execute("arcane_horizons pack spell-block " + spellId + " false", operator);
            var restored = new SpellPreCastEvent(player, spellId, 1, spell.getSchoolType(), CastSource.SPELLBOOK);
            MinecraftForge.EVENT_BUS.post(restored);
            helper.assertTrue(!restored.isCanceled(), "Spell re-enable failed");
            var alreadyCanceled = new SpellPreCastEvent(player, spellId, 1, spell.getSchoolType(), CastSource.SPELLBOOK);
            alreadyCanceled.setCanceled(true);
            MinecraftForge.EVENT_BUS.post(alreadyCanceled);
            helper.assertTrue(alreadyCanceled.isCanceled(), "Another policy's cancellation was undone");
        } finally {
            dispatcher.execute("arcane_horizons pack dac-original " + original + " false", operator);
            dispatcher.execute("arcane_horizons pack dac-replacements true", operator);
            dispatcher.execute("arcane_horizons pack spell-block " + spellId + " false", operator);
            if (before == null) System.clearProperty(flag); else System.setProperty(flag, before);
        }
        // Real Forge player lifecycle: discarded entities must not regain capabilities just to tick.
        var lifecyclePlayer = FakePlayerFactory.get(helper.getLevel(), new com.mojang.authlib.GameProfile(
            java.util.UUID.fromString("17123d2b-2044-4d4e-8e7a-9763cb045c2a"), "AHLifecycleProbe"));
        var liveTick = new net.minecraftforge.event.TickEvent.PlayerTickEvent(net.minecraftforge.event.TickEvent.Phase.END, lifecyclePlayer);
        helper.assertTrue(!com.blueeyespark.schoolequipment.compat.PlayerTickLifecycle.removed(liveTick), "A live player's native cooldown tick would be skipped");
        lifecyclePlayer.remove(net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
        helper.assertTrue(com.blueeyespark.schoolequipment.compat.PlayerTickLifecycle.removed(liveTick), "Removed player tick was not guarded");
        helper.assertTrue(lifecyclePlayer.isRemoved(), "Lifecycle predicate revived a discarded player");
        helper.succeed();
    }
}
