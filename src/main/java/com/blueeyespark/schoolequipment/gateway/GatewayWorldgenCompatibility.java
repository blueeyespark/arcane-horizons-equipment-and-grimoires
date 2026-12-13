package com.blueeyespark.schoolequipment.gateway;

import com.blueeyespark.schoolequipment.compat.BerezkaIronWorldgenCompatibility;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.AbstractPackResources;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.LoggerFactory;

/** Mask only our optional landmarks whose native Iron template pools do not exist. */
@Mod.EventBusSubscriber(modid="school_equipment_complements",bus=Mod.EventBusSubscriber.Bus.MOD)
public final class GatewayWorldgenCompatibility {
    private GatewayWorldgenCompatibility() {}

    @SubscribeEvent
    public static void packs(AddPackFindersEvent event) {
        if(event.getPackType()!=PackType.SERVER_DATA) return;
        List<String> missing=new ArrayList<>();
        if(!BerezkaIronWorldgenCompatibility.bundledPoolExists(new ResourceLocation("irons_spellbooks","citadel/start_pool"))) missing.add("radiant_lands");
        if(!BerezkaIronWorldgenCompatibility.bundledPoolExists(new ResourceLocation("irons_spellbooks","ice_spider_den/start_pool"))) missing.add("frozen_dominion");
        // Keep this built-in pack identity stable across native Iron upgrades.
        // With all pools present its filter is empty.
        byte[] metadata=metadata(missing);
        event.addRepositorySource(consumer -> {
            Pack pack=Pack.readMetaAndCreate("school_equipment_complements:gateway_native_pool_guard",
                    Component.literal("Arcane Horizons native landmark guard"),true,
                    id -> new GuardPack(id,metadata),PackType.SERVER_DATA,Pack.Position.TOP,PackSource.BUILT_IN);
            if(pack!=null) consumer.accept(pack);
        });
        if(!missing.isEmpty()) LoggerFactory.getLogger("Arcane Horizons").info("Gateway: skipping optional landmarks {} because their native Iron pools are absent; all nine realm biomes remain available.",missing);
    }

    private static byte[] metadata(List<String> missing) {
        JsonObject root=new JsonObject();JsonObject pack=new JsonObject();pack.addProperty("pack_format",15);
        pack.addProperty("description","Only omit unavailable native landmark references");root.add("pack",pack);
        JsonArray blocked=new JsonArray();
        for(String biome:missing) {
            JsonObject filter=new JsonObject();filter.addProperty("namespace","school_equipment_complements");
            filter.addProperty("path","worldgen/(structure|structure_set)/forgotten/"+biome+"_landmark\\.json");blocked.add(filter);
        }
        JsonObject filter=new JsonObject();filter.add("block",blocked);root.add("filter",filter);
        return root.toString().getBytes(StandardCharsets.UTF_8);
    }

    private static final class GuardPack extends AbstractPackResources {
        private final byte[] metadata;
        GuardPack(String id,byte[] metadata){super(id,true);this.metadata=metadata;}
        @Override public IoSupplier<InputStream> getRootResource(String... elements) {
            return elements.length==1&&elements[0].equals("pack.mcmeta")?()->new ByteArrayInputStream(metadata):null;
        }
        @Override public IoSupplier<InputStream> getResource(PackType type,ResourceLocation id){return null;}
        @Override public void listResources(PackType type,String namespace,String path,PackResources.ResourceOutput output){}
        @Override public Set<String> getNamespaces(PackType type){return type==PackType.SERVER_DATA?Set.of("school_equipment_complements"):Set.of();}
        @Override public void close(){}
    }
}
