package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.compat.BerezkaIronWorldgenCompatibility;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;

public final class NativeBerezkaWorldgenChecks {
    private NativeBerezkaWorldgenChecks(){}
    public static void nativeResourceLocationSemantics(GameTestHelper h){
        for(String value:List.of("minecraft:stone","custom:path/to/resource","unqualified","custom:","Bad:invalid","custom:Bad Path")){
            ResourceLocation expected=null,actual=null;Class<?> nativeError=null,bridgeError=null;
            try{expected=new ResourceLocation(value);}catch(RuntimeException failure){nativeError=failure.getClass();}
            try{actual=BerezkaIronWorldgenCompatibility.parseResourceLocation(value);}catch(RuntimeException failure){bridgeError=failure.getClass();}
            h.assertTrue(java.util.Objects.equals(expected,actual)&&nativeError==bridgeError,"Native parse validation changed: "+value);
        }
        for(String namespace:List.of("minecraft","custom","Bad",""))for(String path:List.of("stone","path/to/item","Bad Path","")){
            ResourceLocation expected=null,actual=null;Class<?> nativeError=null,bridgeError=null;
            try{expected=new ResourceLocation(namespace,path);}catch(RuntimeException failure){nativeError=failure.getClass();}
            try{actual=BerezkaIronWorldgenCompatibility.resourceLocation(namespace,path);}catch(RuntimeException failure){bridgeError=failure.getClass();}
            h.assertTrue(java.util.Objects.equals(expected,actual)&&nativeError==bridgeError,"Native namespace/path validation changed");
        }
        h.succeed();
    }
    public static void actualNativePools(GameTestHelper h){
        String version=ModList.get().getModContainerById("irons_spellbooks").orElseThrow().getModInfo().getVersion().toString();
        boolean modern=!version.contains("-3.4.");
        for(String id:List.of("citadel/start_pool","ice_spider_den/start_pool"))
            h.assertTrue(BerezkaIronWorldgenCompatibility.bundledPoolExists(new ResourceLocation("irons_spellbooks",id))==modern,"Unexpected actual native pool availability: "+id+" in "+version);
        for(String id:List.of("battleground/start_pool","catacombs/catacombs_start_pool","evoker_fort/start_pool"))
            h.assertTrue(BerezkaIronWorldgenCompatibility.bundledPoolExists(new ResourceLocation("irons_spellbooks",id)),"Existing native worldgen pool lost: "+id);
        h.succeed();
    }
    public static void reviewedBoundary(GameTestHelper h){
        for(String name:List.of("citadel","ice_spider_den")){
            String definition="{\"type\":\"berezka_api:berezka_structures_extra\",\"start_pool\":\"irons_spellbooks:"+name+"/start_pool\",\"biomes\":\"#custom:biomes\",\"size\":7}";
            String set="{\"structures\":[{\"structure\":\"irons_spellbooks:"+name+"\",\"weight\":1}],\"placement\":{\"type\":\"berezka_api:berezkas_structure_placement\",\"spacing\":100,\"salt\":27}}";
            h.assertTrue(!allow("irons_spellbooks","worldgen/structure",name+".json",definition,p->false),"Missing native pool left a dangling structure");
            h.assertTrue(!allow("irons_spellbooks","worldgen/structure_set",name+".json",set,p->false),"Missing native structure left a dangling set");
            h.assertTrue(allow("irons_spellbooks","worldgen/structure",name+".json",definition,p->true),"Supported native structure suppressed");
            h.assertTrue(allow("irons_spellbooks","worldgen/structure_set",name+".json",set,p->true),"Supported placement suppressed");
            h.assertTrue(allow("custom","worldgen/structure",name+".json",definition,p->false),"Foreign namespace changed");
            h.assertTrue(allow("irons_spellbooks","worldgen/structure",name+".json",definition.replace("irons_spellbooks:"+name+"/start_pool","custom:authored_pool"),p->false),"Custom authored pool changed");
            h.assertTrue(allow("irons_spellbooks","worldgen/structure",name+".json","{broken",p->false),"Malformed provider JSON was hidden");
            h.assertTrue(allow("irons_spellbooks","worldgen/template_pool",name+".json",definition,p->false),"Unreviewed pool registration changed");
        }
        for(String filename:List.of("ancient_battleground.json","catacombs.json","evoker_fort.json","impaled_icebreaker.json","mangrove_hut.json","mountain_tower.json","pyromancer_tower.json"))
            h.assertTrue(allow("irons_spellbooks","worldgen/structure",filename,"{}",p->{throw new AssertionError("Unrelated generator inspected");}),"Unrelated generator suppressed");
        h.succeed();
    }
    private static boolean allow(String namespace,String directory,String file,String data,Predicate<ResourceLocation> available){return BerezkaIronWorldgenCompatibility.shouldRegister(namespace,directory,file,data,available);}
}
