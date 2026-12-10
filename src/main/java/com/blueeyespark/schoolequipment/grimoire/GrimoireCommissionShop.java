package com.blueeyespark.schoolequipment.grimoire;

import com.blueeyespark.schoolequipment.ArcaneHorizons;
import com.blueeyespark.schoolequipment.upgrade.OrbUpgrades;
import java.util.*;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

/** Live, provider-scoped commissions generated from the installed Forge 1.20.1 item registry. */
public final class GrimoireCommissionShop {
   private GrimoireCommissionShop() {}
   public enum Template {
      APPRENTICE_CACHE("Apprentice Cache", "A giftable spellbook with a weapon or accessory", 3000),
      RELIC_EXPERIMENT("Relic Experiment", "One armor relic with up to four orb upgrades; native limits apply", 5000),
      FIELD_KIT("Field Kit", "A coherent mix of armor, book, weapon, and accessory relics", 6000),
      ARMORY("Arcane Armory", "Up to three weapons from one provider", 5500),
      REGALIA("Provider Regalia", "A distinct three-piece or better armor set", 6500),
      ACCESSORY_COLLECTION("Curio Collection", "Up to three rings, necklaces, charms, or curios", 4000),
      LIBRARY_CACHE("Library Cache", "Two giftable spellbooks from one provider", 4500),
      SPELLBLADE_PARCEL("Spellblade Parcel", "A spellbook paired with two provider weapons", 5750),
      WARDEN_OUTFIT("Warden Outfit", "Two distinct armor pieces and a protective accessory", 6250),
      TRAVELING_MAGE("Traveling Mage Kit", "A book, weapon, accessory, and practical armor piece", 6750),
      MENTOR_CHEST("Mentor's Chest", "Two giftable books with a weapon and accessory for a new mage", 7250),
      ORB_ARMORY("Orb-forged Armory", "Up to three weapons, each bearing a compatible orb upgrade", 7000),
      ORB_REGALIA("Orb-forged Regalia", "A distinct armor set, each piece bearing an orb upgrade", 9000),
      AWAKENED_FIELD_KIT("Awakened Field Kit", "Five pieces, each with up to two compatible orb upgrades", 10500);
      public final String title, description; public final int cost;
      Template(String title, String description, int cost) { this.title=title; this.description=description; this.cost=cost; }
   }
   private static final Set<String> SUPPORTED_EXPERIENCES = Set.of(
      "irons_spellbooks", "irons_spellbooksdelight", "irons_spellbooks_compat",
      "irons_spellbooks_blood_magic", "windswept_spellbooks", "traveloptics",
      "cataclysm_spellbooks", "legendary_spellbooks", "irons_botany", "goety",
      "ars_nouveau", "ars_nouveau_spellbooks", "ebwizardry", "gtbcs_geomancy_plus",
      "somakespells", "irons_spells_js", "spell_atlas", "artificers_almanac", "spell_codex",
      "ashen_grimoire", "hyper_n_hieis_shenanigans", "icy_iron_spell", "echo_spellbooks",
      "tempest_almanac", "cursespells");
   private static final Set<String> EXTENDED_EXPERIENCES = Set.of(
      "advs_spells_arts", "apprenticecodex", "arcane_mag", "arcane_manifestation",
      "bielgg_spells", "irons_chronomancy", "constructs_casting", "cursed_school",
      "dacxirons", "draconic_spells", "dragonic_spells", "ebw_iron", "elder_tales",
      "esoteric_spell", "frierenvoid", "ias_spellbooks", "irons_epic_spell_slingers",
      "iss_csw", "iss_elden_ring", "pactmagic", "paladin_spells", "twilight_spellbooks",
      "universal_spell", "vampire_spells_addon", "wyse", "sarps_spells", "ioticspellbooks",
      "alexs_caves_spellbooks", "allthewizardgear", "ars_n_spells", "ars_nouveau_spellbooks",
      "beyond_legendary", "darkdoppelganger", "darkermagic", "dnmmod", "goetyiron",
      "goldcrownissb", "ironbound_ars", "irons_spells_enchantments", "irons_nouveau",
      "magicnpcs", "nomorespellbooks", "pmmo_spellbooks_compat", "possession_addon",
      "spells_gone_wrong", "stones_irons_bridge", "wizardcompanion", "wizardshelp",
      "ars_artifice", "ars_extensions", "ars_wa", "ars_conflux", "occultism", "botania",
      "mna", "hexcasting", "goety", "wizards", "wizards_reborn", "elemental_wizards_rpg",
      "lne_wizards", "spell_engine", "arcane_mastery", "ars_additions", "ars_botania",
      "ars_controle", "ars_creo", "ars_elemental", "ars_ocultas", "arscurios", "bloodmagic",
      "bloodmagicgreaterorbs", "bloodsmeltery", "cataclysm_magic_compat", "covenant_of_the_seven",
      "create_wizardry", "dagger_of_bloodletting", "demonology", "ebwmagicprotection",
      "endersourcejars", "even_more_magic", "golemmagicka", "grimal", "grounded_ebwiz",
      "knightsnmages", "magictreasures", "more_magic", "naturesaura", "osmiumsmagic",
      "primalmagick", "tomeofblood", "wizandfire", "zhongguodaojiao");
   private static final Set<String> PACK_EXPANSION_EXPERIENCES = Set.of(
      "acolyte", "antimagic", "arcaneascension", "arcaneessenceblock", "authentic_wizardry",
      "blood_works", "myspellsaddon", "elemental_reactions", "grandsigil", "voicespells",
      "bigeater_magic", "spellbooks_attributes_reforged", "spellbooks_craft", "spellranks",
      "spell_reaction", "spiritual_revival", "summon_guard", "vampirism", "voicecastaddon",
      "wizard_samurai", "wizard_tower", "wre");
   public record Offer(ResourceLocation id, String provider, Template template, boolean researchExercise) {
      public String title() { return (researchExercise ? "Research: " : "") + human(provider) + " " + template.title; }
      public String description() { return researchExercise
         ? "Pack-safe simulated commission; no absent addon content is created or claimed"
         : template.description; }
      public int cost() { return template.cost; }
   }
   private static volatile List<Offer> cache;
   public static List<Offer> offers() {
      if (cache != null) return cache;
      synchronized (GrimoireCommissionShop.class) { if (cache == null) cache = discover(); return cache; }
   }
   public static Optional<Offer> find(ResourceLocation id) { return offers().stream().filter(o -> o.id.equals(id)).findFirst(); }
   private static List<Offer> discover() {
      Map<String,List<GrimoireRelicShop.Offer>> pools = pools(); List<Offer> out = new ArrayList<>();
      pools.forEach((provider,pool) -> {
         long armor=count(pool, GrimoireRelicShop.Kind.ARMOR), weapons=count(pool, GrimoireRelicShop.Kind.WEAPON);
         long books=count(pool, GrimoireRelicShop.Kind.SPELLBOOK), accessories=count(pool, GrimoireRelicShop.Kind.ACCESSORY);
         int slots=armorSlots(pool);
         if (books>0 && weapons+accessories>0) add(out,provider,Template.APPRENTICE_CACHE);
         List<GrimoireRelicShop.Offer> upgradeable = upgradeable(pool);
         if (count(upgradeable,GrimoireRelicShop.Kind.ARMOR)>0) add(out,provider,Template.RELIC_EXPERIMENT);
         if (slots>=2 && books>=1 && weapons>=1 && accessories>=1) add(out,provider,Template.FIELD_KIT);
         if (weapons>=2) add(out,provider,Template.ARMORY);
         if (count(upgradeable,GrimoireRelicShop.Kind.WEAPON)>=2) add(out,provider,Template.ORB_ARMORY);
         if (slots>=3) add(out,provider,Template.REGALIA);
         if (armorSlots(upgradeable)>=3) add(out,provider,Template.ORB_REGALIA);
         if (accessories>=2) add(out,provider,Template.ACCESSORY_COLLECTION);
         if (books>=2) add(out,provider,Template.LIBRARY_CACHE);
         if (books>=1 && weapons>=2) add(out,provider,Template.SPELLBLADE_PARCEL);
         if (slots>=2 && accessories>=1) add(out,provider,Template.WARDEN_OUTFIT);
         if (armor>=1 && books>=1 && weapons>=1 && accessories>=1) {
            add(out,provider,Template.TRAVELING_MAGE);
         }
         if (armorSlots(upgradeable)>=2 && count(upgradeable,GrimoireRelicShop.Kind.SPELLBOOK)>=1
               && count(upgradeable,GrimoireRelicShop.Kind.WEAPON)>=1 && count(upgradeable,GrimoireRelicShop.Kind.ACCESSORY)>=1)
            add(out,provider,Template.AWAKENED_FIELD_KIT);
         if (books>=2 && weapons>=1 && accessories>=1) add(out,provider,Template.MENTOR_CHEST);
      });
      // Only installed providers with real registry-backed pools may create a
      // commission. Earlier builds generated hundreds of synthetic exercises
      // for absent addons, which looked purchasable but did not represent the
      // named provider's content.
      out.sort(Comparator.comparing(Offer::provider).thenComparing(o -> o.template.ordinal())); return List.copyOf(out);
   }
   private static void add(List<Offer> out,String provider,Template type) { add(out,provider,type,false); }
   private static void add(List<Offer> out,String provider,Template type,boolean exercise) {
      out.add(new Offer(new ResourceLocation(ArcaneHorizons.MODID,"commission/"+provider+"/"+type.name().toLowerCase(Locale.ROOT)),provider,type,exercise));
   }
   public static List<ItemStack> fulfill(Offer offer, RegistryAccess access, RandomSource random) {
      if (offer.researchExercise()) return List.of();
      Map<String,List<GrimoireRelicShop.Offer>> available=pools();
      List<GrimoireRelicShop.Offer> pool=available.getOrDefault(offer.provider,
         offer.researchExercise ? available.getOrDefault(ArcaneHorizons.MODID,List.of()) : List.of());
      List<ItemStack> result=new ArrayList<>();
      if (offer.template == Template.RELIC_EXPERIMENT || offer.template == Template.ORB_ARMORY
            || offer.template == Template.ORB_REGALIA || offer.template == Template.AWAKENED_FIELD_KIT) pool = upgradeable(pool);
      boolean upgraded = true;
      switch (offer.template) {
         case APPRENTICE_CACHE -> { take(result,pool,GrimoireRelicShop.Kind.SPELLBOOK,1,random); takeEither(result,pool,random); }
         case RELIC_EXPERIMENT -> { take(result,pool,GrimoireRelicShop.Kind.ARMOR,1,random); upgraded=upgrade(result,access,random,4); }
         case FIELD_KIT -> { takeArmor(result,pool,2,random); take(result,pool,GrimoireRelicShop.Kind.SPELLBOOK,1,random); take(result,pool,GrimoireRelicShop.Kind.WEAPON,1,random); take(result,pool,GrimoireRelicShop.Kind.ACCESSORY,1,random); }
         case ARMORY -> take(result,pool,GrimoireRelicShop.Kind.WEAPON,3,random);
         case REGALIA -> takeArmor(result,pool,4,random);
         case ACCESSORY_COLLECTION -> take(result,pool,GrimoireRelicShop.Kind.ACCESSORY,3,random);
         case LIBRARY_CACHE -> take(result,pool,GrimoireRelicShop.Kind.SPELLBOOK,2,random);
         case SPELLBLADE_PARCEL -> { take(result,pool,GrimoireRelicShop.Kind.SPELLBOOK,1,random); take(result,pool,GrimoireRelicShop.Kind.WEAPON,2,random); }
         case WARDEN_OUTFIT -> { takeArmor(result,pool,2,random); take(result,pool,GrimoireRelicShop.Kind.ACCESSORY,1,random); }
         case TRAVELING_MAGE -> { takeArmor(result,pool,1,random); take(result,pool,GrimoireRelicShop.Kind.SPELLBOOK,1,random); take(result,pool,GrimoireRelicShop.Kind.WEAPON,1,random); take(result,pool,GrimoireRelicShop.Kind.ACCESSORY,1,random); }
         case MENTOR_CHEST -> { take(result,pool,GrimoireRelicShop.Kind.SPELLBOOK,2,random); take(result,pool,GrimoireRelicShop.Kind.WEAPON,1,random); take(result,pool,GrimoireRelicShop.Kind.ACCESSORY,1,random); }
         case ORB_ARMORY -> { take(result,pool,GrimoireRelicShop.Kind.WEAPON,3,random); upgraded=upgrade(result,access,random,1); }
         case ORB_REGALIA -> { takeArmor(result,pool,4,random); upgraded=upgrade(result,access,random,1); }
         case AWAKENED_FIELD_KIT -> { takeArmor(result,pool,2,random); take(result,pool,GrimoireRelicShop.Kind.SPELLBOOK,1,random); take(result,pool,GrimoireRelicShop.Kind.WEAPON,1,random); take(result,pool,GrimoireRelicShop.Kind.ACCESSORY,1,random); upgraded=upgrade(result,access,random,2); }
      }
      return upgraded && complete(offer, result) ? result : List.of();
   }
   /** Guarantees the advertised minimum composition before a single Insight is taken. */
   public static boolean complete(Offer offer, List<ItemStack> rewards) {
      int books=0,weapons=0,accessories=0; Set<String> armor = new HashSet<>(); Set<ResourceLocation> identities = new HashSet<>();
      for (ItemStack stack : rewards) {
         if (stack.isEmpty()) return false;
         ResourceLocation id=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());
         if (!offer.provider().equals(id.getNamespace()) || !identities.add(id)) return false;
         var resolved=GrimoireRelicShop.find(id); if (resolved.isEmpty()) return false;
         switch(resolved.get().kind()) {
            case SPELLBOOK -> books++;
            case WEAPON -> weapons++;
            case ACCESSORY -> accessories++;
            case ARMOR -> { if(stack.getItem() instanceof ArmorItem a) armor.add(a.getType().getName()); }
            default -> { return false; }
         }
      }
      int slots=armor.size();
      return switch(offer.template()) {
         case APPRENTICE_CACHE -> books>=1 && weapons+accessories>=1;
         case RELIC_EXPERIMENT -> slots>=1;
         case FIELD_KIT,AWAKENED_FIELD_KIT -> slots>=2 && books>=1 && weapons>=1 && accessories>=1;
         case ARMORY,ORB_ARMORY -> weapons>=2;
         case REGALIA,ORB_REGALIA -> slots>=3;
         case ACCESSORY_COLLECTION -> accessories>=2;
         case LIBRARY_CACHE -> books>=2;
         case SPELLBLADE_PARCEL -> books>=1 && weapons>=2;
         case WARDEN_OUTFIT -> slots>=2 && accessories>=1;
         case TRAVELING_MAGE -> slots>=1 && books>=1 && weapons>=1 && accessories>=1;
         case MENTOR_CHEST -> books>=2 && weapons>=1 && accessories>=1;
      };
   }
   private static List<GrimoireRelicShop.Offer> upgradeable(List<GrimoireRelicShop.Offer> pool) {
      return pool.stream().filter(o->{try{return OrbUpgrades.canApplyTo(o.create());}catch(RuntimeException|LinkageError failure){return false;}}).toList();
   }
   private static Map<String,List<GrimoireRelicShop.Offer>> pools() { Map<String,List<GrimoireRelicShop.Offer>> m=new TreeMap<>(); for(var o:GrimoireRelicShop.offers()) if(o.kind()!=GrimoireRelicShop.Kind.SERVICE)m.computeIfAbsent(o.itemId().getNamespace(),k->new ArrayList<>()).add(o); return m; }
   private static long count(List<GrimoireRelicShop.Offer> p,GrimoireRelicShop.Kind k){return p.stream().filter(o->o.kind()==k).count();}
   private static int armorSlots(List<GrimoireRelicShop.Offer> p){Set<String>s=new HashSet<>();for(var o:p)if(o.kind()==GrimoireRelicShop.Kind.ARMOR&&o.create().getItem() instanceof ArmorItem a)s.add(a.getType().getName());return s.size();}
   private static <T> List<T> shuffle(Collection<T> c,RandomSource r){List<T>x=new ArrayList<>(c);for(int i=x.size()-1;i>0;i--)Collections.swap(x,i,r.nextInt(i+1));return x;}
   private static void take(List<ItemStack> out,List<GrimoireRelicShop.Offer> p,GrimoireRelicShop.Kind k,int n,RandomSource r){List<GrimoireRelicShop.Offer>x=shuffle(p.stream().filter(o->o.kind()==k).toList(),r);for(int i=0;i<Math.min(n,x.size());i++)out.add(x.get(i).create());}
   private static void takeEither(List<ItemStack> out,List<GrimoireRelicShop.Offer> p,RandomSource r){List<GrimoireRelicShop.Offer>x=p.stream().filter(o->o.kind()==GrimoireRelicShop.Kind.WEAPON||o.kind()==GrimoireRelicShop.Kind.ACCESSORY).toList();if(!x.isEmpty())out.add(x.get(r.nextInt(x.size())).create());}
   private static void takeArmor(List<ItemStack> out,List<GrimoireRelicShop.Offer> p,int n,RandomSource r){Set<String>s=new HashSet<>();for(var o:shuffle(p,r))if(o.kind()==GrimoireRelicShop.Kind.ARMOR&&o.create().getItem() instanceof ArmorItem a&&s.add(a.getType().getName())){out.add(o.create());if(out.size()>=n)break;}}
   private static boolean upgrade(List<ItemStack> out,RegistryAccess a,RandomSource r,int n){boolean complete=!out.isEmpty();for(ItemStack stack:out)if(OrbUpgrades.applyRandom(stack,a,r,n)<1)complete=false;return complete;}
   private static String human(String value){String[] parts=value.split("_");StringBuilder b=new StringBuilder();for(String p:parts)if(!p.isBlank())b.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1)).append(' ');return b.toString().trim();}
}
