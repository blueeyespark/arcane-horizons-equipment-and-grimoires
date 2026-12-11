package com.blueeyespark.schoolequipment.recipe;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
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
   private static final TagKey<Item> STAFF=TagKey.create(ForgeRegistries.ITEMS.getRegistryKey(),new ResourceLocation("irons_spellbooks","staff"));
   private static final ResourceLocation CODEX=new ResourceLocation("irons_spellbooks","netherite_spell_book");
   private static final Map<ServerLevel,Map<BlockPos,Pending>> PENDING=new IdentityHashMap<>();
   private static final Map<ServerLevel,Map<BlockPos,Preview>> PREVIEWS=new IdentityHashMap<>();
   private record Preview(Pending visual,long started) {}
   public static boolean preview(ServerPlayer owner,BlockPos center,boolean expanded) {
      var level=owner.serverLevel();
      var positions=new ArrayList<>(positions(center,0,expanded));
      if(expanded)positions.addAll(addonPositions(center,0).subList(1,21));
      var inputs=read(level,positions);
      if(inputs.size()!=positions.size()||!supportsMatch(level,positions)||!permitted(owner,level,positions)||hasReservation(level,positions))return false;
      var previews=PREVIEWS.computeIfAbsent(level,ignored->new HashMap<>());
      if(previews.size()>=8||previews.containsKey(center))return false;
      var visual=new Pending(owner,List.copyOf(positions),inputs,new ResourceLocation(ArcaneHorizons.MODID,"preview"),level.getGameTime()+DURATION_TICKS,Set.of());
      previews.put(center.immutable(),new Preview(visual,level.getGameTime()));
      return true;
   }
   private record Pending(ServerPlayer owner,List<BlockPos> positions,List<ItemStack> inputs,ResourceLocation recipe,long finishes,Set<ResourceLocation> attunements) {}
   public enum Start { STARTED, BUSY, INVALID, DENIED, STAFF_REQUIRED, MANA_REQUIRED }
   private GrimoireConvergenceRitual() {}
   public static boolean hasReservation(ServerLevel level,Collection<BlockPos> positions) {
      var pending=PENDING.get(level);
      return pending!=null&&pending.values().stream().anyMatch(p->p.positions.stream().anyMatch(positions::contains));
   }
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
   private static boolean supportsMatch(ServerLevel level,List<BlockPos> positions) {
      var shelf=ForgeRegistries.BLOCKS.getValue(new ResourceLocation("irons_spellbooks","wisewood_bookshelf"));
      if(shelf==null)return false;
      int first=positions.size()==21?1:9;
      for(int slot=first;slot<positions.size();slot++) {
         if(!level.getBlockState(positions.get(slot).below()).is(shelf))return false;
         if((first==1||slot>=20)&&!level.getBlockState(positions.get(slot).below(2)).is(shelf))return false;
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
   private static Set<ResourceLocation> addonSchools(List<ItemStack> inputs) {
      if(inputs.size()!=21||!inputs.get(0).is(ModItems.MASTER_GRIMOIRE.get())||inputs.get(0).getCount()!=1)return Set.of();
      Set<ResourceLocation> schools=new LinkedHashSet<>();
      for(int i=1;i<inputs.size();i++)if(!inputs.get(i).isEmpty()) {
         var school=SchoolAttunement.schoolForRune(inputs.get(i));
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
            ||!owner.getAbilities().mayBuild||owner.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(positions.get(positions.size()==21?0:4)))>64)return false;
      for(var pos:positions)if(!level.mayInteract(owner,pos)||!owner.mayUseItemAt(pos,Direction.UP,ItemStack.EMPTY))return false;
      return true;
   }
   public static Start start(ServerPlayer owner,BlockPos center) {
      var level=owner.serverLevel();var pending=PENDING.computeIfAbsent(level,ignored->new HashMap<>());
      if(pending.containsKey(center)||pending.size()>=64||pending.values().stream().anyMatch(p->p.owner.getUUID().equals(owner.getUUID())))return Start.BUSY;
      if(!holdsStaff(owner))return Start.STAFF_REQUIRED;
      if(level.getBlockEntity(center) instanceof PedestalTile pedestal&&pedestal.getHeldItem().is(ModItems.MASTER_GRIMOIRE.get())) {
         for(int rotation=0;rotation<4;rotation++) {
            var positions=addonPositions(center,rotation);var inputs=read(level,positions);var schools=addonSchools(inputs);
            if(schools.isEmpty()||!supportsMatch(level,positions))continue;
            if(pending.values().stream().anyMatch(p->p.positions.stream().anyMatch(positions::contains)))return Start.BUSY;
            if(!permitted(owner,level,positions))return Start.DENIED;
            if(!spendMana(owner))return Start.MANA_REQUIRED;
            pending.put(center.immutable(),new Pending(owner,positions,inputs,null,level.getGameTime()+DURATION_TICKS,schools));
            level.playSound(null,center,SoundEvents.BEACON_ACTIVATE,SoundSource.BLOCKS,.6F,1.2F);return Start.STARTED;
         }
         return Start.INVALID;
      }
      for(boolean expanded:new boolean[]{true,false})for(int rotation=0;rotation<4;rotation++) {
         var positions=positions(center,rotation,expanded);var inputs=read(level,positions);
         if(!runesMatch(inputs)||!supportsMatch(level,positions)||inputs.get(4).getCount()!=1)continue;
         var grid=grid(inputs);
         var recipe=level.getRecipeManager().getAllRecipesFor(ModRecipes.MASTER_GRIMOIRE_RITUAL.get()).stream()
            .sorted(Comparator.comparing(r->r.getId().toString())).filter(r->r.matches(grid,level)).findFirst();
         if(recipe.isEmpty())continue;
         // An outer row is optional during creation, but an offered rune must validate
         // against the complete row and remain reserved until the same atomic commit.
         var outer=addonPositions(center,rotation);
         Set<ResourceLocation> schools=Set.of();
         boolean offered=outer.subList(1,21).stream().anyMatch(pos->level.getBlockEntity(pos) instanceof PedestalTile t&&!t.getHeldItem().isEmpty());
         if(offered) {
            var offerings=read(level,outer);
            if(offerings.size()!=21||!supportsMatch(level,outer))continue;
            var check=new ArrayList<>(offerings);check.set(0,new ItemStack(ModItems.MASTER_GRIMOIRE.get()));
            schools=addonSchools(check);if(schools.isEmpty())continue;
            var combined=new ArrayList<>(positions);combined.addAll(outer.subList(1,21));positions=List.copyOf(combined);
            inputs=read(level,positions);
         }
         final var reserved=positions;
         if(pending.values().stream().anyMatch(p->p.positions.stream().anyMatch(reserved::contains)))return Start.BUSY;
         if(!permitted(owner,level,positions))return Start.DENIED;
         if(!spendMana(owner))return Start.MANA_REQUIRED;
         pending.put(center.immutable(),new Pending(owner,positions,inputs,recipe.get().getId(),level.getGameTime()+DURATION_TICKS,schools));
         level.playSound(null,center,SoundEvents.BEACON_ACTIVATE,SoundSource.BLOCKS,.6F,1.2F);
         return Start.STARTED;
      }
      return Start.INVALID;
   }
   /** Read-only diagnostics for the closest supported orientation. Never spends mana or items. */
   public static List<Component> diagnostics(ServerLevel level,BlockPos center) {
      if(level.getBlockEntity(center) instanceof PedestalTile pedestal&&pedestal.getHeldItem().is(ModItems.MASTER_GRIMOIRE.get()))return addonDiagnostics(level,center);
      List<Component> best=null;
      var recipes=level.getRecipeManager().getAllRecipesFor(ModRecipes.MASTER_GRIMOIRE_RITUAL.get());
      if(recipes.isEmpty())return List.of(Component.literal("The Master Grimoire ritual recipe is missing. Check server datapacks."));
      for(boolean expanded:new boolean[]{true,false})for(int rotation=0;rotation<4;rotation++)for(var recipe:recipes) {
         List<Component> issues=new ArrayList<>();var positions=positions(center,rotation,expanded);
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
               var below=pos.below();var shelf=ForgeRegistries.BLOCKS.getValue(new ResourceLocation("irons_spellbooks","wisewood_bookshelf"));
               if(shelf==null||!level.getBlockState(below).is(shelf))issues.add(Component.literal("["+below.getX()+", "+below.getY()+", "+below.getZ()+"] Needs a Wisewood Bookshelf."));
            }
         }
         if(issues.isEmpty()&&addonPositions(center,rotation).subList(1,21).stream().anyMatch(pos->level.getBlockEntity(pos) instanceof PedestalTile t&&!t.getHeldItem().isEmpty()))
            issues.addAll(addonDiagnostics(level,center));
         if(best==null||issues.size()<best.size())best=issues;
      }
      return best==null?List.of():List.copyOf(best);
   }
   private static List<Component> addonDiagnostics(ServerLevel level,BlockPos center) {
      List<Component> best=null;
      for(int rotation=0;rotation<4;rotation++) {
         List<Component> issues=new ArrayList<>();Set<ResourceLocation> seen=new HashSet<>();int runes=0;
         for(var pos:addonPositions(center,rotation).subList(1,21)) {
            String at="["+pos.getX()+", "+pos.getY()+", "+pos.getZ()+"] ";
            if(!level.hasChunkAt(pos)||!(level.getBlockEntity(pos) instanceof PedestalTile tile)){issues.add(Component.literal(at+"Missing third-ring pedestal."));continue;}
            var shelf=ForgeRegistries.BLOCKS.getValue(new ResourceLocation("irons_spellbooks","wisewood_bookshelf"));
            if(shelf==null||!level.getBlockState(pos.below()).is(shelf)||!level.getBlockState(pos.below(2)).is(shelf))issues.add(Component.literal(at+"Needs two Wisewood Bookshelves beneath it."));
            var held=tile.getHeldItem();if(held.isEmpty())continue;runes++;
            var school=SchoolAttunement.schoolForRune(held);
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
   private static String visualStage(long ticks) {
      return ticks<100?"Awakening":ticks<300?"School Convergence":ticks<500?"Runic Binding":ticks<700?"Greater Attunement":ticks<840?"Ascension":"Birth of the Master Grimoire";
   }
   private static net.minecraft.core.particles.SimpleParticleType focusParticle(ItemStack stack) {
      var id=ForgeRegistries.ITEMS.getKey(stack.getItem());
      String name=id==null?"":id.getPath();
      if(name.contains("fire")||name.contains("blaze"))return ParticleTypes.FLAME;
      if(name.contains("ice"))return ParticleTypes.SNOWFLAKE;
      if(name.contains("lightning"))return ParticleTypes.ELECTRIC_SPARK;
      if(name.contains("holy"))return ParticleTypes.END_ROD;
      if(name.contains("blood"))return ParticleTypes.CRIMSON_SPORE;
      if(name.contains("ender"))return ParticleTypes.PORTAL;
      if(name.contains("nature"))return ParticleTypes.HAPPY_VILLAGER;
      if(name.contains("eldritch"))return ParticleTypes.SOUL;
      return ParticleTypes.ENCHANT;
   }
   // Non-collectible visual copies. Real offerings remain reserved on pedestals.
   private static final Map<Pending,Map<Integer,net.minecraft.world.entity.decoration.ArmorStand>> VISUALS=new IdentityHashMap<>();
   private static ItemStack singleVisual(ItemStack input) {
      var copy=input.copy();copy.setCount(1);return copy;
   }
   private static void animateItems(ServerLevel level,BlockPos center,Pending p,long ticks) {
      var models=VISUALS.computeIfAbsent(p,ignored->new HashMap<>());
      for(int i=0;i<p.positions.size();i++) {
         if(p.inputs.get(i).isEmpty())continue;
         var pos=p.positions.get(i);
         int start=pos.equals(center)?0:p.recipe==null?500:i<9?100:i<20?300:500;
         if(ticks<start||(ticks>=840&&!pos.equals(center))) {
            var old=models.remove(i);if(old!=null)old.discard();continue;
         }
         var model=models.get(i);
         if(model==null||model.isRemoved()) {
            model=new net.minecraft.world.entity.decoration.ArmorStand(level,pos.getX()+.5,pos.getY()+.4,pos.getZ()+.5);
            model.setInvisible(true);model.setNoGravity(true);model.setInvulnerable(true);
            model.addTag("ah_convergence_visual");
            model.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,singleVisual(p.inputs.get(i)));
            var data=new net.minecraft.nbt.CompoundTag();
            model.saveWithoutId(data);data.putBoolean("Marker",true);data.putInt("DisabledSlots",4144959);model.load(data);
            if(!level.addFreshEntity(model))continue;
            models.put(i,model);
         }
         double rise=Math.min(1,(ticks-start)/40.0);
         double converge=pos.equals(center)?0:Math.max(0,Math.min(1,(ticks-700)/140.0));
         double x=pos.getX()+.5+(center.getX()-pos.getX())*converge;
         double z=pos.getZ()+.5+(center.getZ()-pos.getZ())*converge;
         double y=pos.getY()+.4+rise*(pos.equals(center)?1.4:0.65)+Math.sin(ticks*.09+i)*.12;
         if(ticks>=840&&!pos.equals(center)) {
            model.discard();models.remove(i);continue;
         }
         if(pos.equals(center)&&ticks>=840) {
            double descent=Math.min(1,(ticks-840)/60.0);
            y=pos.getY()+.4+1.4*(1-descent);
            if(p.recipe!=null&&p.recipe.getPath().equals("preview")&&ticks>=860)
               model.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(ModItems.MASTER_GRIMOIRE.get()));
         }
         model.moveTo(x,y,z,(float)(ticks*3+i*19),0);
      }
   }
   private static void clearVisuals(Pending p) {
      var models=VISUALS.remove(p);
      if(models!=null)for(var model:models.values())model.discard();
   }
   @SubscribeEvent public static void staleVisual(net.minecraftforge.event.entity.EntityJoinLevelEvent event) {
      if(!event.getLevel().isClientSide&&event.loadedFromDisk()&&event.getEntity().getTags().contains("ah_convergence_visual"))event.setCanceled(true);
   }
   private static void ritualVisuals(ServerLevel level,BlockPos center,Pending p,long ticks) {
      animateItems(level,center,p,ticks);
      if(ticks==100||ticks==300||ticks==500||ticks==700||ticks==840)
         level.playSound(null,center,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.BLOCKS,.8F,.7F+ticks/900F);
      if(ticks%5!=0)return;
      double cx=center.getX()+.5,cy=center.getY()+1.2,cz=center.getZ()+.5;
      double height=1.0+Math.min(1.5,ticks/500.0);
      for(int j=0;j<8;j++) {
         double angle=ticks*.07+j*Math.PI/4;
         double radius=ticks>=840?Math.max(.15,(900-ticks)/60.0):1.2;
         level.sendParticles(ticks>=700?ParticleTypes.END_ROD:ParticleTypes.ENCHANT,cx+Math.cos(angle)*radius,cy+height,cz+Math.sin(angle)*radius,1,0,0,0,0);
      }
      if(ticks%10!=0)return;
      for(int slot=0;slot<p.positions.size();slot++) {
         if(p.inputs.get(slot).isEmpty())continue;
         var pos=p.positions.get(slot);
         if(pos.equals(center))continue;
         int ring=p.recipe==null?2:slot<9?0:slot<20?1:2;
         if(ticks<100||(ring==1&&ticks<300)||(ring==2&&ticks<500))continue;
         double x=pos.getX()+.5,y=pos.getY()+1.2,z=pos.getZ()+.5;
         double progress=(ticks%40)/40.0;
         var particle=focusParticle(p.inputs.get(slot));
         level.sendParticles(particle,x,y,z,2,.12,.15,.12,.02);
         level.sendParticles(particle,x+(cx-x)*progress,y+(cy+height-y)*progress,z+(cz-z)*progress,1,0,0,0,0);
      }
   }
   private static void finale(ServerLevel level,BlockPos center) {
      for(int i=0;i<48;i++) {
         double a=i*Math.PI/24;
         level.sendParticles(ParticleTypes.END_ROD,center.getX()+.5+Math.cos(a)*2,center.getY()+1.5,center.getZ()+.5+Math.sin(a)*2,1,0,0,0,0);
      }
      level.playSound(null,center,SoundEvents.ENCHANTMENT_TABLE_USE,SoundSource.BLOCKS,1F,.8F);
   }
   @SubscribeEvent public static void tick(TickEvent.ServerTickEvent event) {
      if(event.phase!=TickEvent.Phase.END)return;
      for(var levelEntry:PREVIEWS.entrySet()) {
         var level=levelEntry.getKey();if(level.getServer()!=event.getServer())continue;
         var it=levelEntry.getValue().entrySet().iterator();
         while(it.hasNext()) {
            var entry=it.next();var preview=entry.getValue();var p=preview.visual;
            long elapsed=level.getGameTime()-preview.started;
            if(!permitted(p.owner,level,p.positions)||hasReservation(level,p.positions)||!supportsMatch(level,p.positions)||read(level,p.positions).size()!=p.positions.size()) {clearVisuals(p);it.remove();continue;}
            if(elapsed>=DURATION_TICKS) {
               finale(level,entry.getKey());clearVisuals(p);it.remove();
               p.owner.displayClientMessage(Component.literal("Preview complete — no ingredients or mana consumed."),true);continue;
            }
            ritualVisuals(level,entry.getKey(),p,elapsed);
            if(elapsed%20==0)p.owner.displayClientMessage(Component.literal("PREVIEW: "+visualStage(elapsed)),true);
         }
      }
      for(var levelEntry:PENDING.entrySet()) {
         var level=levelEntry.getKey();if(level.getServer()!=event.getServer())continue;
         var it=levelEntry.getValue().entrySet().iterator();
         while(it.hasNext()) {
            var entry=it.next();var p=entry.getValue();var current=read(level,p.positions);
            boolean unchanged=current.size()==p.inputs.size();
            for(int slot=0;unchanged&&slot<current.size();slot++)unchanged=ItemStack.matches(current.get(slot),p.inputs.get(slot));
            if(!unchanged||!supportsMatch(level,p.positions)||!holdsStaff(p.owner)||!permitted(p.owner,level,p.positions)) {clearVisuals(p);it.remove();p.owner.displayClientMessage(Component.translatable("ritual.school_equipment_complements.interrupted"),true);continue;}
            long elapsed=level.getGameTime()-(p.finishes-DURATION_TICKS);
            if(elapsed>0&&elapsed<DURATION_TICKS&&elapsed%(DURATION_TICKS/4)==0&&!spendMana(p.owner)) {
               clearVisuals(p);it.remove();p.owner.displayClientMessage(Component.translatable("ritual.school_equipment_complements.mana_required"),true);continue;
            }
            if(level.getGameTime()<p.finishes) {
               if(elapsed%20==0)p.owner.displayClientMessage(Component.literal("Convergence: "+visualStage(elapsed)+" | "+((DURATION_TICKS-elapsed+19)/20)+"s remaining"),true);
               ritualVisuals(level,entry.getKey(),p,elapsed);
               continue;
            }
            // Remove the reservation before committing, so replayed clicks or
            // subsequent ticks cannot complete this transaction twice.
            clearVisuals(p);it.remove();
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
            finale(level,entry.getKey());
            level.sendParticles(ParticleTypes.FLASH,entry.getKey().getX()+.5,entry.getKey().getY()+1.4,entry.getKey().getZ()+.5,1,0,0,0,0);
            var achievement=level.getServer().getAdvancements().getAdvancement(new ResourceLocation(ArcaneHorizons.MODID,"convergence/complete_ritual"));
            if(achievement!=null)p.owner.getAdvancements().award(achievement,"complete");
            p.owner.displayClientMessage(Component.translatable("ritual.school_equipment_complements.complete"),true);
         }
      }
   }
   @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
      for(var previews:PREVIEWS.values())previews.values().removeIf(p->{if(!p.visual.owner.getUUID().equals(event.getEntity().getUUID()))return false;clearVisuals(p.visual);return true;});
      for(var pending:PENDING.values())pending.values().removeIf(p->{if(!p.owner.getUUID().equals(event.getEntity().getUUID()))return false;clearVisuals(p);return true;});
   }
   @SubscribeEvent public static void unload(LevelEvent.Unload event){if(event.getLevel() instanceof ServerLevel level){var pending=PENDING.remove(level);if(pending!=null)pending.values().forEach(GrimoireConvergenceRitual::clearVisuals);var previews=PREVIEWS.remove(level);if(previews!=null)previews.values().forEach(p->clearVisuals(p.visual));}}
   @SubscribeEvent public static void stop(ServerStoppedEvent event){for(var p:new ArrayList<>(VISUALS.keySet()))if(p.owner.getServer()==event.getServer())clearVisuals(p);PENDING.keySet().removeIf(level->level.getServer()==event.getServer());PREVIEWS.keySet().removeIf(level->level.getServer()==event.getServer());}
}
