package com.blueeyespark.schoolequipment.mixin.client;

import com.blueeyespark.schoolequipment.client.BookCombinerStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ItemCombinerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemCombinerScreen.class)
public abstract class BookCombinerScreenMixin extends AbstractContainerScreen<ItemCombinerMenu> {
   protected BookCombinerScreenMixin(ItemCombinerMenu menu,Inventory inventory,Component title){super(menu,inventory,title);}
   @Inject(method={"renderBg(Lnet/minecraft/client/gui/GuiGraphics;FII)V","m_7286_(Lnet/minecraft/client/gui/GuiGraphics;FII)V"},at=@At("HEAD"),cancellable=true,require=1,remap=false)
   private void arcane$background(GuiGraphics g,float tick,int mx,int my,CallbackInfo ci){
      if(!BookCombinerStyle.applies(this))return;
      BookCombinerStyle.background(g,this,font);ci.cancel();
   }
}
