package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.*;
import com.blueeyespark.schoolequipment.network.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class ArcaneCaseFilesGameTests{
   private static final UUID A=new UUID(300,1),B=new UUID(300,2);
   private static final ResourceLocation ID=new ResourceLocation("test","dossier");
   private static final ResearchContracts.Definition CONTRACT=new ResearchContracts.Definition("test:proof","Test study","One verified cast.",1,ResearchContracts.Objective.PRACTICE,"",1);
   private static final Map<String,ResearchContracts.Definition> CONTRACTS=Map.of(CONTRACT.id(),CONTRACT);
   private static ArcaneCaseFiles.Definition definition(ResourceLocation id){return new ArcaneCaseFiles.Definition(id,"Test dossier","What can your own records demonstrate?",1,List.of(
      new ArcaneCaseFiles.Step(ArcaneCaseFiles.Kind.CONTRACT,CONTRACT.id(),1,"Complete the accepted test study."),
      new ArcaneCaseFiles.Step(ArcaneCaseFiles.Kind.CREATURE_TYPES,"",2,"Study two types."),
      new ArcaneCaseFiles.Step(ArcaneCaseFiles.Kind.SPECIMENS,"",3,"Study three specimens.")));}
   private static final Map<ResourceLocation,ArcaneCaseFiles.Definition> CATALOG=Map.of(ID,definition(ID));
   private static ResearchContracts completed(UUID owner){var data=new ResearchContracts();data.accept(owner,CONTRACT.id(),0,CONTRACTS);data.observe(owner,ResearchLedger.Domain.CASTING,"spell_cast","test:spell",1,1,CONTRACTS,null);return data;}
   private static ObservedBestiary bestiary(UUID owner){var data=new ObservedBestiary();for(int i=0;i<3;i++)data.study(owner,new ResourceLocation("test",i==2?"second":"first"),new ObservedBestiary.Specimen(new UUID(310,i+1),i,false,ObservedBestiary.MobKind.UNDEFINED,20,0));return data;}
   private static ArcaneCaseFiles.Result change(ArcaneCaseFiles data,UUID owner,int revision,ArcaneCaseFiles.Action action,ResearchContracts contracts,ObservedBestiary bestiary,long now){return data.change(owner,revision,action,ID,CATALOG,contracts,CONTRACTS,bestiary,now);}
   private static ArcaneCaseFiles accepted(){var data=new ArcaneCaseFiles();change(data,A,0,ArcaneCaseFiles.Action.ACCEPT,new ResearchContracts(),new ObservedBestiary(),10);return data;}
   private static ArcaneCaseFiles complete(){var data=accepted();for(int i=0;i<3;i++)change(data,A,data.revision(A),ArcaneCaseFiles.Action.REVIEW,completed(A),bestiary(A),11+i);change(data,A,data.revision(A),ArcaneCaseFiles.Action.CLOSE,completed(A),bestiary(A),14);return data;}
   private static CompoundTag owner(CompoundTag root){return root.getList("Players",Tag.TAG_COMPOUND).getCompound(0);}
   private static CompoundTag file(CompoundTag root){return owner(root).getList("Files",Tag.TAG_COMPOUND).getCompound(0);}
   private static void rejects(GameTestHelper h,Runnable run){boolean rejected=false;try{run.run();}catch(IllegalArgumentException expected){rejected=true;}h.assertTrue(rejected,"Invalid case data accepted");}
   private static void preserved(GameTestHelper h,CompoundTag root){var before=root.copy();var data=ArcaneCaseFiles.load(root);h.assertTrue(data.readOnly()&&data.rows(A,CATALOG).isEmpty()&&before.equals(data.save(new CompoundTag())),"Unsupported case save was exposed or overwritten");}
   @GameTest(template="empty") public static void caseAcceptCreatesNoProofAndRemainsPrivate(GameTestHelper h){
      var data=accepted();h.assertTrue(data.revision(A)==1&&data.rows(A,CATALOG).get(0).file().proofs().isEmpty()&&data.rows(B,CATALOG).get(0).file()==null,"Acceptance fabricated evidence or leaked ownership");h.succeed();
   }
   @GameTest(template="empty") public static void caseMissingEvidenceCannotAdvanceOrClose(GameTestHelper h){
      var data=accepted();var before=data.save(new CompoundTag());h.assertTrue(!change(data,A,1,ArcaneCaseFiles.Action.REVIEW,new ResearchContracts(),new ObservedBestiary(),11).success()
         &&!change(data,A,1,ArcaneCaseFiles.Action.CLOSE,new ResearchContracts(),new ObservedBestiary(),11).success()&&before.equals(data.save(new CompoundTag())),"Missing proof advanced or closed case");h.succeed();
   }
   @GameTest(template="empty") public static void caseRecordsOrderedProofsAndClosesExactlyOnce(GameTestHelper h){
      var data=complete();var row=data.rows(A,CATALOG).get(0);h.assertTrue(data.revision(A)==5&&row.file().proofs().size()==3&&row.file().closedAt()==14,"Full dossier did not record ordered evidence");
      var before=data.save(new CompoundTag());h.assertTrue(!change(data,A,5,ArcaneCaseFiles.Action.CLOSE,completed(A),bestiary(A),15).changed()&&before.equals(data.save(new CompoundTag())),"Closed dossier replay changed history");h.succeed();
   }
   @GameTest(template="empty") public static void caseOtherPlayersContractAndSpecimensCannotCount(GameTestHelper h){
      var data=accepted();var before=data.save(new CompoundTag());h.assertTrue(!change(data,A,1,ArcaneCaseFiles.Action.REVIEW,completed(B),bestiary(B),11).success()&&before.equals(data.save(new CompoundTag())),"Other actor research counted");
      change(data,A,1,ArcaneCaseFiles.Action.REVIEW,completed(A),bestiary(A),11);before=data.save(new CompoundTag());h.assertTrue(!change(data,A,2,ArcaneCaseFiles.Action.REVIEW,completed(A),bestiary(B),12).success()&&before.equals(data.save(new CompoundTag())),"Other actor specimens counted");h.succeed();
   }
   @GameTest(template="empty") public static void caseChangedContractRulesCannotSupplyCompletionProof(GameTestHelper h){
      var data=accepted();var changed=new ResearchContracts.Definition(CONTRACT.id(),CONTRACT.title(),CONTRACT.description(),1,CONTRACT.objective(),"",2);
      var before=data.save(new CompoundTag());var result=data.change(A,1,ArcaneCaseFiles.Action.REVIEW,ID,CATALOG,completed(A),Map.of(changed.id(),changed),bestiary(A),11);
      h.assertTrue(!result.success()&&before.equals(data.save(new CompoundTag())),"Changed contract supplied historical completion as current evidence");h.succeed();
   }
   @GameTest(template="empty") public static void caseUnsupportedSourcesCannotCreateNewProof(GameTestHelper h){
      var data=accepted();var future=new CompoundTag();future.putInt("Version",999);var before=data.save(new CompoundTag());
      h.assertTrue(!change(data,A,1,ArcaneCaseFiles.Action.REVIEW,ResearchContracts.load(future),bestiary(A),11).success()&&before.equals(data.save(new CompoundTag())),"Unsupported contracts supplied evidence");
      change(data,A,1,ArcaneCaseFiles.Action.REVIEW,completed(A),bestiary(A),11);before=data.save(new CompoundTag());h.assertTrue(!change(data,A,2,ArcaneCaseFiles.Action.REVIEW,completed(A),ObservedBestiary.load(future),12).success()&&before.equals(data.save(new CompoundTag())),"Unsupported bestiary supplied evidence");h.succeed();
   }
   @GameTest(template="empty") public static void caseStaleAndOtherOwnerActionsDoNotMutate(GameTestHelper h){
      var data=accepted();var before=data.save(new CompoundTag());h.assertTrue(!change(data,A,0,ArcaneCaseFiles.Action.REVIEW,completed(A),bestiary(A),11).success()
         &&!change(data,B,1,ArcaneCaseFiles.Action.REVIEW,completed(B),bestiary(B),11).success()&&before.equals(data.save(new CompoundTag())),"Stale/other owner changed a case");h.succeed();
   }
   @GameTest(template="empty") public static void caseFrozenProofSurvivesLaterSourceRemoval(GameTestHelper h){
      var data=accepted();change(data,A,1,ArcaneCaseFiles.Action.REVIEW,completed(A),bestiary(A),11);var proof=data.rows(A,CATALOG).get(0).file().proofs().get(0);change(data,A,2,ArcaneCaseFiles.Action.REVIEW,new ResearchContracts(),bestiary(A),12);
      h.assertTrue(data.rows(A,CATALOG).get(0).file().proofs().get(0).equals(proof)&&data.revision(A)==3,"Filed citation was rewritten when source contract disappeared");h.succeed();
   }
   @GameTest(template="empty") public static void caseChangedDefinitionArchivesFrozenFileAndPausesEdits(GameTestHelper h){
      var data=accepted();var old=definition(ID);var changed=new ArcaneCaseFiles.Definition(ID,old.title(),old.question(),2,old.steps());var catalog=Map.of(ID,changed);var before=data.save(new CompoundTag());
      h.assertTrue(!data.rows(A,catalog).get(0).available()&&!data.change(A,1,ArcaneCaseFiles.Action.REVIEW,ID,catalog,completed(A),CONTRACTS,bestiary(A),11).success()&&before.equals(data.save(new CompoundTag())),"Changed case rules rewrote or advanced the frozen dossier");h.succeed();
   }
   @GameTest(template="empty") public static void caseSaveReloadRetainsProofsClosureAndRevision(GameTestHelper h){
      var data=complete();var saved=data.save(new CompoundTag());var loaded=ArcaneCaseFiles.load(saved);h.assertTrue(!loaded.readOnly()&&data.rows(A,CATALOG).equals(loaded.rows(A,CATALOG))&&loaded.revision(A)==5&&saved.equals(loaded.save(new CompoundTag())),"Case reload lost proof/closure/revision");file(saved).getCompound("Definition").putString("Title","Caller changed");h.assertTrue(loaded.rows(A,CATALOG).get(0).definition().title().equals("Test dossier"),"Loaded data aliases caller NBT");h.succeed();
   }
   @GameTest(template="empty") public static void caseFutureUnknownAndMalformedSavesArePreserved(GameTestHelper h){
      var root=complete().save(new CompoundTag());root.putInt("Version",99);preserved(h,root);root=complete().save(new CompoundTag());root.putString("Extra","keep");preserved(h,root);
      root=complete().save(new CompoundTag());owner(root).putLong("Revision",5);preserved(h,root);root=complete().save(new CompoundTag());file(root).putLong("ClosedAt",9);preserved(h,root);
      root=complete().save(new CompoundTag());file(root).getList("Proofs",Tag.TAG_COMPOUND).getCompound(0).putLong("Tick",9);preserved(h,root);h.succeed();
   }
   @GameTest(template="empty") public static void caseDuplicateOwnersFilesAndUnsafeProofArePreserved(GameTestHelper h){
      var root=complete().save(new CompoundTag());root.getList("Players",Tag.TAG_COMPOUND).add(owner(root).copy());preserved(h,root);
      root=complete().save(new CompoundTag());owner(root).getList("Files",Tag.TAG_COMPOUND).add(file(root).copy());preserved(h,root);
      root=complete().save(new CompoundTag());file(root).getList("Proofs",Tag.TAG_COMPOUND).getCompound(0).putString("Summary","unsafe\ntext");preserved(h,root);h.succeed();
   }
   @GameTest(template="empty") public static void caseCapacityAndMaximumRevisionRejectWithoutLosingHistory(GameTestHelper h){
      var data=new ArcaneCaseFiles();for(int i=0;i<16;i++){var id=new ResourceLocation("test","case_"+i);var d=definition(id);data.change(A,data.revision(A),ArcaneCaseFiles.Action.ACCEPT,id,Map.of(id,d),completed(A),CONTRACTS,bestiary(A),10+i);}
      var before=data.save(new CompoundTag());h.assertTrue(!change(data,A,16,ArcaneCaseFiles.Action.ACCEPT,completed(A),bestiary(A),30).success()&&before.equals(data.save(new CompoundTag())),"Seventeenth case evicted history");
      var root=accepted().save(new CompoundTag());owner(root).putInt("Revision",Integer.MAX_VALUE);data=ArcaneCaseFiles.load(root);before=data.save(new CompoundTag());h.assertTrue(!change(data,A,Integer.MAX_VALUE,ArcaneCaseFiles.Action.REVIEW,completed(A),bestiary(A),11).success()&&before.equals(data.save(new CompoundTag())),"Revision overflow changed a case");h.succeed();
   }
   @GameTest(template="empty") public static void caseBackdatedMutationDoesNotChangeEvidence(GameTestHelper h){
      var data=accepted();var before=data.save(new CompoundTag());h.assertTrue(!change(data,A,1,ArcaneCaseFiles.Action.REVIEW,completed(A),bestiary(A),9).success()&&before.equals(data.save(new CompoundTag())),"Backdated proof accepted");h.succeed();
   }
   @GameTest(template="empty") public static void casePacketsRoundTripAndRejectInventedProofAuthority(GameTestHelper h){
      var data=complete();var snapshot=new ArcaneCaseFilesSnapshotPacket(A,B,5,data.rows(A,CATALOG),false,"Confirmed dossier");var buffer=new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
      try{ArcaneCaseFilesSnapshotPacket.encode(snapshot,buffer);h.assertTrue(snapshot.equals(ArcaneCaseFilesSnapshotPacket.decode(buffer))&&buffer.readableBytes()==0,"Case snapshot changed on wire");buffer.clear();var request=new RequestArcaneCaseFilesPacket(A,B,5,RequestArcaneCaseFilesPacket.Action.REVIEW,ID.toString());RequestArcaneCaseFilesPacket.encode(request,buffer);h.assertTrue(request.equals(RequestArcaneCaseFilesPacket.decode(buffer))&&buffer.readableBytes()==0,"Case request changed on wire");}finally{buffer.release();}
      h.assertTrue(!snapshot.matches(A,null)&&!snapshot.matches(A,UUID.randomUUID()),"Late case response accepted");rejects(h,()->new ArcaneCaseFilesSnapshotPacket(A,B,0,data.rows(A,CATALOG),false,""));rejects(h,()->new RequestArcaneCaseFilesPacket(A,B,5,RequestArcaneCaseFilesPacket.Action.REQUEST,ID.toString()));h.succeed();
   }
   @GameTest(template="empty") public static void caseCompactReportsStayAboveFooter(GameTestHelper h){
      for(int width:new int[]{320,480,650})for(int height:new int[]{224,242,300,390}){var layout=ArcaneCaseFilesLayout.of(width,height);h.assertTrue(layout.usable()&&layout.rows()>0&&ArcaneCaseFilesLayout.BODY_Y+(layout.rows()-1)*11+9<=height-52,"Case report overlaps paging/footer");}
      h.assertTrue(!ArcaneCaseFilesLayout.of(319,390).usable()&&!ArcaneCaseFilesLayout.of(650,223).usable(),"Small editor allowed overlapping controls");h.succeed();
   }
}
