package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.gateway.*;
import com.blueeyespark.schoolequipment.recipe.GrimoireConvergenceRitual;
import io.redspace.ironsspellbooks.block.pedestal.PedestalTile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.HashSet;

@GameTestHolder("school_equipment_complements") @PrefixGameTestTemplate(false)
public final class AdaptiveConvergenceGameTests {
    @GameTest(template="empty") public static void preservesOriginalOuterRingAndAddsLowSeal(GameTestHelper h){
        var base=new BlockPos(0,0,0);var center=base.above();
        for(int rotation=0;rotation<4;rotation++){
            var old=GrimoireConvergenceRitual.layoutAddonPositions(center,rotation,true,false);
            var revised=GrimoireConvergenceRitual.layoutAddonPositions(center,rotation,true);
            h.assertTrue(revised.size()==22&&revised.subList(0,21).equals(old),"Original pedestal positions moved");
            var seal=revised.get(GrimoireConvergenceRitual.FRONT_ELDRITCH_SLOT);
            var glyph=ConvergenceChalkLayout.marks(base,rotation).stream()
                    .filter(m->m.school()==8&&m.stroke()==ChalkStroke.GLYPH).findFirst().orElseThrow().pos();
            h.assertTrue(seal.below().getY()==glyph.getY()&&seal.below().distManhattan(glyph)==1,"Front seal must sit at public-school height directly outside its glyph");
            var all=new HashSet<>(GrimoireConvergenceRitual.layoutPositions(center,rotation,true,true));
            all.addAll(revised.subList(1,revised.size()));
            h.assertTrue(all.size()==41,"Pedestal positions overlap or count changed");
        }
        h.succeed();
    }
    @GameTest(template="empty") public static void exactRuneFaceMapping(GameTestHelper h){
        for(var path:java.util.List.of("fire","ice","lightning","holy","blood","evocation","ender","nature","arcane","cooldown","protection")){
            var item=ForgeRegistries.ITEMS.getValue(new ResourceLocation("irons_spellbooks",path+"_rune"));
            h.assertTrue(item!=null&&AddonRunestoneBlock.RuneFace.fromRune(new ItemStack(item)).getSerializedName().equals(path),"Wrong registered rune face for "+path);
        }
        h.assertTrue(AddonRunestoneBlock.RuneFace.fromRune(new ItemStack(GatewayRunestones.ELDRITCH_RUNE.get()))==AddonRunestoneBlock.RuneFace.ELDRITCH,"Wrong custom Eldritch face");
        h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=80) public static void blankStoneMirrorsSwapsAndRestores(GameTestHelper h){
        var level=h.getLevel();var pos=h.absolutePos(new BlockPos(0,1,0));
        var stone=(AddonRunestoneBlock)GatewayRunestones.ADDON_RUNESTONE.get();
        var pedestalBlock=ForgeRegistries.BLOCKS.getValue(new ResourceLocation("irons_spellbooks","pedestal"));
        level.setBlockAndUpdate(pos,stone.defaultBlockState());level.setBlockAndUpdate(pos.above(),pedestalBlock.defaultBlockState());
        var tile=(PedestalTile)level.getBlockEntity(pos.above());
        var fire=new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("irons_spellbooks","fire_rune")));
        var arcane=new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("irons_spellbooks","arcane_rune")));
        tile.setHeldItem(fire.copy());
        h.runAfterDelay(15,()->{
            h.assertTrue(level.getBlockState(pos).getValue(AddonRunestoneBlock.FACE)==AddonRunestoneBlock.RuneFace.FIRE,"Fire face missing");
            h.assertTrue(ItemStack.matches(tile.getHeldItem(),fire),"Adaptive face consumed the offered rune");
            tile.setHeldItem(arcane.copy());
        });
        h.runAfterDelay(30,()->{
            h.assertTrue(level.getBlockState(pos).getValue(AddonRunestoneBlock.FACE)==AddonRunestoneBlock.RuneFace.ARCANE,"Same-charge swap did not update");
            tile.setHeldItem(ItemStack.EMPTY);
        });
        h.runAfterDelay(45,()->{
            var state=level.getBlockState(pos);
            h.assertTrue(state.is(stone)&&state.getValue(AddonRunestoneBlock.FACE)==AddonRunestoneBlock.RuneFace.NONE&&state.getValue(GatewayRunestones.CHARGE)==0,"Original blank block did not return");
            h.succeed();
        });
    }
}
