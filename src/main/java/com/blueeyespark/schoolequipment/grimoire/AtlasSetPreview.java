package com.blueeyespark.schoolequipment.grimoire;

import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModList;

/** Optional read-only adapter for audited Spell Atlas 1.88.0/1.91.1 active set definitions. Never calls apply/tick. */
public final class AtlasSetPreview {
   public static final int MAX_SETS=128,MAX_ITEMS=64,MAX_TIERS=16;
   public static final String HEADING="NATIVE ATLAS SET SCENARIOS";
   public enum State { ABSENT, SUPPORTED, UNAVAILABLE }
   public record Tier(int pieces,String school,ResourceLocation powerAttribute,double power,double mana,double cooldown){
      public Tier {if(pieces<1||pieces>64||school==null||school.length()>192||!school.isEmpty()&&ResourceLocation.tryParse(school)==null||powerAttribute==null||!finite(power,10000)||!finite(mana,1E9)||!finite(cooldown,10000))throw new IllegalArgumentException("Native set tier");}
   }
   public record SetDefinition(ResourceLocation id,List<ResourceLocation> items,List<Tier> tiers){
      public SetDefinition {Objects.requireNonNull(id);items=List.copyOf(items);tiers=List.copyOf(tiers);if(id.toString().length()>192||items.isEmpty()||items.size()>MAX_ITEMS||tiers.size()>MAX_TIERS||items.stream().anyMatch(i->i.toString().length()>192||i.toString().equals("minecraft:air")))throw new IllegalArgumentException("Native set definition");}
   }
   public record Snapshot(State state,boolean enabled,List<SetDefinition> sets){
      public Snapshot {Objects.requireNonNull(state);sets=List.copyOf(sets);if(sets.size()>MAX_SETS||sets.stream().map(SetDefinition::id).distinct().count()!=sets.size()||state!=State.SUPPORTED&&!sets.isEmpty())throw new IllegalArgumentException("Native set snapshot");}
   }
   private AtlasSetPreview(){}
   private static boolean finite(double value,double bound){return Double.isFinite(value)&&Math.abs(value)<=bound;}
   private static ResourceLocation id(String value){var id=ResourceLocation.tryParse(value);if(id==null||!id.toString().equals(value)||value.length()>192)throw new IllegalArgumentException("Native set ID");return id;}
   private static Object call(Object target,String method)throws ReflectiveOperationException{return target.getClass().getMethod(method).invoke(target);}
   private static List<?> list(Object value,int limit){if(!(value instanceof List<?> rows)||rows.size()>limit)throw new IllegalArgumentException("Native set bound");return rows;}
   private static String text(Object value){if(!(value instanceof String text)||text.length()>192)throw new IllegalArgumentException("Native set text");return text;}
   private static double number(Object value){if(!(value instanceof Double n)||!Double.isFinite(n))throw new IllegalArgumentException("Native set amount");return n;}
   private static List<SetDefinition> definitions(List<?> nativeSets)throws ReflectiveOperationException{
      var result=new ArrayList<SetDefinition>();var schoolPower=Class.forName("dev.kubas.spellatlas.SchoolAttributes").getMethod("power",SchoolType.class);
      for(Object set:nativeSets){
         var items=new ArrayList<ResourceLocation>();for(Object item:list(call(set,"items"),MAX_ITEMS)){var key=id(text(item));if(!BuiltInRegistries.ITEM.containsKey(key))throw new IllegalArgumentException("Unresolved set item");items.add(key);}
         var tiers=new ArrayList<Tier>();for(Object tier:list(call(set,"bonuses"),MAX_TIERS)){
            Object count=call(tier,"pieces");if(!(count instanceof Integer pieces))throw new IllegalArgumentException("Native set threshold");
            String school=text(call(tier,"school"));
            // 1.91.1 resolves ordered school alternatives at use time. Invoke that
            // audited pure resolver rather than inventing a different fallback.
            if(school.contains("|")){
               var resolver=Class.forName("dev.kubas.spellatlas.SetBonuses").getDeclaredMethod("resolve",tier.getClass());
               resolver.setAccessible(true);tier=resolver.invoke(null,tier);school=text(call(tier,"school"));
            }
            Attribute power=AttributeRegistry.SPELL_POWER.get();
            if(!school.isEmpty()){var key=id(school);var nativeSchool=SchoolRegistry.REGISTRY.get().getValue(key);if(nativeSchool!=null){var found=schoolPower.invoke(null,nativeSchool);if(found!=null){if(!(found instanceof Attribute attribute))throw new IllegalArgumentException("Native school attribute");power=attribute;}}}
            var attribute=BuiltInRegistries.ATTRIBUTE.getKey(power);if(attribute==null)throw new IllegalArgumentException("Unregistered set attribute");
            tiers.add(new Tier(pieces,school,attribute,number(call(tier,"power")),number(call(tier,"mana")),number(call(tier,"cooldown"))));
         }
         result.add(new SetDefinition(id(text(call(set,"id"))),items,tiers));
      }return List.copyOf(result);
   }
   private static boolean enabled()throws ReflectiveOperationException{
      Object value=Class.forName("dev.kubas.spellatlas.AtlasConfig").getField("SETS").get(null);
      if(!(value instanceof ForgeConfigSpec.BooleanValue setting))throw new IllegalArgumentException("Native set configuration");return setting.get();
   }
   public static Snapshot capture(){
      if(!ModList.get().isLoaded("spell_atlas"))return new Snapshot(State.ABSENT,false,List.of());
      try{
         String version=ModList.get().getModContainerById("spell_atlas").orElseThrow().getModInfo().getVersion().toString();
         if(!Set.of("1.20.1-1.88.0","1.88.0","1.20.1-1.91.1","1.91.1").contains(version))return new Snapshot(State.UNAVAILABLE,false,List.of());
         var api=Class.forName("dev.kubas.spellatlas.SetBonuses");boolean on=enabled();var first=definitions(list(api.getMethod("sets").invoke(null),MAX_SETS));
         var second=definitions(list(api.getMethod("sets").invoke(null),MAX_SETS));if(on!=enabled()||!first.equals(second))throw new IllegalArgumentException("Native definitions changed");
         return new Snapshot(State.SUPPORTED,on,first);
      }catch(ReflectiveOperationException|RuntimeException|LinkageError unsupported){return new Snapshot(State.UNAVAILABLE,false,List.of());}
   }
   /** Mirrors the native worn() loop: each declared item matches once across six slots. Duplicate definitions retain native semantics. */
   public static int count(SetDefinition set,Map<EquipmentSlot,ItemStack> slots){
      int count=0;for(var item:set.items())for(var slot:EquipmentSlot.values()){var stack=slots.get(slot);if(stack!=null&&!stack.isEmpty()&&BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(item)){count++;break;}}return count;
   }
   private static String value(double value){return String.format(Locale.ROOT,"%.4f",value);}
   public static List<String> describe(Snapshot snapshot,Map<EquipmentSlot,ItemStack> current,Map<EquipmentSlot,ItemStack> planned){
      var lines=new ArrayList<String>();lines.add(HEADING);
      if(snapshot.state()==State.ABSENT)return List.of(HEADING,"Spell Atlas is not installed. No native set bonuses are inferred.");
      if(snapshot.state()!=State.SUPPORTED)return List.of(HEADING,"UNAVAILABLE: active Atlas definitions, configuration or supported API version could not be verified. Set integration is needed; no set amounts are inferred.");
      lines.add("Native sets "+(snapshot.enabled()?"ENABLED":"DISABLED by configuration")+" | standard armor + main hand + offhand only; functional Curios do not count.");
      lines.add("Activation audit: do not add these tier amounts again. Only VERIFIED ATLAS SET REPLACEMENT in ATTRIBUTES confirms their inclusion in projected totals. Native equip/tick timing remains Atlas-owned. No gear, buffs, mana, auras, spells or research are granted.");
      int seen=0,shownTiers=0;
      for(var set:snapshot.sets()){
         int from=count(set,current),to=count(set,planned);if(from==0&&to==0)continue;
         if(seen++==12){lines.add("Additional matching sets omitted by the report bound. This is not an all-provider total.");break;}
         lines.add("SET "+set.id()+" | native matching entries "+from+" -> "+to+" / "+set.items().size());
         for(var tier:set.tiers()){
            if(shownTiers++==24){lines.add("Additional native tiers omitted by the report bound.");return List.copyOf(lines);}
            boolean before=snapshot.enabled()&&from>=tier.pieces(),after=snapshot.enabled()&&to>=tier.pieces();
            lines.add("Tier "+tier.pieces()+" | "+(before?"ACTIVE":"inactive")+" -> "+(after?"ACTIVE":"inactive")+" | school "+(tier.school().isEmpty()?"general":tier.school()));
            lines.add(tier.powerAttribute()+" | MULTIPLY_BASE | "+value(before?tier.power():0)+" -> "+value(after?tier.power():0));
            lines.add("Native max mana ADDITION "+value(before?tier.mana():0)+" -> "+value(after?tier.mana():0)+" | cooldown MULTIPLY_BASE "+value(before?tier.cooldown():0)+" -> "+value(after?tier.cooldown():0));
         }
      }
      if(seen==0)lines.add("No active Atlas set definition matches current or proposed standard-slot gear.");
      lines.add("Tier amounts come from active native definitions and stack as Atlas defines them. Attribute IDs show the actual resolved target, including native general-power fallback when a configured school is absent.");
      return List.copyOf(lines);
   }
   public static List<String> inspect(Player player,Map<EquipmentSlot,ItemStack> selected){
      if(player==null||player.level().isClientSide||selected==null||selected.size()>6)return List.of(HEADING,"UNAVAILABLE: server-owned standard-slot scenario required.");
      try{
         for(var entry:selected.entrySet())if(entry.getKey()==null||entry.getValue()==null)throw new IllegalArgumentException("Invalid role");
         var current=new EnumMap<EquipmentSlot,ItemStack>(EquipmentSlot.class);var planned=new EnumMap<EquipmentSlot,ItemStack>(EquipmentSlot.class);
         for(var slot:EquipmentSlot.values()){current.put(slot,player.getItemBySlot(slot).copy());planned.put(slot,(selected.containsKey(slot)?selected.get(slot):current.get(slot)).copy());}
         var snapshot=capture();if(snapshot.state()==State.SUPPORTED){
            var api=Class.forName("dev.kubas.spellatlas.SetBonuses");var nativeSets=list(api.getMethod("sets").invoke(null),MAX_SETS);if(!snapshot.sets().equals(definitions(nativeSets)))throw new IllegalArgumentException("Native set reload");
            for(int i=0;i<nativeSets.size();i++){Object set=nativeSets.get(i);Object count=api.getMethod("worn",Player.class,set.getClass()).invoke(null,player,set);if(!(count instanceof Integer n)||n!=count(snapshot.sets().get(i),current))throw new IllegalArgumentException("Native count mismatch");}
            if(!snapshot.equals(capture()))throw new IllegalArgumentException("Native configuration changed");
         }
         for(var slot:EquipmentSlot.values())if(!ItemStack.matches(current.get(slot),player.getItemBySlot(slot)))throw new IllegalArgumentException("Equipment changed");
         return describe(snapshot,current,planned);
      }catch(ReflectiveOperationException|RuntimeException|LinkageError unsupported){return List.of(HEADING,"UNAVAILABLE: native set definitions or worn-item rules changed during inspection. Refresh; no partial set scenario retained.");}
   }
}
