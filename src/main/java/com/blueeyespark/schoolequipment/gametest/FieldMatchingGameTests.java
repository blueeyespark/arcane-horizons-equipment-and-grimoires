package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.registry.ModItems;
import com.blueeyespark.schoolequipment.research.*;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.gametest.*;

@GameTestHolder(ArcaneHorizons.MODID)
@PrefixGameTestTemplate(false)
public final class FieldMatchingGameTests {
   private static ResourceLocation id(String value) { return new ResourceLocation(value); }
   private static FieldResearchDefinition definition(String name, ResearchObjectiveType objective, double radius,
         Set<String> providers, Set<String> excluded, String spell, String item, String tag) {
      return new FieldResearchDefinition(id("test:"+name), objective, name, "Matching fixture", radius,
         100, 1000, 0, providers, excluded, spell==null?null:id(spell), item==null?null:id(item), tag==null?null:id(tag));
   }
   private static ResearchSite site(GameTestHelper h, FieldResearchDefinition d, int x) {
      return FieldResearchService.create(h.getLevel(), d, id("irons_spellbooks:fire"), h.absolutePos(new BlockPos(x,0,0)));
   }
   private static Optional<ResearchSite> spell(GameTestHelper h, List<ResearchSite> sites,
         List<FieldResearchDefinition> definitions, String spell) {
      var map=new HashMap<ResourceLocation,FieldResearchDefinition>();definitions.forEach(d->map.put(d.id(),d));
      return FieldResearchMatching.nearest(sites,h.absolutePos(BlockPos.ZERO),ResearchObjectiveType.CAST,
         s->map.get(s.definitionId()),d->d.matchesSpell(id(spell)));
   }
   private static ServerPlayer actor(GameTestHelper h, boolean book) {
      var player=FakePlayerFactory.get(h.getLevel(),new GameProfile(UUID.randomUUID(),"FieldMatch"));
      // Dedicated launches retain world-owned sites. Isolate event fixtures from both
      // earlier launches and concurrently scheduled test templates, rather than
      // assuming this newly created site wins an equal-distance UUID tie.
      var pos=h.absolutePos(BlockPos.ZERO);
      var active=FieldResearchService.active(h.getLevel());
      boolean occupied;
      do {occupied=false;for(var existing:active)if(existing.position().distSqr(pos)<=257D*257D){occupied=true;pos=pos.offset(1024,0,0);break;}}while(occupied);
      player.setPos(pos.getX()+0.5,pos.getY(),pos.getZ()+0.5);
      if(book)player.getInventory().add(new ItemStack(ModItems.MASTER_GRIMOIRE.get()));
      return player;
   }
   @GameTest(template="empty") public static void incompatibleNearestSpellDoesNotBlockCompatibleFartherSite(GameTestHelper h) {
      var a=definition("other_spell",ResearchObjectiveType.CAST,16,Set.of(),Set.of(),"test:other",null,null);
      var b=definition("matching_spell",ResearchObjectiveType.CAST,16,Set.of(),Set.of(),"test:cast",null,null);
      var near=site(h,a,1);var far=site(h,b,4);
      h.assertTrue(spell(h,List.of(near,far),List.of(a,b),"test:cast").orElseThrow()==far,"Incompatible nearest site swallowed matching evidence");h.succeed();
   }
   @GameTest(template="empty") public static void providerExclusionDoesNotBlockAnotherEligibleSite(GameTestHelper h) {
      var a=definition("excluded",ResearchObjectiveType.CAST,16,Set.of("test"),Set.of("test"),null,null,null);
      var b=definition("allowed",ResearchObjectiveType.CAST,16,Set.of("test"),Set.of(),null,null,null);
      var near=site(h,a,1);var far=site(h,b,2);
      h.assertTrue(spell(h,List.of(near,far),List.of(a,b),"test:cast").orElseThrow()==far,"Denied provider blocked eligible site");h.succeed();
   }
   @GameTest(template="empty") public static void eachCompatibleSiteUsesItsOwnRadius(GameTestHelper h) {
      var a=definition("short",ResearchObjectiveType.CAST,1,Set.of(),Set.of(),null,null,null);
      var b=definition("long",ResearchObjectiveType.CAST,8,Set.of(),Set.of(),null,null,null);
      var near=site(h,a,2);var far=site(h,b,4);
      h.assertTrue(spell(h,List.of(near,far),List.of(a,b),"test:cast").orElseThrow()==far,"Site radius ignored");h.succeed();
   }
   @GameTest(template="empty") public static void equidistantSitesUseStableUuidOrder(GameTestHelper h) {
      var d=definition("tie",ResearchObjectiveType.CAST,16,Set.of(),Set.of(),null,null,null);
      var a=site(h,d,2);var b=site(h,d,-2);var expected=a.id().compareTo(b.id())<0?a:b;
      h.assertTrue(spell(h,List.of(a,b),List.of(d),"test:cast").orElseThrow()==expected
         && spell(h,List.of(b,a),List.of(d),"test:cast").orElseThrow()==expected,"Iteration order selected tied site");h.succeed();
   }
   @GameTest(template="empty") public static void completedCancelledWrongObjectiveAndMissingDefinitionsAreIgnored(GameTestHelper h) {
      var d=definition("closed",ResearchObjectiveType.CAST,16,Set.of(),Set.of(),null,null,null);
      var other=definition("craft",ResearchObjectiveType.CRAFT,16,Set.of(),Set.of(),null,null,null);
      var a=site(h,d,0);var b=site(h,d,1);var c=site(h,other,0);var unknown=site(h,d,2);
      FieldResearchService.complete(h.getLevel(),a.id());FieldResearchService.cancel(h.getLevel(),b.id());
      h.assertTrue(spell(h,List.of(a,b,c),List.of(d,other),"test:cast").isEmpty()
         && spell(h,List.of(unknown),List.of(),"test:cast").isEmpty(),"Ineligible/missing definition selected");h.succeed();
   }
   @GameTest(template="empty") public static void incompatibleItemAndTagAreFilteredBeforeNearestChoice(GameTestHelper h) {
      var a=definition("stone",ResearchObjectiveType.CRAFT,16,Set.of(),Set.of(),null,"minecraft:stone",null);
      var b=definition("tagged",ResearchObjectiveType.CRAFT,16,Set.of(),Set.of(),null,null,"minecraft:planks");
      var near=site(h,a,1);var far=site(h,b,3);var map=Map.of(a.id(),a,b.id(),b);
      var selected=FieldResearchMatching.nearest(List.of(near,far),h.absolutePos(BlockPos.ZERO),ResearchObjectiveType.CRAFT,
         s->map.get(s.definitionId()),d->FieldResearchMatching.matchesItem(d,new ItemStack(Items.OAK_PLANKS)));
      h.assertTrue(selected.orElseThrow()==far && !FieldResearchMatching.matchesItem(b,new ItemStack(Items.STONE))
         && !FieldResearchMatching.matchesItem(b,ItemStack.EMPTY),"Item target/tag matching selected wrong site");h.succeed();
   }
   @GameTest(template="empty") public static void expiredServiceSitesNeverEnterMatchingView(GameTestHelper h) {
      var d=definition("expired_match",ResearchObjectiveType.CAST,16,Set.of(),Set.of(),null,null,null);
      var expired=FieldResearchService.create(h.getLevel(),d.id(),d.objective(),id("test:school"),h.absolutePos(BlockPos.ZERO),100,1);
      h.runAfterDelay(2,()->{h.assertTrue(!FieldResearchService.active(h.getLevel()).contains(expired),"Expired site entered matching view");h.succeed();});
   }
   @GameTest(template="empty") public static void spectatorSpellAndCraftEvidenceCannotProgressSites(GameTestHelper h) {
      var p=actor(h,true);p.setGameMode(GameType.SPECTATOR);
      var cast=FieldResearchService.create(h.getLevel(),ResearchObjectiveType.CAST,id("test:school"),p.blockPosition(),100,1000);
      var craft=FieldResearchService.create(h.getLevel(),ResearchObjectiveType.CRAFT,id("test:school"),p.blockPosition(),100,1000);
      FieldResearchEvents.spellAction(p,id("test:cast"),false);
      FieldResearchEvents.crafted(new PlayerEvent.ItemCraftedEvent(p,new ItemStack(Items.STONE),new SimpleContainer(9)));
      h.assertTrue(cast.currentProgress()==0 && craft.currentProgress()==0,"Spectator supplied research evidence");h.succeed();
   }
   @GameTest(template="empty") public static void deadActorCannotSupplySpellOrCraftEvidence(GameTestHelper h) {
      var p=actor(h,true);p.setHealth(0);
      var cast=FieldResearchService.create(h.getLevel(),ResearchObjectiveType.CAST,id("test:school"),p.blockPosition(),100,1000);
      var craft=FieldResearchService.create(h.getLevel(),ResearchObjectiveType.CRAFT,id("test:school"),p.blockPosition(),100,1000);
      FieldResearchEvents.spellAction(p,id("test:cast"),true);
      FieldResearchEvents.crafted(new PlayerEvent.ItemCraftedEvent(p,new ItemStack(Items.STONE),new SimpleContainer(9)));
      h.assertTrue(cast.currentProgress()==0 && craft.currentProgress()==0,"Dead actor supplied research evidence");h.succeed();
   }
   @GameTest(template="empty") public static void defenseRequiresOwnedGrimoire(GameTestHelper h) {
      var p=actor(h,false);var zombie=new Zombie(h.getLevel());zombie.setPos(p.getX(),p.getY(),p.getZ());
      var site=FieldResearchService.create(h.getLevel(),ResearchObjectiveType.DEFEND,id("test:school"),p.blockPosition(),100,1000);
      FieldResearchEvents.livingDeath(new LivingDeathEvent(zombie,h.getLevel().damageSources().playerAttack(p)));
      h.assertTrue(site.currentProgress()==0,"Bookless kill progressed book field research");h.succeed();
   }
   @GameTest(template="empty") public static void ownedGrimoireDefenseCountsButForeignEncountersRemainExcluded(GameTestHelper h) {
      var p=actor(h,true);var zombie=new Zombie(h.getLevel());zombie.setPos(p.getX(),p.getY(),p.getZ());
      var site=FieldResearchService.create(h.getLevel(),ResearchObjectiveType.DEFEND,id("test:school"),p.blockPosition(),100,1000);
      FieldResearchEvents.livingDeath(new LivingDeathEvent(zombie,h.getLevel().damageSources().playerAttack(p)));
      h.assertTrue(site.currentProgress()==1,"Eligible owned-book defense kill missed");
      zombie.addTag("spell_atlas_nemesis");FieldResearchEvents.livingDeath(new LivingDeathEvent(zombie,h.getLevel().damageSources().playerAttack(p)));
      h.assertTrue(site.currentProgress()==1,"Foreign encounter kill counted");h.succeed();
   }
   @GameTest(template="empty") public static void alreadyCancelledPickupCannotSupplyCollectionEvidence(GameTestHelper h) {
      var p=actor(h,true);var site=FieldResearchService.create(h.getLevel(),ResearchObjectiveType.COLLECT,id("test:school"),p.blockPosition(),100,1000);
      var item=new net.minecraft.world.entity.item.ItemEntity(h.getLevel(),p.getX(),p.getY(),p.getZ(),new ItemStack(Items.STONE));
      var event=new EntityItemPickupEvent(p,item);event.setCanceled(true);FieldResearchEvents.pickedUp(event);
      h.assertTrue(site.currentProgress()==0,"Cancelled pickup counted");h.succeed();
   }
   @GameTest(template="empty") public static void alreadyCancelledDeathCannotSupplyDefenseEvidence(GameTestHelper h) {
      var p=actor(h,true);var zombie=new Zombie(h.getLevel());zombie.setPos(p.getX(),p.getY(),p.getZ());
      var site=FieldResearchService.create(h.getLevel(),ResearchObjectiveType.DEFEND,id("test:school"),p.blockPosition(),100,1000);
      var event=new LivingDeathEvent(zombie,h.getLevel().damageSources().playerAttack(p));event.setCanceled(true);FieldResearchEvents.livingDeath(event);
      h.assertTrue(site.currentProgress()==0,"Cancelled death counted");h.succeed();
   }
}
