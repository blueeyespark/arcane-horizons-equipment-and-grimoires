package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.research.NotebookInteractions;
import com.blueeyespark.schoolequipment.network.*;
import java.util.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.gametest.*;
import io.netty.buffer.Unpooled;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class NotebookInteractions142GameTests {
   public record Effect(String type,double value,double radius,int seconds,int amplifier,int count,String id,String target){}
   public record Reaction(ResourceLocation id,List<String> first,List<String> second,List<?> effects){}
   private static Reaction reaction(String key){return new Reaction(ResourceLocation.tryParse(key),List.of("irons_spellbooks:fire"),List.of("irons_spellbooks:ice"),List.of(new Effect("damage",1.75,0,0,0,0,"","target")));}
   private static String text(NotebookInteractions.Report r){return String.join("\n",r.lines());}
   private static void rejects(GameTestHelper h,Runnable r){boolean rejected=false;try{r.run();}catch(RuntimeException expected){rejected=true;}h.assertTrue(rejected,"Malformed packet/report accepted");}
   @GameTest(template="empty") public static void earnedRecordsOnlyExposeMatchingDefinitions(GameTestHelper h){
      var known=new HashSet<>(Set.of("spell_atlas:thermal_shock"));var active=new ArrayList<>(List.of(reaction("spell_atlas:thermal_shock"),reaction("spell_atlas:secret")));
      var r=NotebookInteractions.describe(known,active);String s=text(r);
      h.assertTrue(r.available()&&s.contains("irons_spellbooks:fire")&&s.contains("1.75")&&!s.contains("spell_atlas:secret")&&s.contains("not a new activation"),"Unlearned definitions leaked or authored values became activation proof");
      h.assertTrue(known.size()==1&&active.size()==2,"Read changed native inputs");h.succeed();
   }
   @GameTest(template="empty") public static void unavailableDefinitionKeepsHistoricalDiscoveryWithoutInventingEffects(GameTestHelper h){
      var r=NotebookInteractions.describe(Set.of("spell_atlas:retired"),List.of());h.assertTrue(r.available()&&text(r).contains("Historical discovery")&&!text(r).contains("Authored effect"),"Historical record fabricated current effects");h.succeed();
   }
   @GameTest(template="empty") public static void emptyNativeHistoryNeverExposesActiveRecipes(GameTestHelper h){
      var r=NotebookInteractions.describe(Set.of(),List.of(reaction("spell_atlas:secret")));h.assertTrue(r.available()&&text(r).contains("No reactions discovered")&&!text(r).contains("secret")&&!text(r).contains("First school"),"Empty history unlocked reaction recipes");h.succeed();
   }
   @GameTest(template="empty") public static void malformedNativeEffectsFailClosed(GameTestHelper h){
      for(Object effects:List.of(List.of(new Effect("damage",Double.NaN,0,0,0,0,"","target")),Collections.nCopies(9,new Effect("damage",1,0,0,0,0,"","target")))){
         var r=new Reaction(ResourceLocation.tryParse("spell_atlas:bad"),List.of("irons_spellbooks:fire"),List.of("irons_spellbooks:ice"),(List<?>)effects);
         h.assertTrue(!NotebookInteractions.describe(Set.of("spell_atlas:bad"),List.of(r)).available(),"Malformed provider effects accepted");
      }h.succeed();
   }
   @GameTest(template="empty") public static void duplicateDefinitionsAndMalformedKeysRemainUnavailable(GameTestHelper h){
      var r=reaction("spell_atlas:test");h.assertTrue(!NotebookInteractions.describe(Set.of("spell_atlas:test"),List.of(r,r)).available()&&!NotebookInteractions.describe(Set.of("unqualified"),List.of()).available()&&!NotebookInteractions.describe(null,List.of()).available(),"Ambiguous native input accepted");h.succeed();
   }
   @GameTest(template="empty") public static void recordsAreSortedAndBriefingIsBounded(GameTestHelper h){
      Set<String> known=new HashSet<>();for(int i=0;i<80;i++)known.add(String.format(Locale.ROOT,"spell_atlas:r%03d",i));
      String s=text(NotebookInteractions.describe(known,List.of()));h.assertTrue(s.contains("r000")&&s.contains("r063")&&!s.contains("r064")&&s.contains("display limit"),"Bounded sorted history failed");h.succeed();
   }
   @GameTest(template="empty") public static void wildcardSchoolsRetainNativeMeaning(GameTestHelper h){
      var r=new Reaction(ResourceLocation.tryParse("spell_atlas:rift"),List.of("irons_spellbooks:ender"),List.of("*"),List.of());var report=NotebookInteractions.describe(Set.of("spell_atlas:rift"),List.of(r));h.assertTrue(report.available()&&text(report).contains("any supported school (*)"),"Native wildcard was rejected or became a fabricated school");h.succeed();
   }
   @GameTest(template="empty") public static void replyRoundTripCorrelatesBookAndRequest(GameTestHelper h){
      var packet=new NotebookInteractionsSnapshotPacket(UUID.randomUUID(),UUID.randomUUID(),NotebookInteractions.describe(Set.of("spell_atlas:thermal_shock"),List.of(reaction("spell_atlas:thermal_shock"))));
      FriendlyByteBuf b=new FriendlyByteBuf(Unpooled.buffer());try{NotebookInteractionsSnapshotPacket.encode(packet,b);var copy=NotebookInteractionsSnapshotPacket.decode(b);h.assertTrue(copy.equals(packet)&&copy.matches(packet.bookId(),packet.requestId())&&!copy.matches(UUID.randomUUID(),packet.requestId())&&!copy.matches(packet.bookId(),UUID.randomUUID())&&!copy.matches(packet.bookId(),null),"Late/foreign reaction response correlates");}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void requestCannotSupplyCastHistoryOrDefinitions(GameTestHelper h){
      var packet=new RequestNotebookInteractionsPacket(UUID.randomUUID(),UUID.randomUUID());FriendlyByteBuf b=new FriendlyByteBuf(Unpooled.buffer());try{RequestNotebookInteractionsPacket.encode(packet,b);h.assertTrue(b.readableBytes()==32&&RequestNotebookInteractionsPacket.decode(b).equals(packet),"Request accepted alleged reaction data");}finally{b.release();}rejects(h,()->new RequestNotebookInteractionsPacket(new UUID(0,0),UUID.randomUUID()));h.succeed();
   }
   @GameTest(template="empty") public static void oversizedReplyRejectedBeforeReadingLines(GameTestHelper h){
      FriendlyByteBuf b=new FriendlyByteBuf(Unpooled.buffer());try{b.writeUUID(UUID.randomUUID());b.writeUUID(UUID.randomUUID());b.writeBoolean(true);b.writeUtf("Native Reactions");b.writeVarInt(NotebookInteractions.MAX_LINES+1);rejects(h,()->NotebookInteractionsSnapshotPacket.decode(b));}finally{b.release();}h.succeed();
   }
   @GameTest(template="empty") public static void actualAtlasPublicRecordShapeIsSupported(GameTestHelper h)throws Exception{
      Class<?> effect=Class.forName("dev.kubas.spellatlas.Reactions$Effect"),reaction=Class.forName("dev.kubas.spellatlas.Reactions$Reaction");
      Object e=effect.getConstructor(String.class,double.class,double.class,int.class,int.class,int.class,String.class,String.class).newInstance("damage",1.75,0.,0,0,0,"","target");
      Object r=reaction.getConstructor(ResourceLocation.class,List.class,List.class,int.class,String.class,String.class,String.class,List.class,int.class).newInstance(ResourceLocation.tryParse("spell_atlas:thermal_shock"),List.of("irons_spellbooks:fire"),List.of("irons_spellbooks:ice"),0,"","","",List.of(e),0);
      h.assertTrue(NotebookInteractions.describe(Set.of("spell_atlas:thermal_shock"),List.of(r)).available(),"Installed Atlas API shape unsupported");
      Class.forName("dev.kubas.spellatlas.api.SpellAtlasApi").getMethod("reactions",net.minecraft.server.level.ServerPlayer.class);
      var active=(List<?>)Class.forName("dev.kubas.spellatlas.Reactions").getMethod("active").invoke(null);Set<String> keys=new HashSet<>();for(Object definition:active)keys.add(definition.getClass().getMethod("id").invoke(definition).toString());
      h.assertTrue(NotebookInteractions.describe(keys,active).available(),"Current loaded Atlas definitions failed inspection");h.succeed();
   }
}
