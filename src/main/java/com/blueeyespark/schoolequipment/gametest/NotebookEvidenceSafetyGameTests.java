package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class NotebookEvidenceSafetyGameTests {
    private static ResourceLocation id(String text){return ResourceLocation.tryParse(text);}
    private static ResearchLedger.Entry cast(String spell,String dimension,long tick){
        return new ResearchLedger.Entry(tick,ResearchLedger.Domain.CASTING,"spell_cast","test",spell,1,dimension,"");
    }
    @GameTest(template="empty") public static void emptySpellPathsCannotBecomePatternEvidence(GameTestHelper h){
        boolean rejected=false;
        try{new SpellCombinationNotebook.Pattern(List.of(id("test:"),id("test:b")),List.of(1),1,2,id("test:dimension"));}
        catch(IllegalArgumentException expected){rejected=true;}
        h.assertTrue(rejected,"Empty spell path was accepted");h.succeed();
    }
    @GameTest(template="empty") public static void emptyDimensionPathsCannotBecomePatternEvidence(GameTestHelper h){
        boolean rejected=false;
        try{new SpellCombinationNotebook.Pattern(List.of(id("test:a"),id("test:b")),List.of(1),1,2,id("test:"));}
        catch(IllegalArgumentException expected){rejected=true;}
        h.assertTrue(rejected,"Empty dimension path was accepted");h.succeed();
    }
    @GameTest(template="empty") public static void invalidSpellBreaksChainWithoutCrashingSnapshot(GameTestHelper h){
        var entries=List.of(cast("test:b","test:dimension",3),cast("test:","test:dimension",2),cast("test:a","test:dimension",1));
        h.assertTrue(SpellCombinationNotebook.observe(entries,3).isEmpty(),"Invalid spell was bridged or used as evidence");h.succeed();
    }
    @GameTest(template="empty") public static void invalidDimensionBreaksChainWithoutCrashingSnapshot(GameTestHelper h){
        var entries=List.of(cast("test:b","test:dimension",3),cast("test:c","test:",2),cast("test:a","test:dimension",1));
        h.assertTrue(SpellCombinationNotebook.observe(entries,3).isEmpty(),"Invalid dimension was bridged or used as evidence");h.succeed();
    }
}
