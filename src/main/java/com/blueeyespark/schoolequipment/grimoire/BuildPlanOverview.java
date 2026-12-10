package com.blueeyespark.schoolequipment.grimoire;

import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;

/** Unified server-owned plan briefing and a conservative joint standard-slot snapshot. */
public final class BuildPlanOverview{
   public static final int MAX_LINES=192,MAX_LINE=512,MAX_OWNED=4096;
   public enum Mode{OWNED_UNIQUE,BASE_EXAMPLES}
   public record Report(boolean available,String title,Mode mode,List<String> lines){
      public Report{Objects.requireNonNull(mode);title=clean(title,96);var bounded=new ArrayList<String>();
         for(String line:lines){if(bounded.size()==MAX_LINES-1){bounded.add("Further details omitted by report limit. Unresolved goals are not a completed build.");break;}bounded.add(clean(line,MAX_LINE));}lines=List.copyOf(bounded);}
   }
   private record Variants(List<ItemStack> items,boolean limited){}
   private BuildPlanOverview(){}
   private static String clean(String value,int limit){Objects.requireNonNull(value);StringBuilder text=new StringBuilder();for(int i=0;i<value.length()&&text.length()<limit;i++){char c=value.charAt(i);if(c=='\u00a7'){if(i+1<value.length())i++;continue;}text.append(Character.isISOControl(c)||Character.getType(c)==Character.FORMAT||Character.isSurrogate(c)?' ':c);}return text.toString();}
   public static Report unavailable(Mode mode,String message){return new Report(false,"Build Overview",mode,List.of(message,"No item is equipped, consumed or changed."));}
   public static Report inspect(Player player,ItemStack book,UUID planId,int revision,Mode mode){
      if(player.level().isClientSide||!GrimoireLocator.isMaster(book)||!GrimoireBuildPlans.supported(book))return unavailable(mode,"Supported server-owned planning data is required.");
      if(!PlanEquipmentChoices.supported(book))return unavailable(mode,"Saved equipment choice data is unsupported and preserved. No automatic substitute is previewed.");
      if(revision!=GrimoireBuildPlans.revision(book))return unavailable(mode,"Plan changed. Return, REFRESH and reopen PREVIEW.");
      var plan=GrimoireBuildPlans.list(book).stream().filter(p->p.id().equals(planId)).findFirst();if(plan.isEmpty())return unavailable(mode,"The selected saved plan no longer exists.");
      try{var progress=BuildPlanProgress.snapshot(player,book);if(progress.readOnly())return unavailable(mode,"Current plan progress is unavailable.");
         var view=progress.plans().stream().filter(p->p.id().equals(planId)).findFirst().orElseThrow();return describe(player,plan.get(),view,mode,PlanEquipmentChoices.list(book,planId));
      }catch(RuntimeException|LinkageError unsupported){return unavailable(mode,"Current inventory or provider data could not be safely inspected.");}
   }
   private static Variants variants(List<ItemStack> owned,ResourceLocation id){
      var variants=new ArrayList<ItemStack>();int inspected=0;
      for(var original:owned){if(original.isEmpty()||!BuiltInRegistries.ITEM.getKey(original.getItem()).equals(id))continue;if(++inspected>EquipmentPlanning.MAX_VARIANTS)return new Variants(List.copyOf(variants),true);
         var copy=original.copy();copy.setCount(1);if(variants.stream().noneMatch(old->ItemStack.isSameItemSameTags(old,copy)))variants.add(copy);
      }return new Variants(List.copyOf(variants),false);
   }
   private static ItemStack selectedVariant(List<ItemStack> owned,PlanEquipmentChoices.Choice choice){
      int seen=0;for(var original:owned){if(original.isEmpty()||!BuiltInRegistries.ITEM.getKey(original.getItem()).equals(choice.item()))continue;if(++seen>EquipmentPlanning.MAX_VARIANTS)break;
         if(PlanEquipmentChoices.fingerprint(original).equals(choice.fingerprint())){var copy=original.copy();copy.setCount(1);if(!PlanEquipmentChoices.fingerprint(copy).equals(choice.fingerprint()))throw new IllegalArgumentException("Variant changed during inspection");return copy;}}
      return ItemStack.EMPTY;
   }
   /** Native armor role first; otherwise preserve a unique current role or require one modifier-bearing slot. */
   public static EquipmentSlot role(Player player,ItemStack candidate){
      if(candidate.getItem() instanceof ArmorItem armor)return armor.getEquipmentSlot();
      var current=new ArrayList<EquipmentSlot>();for(var slot:EquipmentSlot.values())if(!player.getItemBySlot(slot).isEmpty()&&ItemStack.isSameItemSameTags(player.getItemBySlot(slot),candidate))current.add(slot);
      if(current.size()==1)return current.get(0);if(current.size()>1)return null;
      var roles=new ArrayList<EquipmentSlot>();for(var slot:EquipmentSlot.values())if(!candidate.copy().getAttributeModifiers(slot).isEmpty())roles.add(slot);
      return roles.size()==1?roles.get(0):null;
   }
   /** Trusted server/test helper: caller supplies a server-created plan and matching progress, never client items. */
   public static Report describe(Player player,GrimoireBuildPlans.Plan plan,BuildPlanProgress.View progress,Mode mode){return describe(player,plan,progress,mode,List.of());}
   private static Report describe(Player player,GrimoireBuildPlans.Plan plan,BuildPlanProgress.View progress,Mode mode,List<PlanEquipmentChoices.Choice> choices){
      if(plan.targets().size()>GrimoireBuildPlans.MAX_TARGETS||!plan.id().equals(progress.id())||progress.rows().size()!=plan.targets().size())return unavailable(mode,"Plan/progress identity or bounds mismatch.");
      try{
         var owned=GrimoireBuildPlans.ownedStacks(player);if(owned.size()>MAX_OWNED)return unavailable(mode,"Owned inventory inspection exceeds the safe bound.");
         var details=new ArrayList<String>();var selected=new EnumMap<EquipmentSlot,ItemStack>(EquipmentSlot.class);var selectedCurios=new LinkedHashMap<CurioPlanInspection.Address,ItemStack>();boolean blocked=false;int unresolved=0,nonstandard=0,spells=0,upgrades=0;
         for(int i=0;i<plan.targets().size();i++){
            var target=plan.targets().get(i);var row=progress.rows().get(i);if(!row.target().equals(target))return unavailable(mode,"Saved target order changed; reopen this overview.");
            details.add("");details.add((i+1)+". "+target.kind()+" | "+target.id()+" | goal "+target.amount()+" | observed "+row.owned()+" | "+(row.available()?row.ready()?"GOAL MET":"MISSING "+Math.max(0,target.amount()-row.owned()):"PROVIDER UNAVAILABLE"));
            details.add("ROUTE / RESTRICTIONS | "+row.route());
            if(target.kind()==GrimoireBuildPlans.Kind.SPELL){spells++;details.add("Spell level goal for "+target.school()+". This overview does not equip the spell or bypass native learning/casting rules; use the target GUIDE for next steps.");continue;}
            if(target.kind()==GrimoireBuildPlans.Kind.UPGRADE){upgrades++;details.add("Exact orb total: "+target.orb()+". Joint checks below apply only to the selected single copy of its parent item.");continue;}
            if(!BuiltInRegistries.ITEM.containsKey(target.id())){unresolved++;blocked=true;continue;}
            ItemStack candidate;String basis;var choice=choices.stream().filter(c->c.plan().equals(plan.id())&&c.item().equals(target.id())).findFirst().orElse(null);
            if(mode==Mode.BASE_EXAMPLES){candidate=new ItemStack(BuiltInRegistries.ITEM.get(target.id()));basis="BASE EXAMPLE: not an owned variant and not completion evidence.";}
            else if(choice!=null){candidate=selectedVariant(owned,choice);
               if(candidate.isEmpty()||!(choice.curio()==null?PlanEquipmentChoices.slotAllowed(player,candidate,choice.slot()):CurioPlanInspection.allowed(player,candidate,choice.curio()))){unresolved++;blocked=true;details.add("SAVED CHOICE UNRESOLVED: the exact owned metadata variant is missing, changed, beyond the scan bound or incompatible with its saved role. No automatic replacement was selected. Open SAVED GEAR to review it.");continue;}
               basis="SAVED OWNED METADATA VARIANT | "+choice.fingerprint().substring(0,12)+" | planned role "+(choice.curio()!=null?choice.curio().label():choice.slot()<0?"unassigned / nonstandard":EquipmentSlot.values()[choice.slot()].getName());
            }
            else{var variants=variants(owned,target.id());
               if(variants.limited()||variants.items().size()!=1){unresolved++;blocked=true;details.add(variants.limited()?"UNRESOLVED: owned-variant inspection limit reached.":variants.items().isEmpty()?"UNRESOLVED: no owned copy to preview. Switch to BASE EXAMPLES for a hypothetical scenario.":"AMBIGUOUS: multiple exact owned metadata variants. Inspect this target individually; this overview will not pick one silently.");continue;}
               candidate=variants.items().get(0).copy();basis="ONE UNIQUE OWNED METADATA VARIANT: disposable snapshot, not a saved slot/variant assignment.";
            }
            details.add(basis);var slot=mode==Mode.OWNED_UNIQUE&&choice!=null?(choice.slot()<0?null:EquipmentSlot.values()[choice.slot()]):role(player,candidate);details.add("Candidate: "+candidate.getHoverName().getString()+" | native standard role "+(slot==null?"unassigned":slot.getName()));
            var curio=mode==Mode.OWNED_UNIQUE&&choice!=null?choice.curio():null;
            if(curio!=null){details.add("Native functional role: "+curio.label());if(selectedCurios.putIfAbsent(curio,candidate.copy())!=null){unresolved++;blocked=true;details.add("SLOT CONFLICT: another goal also proposes "+curio.label()+". No combined totals are published.");}}
            else if(slot==null){nonstandard++;details.add("No unambiguous standard slot. Curios/conditional effects and resource goals remain in this overview but are excluded from the numeric component.");}
            else if(selected.putIfAbsent(slot,candidate.copy())!=null){unresolved++;blocked=true;details.add("SLOT CONFLICT: another goal also proposes "+slot.getName()+". No combined totals are published.");}
            details.addAll(JointOrbGoalAudit.inspect(candidate,plan.targets(),player.level().registryAccess(),mode==Mode.OWNED_UNIQUE));
         }
         var lines=new ArrayList<String>();lines.add("NAMED BUILD | "+plan.name());lines.add("SCENARIO | "+mode+" | "+progress.ready()+" / "+progress.rows().size()+" reference goals met");
         lines.add("Spells "+spells+" | upgrade goals "+upgrades+" | proposed standard slots "+selected.size()+" | proposed Curio slots "+selectedCurios.size()+" | unassigned/nonstandard items "+nonstandard+" | unresolved/conflicting targets "+unresolved);
         lines.add("All item, spell and exact-orb goals are shown together below. Existing worn gear, offhand and functional Curios contribute to owned counts; nested/cosmetic storage does not.");
         lines.add("Saved exact gear choices: "+choices.size()+". BASE EXAMPLES ignores saved owned choices. Reference quantity goals and exact selected-variant availability are separate checks.");
         lines.add("Quantity goals are stock requirements, not instructions to wear several copies. Unchanged standard slots remain equipped in the snapshot.");
         if(!blocked&&mode==Mode.OWNED_UNIQUE&&!PlanGearAllocation.available(player,selected,selectedCurios)){blocked=true;lines.add("OWNED COPY CONFLICT: a chosen variant is still needed by an unchanged standard or functional Curio slot. Obtain another matching copy or unequip the source, then REFRESH. No equipment was moved.");}
         if(blocked)lines.add("JOINT ATTRIBUTES UNAVAILABLE: an item/variant/slot conflict is unresolved. No partial numeric build total is represented as a full scenario.");
         else {lines.addAll(combined(player,selected,selectedCurios));lines.addAll(ConditionalEquipmentPreview.inspect(player,selected).lines());lines.addAll(AtlasSetPreview.inspect(player,selected));}
         lines.add("SCOPE | The numeric component covers selected standard slots and native current-context functional Curio attributes. Supported native Atlas set modifiers are reconciled before publishing totals. Capacity changes, other providers' equip-triggered sets/conditional effects, spell combat effects and gameplay equip events are not simulated. CONDITIONS audits native enchantment scenarios and set activations separately; do not add its tier amounts again. It is not final damage or an all-provider build guarantee.");
         lines.add("No items are granted, equipped, reserved, consumed or upgraded. SAVED GEAR retains chosen owned metadata fingerprints and roles; otherwise only unique owned variants are inferred. Changed durability, enchantments or provider metadata can require reselecting a saved choice. Use per-target INSPECT/GUIDE/ORBS and MATERIALS for detailed routes.");
         lines.add("ALL SAVED GOALS");lines.addAll(details);return new Report(true,plan.name()+" / Build Preview",mode,lines);
      }catch(RuntimeException|LinkageError unsafeProvider){return unavailable(mode,"Owned/provider state is unresolved. No partial numeric scenario is confirmed.");}
   }
   private static Map<Attribute,List<PlayerAttributeProjection.Modifier>> modifiers(ItemStack stack,EquipmentSlot slot){
      if(stack.isEmpty())return Map.of();var values=stack.copy().getAttributeModifiers(slot);if(values.size()>PlayerAttributeProjection.MAX_ITEM_MODIFIERS)throw new IllegalArgumentException("Item modifier bound");
      var result=new LinkedHashMap<Attribute,List<PlayerAttributeProjection.Modifier>>();for(var entry:values.entries()){
         if(BuiltInRegistries.ATTRIBUTE.getKey(entry.getKey())==null)throw new IllegalArgumentException("Unregistered attribute");result.computeIfAbsent(entry.getKey(),k->new ArrayList<>()).add(PlayerAttributeProjection.Modifier.of(entry.getValue()));
      }return result;
   }
   private static void append(Map<Attribute,List<PlayerAttributeProjection.Modifier>> to,Map<Attribute,List<PlayerAttributeProjection.Modifier>> from){from.forEach((attribute,values)->to.computeIfAbsent(attribute,k->new ArrayList<>()).addAll(values));}
   public static List<String> combined(Player player,Map<EquipmentSlot,ItemStack> selected){return combined(player,selected,Map.of());}
   public static List<String> combined(Player player,Map<EquipmentSlot,ItemStack> selected,Map<CurioPlanInspection.Address,ItemStack> selectedCurios){
      if(selected.isEmpty()&&selectedCurios.isEmpty())return List.of("JOINT STANDARD ATTRIBUTES | No inferred standard equipment roles; no numeric totals claimed.");
      var lines=new ArrayList<String>();lines.add("JOINT STANDARD-SLOT ATTRIBUTE SNAPSHOT | "+selected.keySet());if(!selectedCurios.isEmpty())lines.add("PROPOSED FUNCTIONAL CURIOS | "+selectedCurios.keySet());
      try{
         var outgoing=new LinkedHashMap<Attribute,List<PlayerAttributeProjection.Modifier>>();var incoming=new LinkedHashMap<Attribute,List<PlayerAttributeProjection.Modifier>>();var retained=new LinkedHashMap<Attribute,List<PlayerAttributeProjection.Modifier>>();
         for(var slot:EquipmentSlot.values())if(selected.containsKey(slot)){append(outgoing,modifiers(player.getItemBySlot(slot),slot));append(incoming,modifiers(Objects.requireNonNull(selected.get(slot)),slot));}else append(retained,modifiers(player.getItemBySlot(slot),slot));
         var curios=CurioPlanInspection.slots(player);int resolved=0;
         for(var slot:curios){var old=CurioPlanInspection.read(player,slot,slot.stack());var replacement=selectedCurios.get(slot.address());
            if(replacement==null){append(retained,old.attributes());continue;}
            resolved++;if(!CurioPlanInspection.allowed(player,replacement,slot.address()))throw new IllegalArgumentException("Native Curio role no longer valid");
            var next=CurioPlanInspection.read(player,slot,replacement);if(!old.capacity().equals(next.capacity()))throw new IllegalArgumentException("Curio slot capacity would change; preview needs integration");
            append(outgoing,old.attributes());append(incoming,next.attributes());
         }
         if(resolved!=selectedCurios.size())throw new IllegalArgumentException("Curio role missing");
         var sets=AtlasSetProjection.inspect(player,selected);append(outgoing,sets.outgoing());append(incoming,sets.incoming());
         var affected=new TreeSet<Attribute>(Comparator.comparing(a->BuiltInRegistries.ATTRIBUTE.getKey(a).toString()));affected.addAll(outgoing.keySet());affected.addAll(incoming.keySet());if(affected.size()>PlayerAttributeProjection.MAX_ATTRIBUTES)throw new IllegalArgumentException("Attribute bound");
         var numeric=new ArrayList<String>();
         for(var attribute:affected){var instance=player.getAttribute(attribute);if(instance==null)throw new IllegalArgumentException("Missing player attribute");var remove=outgoing.getOrDefault(attribute,List.of());var add=incoming.getOrDefault(attribute,List.of());var touched=new HashSet<UUID>();remove.forEach(m->touched.add(m.id()));add.forEach(m->touched.add(m.id()));
            if(retained.getOrDefault(attribute,List.of()).stream().anyMatch(m->touched.contains(m.id())))throw new IllegalArgumentException("Retained-slot UUID conflict");var live=instance.getModifiers();if(live.size()>PlayerAttributeProjection.MAX_MODIFIERS)throw new IllegalArgumentException("Modifier bound");
            var projected=PlayerAttributeProjection.replace(instance.getBaseValue(),live.stream().map(PlayerAttributeProjection.Modifier::of).toList(),remove,add);
            double current=attribute.sanitizeValue(projected.current()),next=attribute.sanitizeValue(projected.projected()),actual=instance.getValue();
            if(!Double.isFinite(current)||!Double.isFinite(next)||!Double.isFinite(actual)||!Double.isFinite(next-current)||Math.abs(current-actual)>1E-7*Math.max(1,Math.abs(actual)))throw new IllegalArgumentException("Unreconciled native snapshot");
            numeric.add(BuiltInRegistries.ATTRIBUTE.getKey(attribute)+" | current "+String.format(Locale.ROOT,"%.4f",current)+" | projected "+String.format(Locale.ROOT,"%.4f",next)+" | delta "+String.format(Locale.ROOT,"%.4f",next-current));
         }
         var after=CurioPlanInspection.slots(player);if(after.size()!=curios.size())throw new IllegalArgumentException("Curios changed during preview");for(int i=0;i<after.size();i++)if(!after.get(i).address().equals(curios.get(i).address())||after.get(i).visible()!=curios.get(i).visible()||!ItemStack.matches(after.get(i).stack(),curios.get(i).stack()))throw new IllegalArgumentException("Curios changed during preview");
         sets.verify(player);
         if(sets.basis().state()==AtlasSetPreview.State.SUPPORTED)lines.add("VERIFIED ATLAS SET REPLACEMENT | outgoing native tier UUIDs removed; planned tier UUIDs included once in the projected attributes below.");
         if(numeric.isEmpty())lines.add("No affected standard attributes were reported.");else lines.addAll(numeric);
         lines.add("Functional Curio attributes use native current-context reads and validated existing slots. Supported native Atlas tier changes are reconciled. Other conditional/combat effects require integration and are not included.");
         lines.add("Joint replacement removes all proposed old slot UUIDs before adding all candidate UUIDs, retaining other current modifiers and applying native clamps.");
      }catch(RuntimeException|LinkageError unavailable){lines.add("UNAVAILABLE: "+(unavailable instanceof AtlasSetProjection.Unresolved?unavailable.getMessage():"conflicting UUIDs, changed Curio capacity, native role restrictions, unresolved provider values or inspection limits.")+" No partial numeric totals retained.");}
      return List.copyOf(lines);
   }
}
