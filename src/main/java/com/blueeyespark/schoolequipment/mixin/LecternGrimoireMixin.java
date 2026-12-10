package com.blueeyespark.schoolequipment.mixin;

import com.blueeyespark.schoolequipment.grimoire.GrimoireLocator;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Retain native lectern rendering/persistence for the Master Grimoire only. */
@Mixin(LecternBlockEntity.class)
public abstract class LecternGrimoireMixin {
   @Inject(method={"hasBook()Z","m_59567_()Z"},at=@At("RETURN"),cancellable=true,require=1,remap=false)
   private void arcaneHorizons$masterBook(CallbackInfoReturnable<Boolean> callback){if(GrimoireLocator.isMaster(((LecternBlockEntity)(Object)this).getBook()))callback.setReturnValue(true);}
}
