package com.blueeyespark.schoolequipment.compat;

import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;

/** Preserve native Iron worldgen when an extension targets structures absent from older Iron. */
public final class BerezkaIronWorldgenCompatibility {
    private static final Set<String> WARNED=ConcurrentHashMap.newKeySet();
    private BerezkaIronWorldgenCompatibility(){}

    /** Exact implementations of the newer Forge factories, including native validation. */
    public static ResourceLocation resourceLocation(String namespace,String path){return new ResourceLocation(namespace,path);}
    public static ResourceLocation parseResourceLocation(String location){return new ResourceLocation(location);}

    public static boolean bundledPoolExists(ResourceLocation pool){
        var iron=ModList.get().getModFileById("irons_spellbooks");
        // An unknown provider environment retains its original failure behavior.
        if(iron==null)return true;
        return Files.isRegularFile(iron.getFile().findResource("data",pool.getNamespace(),"worldgen","template_pool",pool.getPath()+".json"));
    }

    /** Unknown filenames, schemas and custom pool targets always retain the provider's behavior. */
    public static boolean shouldRegister(String namespace,String directory,String filename,String data,Predicate<ResourceLocation> available){
        if(!"irons_spellbooks".equals(namespace))return true;
        String structure=switch(filename){case "citadel.json"->"citadel";case "ice_spider_den.json"->"ice_spider_den";default->null;};
        if(structure==null)return true;
        String path=directory.endsWith("/")?directory.substring(0,directory.length()-1):directory;
        var pool=new ResourceLocation("irons_spellbooks",structure+"/start_pool");
        try{
            var json=JsonParser.parseString(data).getAsJsonObject();
            if("worldgen/structure".equals(path)){
                if(!json.has("type")||!"berezka_api:berezka_structures_extra".equals(json.get("type").getAsString())
                    ||!json.has("start_pool")||!pool.toString().equals(json.get("start_pool").getAsString()))return true;
            }else if("worldgen/structure_set".equals(path)){
                var structures=json.getAsJsonArray("structures");
                if(structures==null||structures.size()!=1||!structures.get(0).getAsJsonObject().has("structure")
                    ||!("irons_spellbooks:"+structure).equals(structures.get(0).getAsJsonObject().get("structure").getAsString())
                    ||!json.has("placement")||!json.getAsJsonObject("placement").has("type")
                    ||!"berezka_api:berezkas_structure_placement".equals(json.getAsJsonObject("placement").get("type").getAsString()))return true;
            }else return true;
        }catch(RuntimeException malformed){return true;} // Do not hide native parsing errors.
        return available.test(pool);
    }

    public static void register(String namespace,String directory,String filename,String data){
        if(!shouldRegister(namespace,directory,filename,data,BerezkaIronWorldgenCompatibility::bundledPoolExists)){
            if(WARNED.add(filename))LogUtils.getLogger().warn("Berezka Iron worldgen: {} needs a structure pool not bundled by this Iron version; native worldgen retained. Integration needed for this newer structure.",filename);
            return;
        }
        try{NativeApi.REGISTER.invoke(null,namespace,directory,filename,data);}
        catch(InvocationTargetException failure){
            Throwable cause=failure.getCause();
            if(cause instanceof RuntimeException runtime)throw runtime;
            if(cause instanceof Error error)throw error;
            throw new IllegalStateException("Native Berezka resource registration failed",cause);
        }catch(ReflectiveOperationException failure){throw new IllegalStateException("Native Berezka API unavailable",failure);}
    }
    private static final class NativeApi {
        private static final Method REGISTER=resolve();
        private static Method resolve(){
            try{return Class.forName("org.berezka.berezka_api.API").getMethod("registerResourcePackData",String.class,String.class,String.class,String.class);}
            catch(ReflectiveOperationException failure){throw new IllegalStateException("Reviewed Berezka resource API changed",failure);}
        }
    }
}
