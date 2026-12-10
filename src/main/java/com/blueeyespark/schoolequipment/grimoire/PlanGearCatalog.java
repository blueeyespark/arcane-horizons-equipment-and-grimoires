package com.blueeyespark.schoolequipment.grimoire;

import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Plan-scoped owned selector. Wire rows contain names, roles and digests, never item NBT. */
public final class PlanGearCatalog {
   public record Target(ResourceLocation id,String name,String fingerprint,int slot,CurioPlanInspection.Address curio){
      public Target(ResourceLocation id,String name,String fingerprint,int slot){this(id,name,fingerprint,slot,null);}
      public Target{Objects.requireNonNull(id);Objects.requireNonNull(name);Objects.requireNonNull(fingerprint);if(id.toString().length()>192||name.isEmpty()||!name.equals(OwnedAppraisalCatalog.clean(name,96))||!fingerprint.isEmpty()&&!fingerprint.matches("[0-9a-f]{64}")||slot< -1||slot>=EquipmentSlot.values().length||(fingerprint.isEmpty()&&(slot!= -1||curio!=null))||curio!=null&&slot!= -1)throw new IllegalArgumentException("Gear target");}
   }
   public record Candidate(int index,String name,String location,int count,String fingerprint,int allowedSlots,int suggested,String detail,List<CurioPlanInspection.Address> curios){
      public Candidate(int index,String name,String location,int count,String fingerprint,int allowedSlots,int suggested,String detail){this(index,name,location,count,fingerprint,allowedSlots,suggested,detail,List.of());}
      public Candidate{curios=List.copyOf(curios);if(curios.size()>CurioPlanInspection.MAX_ROLES||new HashSet<>(curios).size()!=curios.size())throw new IllegalArgumentException("Curio candidate roles");Objects.requireNonNull(name);Objects.requireNonNull(location);Objects.requireNonNull(fingerprint);Objects.requireNonNull(detail);if(!detail.equals(OwnedAppraisalCatalog.clean(detail,256))||index<0||index>=OwnedAppraisalCatalog.MAX_ROWS||count<1||count>OwnedAppraisalCatalog.MAX_COUNT||name.isEmpty()||location.isEmpty()||!name.equals(OwnedAppraisalCatalog.clean(name,96))||!location.equals(OwnedAppraisalCatalog.clean(location,96))||!fingerprint.matches("[0-9a-f]{64}")||allowedSlots<0||allowedSlots>=(1<<EquipmentSlot.values().length)||suggested< -1||suggested>=EquipmentSlot.values().length||suggested>=0&&(allowedSlots&(1<<suggested))==0)throw new IllegalArgumentException("Gear candidate");}
   }
   public record Snapshot(boolean available,int planRevision,int choiceRevision,UUID token,ResourceLocation selected,List<Target> targets,List<Candidate> candidates,String notice){
      public Snapshot{Objects.requireNonNull(token);Objects.requireNonNull(notice);targets=List.copyOf(targets);candidates=List.copyOf(candidates);
         if(planRevision<0||choiceRevision<0||targets.size()>GrimoireBuildPlans.MAX_TARGETS||candidates.size()>OwnedAppraisalCatalog.MAX_ROWS||targets.stream().map(Target::id).distinct().count()!=targets.size()||candidates.stream().map(Candidate::index).distinct().count()!=candidates.size()||!notice.equals(OwnedAppraisalCatalog.clean(notice,192))
            ||selected!=null&&targets.stream().noneMatch(t->t.id.equals(selected))||selected==null&&!candidates.isEmpty()||!available&&(!targets.isEmpty()||!candidates.isEmpty()||selected!=null||!token.equals(GrimoireBuildPlans.NONE))||!candidates.isEmpty()&&token.equals(GrimoireBuildPlans.NONE))throw new IllegalArgumentException("Gear snapshot");}
   }
   private PlanGearCatalog(){}
   public static Snapshot unavailable(int planRevision,String message){return new Snapshot(false,Math.max(0,planRevision),0,GrimoireBuildPlans.NONE,null,List.of(),List.of(),OwnedAppraisalCatalog.clean(message,192));}
   public static Snapshot capture(Player player,ItemStack book,UUID bookId,UUID planId,int revision,ResourceLocation selected){
      try{
         if(player.level().isClientSide||!GrimoireData.hasPersistentBookId(book)||!GrimoireData.bookId(book).equals(bookId)||!PlanEquipmentChoices.supported(book)||GrimoireBuildPlans.revision(book)!=revision)return unavailable(revision,"Plan or saved gear is unsupported or changed. Return and REFRESH the plan; data was retained.");
         var plan=GrimoireBuildPlans.list(book).stream().filter(p->p.id().equals(planId)).findFirst().orElse(null);if(plan==null)return unavailable(revision,"That plan no longer exists.");
         var choices=PlanEquipmentChoices.list(book,planId);var targets=new ArrayList<Target>();
         for(var goal:plan.targets())if(goal.kind()==GrimoireBuildPlans.Kind.ITEM){var choice=choices.stream().filter(c->c.item().equals(goal.id())).findFirst();String name=goal.id().toString();try{if(BuiltInRegistries.ITEM.containsKey(goal.id()))name=BuiltInRegistries.ITEM.get(goal.id()).getDescription().getString();}catch(RuntimeException|LinkageError unknown){}targets.add(new Target(goal.id(),OwnedAppraisalCatalog.clean(name,96),choice.map(PlanEquipmentChoices.Choice::fingerprint).orElse(""),choice.map(PlanEquipmentChoices.Choice::slot).orElse(-1),choice.map(PlanEquipmentChoices.Choice::curio).orElse(null)));}
         if(targets.isEmpty())return new Snapshot(true,revision,PlanEquipmentChoices.revision(book),GrimoireBuildPlans.NONE,null,targets,List.of(),"Add an item goal to this plan before saving an exact equipment choice.");
         ResourceLocation target=selected!=null&&targets.stream().anyMatch(t->t.id.equals(selected))?selected:targets.get(0).id;
         var destinations=CurioPlanInspection.slots(player).stream().limit(CurioPlanInspection.MAX_ROLES).map(CurioPlanInspection.Slot::address).toList();
         var owned=OwnedAppraisalCatalog.capture(player,bookId,player.level().getGameTime());var candidates=new ArrayList<Candidate>();boolean skipped=false;
         for(var row:owned.rows())if(row.itemId().equals(target))try{
            var resolved=OwnedAppraisalCatalog.selected(player,book,bookId,owned.token(),row.index(),player.level().getGameTime());if(resolved.isEmpty()||GrimoireLocator.isMaster(resolved.get()))continue;var stack=resolved.get();String fingerprint=PlanEquipmentChoices.fingerprint(stack);int mask=0;
            for(var slot:EquipmentSlot.values())if(PlanEquipmentChoices.slotAllowed(player,stack,slot.ordinal()))mask|=1<<slot.ordinal();
            var role=BuildPlanOverview.role(player,stack);int suggested=role!=null&&(mask&(1<<role.ordinal()))!=0?role.ordinal():-1;
            var enchantments=net.minecraft.world.item.enchantment.EnchantmentHelper.getEnchantments(stack);String detail=(stack.isDamageableItem()?"Durability "+(stack.getMaxDamage()-stack.getDamageValue())+" / "+stack.getMaxDamage()+". ":"")+"Enchantments: "+(enchantments.isEmpty()?"none":String.join(", ",enchantments.entrySet().stream().limit(8).map(e->e.getKey().getFullname(e.getValue()).getString()).toList()))+". Count "+row.count()+"; hover details are descriptive, not a full effect simulation.";
            candidates.add(new Candidate(row.index(),row.name(),row.location(),row.count(),fingerprint,mask,suggested,OwnedAppraisalCatalog.clean(detail,256),destinations.stream().filter(address->CurioPlanInspection.allowed(player,stack,address)).toList()));
         }catch(RuntimeException|LinkageError unsafe){skipped=true;}
         String notice=(skipped?"Unreadable variants omitted. ":"")+"First 64 functional Curio roles checked. Selection expires in 10s; REFRESH after moving gear. "+owned.notice();
         return new Snapshot(true,revision,PlanEquipmentChoices.revision(book),owned.token(),target,targets,candidates,OwnedAppraisalCatalog.clean(notice,192));
      }catch(RuntimeException|LinkageError unsafe){return unavailable(revision,"Owned gear or provider data could not be safely read. Existing choices were retained.");}
   }
   public static GrimoireBuildPlans.Result select(Player player,ItemStack book,UUID bookId,UUID plan,int revision,int choiceRevision,ResourceLocation target,UUID token,int index,int slot){return select(player,book,bookId,plan,revision,choiceRevision,target,token,index,slot,null);}
   public static GrimoireBuildPlans.Result select(Player player,ItemStack book,UUID bookId,UUID plan,int revision,int choiceRevision,ResourceLocation target,UUID token,int index,int slot,CurioPlanInspection.Address curio){
      var selected=OwnedAppraisalCatalog.selected(player,book,bookId,token,index,player.level().getGameTime());
      return selected.isEmpty()?new GrimoireBuildPlans.Result(false,"Owned selection expired, moved or changed. REFRESH; no choice was saved."):PlanEquipmentChoices.save(player,book,plan,revision,choiceRevision,target,selected.get(),slot,curio);
   }
}
