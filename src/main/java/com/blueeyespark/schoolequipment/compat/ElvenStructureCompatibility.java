package com.blueeyespark.schoolequipment.compat;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.AbstractPackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.LoggerFactory;

/** Supply the required 1.20.1 structure setting without altering upstream archives. */
@Mod.EventBusSubscriber(modid="school_equipment_complements",bus=Mod.EventBusSubscriber.Bus.MOD)
public final class ElvenStructureCompatibility {
    private ElvenStructureCompatibility() {}
    @SubscribeEvent public static void packs(AddPackFindersEvent event) {
        if(event.getPackType()!=PackType.SERVER_DATA || !ModList.get().isLoaded("elven_realms_arcana")) return;
        Map<ResourceLocation,byte[]> repairs=new LinkedHashMap<>();
        var file=ModList.get().getModFileById("elven_realms_arcana").getFile();
        for(String name:new String[]{"dark_elf_citadel","high_elf_palace","wood_elf_village"}) {
            var id=new ResourceLocation("elven_realms_arcana","worldgen/structure/"+name+".json");
            try {
                var path=file.findResource("data",id.getNamespace(),id.getPath());
                if(!Files.isRegularFile(path))continue;
                JsonObject original=JsonParser.parseString(Files.readString(path)).getAsJsonObject();
                if(!original.has("type") || !"minecraft:jigsaw".equals(original.get("type").getAsString()) || original.has("spawn_overrides"))continue;
                original.add("spawn_overrides",new JsonObject());
                repairs.put(id,original.toString().getBytes(StandardCharsets.UTF_8));
            } catch(Exception e) {LoggerFactory.getLogger("Arcane Horizons").warn("Elven structure compatibility could not inspect {}",id,e);}
        }
        if(repairs.isEmpty())return;
        Map<ResourceLocation,byte[]> resources=Map.copyOf(repairs);
        event.addRepositorySource(consumer->{
            Pack pack=Pack.readMetaAndCreate("school_equipment_complements:elven_structure_settings",Component.literal("Arcane Horizons Elven structure compatibility"),true,id->new RepairPack(id,resources),PackType.SERVER_DATA,Pack.Position.TOP,PackSource.BUILT_IN);
            if(pack!=null)consumer.accept(pack);
        });
        LoggerFactory.getLogger("Arcane Horizons").info("AH_ELVEN_STRUCTURE_SETTINGS {} native structures retain all fields with empty spawn overrides",repairs.size());
    }
    private static final class RepairPack extends AbstractPackResources {
        private final Map<ResourceLocation,byte[]> resources;
        private static final byte[] METADATA="{\"pack\":{\"pack_format\":15,\"description\":\"Required Minecraft 1.20.1 Elven structure settings\"}}".getBytes(StandardCharsets.UTF_8);
        RepairPack(String id,Map<ResourceLocation,byte[]> resources){super(id,true);this.resources=resources;}
        @Override public IoSupplier<InputStream> getRootResource(String... elements){return elements.length==1&&"pack.mcmeta".equals(elements[0])?()->new ByteArrayInputStream(METADATA):null;}
        @Override public IoSupplier<InputStream> getResource(PackType type,ResourceLocation id){byte[] data=type==PackType.SERVER_DATA?resources.get(id):null;return data==null?null:()->new ByteArrayInputStream(data);}
        @Override public void listResources(PackType type,String namespace,String path,ResourceOutput output){if(type==PackType.SERVER_DATA)resources.forEach((id,data)->{if(id.getNamespace().equals(namespace)&&id.getPath().startsWith(path+"/"))output.accept(id,()->new ByteArrayInputStream(data));});}
        @Override public Set<String> getNamespaces(PackType type){return type==PackType.SERVER_DATA?Set.of("elven_realms_arcana"):Set.of();}
        @Override public void close(){}
    }
}
