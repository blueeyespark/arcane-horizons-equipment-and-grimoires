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

    @Override public String getRefMapperConfig() { return null; }
    @Override public boolean shouldApplyMixin(String target, String mixin) { return true; }
    @Override public void acceptTargets(Set<String> own, Set<String> others) { }
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) { }
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) { }
}
