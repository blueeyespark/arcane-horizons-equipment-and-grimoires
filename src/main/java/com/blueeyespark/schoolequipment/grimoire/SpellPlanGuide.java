package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.bridge.iron.NativeSpellLearning;
import com.blueeyespark.schoolequipment.compat.magic.MagicProviderRegistry;
import java.util.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Read-only guidance for one exactly revision-bound planned spell; never a checkout quote token. */
public final class SpellPlanGuide {
   public static final int MAX_LINES=48, MAX_TEXT=384;
   public record Report(String title,List<String> lines) {
      public Report {
         title=clean(title,128);List<String> copy=new ArrayList<>();
         for(String line:lines){if(copy.size()==MAX_LINES-1&&lines.size()>MAX_LINES)break;copy.add(clean(line,MAX_TEXT));if(copy.size()==MAX_LINES)break;}
         if(lines.size()>MAX_LINES)copy.add("Additional guidance omitted by the safety limit.");lines=List.copyOf(copy);
      }
   }
   private SpellPlanGuide(){}
   private static String clean(String text,int max){
      StringBuilder out=new StringBuilder();for(int i=0;i<text.length()&&out.length()<=max;i++){
         char c=text.charAt(i);if(c=='\u00a7'){if(i+1<text.length())i++;continue;}
         out.append(Character.isISOControl(c)||Character.getType(c)==Character.FORMAT?' ':c);
      }return out.length()<=max?out.toString():out.substring(0,max-3)+"...";
   }
   public static Report unavailable(String message){return new Report("Spell Plan Guide",List.of(message,"Nothing was spent, inscribed, equipped or unlocked. Return to Build Planning and refresh its targets if the plan changed."));}
   public static String levelRangeStatus(int desired,int minimum,int maximum){
      if(desired<minimum)return "Requested level is below the provider minimum; first inscription starts at level "+minimum+", not the requested level.";
      return desired>maximum?"Requested level exceeds the current provider limit; edit the target.":"Requested target is within the provider level limit.";
   }
   public static Report inspect(Player player,ItemStack book,UUID planId,int revision,int index){
      if(player.level().isClientSide||!GrimoireLocator.isMaster(book))return unavailable("A server-owned Master Grimoire is required.");
      if(book.hasTag()&&book.getTag().getCompound(GrimoireData.ROOT).getInt("Format")>GrimoireData.FORMAT)
         return unavailable("This book uses a newer data format. Preserved read-only; no progression guidance is inferred.");
      if(!GrimoireBuildPlans.supported(book))return unavailable("Planning data is unsupported and preserved read-only. No spell selection is confirmed.");
      if(revision!=GrimoireBuildPlans.revision(book))return unavailable("Plan changed. Reopen this guide from the refreshed plan.");
      var plan=GrimoireBuildPlans.list(book).stream().filter(p->p.id().equals(planId)).findFirst();
      if(plan.isEmpty()||index<0||index>=plan.get().targets().size())return unavailable("That planned spell no longer exists.");
      var target=plan.get().targets().get(index);
      if(target.kind()!=GrimoireBuildPlans.Kind.SPELL)return unavailable("This target is not a spell. Use the item/orb inspector instead.");
      try{
         List<String> lines=new ArrayList<>();int current=GrimoireData.spellLevel(book,target.school(),target.id());
         lines.add("Spell ID: "+target.id()+" | school "+target.school());
         lines.add("Desired inscribed level "+target.amount()+" | currently stored "+current+" | remaining "+Math.max(0,target.amount()-current));
         lines.add("A stored level is not proof of native casting permission, equipped loadout, player stats or completed foreign research.");
         if(!GrimoireData.schools(book).contains(target.school()))lines.add("This school page is not recorded in the book. Import an actual supported source first; current shop checkout requires the page.");
         var spell=GrimoireCatalog.exactIronSpell(target.id());
         if(spell==null){
            boolean available=MagicProviderRegistry.validForPage(target.id(),target.school());
            lines.add(available?"Native provider reference: acquire/import through its supported source. No Iron Insight/ink upgrade route is inferred."
               :"Provider unavailable or incompatible with this saved school; target retained. No substitute spell is selected.");
            lines.add("Native spell recipes, research and upgrades require a provider-specific adapter; this guide cannot invent them.");
         }else if(!GrimoireCatalog.valid(spell,target.school())){
            lines.add("Spell is disabled or its registered school no longer matches this plan. Target retained; no upgrade or purchase route is advertised.");
         }else{
            lines.add("Provider supports levels "+spell.getMinLevel()+"-"+spell.getMaxLevel()+". "+levelRangeStatus(target.amount(),spell.getMinLevel(),spell.getMaxLevel()));
            boolean nativeReady=!NativeSpellLearning.requiresLearning(spell)||spell.isLearned(player);
            lines.add(nativeReady?"Native research: no unmet learning requirement reported by this spell API. Other casting restrictions may still apply."
               :"Native research: REQUIRED. Complete the provider's own research; the book cannot bypass it.");
            int casts=GrimoireData.castCount(book,target.school(),target.id()),schoolCasts=GrimoireData.schoolCasts(book,target.school());
            lines.add("Book observations: spell "+casts+" casts (rank "+GrimoireData.masteryRank(casts)+"); school "+schoolCasts+" casts (rank "+GrimoireData.masteryRank(schoolCasts)+"). These are this book's records, not permanent player service unlocks.");
            if(current>=target.amount())lines.add("Target already meets its stored-level goal. This does not equip or cast the spell.");
            else if(current==0){
               boolean listed=GrimoireData.isDiscovered(book,target.school(),target.id())||GrimoireCatalog.listed(spell,target.school(),false);
               lines.add(listed?"First inscription: Insight Shop > Inscriptions may offer this spell; fresh server checkout rules still apply."
                  :"First inscription is not currently listed by catalog policy. Seek an actual supported source; do not assume a shop purchase exists.");
               if(listed)lines.add("Advisory first-inscription cost "+InsightEconomy.unlockCost(spell)+" Insight | book balance "+GrimoireData.insight(book)+". Not a reserved checkout quote.");
            }else if(current<spell.getMaxLevel()){
               int next=current+1,required=InsightEconomy.requiredUpgradeMastery(spell,current),actual=GrimoireData.masteryRank(schoolCasts);
               int cost=InsightEconomy.masteryUpgradeCost(spell,current,GrimoireData.masteryRank(casts));var rarity=spell.getRarity(next);
               lines.add("Next step only: Archive level "+next+" | advisory cost "+cost+" Insight | balance "+GrimoireData.insight(book));
               lines.add("School mastery required "+required+" | current "+actual+(actual<required?" | NOT MET":" | met"));
               lines.add("Next-level material: "+GrimoireUpgradeMaterials.required(rarity)+" "+GrimoireUpgradeMaterials.label(rarity)+" | ordinary inventory have "+GrimoireUpgradeMaterials.count(player,rarity));
               lines.add("Later levels have different costs and mastery/ink requirements. This is not a total-cost forecast or permission to upgrade.");
            }else lines.add("No higher provider level exists. Edit an impossible target instead of spending resources.");
         }
         var sources=GrimoireData.sourceItemsForSpell(book,target.school(),target.id()).stream().sorted(Comparator.comparing(Object::toString)).limit(9).toList();
         lines.add(sources.isEmpty()?"Recorded sources: none. This does not prove there is no crafting, loot, trading or exploration route."
            :"Recorded source base-item IDs (historical evidence, not guaranteed current inventory or exact contents):");
         sources.stream().limit(8).forEach(source->lines.add("Source: "+source));if(sources.size()>8)lines.add("Additional source IDs omitted by the eight-source limit.");
         lines.add("Use Source Library/Archive/Insight Shop for their normal actions. This guide never changes your active class or wand, buys a level, consumes ink, or grants discovery. Refresh after inventory, book or server rules change.");
         return new Report("Spell Guide: "+target.id().getPath().replace('_',' '),lines);
      }catch(RuntimeException|LinkageError unsafeProvider){return unavailable("Provider guidance could not be inspected safely. No readiness or purchase eligibility is inferred.");}
   }
}
