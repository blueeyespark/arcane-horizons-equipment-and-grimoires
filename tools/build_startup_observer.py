"""Build a probe-only client-screen observer; never installed in user profiles."""
from pathlib import Path
import json,subprocess,zipfile
ROOT=Path(__file__).resolve().parents[1]
DEST=ROOT/'build/startup-observer';DEST.mkdir(parents=True,exist_ok=True)
source=DEST/'AHStartupObserver.java'
source.write_text('''package ah.probe;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import java.lang.reflect.*;
import java.nio.file.*;
@Mod("ah_startup_observer")
public class AHStartupObserver {
 private String last=""; private int ready;private boolean warningHandled;
 private boolean nativeRequested;private volatile boolean nativeReady;
 private boolean bardRequested;private volatile boolean bardReady;
 private boolean castingRequested;private volatile boolean castingReady;
 private boolean registryCensusReady;private boolean cookingMigrationReady;private boolean cookingRequested;
 private boolean worldDataRequested;private boolean worldDataReady;
 private boolean addonApiRequested;private volatile boolean addonApiReady;
 private boolean inventoryRequested;private volatile boolean inventoryReady;
 public AHStartupObserver(){
  Thread watch=new Thread(()->{while(true){try{Thread.sleep(1000);sample();}catch(InterruptedException stop){return;}}},"AH-Startup-Screen-Observer");
  watch.setDaemon(true);watch.start();
 }
 private void tick(TickEvent.ClientTickEvent event){
  if(event.phase!=TickEvent.Phase.END)return;
  sample();
 }
 private void sample(){
  try {
   Class<?> type=Class.forName("net.minecraft.client.Minecraft");
   Method get=type.getDeclaredMethod("m_91087_");Object client=get.invoke(null);
   Field screenField=type.getDeclaredField("f_91080_");screenField.setAccessible(true);
   Object screen=screenField.get(client);Object overlay=null;
   for(Field field:type.getDeclaredFields()) if(field.getType().getName().equals("net.minecraft.client.gui.screens.Overlay")){field.setAccessible(true);overlay=field.get(client);break;}
   String name=screen==null?"null":screen.getClass().getName();
   String current=name+" | overlay="+(overlay==null?"null":overlay.getClass().getName());
   if(!current.equals(last)){System.out.println("AH_PROBE_SCREEN "+current);last=current;}
   boolean title=false;
   for(Class<?> parent=screen==null?null:screen.getClass();parent!=null;parent=parent.getSuperclass())if(parent.getName().equals("net.minecraft.client.gui.screens.TitleScreen"))title=true;
   if(Boolean.getBoolean("ah.probe.newWorldData")&&worldDataRequested&&!worldDataReady&&overlay==null
      &&name.equals("net.minecraft.client.gui.screens.worldselection.CreateWorldScreen")){
    worldDataReady=true;
    Files.writeString(Path.of("AH_NEW_WORLD_DATA_CONFIRMED.txt"),"Native CreateWorldScreen reached after default new-world datapack loading. No world creation button pressed; no saved world loaded.");
    System.out.println("AH_PROBE_NEW_WORLD_DATA_CONFIRMED");
   }
   if((title&&overlay==null)||Boolean.getBoolean("ah.probe.castingEarly")||Boolean.getBoolean("ah.probe.inventoryClasses")){
    if(Boolean.getBoolean("ah.probe.inventoryClasses")&&!inventoryReady){
     if(!inventoryRequested){inventoryRequested=true;((java.util.concurrent.Executor)client).execute(()->{
      try{
       String names="com.blueeyespark.schoolequipment.client.BookArchiveScreen,com.blueeyespark.schoolequipment.client.ArchiveSidePanels,com.blueeyespark.schoolequipment.storage.ArchiveMenu,com.blueeyespark.schoolequipment.network.ArchiveRequestPacket";
       for(String className:names.split(","))Class.forName(className,false,type.getClassLoader());
       Class<?> action=Class.forName("com.blueeyespark.schoolequipment.network.ArchiveRequestPacket$Action");
       java.util.Set<String> actions=new java.util.HashSet<>();for(Object value:action.getEnumConstants())actions.add(value.toString());
       if(!actions.contains("QUICK_STACK")||!actions.contains("DEPOSIT_INVENTORY"))throw new IllegalStateException("New inventory actions absent");
       Files.writeString(Path.of("AH_INVENTORY_CLASSES_LOADED.txt"),names+"; transfer_actions_present=true; GUI_and_inventory_gameplay_not_tested=true");
       inventoryReady=true;System.out.println("AH_PROBE_INVENTORY_CLASSES_LOADED");
      }catch(Exception|LinkageError failure){try{Files.writeString(Path.of("AH_INVENTORY_CLASSLOAD_ERROR.txt"),failure.toString());}catch(Exception ignored){}failure.printStackTrace();}
     });}
     return;
    }
    if(Boolean.getBoolean("ah.probe.castingClasses")&&!castingReady){
     if(!castingRequested){castingRequested=true;((java.util.concurrent.Executor)client).execute(()->{
      try{
       String names="io.redspace.ironsspellbooks.api.spells.AbstractSpell,io.redspace.ironsspellbooks.util.TooltipsUtils";
       for(String className:names.split(","))Class.forName(className,false,type.getClassLoader());
       Files.writeString(Path.of("AH_CASTING_CLASSES_LOADED.txt"),names);castingReady=true;
       System.out.println("AH_PROBE_CASTING_CLASSES_LOADED");
      }catch(Exception|LinkageError failure){try{Files.writeString(Path.of("AH_CASTING_CLASSLOAD_ERROR.txt"),failure.toString());}catch(Exception ignored){}
       failure.printStackTrace();System.out.println("AH_PROBE_CASTING_CLASSLOAD_ERROR "+failure);}
     });}
     return;
    }
    if(!title||overlay!=null){ready=0;return;}
    if(Boolean.getBoolean("ah.probe.addonApi")&&!addonApiReady){
     if(!addonApiRequested){addonApiRequested=true;((java.util.concurrent.Executor)client).execute(()->{
      try{
       String[] names={"com.havnnek.advspellarts.entity.RealHellfist","com.havnnek.advspellarts.spells.nature.GroundSlamSpell",
        "org.yunz21.powerofthevoid.spells.orokin.ThermalSunderFireSpell","org.yunz21.powerofthevoid.spells.orokin.ThermalSunderNewSpell",
        "org.yunz21.powerofthevoid.spells.orokin.ThermalSunderSpell","com.gametechbc.iasspellbooks.entity.summons.SummonedChagrinSentry",
        "com.gametechbc.iasspellbooks.entity.summons.SummonedMobSpirit","com.gametechbc.iasspellbooks.entity.summons.SummonedRagno",
        "com.gametechbc.iasspellbooks.entity.summons.SummonedSpiritHand"};
       for(String className:names)Class.forName(className,false,type.getClassLoader());
       Class<?> bridge=Class.forName("com.blueeyespark.schoolequipment.compat.IronAddonApiBridge");
       Class<?> particles=Class.forName("io.redspace.ironsspellbooks.registries.ParticleRegistry");
       Object fire=null;
       for(String key:new String[]{"BLOOD_PARTICLE","FIRE_PARTICLE"}){
        Object actual=bridge.getMethod("particle",String.class).invoke(null,key);
        Object expected=((java.util.function.Supplier<?>)particles.getField(key).get(null)).get();
        if(actual==null||actual!=expected)throw new IllegalStateException("Native particle identity mismatch: "+key);
        if(key.equals("FIRE_PARTICLE"))fire=actual;
       }
       Class<?> vec=Class.forName("net.minecraft.world.phys.Vec3"),particle=Class.forName("net.minecraft.core.particles.ParticleType");
       Object packet=bridge.getMethod("shockwave",vec,float.class,particle).invoke(null,vec.getConstructor(double.class,double.class,double.class).newInstance(0d,0d,0d),2f,fire);
       String packetName=packet.getClass().getName();
       if(!packetName.equals("io.redspace.ironsspellbooks.network.particles.ShockwaveParticlesPacket")&&!packetName.equals("io.redspace.ironsspellbooks.network.spell.ClientboundParticleShockwave"))
        throw new IllegalStateException("Non-native shockwave packet: "+packetName);
       Files.writeString(Path.of("AH_ADDON_API_CONFIRMED.txt"),"original_addon_classes_loaded=9; native_particle_identity=true; native_shockwave="+packetName+"; spell_casts_and_summons_not_tested=true");
       addonApiReady=true;System.out.println("AH_PROBE_ADDON_API_CONFIRMED");
      }catch(Exception|LinkageError failure){try{Files.writeString(Path.of("AH_ADDON_API_ERROR.txt"),failure.toString());}catch(Exception ignored){}failure.printStackTrace();}
     });}
     return;
    }
    if(Boolean.getBoolean("ah.probe.bardRegistries")&&!bardReady){
     if(!bardRequested){bardRequested=true;((java.util.concurrent.Executor)client).execute(()->{
      try{
       Class<?> bridge=Class.forName("com.blueeyespark.schoolequipment.compat.BardFamiliarsRegistryBridge");
       Object resource=bridge.getMethod("soundResource").invoke(null);
       Object power=bridge.getMethod("soundPower").invoke(null);
       Object expectedResource=Class.forName("net.alshanex.familiarslib.registry.FSchoolRegistry").getField("SOUND_RESOURCE").get(null);
       Object expectedPower=Class.forName("net.alshanex.familiarslib.registry.AttributeRegistry").getField("SOUND_SPELL_POWER").get(null);
       if(resource==null||resource!=expectedResource||power==null||power!=expectedPower)
        throw new IllegalStateException("Shared Bard bridge did not return native Familiars registry objects");
       Files.writeString(Path.of("AH_BARD_REGISTRY_BRIDGE_CONFIRMED.txt"),"sound_resource="+resource+System.lineSeparator()+"resource_identity=true"+System.lineSeparator()+"attribute_identity=true");
       bardReady=true;System.out.println("AH_PROBE_BARD_REGISTRY_BRIDGE_CONFIRMED");
      }catch(Exception|LinkageError failure){try{Files.writeString(Path.of("AH_BARD_REGISTRY_BRIDGE_ERROR.txt"),failure.toString());}catch(Exception ignored){}
       failure.printStackTrace();System.out.println("AH_PROBE_BARD_REGISTRY_BRIDGE_ERROR "+failure);}
     });}
     return;
    }
    if(Boolean.getBoolean("ah.probe.fireRenderers")&&!nativeReady){
     if(!nativeRequested){nativeRequested=true;((java.util.concurrent.Executor)client).execute(()->{
      try{
       String names="net.minecraft.client.renderer.ScreenEffectRenderer,net.minecraft.client.renderer.entity.EntityRenderDispatcher";
       for(String className:names.split(","))Class.forName(className,false,type.getClassLoader());
       Files.writeString(Path.of("AH_NATIVE_CLASSES_LOADED.txt"),names);nativeReady=true;
       System.out.println("AH_PROBE_NATIVE_RENDER_CLASSES_LOADED");
      }catch(Exception|LinkageError failure){try{Files.writeString(Path.of("AH_NATIVE_CLASSLOAD_ERROR.txt"),failure.toString());}catch(Exception ignored){}
       failure.printStackTrace();System.out.println("AH_PROBE_NATIVE_CLASSLOAD_ERROR "+failure);}
     });}
     return;
    }
    if(Boolean.getBoolean("ah.probe.cookingMigration")&&!cookingMigrationReady){
     if(!cookingRequested){cookingRequested=true;((java.util.concurrent.Executor)client).execute(()->{
      try{verifyCookingMigration();cookingMigrationReady=true;}
      catch(Exception|LinkageError failure){try{Files.writeString(Path.of("AH_COOKING_MIGRATION_ERROR.txt"),failure.toString());}catch(Exception ignored){}failure.printStackTrace();}
     });}
     return;
    }
    if(Boolean.getBoolean("ah.probe.captureRegistries")&&!registryCensusReady){
     try{captureRegistryCensus();registryCensusReady=true;}
     catch(Exception|LinkageError failure){Files.writeString(Path.of("AH_REGISTRY_CENSUS_ERROR.txt"),failure.toString());throw failure;}
    }
    if(++ready==3){
     Files.writeString(Path.of("AH_TITLE_SCREEN_CONFIRMED.txt"),current);System.out.println("AH_PROBE_TITLE_SCREEN_CONFIRMED");
     if(Boolean.getBoolean("ah.probe.newWorldData")&&!worldDataRequested){
      worldDataRequested=true;Object parentScreen=screen;
      ((java.util.concurrent.Executor)client).execute(()->{try{
       Class<?> create=Class.forName("net.minecraft.client.gui.screens.worldselection.CreateWorldScreen");
       java.util.List<Method> factories=java.util.Arrays.stream(create.getDeclaredMethods()).filter(m->!m.isSynthetic()&&Modifier.isStatic(m.getModifiers())&&m.getReturnType()==void.class&&java.util.Arrays.equals(m.getParameterTypes(),new Class<?>[]{type,screenField.getType()})).toList();
       if(factories.size()!=1)throw new IllegalStateException("Ambiguous native fresh-world screen factory: "+factories);
       Method factory=factories.get(0);factory.setAccessible(true);factory.invoke(null,client,parentScreen);
      }catch(Exception|LinkageError failure){try{Files.writeString(Path.of("AH_NEW_WORLD_DATA_ERROR.txt"),failure.toString());}catch(Exception ignored){}failure.printStackTrace();}});
     }
    }
   }else ready=0;
   if(name.equals("net.minecraftforge.client.gui.LoadingErrorScreen")){
    Field errors=screen.getClass().getDeclaredField("modLoadErrors");errors.setAccessible(true);
    Field warnings=screen.getClass().getDeclaredField("modLoadWarnings");warnings.setAccessible(true);
    java.util.List<?> errorList=(java.util.List<?>)errors.get(screen);java.util.List<?> warningList=(java.util.List<?>)warnings.get(screen);
    String details="errors="+errorList.size()+" warnings="+warningList.size()+"\\n"+errorList+"\\n"+warningList;
    Files.writeString(Path.of("AH_LOADING_SCREEN_DETAILS.txt"),details);
    if(!errorList.isEmpty()){Files.writeString(Path.of("AH_LOADING_ERROR_SCREEN.txt"),details);System.out.println("AH_PROBE_LOADING_ERROR_SCREEN "+details);}
    else if(overlay==null&&!warningHandled){
     warningHandled=true;Files.writeString(Path.of("AH_LOADING_WARNINGS_ONLY.txt"),details);System.out.println("AH_PROBE_LOADING_WARNINGS_ONLY "+details);
     Object warningScreen=screen;
     ((java.util.concurrent.Executor)client).execute(()->{try{
      Method proceed=warningScreen.getClass().getDeclaredMethod("lambda$init$2",Class.forName("net.minecraft.client.gui.components.Button"));
      proceed.setAccessible(true);proceed.invoke(warningScreen,new Object[]{null});
     }catch(Exception ex){System.out.println("AH_PROBE_WARNING_CONTINUE_ERROR "+ex);}});
    }
   }
  } catch(Exception ex){if(!last.equals("observer_error")){System.out.println("AH_PROBE_OBSERVER_ERROR "+ex);last="observer_error";}}
 }
 private void verifyCookingMigration() throws Exception {
  if(net.minecraftforge.registries.ForgeRegistries.ITEMS.containsKey(new net.minecraft.resources.ResourceLocation("galosphere:silver_ingot")))throw new IllegalStateException("Trial does not have migrated Galosphere registry");
  java.util.Map<net.minecraft.resources.ResourceLocation,com.google.gson.JsonElement> inputs=new java.util.LinkedHashMap<>();
  try(var jars=Files.list(Path.of("mods"))){
   Path create=jars.filter(p->p.getFileName().toString().startsWith("create-")&&p.toString().endsWith(".jar")).findFirst().orElseThrow();
   try(var jar=new java.util.jar.JarFile(create.toFile())){
    for(String kind:new String[]{"smelting","blasting"}){
     String id=kind+"/silver_ingot_compat_galosphere";
     try(var stream=jar.getInputStream(jar.getJarEntry("data/create/recipes/"+id+".json"))){inputs.put(new net.minecraft.resources.ResourceLocation("create",id),com.google.gson.JsonParser.parseString(new String(stream.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8)));}
    }
   }
  }
  String before=inputs.toString();
  Class<?> managerType=Class.forName("net.minecraft.world.item.crafting.RecipeManager");Object manager=managerType.getConstructor().newInstance();
  Method apply=managerType.getDeclaredMethod("m_5787_",java.util.Map.class,Class.forName("net.minecraft.server.packs.resources.ResourceManager"),Class.forName("net.minecraft.util.profiling.ProfilerFiller"));
  apply.setAccessible(true);apply.invoke(manager,inputs,null,null);
  java.util.Collection<?> recipes=(java.util.Collection<?>)managerType.getMethod("m_44051_").invoke(manager);
  if(recipes.size()!=2||!before.equals(inputs.toString()))throw new IllegalStateException("Recipes dropped or original input mutated");
  Object access=Class.forName("net.minecraft.core.RegistryAccess").getField("f_243945_").get(null);
  for(Object recipe:recipes){
   Object stack=recipe.getClass().getMethod("m_8043_",Class.forName("net.minecraft.core.RegistryAccess")).invoke(recipe,access);
   Object item=stack.getClass().getMethod("m_41720_").invoke(stack);
   if(!"galosphere:palladium_ingot".equals(((net.minecraftforge.registries.IForgeRegistry)net.minecraftforge.registries.ForgeRegistries.ITEMS).getKey(item).toString()))throw new IllegalStateException("Wrong migrated cooking result");
  }
  Files.writeString(Path.of("AH_COOKING_MIGRATION_CONFIRMED.txt"),"Two original Create cooking resources parsed by the transformed native RecipeManager; palladium outputs verified; resource inputs unchanged.");
  System.out.println("AH_PROBE_COOKING_MIGRATION_CONFIRMED");
 }
 private void captureRegistryCensus() throws Exception {
  java.util.Map<String,Object> census=new java.util.TreeMap<>();
  java.util.Map<String,String> mods=new java.util.TreeMap<>();
  for(var info:net.minecraftforge.fml.ModList.get().getMods())mods.put(info.getModId(),info.getVersion().toString());
  census.put("selected_mod_versions",mods);
  String[][] fields={{"schools","io.redspace.ironsspellbooks.api.registry.SchoolRegistry"},{"spells","io.redspace.ironsspellbooks.api.registry.SpellRegistry"}};
  for(String[] field:fields){
   Object registry=((java.util.function.Supplier<?>)Class.forName(field[1]).getField("REGISTRY").get(null)).get();
   java.util.List<String> keys=new java.util.ArrayList<>();
   for(Object key:((net.minecraftforge.registries.IForgeRegistry<?>)registry).getKeys())keys.add(key.toString());
   java.util.Collections.sort(keys);census.put(field[0],keys);
  }
  java.util.List<String> items=new java.util.ArrayList<>();
  for(Object key:net.minecraftforge.registries.ForgeRegistries.ITEMS.getKeys())items.add(key.toString());
  java.util.Collections.sort(items);census.put("items",items);
  Class<?> bookType=Class.forName("io.redspace.ironsspellbooks.item.SpellBook");
  java.util.List<String> books=new java.util.ArrayList<>();
  for(Object item:net.minecraftforge.registries.ForgeRegistries.ITEMS.getValues())if(bookType.isInstance(item))
   books.add(((net.minecraftforge.registries.IForgeRegistry)net.minecraftforge.registries.ForgeRegistries.ITEMS).getKey(item).toString());
  java.util.Collections.sort(books);census.put("native_spellbook_items",books);
  Class<?> inkType=Class.forName("io.redspace.ironsspellbooks.item.InkItem");
  java.util.Map<String,Object> inks=new java.util.TreeMap<>();
  Method fluidGetter=null;try{fluidGetter=inkType.getMethod("fluid");}catch(NoSuchMethodException historical){}
  for(Object item:net.minecraftforge.registries.ForgeRegistries.ITEMS.getValues())if(inkType.isInstance(item)){
   String key=((net.minecraftforge.registries.IForgeRegistry)net.minecraftforge.registries.ForgeRegistries.ITEMS).getKey(item).toString();
   if(!key.startsWith("aether_chronicles:")&&!key.startsWith("beyond_legendary:"))continue;
   java.util.Map<String,Object> row=new java.util.TreeMap<>();
   Object rarity=inkType.getMethod("getRarity").invoke(item);
   row.put("rarity",rarity instanceof Enum<?> value?value.name():String.valueOf(rarity));
   Object supplier=fluidGetter==null?null:fluidGetter.invoke(item);
   row.put("fluid_api_present",fluidGetter!=null);row.put("fluid_supplier_present",supplier!=null);
   Object fluid=supplier instanceof java.util.function.Supplier<?> value?value.get():null;
   Object fluidKey=fluid==null?null:((net.minecraftforge.registries.IForgeRegistry)net.minecraftforge.registries.ForgeRegistries.FLUIDS).getKey(fluid);
   row.put("registered_fluid",fluidKey==null?null:fluidKey.toString());inks.put(key,row);
  }
  census.put("reviewed_native_ink_items",inks);
  Class<?> spellType=Class.forName("io.redspace.ironsspellbooks.api.spells.AbstractSpell");
  Method listed=Class.forName("com.blueeyespark.schoolequipment.grimoire.GrimoireCatalog").getMethod("listed",spellType,Class.forName("net.minecraft.resources.ResourceLocation"),boolean.class);
  Object spellRegistry=((java.util.function.Supplier<?>)Class.forName("io.redspace.ironsspellbooks.api.registry.SpellRegistry").getField("REGISTRY").get(null)).get();
  java.util.List<String> eligible=new java.util.ArrayList<>();
  java.util.Map<String,Object> excluded=new java.util.TreeMap<>();
  for(Object spell:((net.minecraftforge.registries.IForgeRegistry<?>)spellRegistry).getValues()){
   Object school=spellType.getMethod("getSchoolType").invoke(spell);
   String spellId=spellType.getMethod("getSpellResource").invoke(spell).toString();
   if(school==null){excluded.put(spellId,"Native spell returns no school");continue;}
   Object id=school.getClass().getMethod("getId").invoke(school);
   if(Boolean.TRUE.equals(listed.invoke(null,spell,id,false)))eligible.add(spellId);
   else excluded.put(spellId,Boolean.TRUE.equals(spellType.getMethod("isEnabled").invoke(spell))?"Catalog policy or native school validation excludes entry":"Native spell is disabled");
  }
  java.util.Collections.sort(eligible);census.put("grimoire_catalog_eligible_spells",eligible);
  census.put("catalog_exclusion_reasons",excluded);
  census.put("scope","Actual loaded mod versions and global item/school/spell registries at title screen. No world-specific orb datapack registry or gameplay tested.");
  Files.writeString(Path.of("AH_RUNTIME_REGISTRY_CENSUS.json"),new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(census));
  System.out.println("AH_PROBE_REGISTRY_CENSUS_CAPTURED");
 }
}
''')
install=Path(r'C:/Users/YOUR_USERNAME/curseforge/minecraft/Install/libraries')
probe=max((ROOT/'build/production-client-probes').glob('pack-2-*/java.args'),key=lambda p:p.stat().st_mtime)
cp=next(json.loads(line).split('=',1)[1] for line in probe.read_text().splitlines() if line.startswith('"-DlegacyClassPath='))
javac=Path(r'C:/Users/YOUR_USERNAME/.gradle/jdks/eclipse_adoptium-17-amd64-windows/jdk-17.0.19+10/bin/javac.exe')
args=DEST/'javac.args';args.write_text('\n'.join(json.dumps(v) for v in ['-proc:none','-classpath',cp,'-d',str(DEST/'classes'),str(source)]))
subprocess.run([str(javac),'@'+str(args)],check=True)
with zipfile.ZipFile(DEST/'ah-startup-observer.jar','w',zipfile.ZIP_DEFLATED) as z:
 for p in (DEST/'classes').rglob('*.class'):z.write(p,p.relative_to(DEST/'classes').as_posix())
 z.writestr('META-INF/mods.toml','modLoader="javafml"\nloaderVersion="[47,)"\nlicense="All Rights Reserved"\n[[mods]]\nmodId="ah_startup_observer"\nversion="1.0.0"\ndisplayName="Isolated Startup Observer"\n')
 z.writestr('pack.mcmeta',json.dumps({'pack':{'pack_format':15,'description':'Isolated startup observer; no gameplay resources'}}))
print(DEST/'ah-startup-observer.jar')
