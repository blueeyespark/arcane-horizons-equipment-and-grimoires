package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.bridge.iron.NativeSpellLearning;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;

/** Compiled and executed against both real native API families. */
public final class NativeSpellLearningChecks {
    private NativeSpellLearningChecks() {}
    public static void addonOverridesStayAuthoritative(GameTestHelper h) {
        Fixture spell = new Fixture();
        h.assertTrue(!NativeSpellLearning.requiresLearning(spell), "Research-free addon spell was gated");
        spell.required = true;
        h.assertTrue(NativeSpellLearning.requiresLearning(spell), "Addon research requirement was bypassed");
        spell.required = false;
        h.assertTrue(!NativeSpellLearning.requiresLearning(spell), "Native requirement was cached instead of evaluated");
        h.succeed();
    }
    public static void brokenRequirementsCannotGrantAccess(GameTestHelper h) {
        Fixture spell = new Fixture(); spell.broken = true;
        boolean rejected = false;
        try { NativeSpellLearning.requiresLearning(spell); }
        catch (IllegalStateException expected) { rejected = expected.getCause() instanceof UnsupportedOperationException; }
        h.assertTrue(rejected, "Unreadable native research was treated as unlocked");
        h.succeed();
    }
    public static final class Fixture extends AbstractSpell {
        boolean required, broken;
        private boolean requirement() {
            if (broken) throw new UnsupportedOperationException("Fixture research unavailable");
            return required;
        }
        // Each real API family overrides one of these names.
        public boolean requiresLearning() { return requirement(); }
        public boolean needsLearning() { return requirement(); }
        public ResourceLocation getSpellResource() { return new ResourceLocation("ah_fixture", "research"); }
        public DefaultConfig getDefaultConfig() { return new DefaultConfig(); }
        public CastType getCastType() { return CastType.INSTANT; }
    }
}
