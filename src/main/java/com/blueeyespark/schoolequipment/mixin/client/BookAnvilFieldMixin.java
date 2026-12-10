package com.blueeyespark.schoolequipment.mixin.client;

import com.blueeyespark.schoolequipment.client.BookCombinerStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilScreen.class)
public abstract class BookAnvilFieldMixin {
   @Inject(method={"renderBg(Lnet/minecraft/client/gui/GuiGraphics;FII)V","m_7286_(Lnet/minecraft/client/gui/GuiGraphics;FII)V"},at=@At("TAIL"),require=1,remap=false)
   private void arcane$renameField(GuiGraphics g,float tick,int mx,int my,CallbackInfo ci){
      var screen=(AbstractContainerScreen<?>)(Object)this;
      if(!BookCombinerStyle.applies(screen))return;
      int x=screen.getGuiLeft()+59,y=screen.getGuiTop()+20;
      g.fill(x,y,x+110,y+16,0xFFBDA77E);g.fill(x+1,y+1,x+109,y+15,0xFFF5E9CC);
      for(var child:screen.children())if(child instanceof EditBox name){name.setTextColor(0xFF3B2118);name.setTextColorUneditable(0xFF8B7958);}
   }
}
