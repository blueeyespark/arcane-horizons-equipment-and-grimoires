package com.blueeyespark.schoolequipment.gateway;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.*;

/** Client-only stencil sampling. Read the installed provider's glyph pixels,
 * never render its complete tablet, and never redistribute addon textures.
 * Review coordinates are normalized to a 16x16 square; animated strips use
 * the first frame. Resource-pack reloads invalidate this small cache. */
final class NativeRuneGlyphs {
    private enum Mode { BRIGHT, TECH, TEAL, DARK, ALPHA }
    private record Profile(ResourceLocation texture,int x0,int y0,int x1,int y1,Mode mode,int threshold,int tint) {}
    private record Pixel(int x,int y,int r,int g,int b) {}
    record Glyph(List<Pixel> pixels,int minX,int minY,int maxX,int maxY) {
        private static final Glyph EMPTY=new Glyph(List.of(),0,0,0,0);
        boolean empty(){return pixels.isEmpty();}
    }
    private static Map.Entry<ResourceLocation,Profile> entry(String id,String texture,int x0,int y0,int x1,int y1,Mode mode,int threshold,int tint) {
        var res=new ResourceLocation(texture);
        return Map.entry(new ResourceLocation(id),new Profile(new ResourceLocation(res.getNamespace(),"textures/"+res.getPath()+".png"),x0,y0,x1,y1,mode,threshold,tint));
    }
    private static final Map<ResourceLocation,Profile> PROFILES=Map.ofEntries(
        entry("aether_chronicles:aether_rune","aether_chronicles:item/aether_rune",3,3,13,13,Mode.BRIGHT,155,0),
        entry("ashen_grimoire:occult_rune","ashen_grimoire:item/occult_rune",3,5,13,11,Mode.BRIGHT,175,0),
        entry("bigeater_magic:glutton_rune","bigeater_magic:item/glutton_rune",3,4,13,14,Mode.BRIGHT,170,0),
        entry("cataclysm_spellbooks:abyssal_rune","cataclysm_spellbooks:item/abyssal_rune",4,4,13,12,Mode.BRIGHT,180,0),
        entry("cataclysm_spellbooks:technomancy_rune","cataclysm_spellbooks:item/technomancy_rune",5,4,11,11,Mode.TECH,0,0),
        entry("cursed_school:cursed_rune","cursed_school:item/cursed_rune",4,2,12,14,Mode.BRIGHT,85,0),
        entry("cursespells:curse_rune","cursespells:item/curse_rune",3,4,13,14,Mode.BRIGHT,170,0),
        entry("echo_spellbooks:echo_rune","echo_spellbooks:item/echo_rune",3,3,13,13,Mode.BRIGHT,155,0),
        entry("esoteric_spell:esoteric_rune","esoteric_spell:item/esoteric_rune",3,5,13,13,Mode.BRIGHT,175,0),
        entry("alshanex_familiars:sound_rune","alshanex_familiars:item/sound_rune",3,4,13,14,Mode.BRIGHT,170,0),
        entry("gtbcs_geomancy_plus:geo_rune","gtbcs_geomancy_plus:item/geo_rune",3,6,13,13,Mode.BRIGHT,170,0),
        entry("hydromancy:hydro_rune","hydromancy:item/hydro_rune",3,3,13,13,Mode.BRIGHT,175,0),
        entry("irons_chronomancy:time_rune","irons_chronomancy:item/time_rune",5,4,11,11,Mode.TEAL,95,0),
        entry("iss_elden_ring:glintstone_rune","iss_elden_ring:item/glintstone_rune",3,4,13,14,Mode.BRIGHT,170,0),
        entry("iss_magicfromtheeast:spirit_rune","iss_magicfromtheeast:item/spirit_rune",3,4,13,14,Mode.BRIGHT,170,0),
        entry("iss_magicfromtheeast:symmetry_rune","iss_magicfromtheeast:item/symmetry_rune",3,4,13,14,Mode.BRIGHT,170,0),
        entry("order_quarter_spell:order_quarter_rune","order_quarter_spell:item/order_quarter_rune",3,4,13,14,Mode.BRIGHT,170,0),
        entry("somakespells:aqua_rune","somakespells:item/aqua_rune",3,4,13,14,Mode.BRIGHT,170,0),
        entry("tickinghours:bloombinding_rune","tickinghours:item/bloombinding_rune",3,4,13,14,Mode.BRIGHT,160,0),
        entry("tickinghours:chronomancy_rune","tickinghours:item/chronomancy_rune",3,4,13,14,Mode.BRIGHT,160,0),
        entry("tickinghours:oneiromancy_rune","tickinghours:item/oneiromancy_rune",3,4,13,14,Mode.BRIGHT,170,0),
        entry("tickinghours:resonancy_rune","tickinghours:item/resonancy_rune",3,4,13,14,Mode.BRIGHT,170,0),
        entry("tickinghours:unraveling_rune","tickinghours:item/unraveling_rune",3,4,13,14,Mode.BRIGHT,165,0),
        entry("traveloptics:aqua_rune","traveloptics:item/aqua_rune",3,4,13,14,Mode.BRIGHT,170,0),
        entry("wind_spellbooks:wind_rune","wind_spellbooks:item/wind_rune",3,4,13,14,Mode.BRIGHT,170,0),
        entry("hazennstuff:eldritch_rune","hazennstuff:item/materials/eldritch_rune",5,5,12,12,Mode.DARK,30,6936031),
        entry("somakespells:eldritch_rune","somakespells:item/eldritch_rune",4,5,12,13,Mode.DARK,35,6936031),
        entry("somakespells:soul_fire_rune","somakespells:item/soul_fire_rune",3,4,13,14,Mode.BRIGHT,170,0),
        entry("somakespells:infernal_fire_rune","somakespells:item/infernal_fire_rune",3,4,13,14,Mode.BRIGHT,170,0),
        entry("spirit_mediumship_spell:spirit_mediumship_rune","spirit_mediumship_spell:item/spirit_mediumship_rune",3,4,13,14,Mode.BRIGHT,170,0),
        entry("dacxirons:wither_rune","dacxirons:item/wither_rune",3,4,13,14,Mode.BRIGHT,170,0),
        entry("origin_and_finality:finality_rune","origin_and_finality:item/finality_rune_glyph",0,0,16,16,Mode.ALPHA,0,0)
    );
    private static final ResourceLocation PURE=new ResourceLocation("pure_spellbook_and_things","pure_rune");
    private static final ResourceLocation WHITE=new ResourceLocation("school_equipment_complements","textures/misc/rune_pixel.png");
    private static final ResourceLocation BLANK=new ResourceLocation("irons_spellbooks","textures/item/blank_rune.png");
    private static final Map<ResourceLocation,Glyph> CACHE=new HashMap<>();
    static void clear(){CACHE.clear();}
    static Glyph glyph(ItemStack stack) {
        var id=ForgeRegistries.ITEMS.getKey(stack.getItem());
        if(id==null||stack.isEmpty()||PURE.equals(id))return Glyph.EMPTY;
        return CACHE.computeIfAbsent(id,key->sample(stack,key));
    }
    private static NativeImage read(ResourceLocation texture) throws java.io.IOException {
        var resource=Minecraft.getInstance().getResourceManager().getResource(texture);
        if(resource.isEmpty())return null;
        try(var stream=resource.get().open()){return NativeImage.read(stream);}
    }
    private static ResourceLocation modelTexture(ItemStack stack) {
        var sprite=Minecraft.getInstance().getItemRenderer().getModel(stack,null,null,0).getParticleIcon().contents().name();
        return new ResourceLocation(sprite.getNamespace(),"textures/"+sprite.getPath()+".png");
    }
    private static boolean valid(NativeImage im){
        return im!=null && im.getWidth()>=16 && im.getWidth()<=128 && im.getHeight()>=im.getWidth()
                && im.getHeight()<=4096 && im.getHeight()%im.getWidth()==0;
    }
    private static int at(NativeImage im,int x,int y) {
        int w=im.getWidth();
        return im.getPixelRGBA(Math.min(w-1,(2*x+1)*w/32),Math.min(w-1,(2*y+1)*w/32));
    }
    /** Unknown opt-in runes may use the standard Iron tablet. Verify the
     * unchanged upper frame against Iron's blank before extracting a central
     * high-contrast glyph. An unknown carrier is deliberately left blank. */
    private static boolean standardFrame(NativeImage im) throws java.io.IOException {
        try(var blank=read(BLANK)){
            if(!valid(blank))return false;
            int count=0,matched=0;
            for(int y=1;y<=3;y++)for(int x=3;x<=12;x++){
                int b=at(blank,x,y),a=at(im,x,y);
                if((b>>>24)<200)continue;
                count++;
                if((a>>>24)>=200 && Math.abs((a&255)-(b&255))<=12
                    && Math.abs((a>>>8&255)-(b>>>8&255))<=12
                    && Math.abs((a>>>16&255)-(b>>>16&255))<=12)matched++;
            }
            return count>=12 && matched*100>=count*85;
        }
    }
    private static Glyph sample(ItemStack stack,ResourceLocation id) {
        Profile p=PROFILES.get(id);
        boolean fallback=p==null;
        try {
            if(fallback)p=new Profile(modelTexture(stack),3,4,13,13,Mode.BRIGHT,180,0);
            try(var im=read(p.texture())){
                if(!valid(im)||(fallback&&!standardFrame(im)))return Glyph.EMPTY;
                int w=im.getWidth(),grid=Math.min(64,w);
                int x0=p.x0()*grid/16,y0=p.y0()*grid/16,x1=p.x1()*grid/16,y1=p.y1()*grid/16;
                var pixels=new ArrayList<Pixel>();
                int minX=grid,minY=grid,maxX=-1,maxY=-1;
                for(int y=y0;y<y1;y++)for(int x=x0;x<x1;x++){
                    int rgba=im.getPixelRGBA((2*x+1)*w/(2*grid),(2*y+1)*w/(2*grid));
                    int r=rgba&255,g=rgba>>>8&255,b=rgba>>>16&255,a=rgba>>>24;
                    if(a<100 || !accept(p,r,g,b))continue;
                    if(p.tint()!=0){r=p.tint()>>>16&255;g=p.tint()>>>8&255;b=p.tint()&255;}
                    // Keep dark glyph layers legible on the stone, without changing their shape.
                    if(p.mode()==Mode.ALPHA){r=96+r*159/255;g=96+g*159/255;b=96+b*159/255;}
                    pixels.add(new Pixel(x,y,r,g,b));
                    minX=Math.min(minX,x);minY=Math.min(minY,y);maxX=Math.max(maxX,x);maxY=Math.max(maxY,y);
                }
                if(pixels.size()<3 || (fallback&&pixels.size()*100>(x1-x0)*(y1-y0)*65))return Glyph.EMPTY;
                return new Glyph(List.copyOf(pixels),minX,minY,maxX,maxY);
            }
        }catch(java.io.IOException|RuntimeException missing){return Glyph.EMPTY;}
    }
    private static boolean accept(Profile p,int r,int g,int b){
        int peak=Math.max(r,Math.max(g,b));
        return switch(p.mode()){
            case BRIGHT -> peak>=p.threshold();
            case TECH -> r>=220&&g>=95&&b<100;
            case TEAL -> g>=p.threshold()&&b>=p.threshold()&&g-r>=25;
            case DARK -> peak<=p.threshold();
            case ALPHA -> true;
        };
    }
    static void draw(Glyph glyph,PoseStack pose,MultiBufferSource buffers,int light,float span) {
        if(glyph.empty())return;
        float unit=span/Math.max(glyph.maxX()-glyph.minX()+1,glyph.maxY()-glyph.minY()+1);
        float cx=(glyph.minX()+glyph.maxX()+1)*.5F,cy=(glyph.minY()+glyph.maxY()+1)*.5F;
        var out=buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        var transform=pose.last();
        for(Pixel p:glyph.pixels()){
            float x=(p.x()-cx)*unit,y=(cy-p.y()-1)*unit;
            vertex(out,transform,p,x,y,0,1,light);
            vertex(out,transform,p,x+unit,y,1,1,light);
            vertex(out,transform,p,x+unit,y+unit,1,0,light);
            vertex(out,transform,p,x,y+unit,0,0,light);
        }
    }
    private static void vertex(VertexConsumer out,PoseStack.Pose pose,Pixel pixel,float x,float y,float u,float v,int light){
        out.vertex(pose.pose(),x,y,0).color(pixel.r(),pixel.g(),pixel.b(),255)
            .uv(u,v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(),0,0,1).endVertex();
    }
    private NativeRuneGlyphs(){}
}
