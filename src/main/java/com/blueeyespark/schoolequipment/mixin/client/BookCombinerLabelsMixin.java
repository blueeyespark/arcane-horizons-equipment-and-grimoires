package com.blueeyespark.schoolequipment.mixin.client;

import com.blueeyespark.schoolequipment.client.BookCombinerStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class BookCombinerLabelsMixin extends Screen {
   protected BookCombinerLabelsMixin(Component title){super(title);}
   @Inject(method={"renderLabels(Lnet/minecraft/client/gui/GuiGraphics;II)V","m_280003_(Lnet/minecraft/client/gui/GuiGraphics;II)V"},at=@At("HEAD"),cancellable=true,require=1,remap=false)
   private void arcane$labels(GuiGraphics g,int mx,int my,CallbackInfo ci){
      var screen=(AbstractContainerScreen<?>)(Object)this;
      if(!BookCombinerStyle.applies(screen))return;
      BookCombinerStyle.labels(g,screen,font);ci.cancel();
   }
}
