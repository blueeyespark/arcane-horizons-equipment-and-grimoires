package com.blueeyespark.schoolequipment.recipe;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.gateway.GatewayRunestones;
import com.blueeyespark.schoolequipment.gateway.AddonRunestoneBlock;
import com.blueeyespark.schoolequipment.registry.ModRecipes;
import com.blueeyespark.schoolequipment.grimoire.GrimoireData;
import com.blueeyespark.schoolequipment.grimoire.SchoolAttunement;
import com.blueeyespark.schoolequipment.registry.ModItems;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.block.pedestal.PedestalTile;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.item.weapons.StaffItem;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/** One server-owned transaction; no ingredient is removed during charging. */
@Mod.EventBusSubscriber(modid=ArcaneHorizons.MODID)
public final class GrimoireConvergenceRitual {
   public static final int DURATION_TICKS=900;
   public static final int MANA_PER_SECOND=150;
   public static final int TOTAL_MANA=600;
   public static final List<ResourceLocation> CORE_SCHOOLS=java.util.stream.Stream.of(
      "fire","ice","lightning","holy","blood","evocation","ender","nature","eldritch")
      .map(name->new ResourceLocation("irons_spellbooks",name)).toList();
   public static final List<ResourceLocation> CORE_RUNES=java.util.stream.Stream.of(
      "fire_rune","ice_rune","lightning_rune","holy_rune","blood_rune",
      "evocation_rune","ender_rune","arcane_rune","cooldown_rune","protection_rune","nature_rune")
      .map(name->new ResourceLocation("irons_spellbooks",name)).toList();
   /** Stable display order for our redesigned test scaffold and chalk guide.
    * The actual recipe remains order-independent for its 11 core offerings. */
   public static List<ResourceLocation> designedCoreRunes() {
      var runes=new ArrayList<>(CORE_RUNES);
      var utility=List.of("arcane_rune","cooldown_rune","protection_rune");
      runes.sort(Comparator.comparingInt(id->{int i=utility.indexOf(id.getPath());return i<0?3:i;}));
      return List.copyOf(runes);
   }
   private static final TagKey<Item> STAFF=TagKey.create(ForgeRegistries.ITEMS.getRegistryKey(),new ResourceLocation("irons_spellbooks","staff"));
   private static final ResourceLocation CODEX=new ResourceLocation("irons_spellbooks","netherite_spell_book");
   private static final Map<ServerLevel,Map<BlockPos,Pending>> PENDING=new IdentityHashMap<>();
   private record Pending(ServerPlayer owner,List<BlockPos> positions,List<ItemStack> inputs,ResourceLocation recipe,long finishes,Set<ResourceLocation> attunements,boolean raised,int pulses,long chargeExpires) {}
   public enum Start { STARTED, CHARGING, BUSY, INVALID, DENIED, STAFF_REQUIRED, MANA_REQUIRED }
   private static final long CHARGE_TIMEOUT=20L*120L;
   private GrimoireConvergenceRitual() {}
   public static boolean holdsStaff(Player player) {
      var held=player.getMainHandItem();
      return !held.isEmpty()&&(held.getItem() instanceof StaffItem||held.is(STAFF));
   }
   private static boolean spendMana(ServerPlayer player) {
      if(player.getAbilities().instabuild)return true;
      var magic=MagicData.getPlayerMagicData(player);float before=magic.getMana();
      if(!Float.isFinite(before)||before<MANA_PER_SECOND)return false;
      magic.setMana(before-MANA_PER_SECOND);
      // Respect native mana events: a canceled debit must not fund the ritual.
      return Float.isFinite(magic.getMana())&&magic.getMana()<=before-MANA_PER_SECOND;
   }

   /** Row-major north-to-south; rotations retain the center and relative spots. */
   public static List<BlockPos> positions(BlockPos center,int rotation) {
      return positions(center,rotation,false);
   }
   /** Expanded arrangement used by the in-world ritual build; compact builds remain valid. */
   public static List<BlockPos> positions(BlockPos center,int rotation,boolean expanded) {
      List<BlockPos> result=new ArrayList<>(9);
      for(int slot=0;slot<9;slot++) {
         int step=expanded?3:2;
         int x=(slot%3-1)*step,z=(slot/3-1)*step;
         for(int r=0;r<Math.floorMod(rotation,4);r++){int old=x;x=-z;z=old;}
         result.add(center.offset(x,0,z));
      }
      // Eleven raised outer pedestals: three across the back, four per side; front open.
      int[][] ring=expanded
         ?new int[][]{{-3,-5},{0,-5},{3,-5},{5,-4},{5,-1},{5,2},{5,5},{-5,5},{-5,2},{-5,-1},{-5,-4}}
         :new int[][]{{-2,-4},{0,-4},{2,-4},{4,-2},{4,0},{4,2},{4,4},{-4,4},{-4,2},{-4,0},{-4,-2}};
      for(var offset:ring){int x=offset[0],z=offset[1];for(int r=0;r<Math.floorMod(rotation,4);r++){int old=x;x=-z;z=old;}result.add(center.offset(x,1,z));}
      return List.copyOf(result);
   }
   /** A focus directly below the codex raises only the central pedestal.
    * Legacy floor-level builds keep their original geometry and recipe. */
   public static boolean raisedCenter(ServerLevel level,BlockPos center) {
      return level.getBlockState(center.below()).is(GatewayRunestones.MANA_FOCUS.get());
   }
   public static List<BlockPos> layoutPositions(BlockPos center,int rotation,boolean expanded,boolean raised) {
      if(!raised)return positions(center,rotation,expanded);
      var result=new ArrayList<>(positions(center.below(),rotation,expanded));
      result.set(4,center.immutable());
      return List.copyOf(result);
   }
   /** Keep the entire original outer ring and append one low Eldritch seal. */
   public static final int ELDRITCH_OUTER_SLOT=4; // Archived moved-pedestal position only.
   public static final int FRONT_ELDRITCH_SLOT=21;
   public static List<BlockPos> layoutAddonPositions(BlockPos center,int rotation,boolean raised) {
      if(!raised)return addonPositions(center,rotation);
      var result=new ArrayList<>(layoutAddonPositions(center,rotation,true,false));
      result.add(frontEldritchPosition(center,rotation));
      return List.copyOf(result);
   }
   public static BlockPos frontEldritchPosition(BlockPos center,int rotation){
      int x=0,z=6;
      for(int r=0;r<Math.floorMod(rotation,4);r++){int old=x;x=-z;z=old;}
      // Same pedestal height as the public-school supports, no bookshelf below.
      return center.offset(x,0,z);
   }
   /** Preserve both earlier 40-pedestal forms for existing saves. */
   public static List<BlockPos> layoutAddonPositions(BlockPos center,int rotation,boolean raised,boolean moved) {
      if(!raised)return addonPositions(center,rotation);
      var result=new ArrayList<>(addonPositions(center.below(),rotation));
      result.set(0,center.immutable());
      if(moved)result.set(ELDRITCH_OUTER_SLOT,frontEldritchPosition(center,rotation).above());
      return List.copyOf(result);
   }
   private static List<BlockPos> outerLayout(ServerLevel level,BlockPos center,int rotation,boolean raised) {
      var revised=layoutAddonPositions(center,rotation,raised);
      if(!raised)return revised;
      if(level.getBlockEntity(revised.get(FRONT_ELDRITCH_SLOT)) instanceof PedestalTile)return revised;
      var moved=layoutAddonPositions(center,rotation,true,true);
      var previous=layoutAddonPositions(center,rotation,true,false);
      var front=level.getBlockEntity(moved.get(ELDRITCH_OUTER_SLOT));
      var rear=level.getBlockEntity(previous.get(ELDRITCH_OUTER_SLOT));
      if(front instanceof PedestalTile f&&!f.getHeldItem().isEmpty())return moved;
      if(rear instanceof PedestalTile r&&!r.getHeldItem().isEmpty())return previous;
      if(front instanceof PedestalTile&&!(rear instanceof PedestalTile))return moved;
      return previous;
   }
   public static boolean focusChanneling(ServerLevel level,BlockPos center) {
      var pending=PENDING.get(level);
      var active=pending==null?null:pending.get(center);
      return active!=null&&active.raised;
   }
   private static void focusProgress(ServerLevel level,BlockPos center,int stage) {
      var pos=center.below();var state=level.getBlockState(pos);
      if(!state.is(GatewayRunestones.MANA_FOCUS.get()))return;
      var property=com.blueeyespark.schoolequipment.gateway.GatewayManaRitual.CHANNEL;
      if(state.getValue(property)!=stage) {
         level.setBlock(pos,state.setValue(property,stage),3);
         if(stage>0)level.scheduleTick(pos,state.getBlock(),10);
      }
   }
   private static boolean supportMatches(ServerLevel level,BlockPos pedestal,boolean outer) {
      var shelf=ForgeRegistries.BLOCKS.getValue(new ResourceLocation("irons_spellbooks","wisewood_bookshelf"));
      var support=pedestal.below();
      if(!level.hasChunkAt(support)||shelf==null)return false;
      if(outer&&!level.getBlockState(pedestal.below(2)).is(shelf))return false;
      var block=level.getBlockState(support).getBlock();
      if(block==shelf)return true;
      if(!(level.getBlockEntity(pedestal) instanceof PedestalTile tile))return false;
      var held=tile.getHeldItem();
      if(block instanceof GatewayRunestones.Stone stone)return held.isEmpty()||stone.matchesRune(held);
      if(block instanceof AddonRunestoneBlock)return held.isEmpty()||AddonRunestoneBlock.matchesRune(level,support,held);
      return false;
   }
   private static boolean supportsMatch(ServerLevel level,List<BlockPos> positions) {
      // Both saved 40-slot and new 41-slot combinations are accepted.
      boolean standalone=positions.size()==21||positions.size()==22;
      boolean extra=positions.size()==22||positions.size()==41;
      int first=standalone?1:9;
      for(int slot=first;slot<positions.size();slot++){
         boolean front=extra&&slot==positions.size()-1;
         if(!supportMatches(level,positions.get(slot),!front&&(standalone||slot>=20)))return false;
      }
      return true;
   }
   /** The twenty third-row pedestals from the saved Clockwork structure. */
   public static List<BlockPos> addonPositions(BlockPos center,int rotation) {
      List<BlockPos> result=new ArrayList<>();result.add(center.immutable());
      List<int[]> offsets=new ArrayList<>();
      for(int x=-7;x<=7;x+=2)offsets.add(new int[]{x,-7});
      for(int z=-5;z<=5;z+=2){offsets.add(new int[]{-7,z});offsets.add(new int[]{7,z});}
      for(var o:offsets){int x=o[0],z=o[1];for(int r=0;r<Math.floorMod(rotation,4);r++){int old=x;x=-z;z=old;}result.add(center.offset(x,2,z));}
      return List.copyOf(result);
   }
   private static Optional<ResourceLocation> offeringSchool(ItemStack held) {
      if(held.is(GatewayRunestones.ELDRITCH_RUNE.get())
            && SchoolRegistry.REGISTRY.get().containsKey(new ResourceLocation("irons_spellbooks","eldritch")))
         return Optional.of(new ResourceLocation("irons_spellbooks","eldritch"));
      return SchoolAttunement.schoolForRune(held);
   }
   private static Set<ResourceLocation> addonSchools(List<ItemStack> inputs) {
      if((inputs.size()!=21&&inputs.size()!=22)||!inputs.get(0).is(ModItems.MASTER_GRIMOIRE.get())||inputs.get(0).getCount()!=1)return Set.of();
      Set<ResourceLocation> schools=new LinkedHashSet<>();
      for(int i=1;i<inputs.size();i++)if(!inputs.get(i).isEmpty()) {
         if(inputs.size()==22&&i==FRONT_ELDRITCH_SLOT&&!inputs.get(i).is(GatewayRunestones.ELDRITCH_RUNE.get()))return Set.of();
         var school=offeringSchool(inputs.get(i));
         if(school.isEmpty()||!schools.add(school.get())||GrimoireData.page(inputs.get(0).copy(),school.get()).getBoolean("ConvergenceAttuned"))return Set.of();
      }
      return Set.copyOf(schools);
   }
   private static boolean runesMatch(List<ItemStack> inputs) {
      if(inputs.size()!=9+CORE_RUNES.size())return false;
      var remaining=new HashSet<>(CORE_RUNES);
      for(int slot=9;slot<inputs.size();slot++)if(!remaining.remove(ForgeRegistries.ITEMS.getKey(inputs.get(slot).getItem())))return false;
      return remaining.isEmpty();
   }
   private static TransientCraftingContainer grid(List<ItemStack> inputs) {
      var grid=new TransientCraftingContainer(new AbstractContainerMenu(null,0) {
         @Override public boolean stillValid(Player player){return false;}
         @Override public ItemStack quickMoveStack(Player player,int slot){return ItemStack.EMPTY;}
      },3,3);
      for(int slot=0;slot<9;slot++)grid.setItem(slot,inputs.get(slot).copy());
      return grid;
   }
   private static List<ItemStack> read(ServerLevel level,List<BlockPos> positions) {
      List<ItemStack> inputs=new ArrayList<>(9);
      for(var pos:positions) {
         if(!level.hasChunkAt(pos)||!(level.getBlockEntity(pos) instanceof PedestalTile pedestal))return List.of();
         inputs.add(pedestal.getHeldItem().copy());
      }
      return List.copyOf(inputs);
   }
   private static boolean permitted(ServerPlayer owner,ServerLevel level,List<BlockPos> positions) {
      if(owner.isRemoved()||!owner.isAlive()||owner.isSpectator()||owner.serverLevel()!=level
            ||!owner.getAbilities().mayBuild||owner.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(positions.get(positions.size()==21||positions.size()==22?0:4)))>64)return false;
      for(var pos:positions)if(!level.mayInteract(owner,pos)||!owner.mayUseItemAt(pos,Direction.UP,ItemStack.EMPTY))return false;
      return true;
   }
   private static boolean unchanged(ServerLevel level,Pending p,List<ItemStack> current) {
      if(current.size()!=p.inputs.size())return false;
      for(int slot=0;slot<current.size();slot++)if(!ItemStack.matches(current.get(slot),p.inputs.get(slot)))return false;
      return supportsMatch(level,p.positions);
   }
   private static void showDeposit(ServerPlayer owner,BlockPos center,int pulses) {
      var level=owner.serverLevel();
      focusProgress(level,center,pulses);
      owner.displayClientMessage(Component.literal("Mana Focus: "+(pulses*MANA_PER_SECOND)+"/"+TOTAL_MANA+
            (pulses==4?" — convergence begins!":" — sneak-right-click again to deposit 150 mana.")),false);
      level.playSound(null,center,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.BLOCKS,.8F,.8F+.15F*pulses);
   }
   private static Start reserve(ServerPlayer owner,BlockPos center,Map<BlockPos,Pending> pending,List<BlockPos> positions,
         List<ItemStack> inputs,ResourceLocation recipe,Set<ResourceLocation> schools,boolean raised) {
      if(!spendMana(owner))return Start.MANA_REQUIRED;
      var level=owner.serverLevel();long now=level.getGameTime();
      pending.put(center.immutable(),new Pending(owner,positions,inputs,recipe,raised?0:now+DURATION_TICKS,
            schools,raised,1,raised?now+CHARGE_TIMEOUT:0));
      if(raised) {showDeposit(owner,center,1);return Start.CHARGING;}
      level.playSound(null,center,SoundEvents.BEACON_ACTIVATE,SoundSource.BLOCKS,.6F,1.2F);
      return Start.STARTED;
   }
   private static Start pump(ServerPlayer owner,BlockPos center,Map<BlockPos,Pending> pending,Pending p) {
      var level=owner.serverLevel();long now=level.getGameTime();
      if(!p.raised||p.finishes!=0||!p.owner.getUUID().equals(owner.getUUID()))return Start.BUSY;
      if(!raisedCenter(level,center)||now>=p.chargeExpires||!unchanged(level,p,read(level,p.positions))) {
         pending.remove(center);focusProgress(level,center,0);return Start.INVALID;
      }
      if(!permitted(owner,level,p.positions)||!owner.mayInteract(level,center.below()))return Start.DENIED;
      if(!spendMana(owner))return Start.MANA_REQUIRED;
      int pulses=p.pulses+1;
      pending.put(center.immutable(),new Pending(owner,p.positions,p.inputs,p.recipe,pulses==4?now+DURATION_TICKS:0,
            p.attunements,true,pulses,pulses==4?0:now+CHARGE_TIMEOUT));
      showDeposit(owner,center,pulses);
      if(pulses==4) {
         level.playSound(null,center,SoundEvents.BEACON_ACTIVATE,SoundSource.BLOCKS,1F,1.2F);
         return Start.STARTED;
      }
      return Start.CHARGING;
   }
   public static Start start(ServerPlayer owner,BlockPos center) {
      var level=owner.serverLevel();boolean raised=raisedCenter(level,center);var pending=PENDING.computeIfAbsent(level,ignored->new HashMap<>());
      if(!holdsStaff(owner))return Start.STAFF_REQUIRED;
      if(raised&&!owner.mayInteract(level,center.below()))return Start.DENIED;
      var existing=pending.get(center);
      if(existing!=null)return pump(owner,center,pending,existing);
      if(pending.size()>=64||pending.values().stream().anyMatch(p->p.owner.getUUID().equals(owner.getUUID())))return Start.BUSY;
      if(level.getBlockEntity(center) instanceof PedestalTile pedestal&&pedestal.getHeldItem().is(ModItems.MASTER_GRIMOIRE.get())) {
         for(int rotation=0;rotation<4;rotation++) {
            var positions=outerLayout(level,center,rotation,raised);var inputs=read(level,positions);var schools=addonSchools(inputs);
            if(schools.isEmpty()||!supportsMatch(level,positions))continue;
            if(pending.values().stream().anyMatch(p->p.positions.stream().anyMatch(positions::contains)))return Start.BUSY;
            if(!permitted(owner,level,positions))return Start.DENIED;
            return reserve(owner,center,pending,positions,inputs,null,schools,raised);
         }
         return Start.INVALID;
      }
      for(boolean expanded:new boolean[]{true,false})for(int rotation=0;rotation<4;rotation++) {
         var positions=layoutPositions(center,rotation,expanded,raised);var inputs=read(level,positions);
         if(!runesMatch(inputs)||!supportsMatch(level,positions)||inputs.get(4).getCount()!=1)continue;
         var grid=grid(inputs);
         var recipe=level.getRecipeManager().getAllRecipesFor(ModRecipes.MASTER_GRIMOIRE_RITUAL.get()).stream()
            .sorted(Comparator.comparing(r->r.getId().toString())).filter(r->r.matches(grid,level)).findFirst();
         if(recipe.isEmpty())continue;
         // An outer row is optional during creation, but an offered rune must validate
         // against the complete row and remain reserved until the same atomic commit.
         var outer=outerLayout(level,center,rotation,raised);
         Set<ResourceLocation> schools=Set.of();
         boolean offered=outer.subList(1,outer.size()).stream().anyMatch(pos->level.getBlockEntity(pos) instanceof PedestalTile t&&!t.getHeldItem().isEmpty());
         if(offered) {
            var offerings=read(level,outer);
            if(offerings.size()!=outer.size()||!supportsMatch(level,outer))continue;
            var check=new ArrayList<>(offerings);check.set(0,new ItemStack(ModItems.MASTER_GRIMOIRE.get()));
            schools=addonSchools(check);if(schools.isEmpty())continue;
            var combined=new ArrayList<>(positions);combined.addAll(outer.subList(1,outer.size()));positions=List.copyOf(combined);
            inputs=read(level,positions);
         }
         final var reserved=positions;
         if(pending.values().stream().anyMatch(p->p.positions.stream().anyMatch(reserved::contains)))return Start.BUSY;
         if(!permitted(owner,level,positions))return Start.DENIED;
         return reserve(owner,center,pending,positions,inputs,recipe.get().getId(),schools,raised);
      }
      return Start.INVALID;
   }
   /** Read-only diagnostics for the closest supported orientation. Never spends mana or items. */
   public static List<Component> diagnostics(ServerLevel level,BlockPos center) {
      if(level.getBlockEntity(center) instanceof PedestalTile pedestal&&pedestal.getHeldItem().is(ModItems.MASTER_GRIMOIRE.get()))return addonDiagnostics(level,center);
      boolean raised=raisedCenter(level,center);
      List<Component> best=null;
      var recipes=level.getRecipeManager().getAllRecipesFor(ModRecipes.MASTER_GRIMOIRE_RITUAL.get());
      if(recipes.isEmpty())return List.of(Component.literal("The Master Grimoire ritual recipe is missing. Check server datapacks."));
      for(boolean expanded:new boolean[]{true,false})for(int rotation=0;rotation<4;rotation++)for(var recipe:recipes) {
         List<Component> issues=new ArrayList<>();var positions=layoutPositions(center,rotation,expanded,raised);
         var remaining=new HashSet<>(CORE_RUNES);var ingredients=recipe.getIngredients();
         for(int slot=0;slot<positions.size();slot++) {
            var pos=positions.get(slot);String at="["+pos.getX()+", "+pos.getY()+", "+pos.getZ()+"] ";
            if(!level.hasChunkAt(pos)||!(level.getBlockEntity(pos) instanceof PedestalTile pedestal)) {
               issues.add(Component.literal(at+"Missing ritual pedestal."));continue;
            }
            var held=pedestal.getHeldItem();
            if(slot<9) {
               if(slot>=ingredients.size()||!ingredients.get(slot).test(held))
                  issues.add(Component.literal(at+"Needs "+(slot==1||slot==2||slot==6||slot==7?"a qualifying spellbook (8+ slots).":"the correct inner ingredient.")+" Found: ").append(held.isEmpty()?Component.literal("empty"):held.getHoverName()));
               if(slot==4&&held.getCount()!=1)issues.add(Component.literal(at+"Place exactly one Ancient Codex at the center."));
            } else {
               if(!remaining.remove(ForgeRegistries.ITEMS.getKey(held.getItem())))
                  issues.add(Component.literal(at+"Wrong or repeated core rune. Found: ").append(held.isEmpty()?Component.literal("empty"):held.getHoverName()));
               if(!supportMatches(level,pos,false))
                  issues.add(Component.literal("["+pos.below().getX()+", "+pos.below().getY()+", "+pos.below().getZ()+"] Needs a Wisewood Bookshelf or a runestone matching the offered rune."));
            }
         }
         var outer=outerLayout(level,center,rotation,raised);
         if(issues.isEmpty()&&outer.subList(1,outer.size()).stream().anyMatch(pos->level.getBlockEntity(pos) instanceof PedestalTile t&&!t.getHeldItem().isEmpty()))
            issues.addAll(addonDiagnostics(level,center));
         if(best==null||issues.size()<best.size())best=issues;
      }
      return best==null?List.of():List.copyOf(best);
   }
   private static List<Component> addonDiagnostics(ServerLevel level,BlockPos center) {
      boolean raised=raisedCenter(level,center);
      List<Component> best=null;
      for(int rotation=0;rotation<4;rotation++) {
         List<Component> issues=new ArrayList<>();Set<ResourceLocation> seen=new HashSet<>();int runes=0;
         var outer=outerLayout(level,center,rotation,raised);
         for(int i=1;i<outer.size();i++) {
            var pos=outer.get(i);
            boolean front=outer.size()==22&&i==FRONT_ELDRITCH_SLOT;
            String at="["+pos.getX()+", "+pos.getY()+", "+pos.getZ()+"] ";
            if(!level.hasChunkAt(pos)||!(level.getBlockEntity(pos) instanceof PedestalTile tile)){issues.add(Component.literal(at+"Missing third-ring pedestal."));continue;}
            if(!supportMatches(level,pos,!front))issues.add(Component.literal(at+(front?"Needs a matching Eldritch runestone below the pedestal.":"Needs a lower Wisewood Bookshelf and a matching rune support or upper bookshelf.")));
            var held=tile.getHeldItem();if(held.isEmpty())continue;runes++;
            if(front&&!held.is(GatewayRunestones.ELDRITCH_RUNE.get())){issues.add(Component.literal(at+"The front seal accepts only the Eldritch Rune."));continue;}
            var school=offeringSchool(held);
            if(school.isEmpty())issues.add(Component.literal(at+"No unique addon school matches this focus. Use a supported addon rune."));
            else if(!seen.add(school.get()))issues.add(Component.literal(at+"Repeated addon school: "+school.get()));
            else if(GrimoireData.page(((PedestalTile)level.getBlockEntity(center)).getHeldItem().copy(),school.get()).getBoolean("ConvergenceAttuned"))issues.add(Component.literal(at+"School already attuned: "+school.get()));
         }
         if(runes==0)issues.add(Component.literal("Place at least one addon school rune in the third ring; other positions may stay empty."));
         if(best==null||issues.size()<best.size())best=issues;
      }
      return List.copyOf(best);
   }
   @SubscribeEvent(priority=EventPriority.LOWEST)
   public static void interact(PlayerInteractEvent.RightClickBlock event) {
      var player=event.getEntity();var level=event.getLevel();var center=event.getPos();
      if(!player.isShiftKeyDown()||!holdsStaff(player)
            ||!(level.getBlockEntity(center) instanceof PedestalTile pedestal)
            ||!(CODEX.equals(ForgeRegistries.ITEMS.getKey(pedestal.getHeldItem().getItem()))||pedestal.getHeldItem().is(ModItems.MASTER_GRIMOIRE.get())))return;
      event.setCanceled(true);event.setCancellationResult(InteractionResult.SUCCESS);
      if(level.isClientSide||event.getHand()!=InteractionHand.MAIN_HAND||!(player instanceof ServerPlayer owner))return;
      Start result=start(owner,center);
      owner.displayClientMessage(Component.translatable("ritual.school_equipment_complements."+result.name().toLowerCase(Locale.ROOT)),true);
      if(result==Start.INVALID) {
         var issues=diagnostics(owner.serverLevel(),center);
         owner.sendSystemMessage(Component.literal("Convergence: "+issues.size()+" layout/ingredient issue(s). Coordinates below; open chat to read."));
         for(var issue:issues)owner.sendSystemMessage(issue);
      }
   }
   @SubscribeEvent public static void tick(TickEvent.ServerTickEvent event) {
      if(event.phase!=TickEvent.Phase.END)return;
      for(var levelEntry:PENDING.entrySet()) {
         var level=levelEntry.getKey();if(level.getServer()!=event.getServer())continue;
         var it=levelEntry.getValue().entrySet().iterator();
         while(it.hasNext()) {
            var entry=it.next();var p=entry.getValue();var current=read(level,p.positions);
            if(!unchanged(level,p,current)||p.raised!=raisedCenter(level,entry.getKey())||(p.raised&&!p.owner.mayInteract(level,entry.getKey().below()))||(!p.raised&&!holdsStaff(p.owner))||!permitted(p.owner,level,p.positions)) {it.remove();if(p.raised)focusProgress(level,entry.getKey(),0);p.owner.displayClientMessage(Component.translatable("ritual.school_equipment_complements.interrupted"),true);continue;}
            if(p.raised&&p.finishes==0) {
               if(level.getGameTime()>=p.chargeExpires) {
                  it.remove();focusProgress(level,entry.getKey(),0);
                  p.owner.displayClientMessage(Component.literal("Mana Focus charge timed out. Ingredients retained."),true);
               }
               continue; // The 45-second ritual clock cannot begin before all four paid deposits.
            }
            long elapsed=level.getGameTime()-(p.finishes-DURATION_TICKS);
            if(!p.raised&&elapsed>0&&elapsed<DURATION_TICKS&&elapsed%(DURATION_TICKS/4)==0&&!spendMana(p.owner)) {
               it.remove();if(p.raised)focusProgress(level,entry.getKey(),0);p.owner.displayClientMessage(Component.translatable("ritual.school_equipment_complements.mana_required"),true);continue;
            }
            if(level.getGameTime()<p.finishes) {
               if(p.raised&&elapsed%20==0)
                  com.blueeyespark.schoolequipment.gateway.ConvergenceChalkLayout.animate(level,entry.getKey().below());
               if(elapsed%20==0)p.owner.displayClientMessage(Component.literal("Convergence: "+Math.min(99,elapsed*100/DURATION_TICKS)+"% | "+((DURATION_TICKS-elapsed+19)/20)+"s remaining"),true);
               if(elapsed%10==0)for(var pos:p.positions)
                  level.sendParticles(ParticleTypes.ENCHANT,pos.getX()+.5,pos.getY()+1.2,pos.getZ()+.5,1,.15,.2,.15,.1);
               continue;
            }
            // Remove the reservation before committing, so replayed clicks or
            // subsequent ticks cannot complete this transaction twice.
            it.remove();
            if(p.raised)focusProgress(level,entry.getKey(),0);
            if(p.recipe==null) {
               var result=current.get(0).copy();
               GrimoireData.root(result).putInt("ConvergenceRitualVersion",Math.max(1,GrimoireData.root(result).getInt("ConvergenceRitualVersion")));
               for(var school:p.attunements)SchoolAttunement.unlock(result,school);
               for(int slot=1;slot<current.size();slot++)if(!current.get(slot).isEmpty()) {
                  var remaining=current.get(slot).copy();remaining.shrink(1);((PedestalTile)level.getBlockEntity(p.positions.get(slot))).setHeldItem(remaining);
               }
               ((PedestalTile)level.getBlockEntity(p.positions.get(0))).setHeldItem(result);
               p.owner.displayClientMessage(Component.literal("Attuned "+p.attunements.size()+" addon school(s). Absorb inscriptions to learn spells."),true);
               level.playSound(null,entry.getKey(),SoundEvents.ENCHANTMENT_TABLE_USE,SoundSource.BLOCKS,1F,.8F);continue;
            }
            var grid=grid(current);
            var recipe=level.getRecipeManager().getAllRecipesFor(ModRecipes.MASTER_GRIMOIRE_RITUAL.get()).stream()
               .filter(r->r.getId().equals(p.recipe)&&r.matches(grid,level)).findFirst();
            if(recipe.isEmpty())continue;
            ItemStack result;
            try {
               result=recipe.get().assemble(grid,level.registryAccess());
               if(!result.isEmpty()) {
                  // An attuned page is access, never an inscription or a mastery reward.
                  // Only original registered schools belong to the base ritual.
                  for(var school:CORE_SCHOOLS)if(SchoolRegistry.REGISTRY.get().containsKey(school))
                     GrimoireData.page(result,school).putBoolean("ConvergenceAttuned",true);
                  GrimoireData.root(result).putInt("ConvergenceRitualVersion",2);
                  for(var school:p.attunements)SchoolAttunement.unlock(result,school);
                  if(!GrimoireData.schools(result).contains(GrimoireData.activeSchool(result)))
                     GrimoireData.setActiveSchool(result,CORE_SCHOOLS.get(0));
               }
            }
            catch(RuntimeException|LinkageError malformedSource) {
               org.slf4j.LoggerFactory.getLogger(ArcaneHorizons.MODID).warn("Convergence source could not be imported; ingredients retained",malformedSource);continue;
            }
            if(result.isEmpty())continue;
            for(int slot=0;slot<current.size();slot++) {
               if(current.get(slot).isEmpty())continue;
               var remaining=current.get(slot).copy();remaining.shrink(1);
               ((PedestalTile)level.getBlockEntity(p.positions.get(slot))).setHeldItem(slot==4?result:remaining);
            }
            level.sendParticles(ParticleTypes.END_ROD,entry.getKey().getX()+.5,entry.getKey().getY()+1.3,entry.getKey().getZ()+.5,32,.4,.5,.4,.07);
            level.playSound(null,entry.getKey(),SoundEvents.ENCHANTMENT_TABLE_USE,SoundSource.BLOCKS,1F,.8F);
            p.owner.displayClientMessage(Component.translatable("ritual.school_equipment_complements.complete"),true);
         }
      }
   }
   @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
      for(var pending:PENDING.values())pending.values().removeIf(p->p.owner.getUUID().equals(event.getEntity().getUUID()));
   }
   @SubscribeEvent public static void unload(LevelEvent.Unload event){if(event.getLevel() instanceof ServerLevel level)PENDING.remove(level);}
   @SubscribeEvent public static void stop(ServerStoppedEvent event){PENDING.keySet().removeIf(level->level.getServer()==event.getServer());}
}
