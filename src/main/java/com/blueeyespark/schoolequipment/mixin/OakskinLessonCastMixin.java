package com.blueeyespark.schoolequipment.mixin;
import com.blueeyespark.schoolequipment.research.SupportLessonEvents;
import io.redspace.ironsspellbooks.spells.nature.OakskinSpell;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/** Observe the native cast; do not change effects, costs or casting permissions. */
@Mixin(value=OakskinSpell.class,remap=false)
public abstract class OakskinLessonCastMixin {
   @Inject(method="onCast",at=@At("HEAD"),require=1)
   private void ah$begin(Level level,int spellLevel,LivingEntity caster,CastSource source,MagicData data,CallbackInfo ci){if((Object)this==io.redspace.ironsspellbooks.api.registry.SpellRegistry.getSpell(SupportLessonEvents.OAKSKIN))SupportLessonEvents.beforeWardCast(caster);}
   @Inject(method="onCast",at=@At("RETURN"),require=1)
   private void ah$finish(Level level,int spellLevel,LivingEntity caster,CastSource source,MagicData data,CallbackInfo ci){if((Object)this==io.redspace.ironsspellbooks.api.registry.SpellRegistry.getSpell(SupportLessonEvents.OAKSKIN))SupportLessonEvents.afterWardCast(caster);}
}
