package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.*;
import com.blueeyespark.schoolequipment.network.*;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class NotebookAnnotationDraftGameTests {
   @GameTest(template="empty") public static void noteWhitespaceOnlyChangesNeedNoSave(GameTestHelper h){
      var d=NotebookAnnotationDraft.prepare("  hello  ","hello");h.assertTrue(d.note().equals("hello")&&!d.dirty()&&d.normalized(),"Whitespace draft incorrectly requires strict-wire save");h.succeed();
   }
   @GameTest(template="empty") public static void pastedControlsBecomeCanonicalSingleLine(GameTestHelper h){
      var d=NotebookAnnotationDraft.prepare("  alpha\nbeta\tend\r  ","");h.assertTrue(d.note().equals("alpha beta end")&&d.dirty()&&d.normalized(),"Pasted controls reached annotation wire");SpellNotebookSnapshotPacket.validateNote(d.note());h.succeed();
   }
   @GameTest(template="empty") public static void formattingAndDirectionControlsAreNotSent(GameTestHelper h){
      var d=NotebookAnnotationDraft.prepare("a\u00a7cb\u202ec\u2028d","");h.assertTrue(d.note().equals("a b c d"),"Formatting or direction controls survived normalization");SpellNotebookSnapshotPacket.validateNote(d.note());h.succeed();
   }
   @GameTest(template="empty") public static void ordinaryUnicodeNotesArePreserved(GameTestHelper h){
      String text="Caf\u00e9 \u7814\u7a76";var d=NotebookAnnotationDraft.prepare(text,"");h.assertTrue(d.note().equals(text)&&d.dirty()&&!d.normalized(),"Ordinary Unicode personal prose was damaged");h.succeed();
   }
   @GameTest(template="empty") public static void longAndSurrogateDraftsMeetStrictBounds(GameTestHelper h){
      var d=NotebookAnnotationDraft.prepare("a".repeat(200)+"\ud83d\ude00","");h.assertTrue(d.note().length()==160&&d.normalized(),"Draft exceeded note cap");SpellNotebookSnapshotPacket.validateNote(d.note());
      var emoji=NotebookAnnotationDraft.prepare("a\ud83d\ude00b","");SpellNotebookSnapshotPacket.validateNote(emoji.note());h.assertTrue(!emoji.note().contains("\ud83d"),"Unpaired or supplementary surrogate reached strict wire");h.succeed();
   }
   @GameTest(template="empty") public static void whitespaceDraftCanClearExistingNote(GameTestHelper h){
      var d=NotebookAnnotationDraft.prepare(" \n\t ","old");h.assertTrue(d.note().isEmpty()&&d.dirty()&&d.normalized(),"Canonical empty draft did not clear old note");h.succeed();
   }
   @GameTest(template="empty") public static void normalizedEditorTextPassesActualRequestValidation(GameTestHelper h){
      var p=new SpellCombinationNotebook.Pattern(List.of(new ResourceLocation("test:first"),new ResourceLocation("test:second")),List.of(1),1,2,new ResourceLocation("minecraft:overworld"));
      var d=NotebookAnnotationDraft.prepare("  hello\nworld\u00a7c  ","");
      var request=new RequestSpellNotebookPacket(UUID.randomUUID(),UUID.randomUUID(),RequestSpellNotebookPacket.Action.ANNOTATE,p,"",d.note());
      h.assertTrue(request.note().equals(d.note()),"Strict request rejected or changed canonical editor prose");h.succeed();
   }
}
