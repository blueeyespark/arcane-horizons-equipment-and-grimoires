package com.blueeyespark.schoolequipment.mixin;
import com.blueeyespark.schoolequipment.research.SupportLessonEvents;
import io.redspace.ironsspellbooks.effect.OakskinEffect;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/** Observe the native handler's own before/after amount, never infer protection from an unrelated hit. */
@Mixin(value=OakskinEffect.class,remap=false)
public abstract class OakskinLessonReductionMixin {
   @Inject(method="reduceDamage",at=@At("HEAD"),require=1)
   private static void ah$before(LivingDamageEvent event,CallbackInfo ci){SupportLessonEvents.beforeWardReduction(event);}
   @Inject(method="reduceDamage",at=@At("RETURN"),require=1)
   private static void ah$after(LivingDamageEvent event,CallbackInfo ci){SupportLessonEvents.afterWardReduction(event);}
}
