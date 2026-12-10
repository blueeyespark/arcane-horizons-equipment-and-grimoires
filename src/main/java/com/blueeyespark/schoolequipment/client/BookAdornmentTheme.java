package com.blueeyespark.schoolequipment.client;

import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import java.lang.ref.WeakReference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.*;

/** Confirmed presentation only, scoped to the current connection and player. */
public final class BookAdornmentTheme {
   private static WeakReference<Object> connection=new WeakReference<>(null);private static UUID player;private static ResearchTrophies.Badge bookmark;private static List<ResearchCosmetics.Display> display=List.of();
   private BookAdornmentTheme(){}
   public static void confirmed(ResearchTrophies.Badge ribbon,List<ResearchCosmetics.Display> showcase){var mc=Minecraft.getInstance();connection=new WeakReference<>(mc.getConnection());player=mc.player==null?null:mc.player.getUUID();bookmark=ribbon;display=List.copyOf(showcase);}
   private static boolean valid(){var mc=Minecraft.getInstance();return connection.get()!=null&&connection.get()==mc.getConnection()&&mc.player!=null&&mc.player.getUUID().equals(player);}
   public static ResearchTrophies.Badge bookmark(){return valid()?bookmark:null;}
   public static List<ResearchCosmetics.Display> display(){return valid()?display:List.of();}
   public static Item icon(ResearchTrophies.Badge badge){return switch(badge){case RESEARCHER->Items.WRITABLE_BOOK;case SPELL_SCHOLAR->Items.ENCHANTED_BOOK;case FIELD_RESEARCHER->Items.SPYGLASS;case EXPEDITIONER->Items.COMPASS;case EQUIPMENT_SCHOLAR->Items.AMETHYST_SHARD;case FABRICATOR->Items.CRAFTING_TABLE;};}
   public static void ribbon(GuiGraphics g,int x,int y){var badge=bookmark();if(badge==null)return;var colors=ResearchCovers.palette(badge);g.fill(x,y,x+6,y+20,colors.border());g.fill(x+1,y+1,x+5,y+18,colors.ribbon());g.fill(x,y+20,x+2,y+23,colors.border());g.fill(x+4,y+20,x+6,y+23,colors.border());g.fill(x+2,y+5,x+4,y+7,0xFFFFE8A8);}
   public static void miniShowcase(GuiGraphics g,int x,int y){for(var choice:display()){int px=x+choice.slot()*16;var colors=ResearchCovers.palette(choice.badge());g.fill(px,y,px+12,y+12,colors.border());g.fill(px+1,y+1,px+11,y+11,colors.header());g.pose().pushPose();g.pose().translate(px+2,y+2,0);g.pose().scale(.5f,.5f,1);g.renderItem(new ItemStack(icon(choice.badge())),0,0);g.pose().popPose();}}
}
