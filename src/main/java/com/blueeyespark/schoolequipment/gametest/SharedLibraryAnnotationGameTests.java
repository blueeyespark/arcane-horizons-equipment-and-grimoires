package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class SharedLibraryAnnotationGameTests {
    private static final UUID SENDER=new UUID(40,1),OWNER=new UUID(40,2),OTHER=new UUID(40,3);
    private static SpellCombinationNotebook.Pattern pattern(){
        return new SpellCombinationNotebook.Pattern(List.of(new ResourceLocation("test","first"),new ResourceLocation("test","second")),List.of(2),1,10,new ResourceLocation("minecraft","overworld"));
    }
    private static SharedResearchLibrary received(boolean accepted){
        var data=new SharedResearchLibrary();data.share(SENDER,OWNER,"Scholar",pattern(),"Sender's frozen note",100);
        if(accepted)data.accept(OWNER,data.revision(OWNER),id(data));return data;
    }
    private static UUID id(SharedResearchLibrary data){return data.rows(OWNER).get(0).id();}
    private static CompoundTag owner(CompoundTag root,UUID player){
        for(Tag raw:root.getList("Players",Tag.TAG_COMPOUND)){var row=(CompoundTag)raw;if(row.getUUID("Player").equals(player))return row;}
        throw new IllegalStateException("Missing fixture owner");
    }
    private static CompoundTag annotation(UUID entry,String text){var row=new CompoundTag();row.putUUID("Entry",entry);row.putString("Note",text);return row;}
    private static CompoundTag annotatedRoot(){var data=received(true);data.annotate(OWNER,data.revision(OWNER),id(data),"","Private observation");return data.save(new CompoundTag());}
    private static void preserved(GameTestHelper h,CompoundTag root){
        var before=root.copy();var data=SharedResearchLibrary.load(root);
        h.assertTrue(data.readOnly()&&data.annotation(OWNER,UUID.randomUUID()).isEmpty()&&!data.annotate(OWNER,0,UUID.randomUUID(),"","New note").success()&&data.save(new CompoundTag()).equals(before),"Malformed annotations exposed or changed stored data");
        root.putInt("CallerMutation",1);data.save(new CompoundTag()).putInt("OutputMutation",1);
        h.assertTrue(data.save(new CompoundTag()).equals(before),"Read-only annotation preservation aliases input/output");
    }

    @GameTest(template="empty") public static void versionOneMigratesWithoutInventingPrivateNotes(GameTestHelper h){
        var original=received(true);var root=original.save(new CompoundTag());root.putInt("Version",1);
        for(Tag raw:root.getList("Players",Tag.TAG_COMPOUND))((CompoundTag)raw).remove("Annotations");
        var data=SharedResearchLibrary.load(root);var saved=data.save(new CompoundTag());
        h.assertTrue(!data.readOnly()&&data.rows(OWNER).equals(original.rows(OWNER))&&data.revision(OWNER)==2&&data.sharesRemaining(SENDER,100)==3&&data.annotation(OWNER,id(data)).isEmpty()&&saved.getInt("Version")==2&&owner(saved,OWNER).getList("Annotations",Tag.TAG_COMPOUND).isEmpty(),"Legacy migration lost evidence, quota or revisions, or invented a note");h.succeed();
    }
    @GameTest(template="empty") public static void recipientAnnotationNeverChangesSenderSnapshot(GameTestHelper h){
        var data=received(true);var before=data.rows(OWNER).get(0);int revision=data.revision(OWNER);
        var result=data.annotate(OWNER,revision,before.id(),"","My own finding");
        h.assertTrue(result.success()&&result.changed()&&data.revision(OWNER)==revision+1&&data.annotation(OWNER,before.id()).equals("My own finding")&&data.rows(OWNER).get(0).equals(before)&&data.annotation(SENDER,before.id()).isEmpty()&&data.annotation(OTHER,before.id()).isEmpty()&&data.rows(OWNER).get(0).note().equals("Sender's frozen note"),"Private annotation changed original evidence or crossed ownership");h.succeed();
    }
    @GameTest(template="empty") public static void pendingAndUnknownEntriesCannotBeAnnotated(GameTestHelper h){
        var data=received(false);var before=data.save(new CompoundTag());
        h.assertTrue(!data.annotate(OWNER,1,id(data),"","New note").success()&&!data.annotate(OTHER,0,id(data),"","New note").success()&&!data.annotate(OWNER,1,UUID.randomUUID(),"","New note").success()&&!data.annotate(OWNER,1,new UUID(0,0),"","New note").success()&&before.equals(data.save(new CompoundTag())),"Pending, unknown or foreign entry accepted a private note");h.succeed();
    }
    @GameTest(template="empty") public static void staleRevisionRejectsAnnotationAtomically(GameTestHelper h){
        var data=received(true);var before=data.save(new CompoundTag());
        h.assertTrue(!data.annotate(OWNER,1,id(data),"","New note").success()&&before.equals(data.save(new CompoundTag())),"Stale annotation revision mutated the library");h.succeed();
    }
    @GameTest(template="empty") public static void staleExpectedNoteRejectsEvenAtCurrentRevision(GameTestHelper h){
        var data=received(true);data.annotate(OWNER,2,id(data),"","First note");var before=data.save(new CompoundTag());
        h.assertTrue(!data.annotate(OWNER,3,id(data),"","Replacement").success()&&!data.annotate(OWNER,3,id(data),"Different note","Replacement").success()&&before.equals(data.save(new CompoundTag())),"Stale prior text overwrote an existing private note");h.succeed();
    }
    @GameTest(template="empty") public static void clearingAnnotationRemovesStoredRowButKeepsEvidence(GameTestHelper h){
        var data=received(true);var entry=data.rows(OWNER).get(0);data.annotate(OWNER,2,entry.id(),"","Private note");
        var result=data.annotate(OWNER,3,entry.id(),"Private note","");var saved=data.save(new CompoundTag());
        h.assertTrue(result.success()&&result.changed()&&data.revision(OWNER)==4&&data.annotation(OWNER,entry.id()).isEmpty()&&owner(saved,OWNER).getList("Annotations",Tag.TAG_COMPOUND).isEmpty()&&data.rows(OWNER).get(0).equals(entry),"Clearing retained a blank annotation or removed received evidence");h.succeed();
    }
    @GameTest(template="empty") public static void identicalAnnotationIsSuccessfulWithoutRevisionChange(GameTestHelper h){
        var data=received(true);var blank=data.annotate(OWNER,2,id(data),"","");
        data.annotate(OWNER,2,id(data),"","Private note");var before=data.save(new CompoundTag());
        var same=data.annotate(OWNER,3,id(data),"Private note","Private note");
        h.assertTrue(blank.success()&&!blank.changed()&&same.success()&&!same.changed()&&before.equals(data.save(new CompoundTag()))&&data.revision(OWNER)==3,"No-op annotation changed revision or data");h.succeed();
    }
    @GameTest(template="empty") public static void unsafeDraftAndPriorTextNeverMutateAnnotation(GameTestHelper h){
        var data=received(true);var before=data.save(new CompoundTag());
        for(String text:List.of(" leading","trailing ","line\nbreak","\u00a7cColor","x".repeat(161),"\ud83d\ude00")){
            h.assertTrue(!data.annotate(OWNER,2,id(data),"",text).success()&&!data.annotate(OWNER,2,id(data),text,"Replacement").success(),"Unsafe private annotation was accepted");
        }
        h.assertTrue(!data.annotate(OWNER,2,id(data),null,"Replacement").success()&&!data.annotate(OWNER,2,id(data),"",null).success()&&before.equals(data.save(new CompoundTag()))&&data.annotate(OWNER,2,id(data),"","x".repeat(160)).success(),"Invalid text mutated state or exact length boundary rejected");h.succeed();
    }
    @GameTest(template="empty") public static void annotationSurvivesReloadWithoutQuotaOrSenderRevisionChanges(GameTestHelper h){
        var data=received(true);int quota=data.sharesRemaining(SENDER,100),senderRevision=data.revision(SENDER);data.annotate(OWNER,2,id(data),"","Private note");
        var root=data.save(new CompoundTag());var loaded=SharedResearchLibrary.load(root);owner(root,OWNER).getList("Annotations",Tag.TAG_COMPOUND).getCompound(0).putString("Note","Caller changed");
        h.assertTrue(!loaded.readOnly()&&loaded.annotation(OWNER,id(loaded)).equals("Private note")&&loaded.sharesRemaining(SENDER,100)==quota&&loaded.revision(SENDER)==senderRevision&&loaded.revision(OWNER)==3,"Reload lost private notes, aliased input, spent quota or changed sender revision");h.succeed();
    }
    @GameTest(template="empty") public static void removingReceivedCopyDeletesOnlyItsPrivateAnnotation(GameTestHelper h){
        var data=received(true);var old=id(data);data.annotate(OWNER,2,old,"","Private note");data.remove(OWNER,3,old);
        h.assertTrue(data.annotation(OWNER,old).isEmpty()&&owner(data.save(new CompoundTag()),OWNER).getList("Annotations",Tag.TAG_COMPOUND).isEmpty()&&data.share(SENDER,OWNER,"Scholar",pattern(),"Sender's frozen note",101).success()&&data.annotation(OWNER,id(data)).isEmpty()&&!id(data).equals(old),"Removing or resharing retained private commentary on a new entry");h.succeed();
    }
    @GameTest(template="empty") public static void versionTwoRequiresCorrectAnnotationListType(GameTestHelper h){
        var root=annotatedRoot();owner(root,OWNER).remove("Annotations");preserved(h,root);
        root=annotatedRoot();owner(root,OWNER).putString("Annotations","wrong");preserved(h,root);
        root=annotatedRoot();var list=new ListTag();list.add(StringTag.valueOf("wrong"));owner(root,OWNER).put("Annotations",list);preserved(h,root);h.succeed();
    }
    @GameTest(template="empty") public static void malformedAnnotationFieldsArePreservedReadOnly(GameTestHelper h){
        for(int mode=0;mode<4;mode++){var root=annotatedRoot();var row=owner(root,OWNER).getList("Annotations",Tag.TAG_COMPOUND).getCompound(0);
            if(mode==0)row.putString("Entry","wrong");else if(mode==1)row.putInt("Note",2);else if(mode==2)row.putString("Extra","unknown");else row.remove("Note");preserved(h,root);
        }h.succeed();
    }
    @GameTest(template="empty") public static void danglingPendingAndForeignAnnotationIdsAreRejected(GameTestHelper h){
        var root=annotatedRoot();owner(root,OWNER).getList("Annotations",Tag.TAG_COMPOUND).getCompound(0).putUUID("Entry",UUID.randomUUID());preserved(h,root);
        root=annotatedRoot();owner(root,OWNER).getList("Entries",Tag.TAG_COMPOUND).getCompound(0).putString("Status","PENDING");preserved(h,root);
        root=annotatedRoot();var row=owner(root,OWNER).getList("Annotations",Tag.TAG_COMPOUND).getCompound(0).copy();owner(root,SENDER).getList("Annotations",Tag.TAG_COMPOUND).add(row);preserved(h,root);
        root=annotatedRoot();owner(root,OWNER).getList("Annotations",Tag.TAG_COMPOUND).getCompound(0).putUUID("Entry",new UUID(0,0));preserved(h,root);h.succeed();
    }
    @GameTest(template="empty") public static void duplicateAndNoncanonicalStoredAnnotationsAreRejected(GameTestHelper h){
        var data=received(true);var first=id(data);data.annotate(OWNER,2,first,"","Private observation");
        data.share(OTHER,OWNER,"Other scholar",pattern(),"A different source",101);var second=data.rows(OWNER).get(1).id();data.accept(OWNER,data.revision(OWNER),second);
        var root=data.save(new CompoundTag());var rows=owner(root,OWNER).getList("Annotations",Tag.TAG_COMPOUND);rows.add(rows.getCompound(0).copy());preserved(h,root);
        for(String text:List.of(""," padded ","line\nbreak","x".repeat(161))){root=annotatedRoot();owner(root,OWNER).getList("Annotations",Tag.TAG_COMPOUND).getCompound(0).putString("Note",text);preserved(h,root);}h.succeed();
    }
    @GameTest(template="empty") public static void futureAndContradictoryLegacyAnnotationsArePreserved(GameTestHelper h){
        var root=annotatedRoot();root.putInt("Version",SharedResearchLibrary.VERSION+1);preserved(h,root);
        root=annotatedRoot();root.putInt("Version",1);preserved(h,root);h.succeed();
    }
    @GameTest(template="empty") public static void maximumRevisionRejectsChangesAndKeepsNoOpIdempotent(GameTestHelper h){
        var root=annotatedRoot();owner(root,OWNER).putInt("Revision",Integer.MAX_VALUE);var data=SharedResearchLibrary.load(root);var before=data.save(new CompoundTag());
        var same=data.annotate(OWNER,Integer.MAX_VALUE,id(data),"Private observation","Private observation");
        h.assertTrue(!data.readOnly()&&same.success()&&!same.changed()&&!data.annotate(OWNER,Integer.MAX_VALUE,id(data),"Private observation","Changed").success()&&before.equals(data.save(new CompoundTag())),"Maximum annotation revision wrapped or no-op stopped being idempotent");h.succeed();
    }
}
