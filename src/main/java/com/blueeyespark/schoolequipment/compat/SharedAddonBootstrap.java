package com.blueeyespark.schoolequipment.compat;

import java.nio.file.Files;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Set;
import net.minecraftforge.fml.loading.FMLLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Discover optional native targets before Mixin prepares addon classes.
 * Does not replace another config/plugin or load optional gameplay classes. */
public final class SharedAddonBootstrap implements IMixinConfigPlugin {
    public static final String CGM = "arcanehorizons.compat.cgm.mineandslash";
    public static final String MONSTERS = "arcanehorizons.compat.legendary.collapsedkingdom";

    @Override public void onLoad(String mixinPackage) { discover(); }

    private static void discover() {
        boolean guns = false, monsters = false;
        var mods = FMLLoader.getLoadingModList();
        if (mods != null) {
            var mineAndSlash = mods.getModFileById("mmorpg");
            if (mineAndSlash != null) {
                var hook = mineAndSlash.getFile().findResource("com/robertx22/mine_and_slash/mixins/SelfDamageNoTiltMixin.class");
                try {
                    guns = Files.isRegularFile(hook) && HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(hook)))
                            .equals("8dd5153832f98ab1b7ffe307c493129808a9062ccecf7c71ab038d2fabdd8bcc");
                } catch (IOException | NoSuchAlgorithmException exception) {
                    System.err.println("[Arcane Horizons] Could not inspect optional Mine and Slash knockback hook: " + exception);
                }
                if (!guns) System.err.println("[Arcane Horizons] Unreviewed Mine and Slash knockback hook; original CGM behavior retained.");
            }
            var file = mods.getModFileById("legendary_monsters");
            if (file != null) {
                String prefix = "net/miauczel/legendary_monsters/entity/AnimatedMonster/Mobs/";
                var archive = file.getFile();
                monsters = Files.isRegularFile(archive.findResource(prefix + "CollapsedKingdom/HauntedGuardEntity.class"))
                        && Files.isRegularFile(archive.findResource(prefix + "CollapsedKingdom/HauntedKnightEntity.class"))
                        && !Files.exists(archive.findResource(prefix + "AbandonedCrypt/HauntedGuardEntity.class"))
                        && !Files.exists(archive.findResource(prefix + "AbandonedCrypt/HauntedKnightEntity.class"));
            }
        }
        boolean eclipseApoli = false, atlasLegacy = false, safeFallModern = false, gaiaCoral = false;
        if (mods != null) {
            var apoli = mods.getModFileById("apoli");
            if (apoli != null) {
                var hook = apoli.getFile().findResource("io/github/apace100/apoli/mixin/LivingEntityRendererMixin.class");
                try {
                    eclipseApoli = Files.isRegularFile(hook) && HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(hook)))
                            .equals("ce8da42477df91d4f8d73c8724007684b111a76da08ee80c7d463adc6acf057a");
                } catch (IOException | NoSuchAlgorithmException exception) {
                    System.err.println("[Arcane Horizons] Could not inspect Apoli renderer: " + exception);
                }
            }
            var iron = mods.getModFileById("irons_spellbooks");
            atlasLegacy = iron != null && !Files.exists(iron.getFile().findResource("io/redspace/ironsspellbooks/item/curios/SimpleAttributeCurio.class"));
            if (iron != null) {
                var starfall = iron.getFile().findResource("io/redspace/ironsspellbooks/spells/ender/StarfallSpell.class");
                try {
                    safeFallModern = Files.isRegularFile(starfall) && HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(starfall)))
                            .equals("d03967a4cc51f23ade040e63f27d746efd5bc8d3fdf4d0e8fbfca5baadf73e97");
                } catch (IOException | NoSuchAlgorithmException exception) {
                    System.err.println("[Arcane Horizons] Could not inspect Starfall API: " + exception);
                }
            }
        }
        if (mods != null) {
            var travel = mods.getModFileById("traveloptics");
            if (travel != null) {
                var coral = travel.getFile().findResource("com/gametechbc/traveloptics/entity/projectiles/coral_bolt/CoralBoltProjectile.class");
                try { gaiaCoral = Files.isRegularFile(coral) && HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(coral)))
                        .equals("a6612601734be5473fdabce8649d9baacb1cd0ad2917640712d978cb84e731a4"); }
                catch (IOException | NoSuchAlgorithmException exception) { System.err.println("[Arcane Horizons] Could not inspect Coral Bolt API: " + exception); }
            }
        }
        boolean questTransport=false;
        if(mods!=null){
            var arch=mods.getModFileById("architectury");var ftb=mods.getModFileById("ftbquests");
            if(arch!=null&&ftb!=null)questTransport=
                matchesHash(arch.getFile().findResource("dev/architectury/networking/NetworkManager.class"),"06f780acac4f0b021d642627f767c3dadc0fd0b9b0baef3cc1c96c8af29b5518")&&
                matchesHash(arch.getFile().findResource("dev/architectury/networking/simple/SimpleNetworkManager.class"),"636922e3ac9b24517e102003d54cf6028e99e5547683d5f4286f685bc2ed6185")&&
                matchesHash(arch.getFile().findResource("dev/architectury/networking/transformers/SplitPacketTransformer.class"),"f120bf657ae0a2dd7f49d30803c4306a4c9147409cd121cfdbce365719cd4458")&&
                matchesHash(ftb.getFile().findResource("dev/ftb/mods/ftbquests/net/FTBQuestsNetHandler.class"),"24e949b6054e4cf1355f79aedf5db5b74e449dedbf4d921fa1db1e001c2f7ff3");
        }
        String questFlag="arcanehorizons.compat.ftb.large_quest_sync";
        System.setProperty(questFlag,Boolean.toString(questTransport));System.setProperty("coremod."+questFlag,questFlag);
        String lyraFlag="arcanehorizons.compat.lyra.compact_component_maps";
        var lyra=mods==null?null:mods.getModFileById("lyra");
        boolean compactLyra=lyra!=null&&matchesHash(lyra.getFile().findResource("first/lyra/compat/component/ItemComponentStorage.class"),"8dfcf2b403d6fb86d446a7eabd30a7d7e57d9da1c76d71c76ef93a78c6879df3");
        System.setProperty(lyraFlag,Boolean.toString(compactLyra));System.setProperty("coremod."+lyraFlag,lyraFlag);
        String runeIndexFlag="arcanehorizons.compat.jei.dormant_stones_runes";
        var jei=mods==null?null:mods.getModFileById("jei");var stones=mods==null?null:mods.getModFileById("stones");
        boolean dormantRunes=jei!=null&&stones!=null&&matchesHash(jei.getFile().findResource("mezz/jei/library/plugins/vanilla/anvil/AnvilRecipeMaker$EnchantmentData.class"),"90dba786b71256e6d5287dd7a601600b115498b14a5fce263cdeb9784f4e23d7")&&matchesHash(stones.getFile().findResource("net/stones/enchantment/RuneEnchantment.class"),"769b5697e3936675f72397d86507136ae8c8164afdb289a6fcdf1e9e14b338ef")&&matchesHash(stones.getFile().findResource("net/stones/enchantment/AmplifyEnchantment.class"),"fac72d658d2870d0525eb8d5f60effd7b21f55727cedfc6036953541b60960d0");
        System.setProperty(runeIndexFlag,Boolean.toString(dormantRunes));System.setProperty("coremod."+runeIndexFlag,runeIndexFlag);
        String grindstoneFlag="arcanehorizons.compat.jei.dormant_grindstone";
        boolean dormantGrindstone=jei!=null&&stones!=null&&matchesHash(jei.getFile().findResource("mezz/jei/library/plugins/vanilla/grindstone/GrindstoneRecipeMaker.class"),"8418236dd2c002f88a2b4e7d803751d314f9d0b023e96266fb6af2989d8ec33f")&&matchesHash(stones.getFile().findResource("net/stones/enchantment/RuneEnchantment.class"),"769b5697e3936675f72397d86507136ae8c8164afdb289a6fcdf1e9e14b338ef");
        System.setProperty(grindstoneFlag,Boolean.toString(dormantGrindstone));System.setProperty("coremod."+grindstoneFlag,grindstoneFlag);
        String snapshotFlag="arcanehorizons.compat.jei.immutable_snapshot_tags";
        boolean sharedSnapshots=jei!=null&&matchesHash(jei.getFile().findResource("mezz/jei/common/ingredients/itemStacks/NormalizedTypedItemStack.class"),"9d0e2b849fa288f82c7a729b64eee0e6d0453925f469455c2283008e5db91291");
        System.setProperty(snapshotFlag,Boolean.toString(sharedSnapshots));System.setProperty("coremod."+snapshotFlag,snapshotFlag);
        String configFlag="arcanehorizons.compat.autoconfig.parallel_registration";
        var cloth=mods==null?null:mods.getModFileById("cloth_config");
        boolean concurrentConfig=cloth!=null&&matchesHash(cloth.getFile().findResource("me/shedaniel/autoconfig/AutoConfig.class"),"47c5111f681aeacb3ca72b4eef38c04c9102d872db3cdcbe324303c92fee17d1");
        System.setProperty(configFlag,Boolean.toString(concurrentConfig));System.setProperty("coremod."+configFlag,configFlag);
        String coralFlag = "arcanehorizons.compat.gaia.coral72";
        System.setProperty(coralFlag, Boolean.toString(gaiaCoral));
        System.setProperty("coremod." + coralFlag, coralFlag);
        String esotericFlag = "arcanehorizons.compat.esoteric.restrictions";
        System.setProperty(esotericFlag, Boolean.toString(mods != null && mods.getModFileById("irons_restrictions") != null));
        System.setProperty("coremod." + esotericFlag, esotericFlag);
        String eclipseFlag = "arcanehorizons.compat.eclipse.apoli";
        String safeFallFlag = "arcanehorizons.compat.safefall.starfall3164";
        System.setProperty(safeFallFlag, Boolean.toString(safeFallModern));
        System.setProperty("coremod." + safeFallFlag, safeFallFlag);
        String atlasFlag = "arcanehorizons.compat.atlas.legacycurio";
        System.setProperty(eclipseFlag, Boolean.toString(eclipseApoli));
        System.setProperty(atlasFlag, Boolean.toString(atlasLegacy));
        System.setProperty("coremod." + eclipseFlag, eclipseFlag);
        System.setProperty("coremod." + atlasFlag, atlasFlag);
        // Forge coremods 5.0.1 treats the alias VALUE as another property name.
        // 5.2.4 also accepts that indirection. Never set the global TRUE property.
        System.setProperty(CGM, Boolean.toString(guns));
        System.setProperty(MONSTERS, Boolean.toString(monsters));
        System.setProperty("coremod." + CGM, CGM);
        System.setProperty("coremod." + MONSTERS, MONSTERS);
    }

    private static boolean matchesHash(java.nio.file.Path path,String expected){
        try{return Files.isRegularFile(path)&&HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(path))).equals(expected);}
        catch(IOException|NoSuchAlgorithmException exception){System.err.println("[Arcane Horizons] Could not inspect optional quest transport API: "+exception);return false;}
    }

    @Override public String getRefMapperConfig() { return null; }
    @Override public boolean shouldApplyMixin(String target, String mixin) { return true; }
    @Override public void acceptTargets(Set<String> own, Set<String> others) { }
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) { }
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) { }
}
