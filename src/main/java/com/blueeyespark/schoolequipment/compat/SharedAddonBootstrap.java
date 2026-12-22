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
        {
            var ysm = mods == null ? null : mods.getModFileById("yes_steve_model");
            String flag = "arcanehorizons.compat.ysm.native_player";
            boolean reviewed = ysm != null && mods.getModFileById("epicfight") != null
                && !"false".equals(System.getProperty(flag));
            String[][] inputs = {
                {"OoOoOOoOOoOo0OooOOoO00Oo", "108ba1ef2dd1140875884bceb47c8dc6c2852a2120156bc0402e7d064bd334b8"},
                {"O000O0O00ooo000O0oOOoo00", "9210015ce45d2139b022c16fb3592e99f50da54b526e41d11e6d1bde751e499f"},
                {"O0oOOo00o0oooOo0OoO0OOo0", "5bc4054b0781b2e61ef478e81b0e8119d95bc31552a181c2d49f037d575aa8f3"},
                {"ooOOOoOO000oo0o00o00o000", "350610bb60288a39f84900a325422946ae5c9727680cd70956930f939d6dd6fb"},
                {"o0ooooOo0o000OOo0oO00OoO", "f943559c42a92db296abe3fd51b1349361f72217e348958907ba05d8ffa5c8a7"}
            };
            if (reviewed) for (String[] input : inputs) reviewed &= matchesHash(
                ysm.getFile().findResource("com/elfmcys/yesstevemodel/" + input[0] + ".class"), input[1]);
            System.setProperty(flag, Boolean.toString(reviewed));
            System.setProperty("coremod." + flag, flag);
        }
        {
            var tempo = mods == null ? null : mods.getModFileById("temponottime");
            String flag = "arcanehorizons.compat.tempo.removed_mana_read";
            boolean reviewed = tempo != null && !"false".equals(System.getProperty(flag))
                && matchesHash(tempo.getFile().findResource("com/cappleapple/temponottime/mixin/MagicDataMixin.class"),
                    "91a5014547f9fcc984e26497f01881477d853a5a5ff417433355325482dd8c10");
            System.setProperty(flag, Boolean.toString(reviewed));
            System.setProperty("coremod." + flag, flag);
        }
        {
            var tempo = mods == null ? null : mods.getModFileById("temponottime");
            String flag = "arcanehorizons.compat.tempo.removed_player_tick";
            boolean reviewed = tempo != null && !"false".equals(System.getProperty(flag))
                && matchesHash(tempo.getFile().findResource("com/cappleapple/temponottime/casting/CooldownManager.class"),
                    "58aef6d600e0e140f8ff0d24dbad696b00b2f2ac0c22baaa871c56f071f945c2");
            System.setProperty(flag, Boolean.toString(reviewed));
            System.setProperty("coremod." + flag, flag);
        }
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
        {
            var provider = mods == null ? null : mods.getModFileById("epicfight");
            String flag = "arcanehorizons.compat.keypoll.yesman.epicfight.api.client.input.InputManager";
            boolean reviewed = provider != null && !"false".equals(System.getProperty(flag))
                && matchesHash(provider.getFile().findResource("yesman/epicfight/api/client/input/InputManager.class"), "fab005b424c5325254993f10da3969e3c311dc6d69f8f917035215a468eb7d87");
            System.setProperty(flag, Boolean.toString(reviewed));
            System.setProperty("coremod." + flag, flag);
        }
        {
            var provider = mods == null ? null : mods.getModFileById("epicfight");
            String flag = "arcanehorizons.compat.keypoll.yesman.epicfight.client.events.engine.ControlEngine";
            boolean reviewed = provider != null && !"false".equals(System.getProperty(flag))
                && matchesHash(provider.getFile().findResource("yesman/epicfight/client/events/engine/ControlEngine.class"), "34a048017d65efcfbe063625815f592fafb4f2edbb82503eb0910a330779fc8a");
            System.setProperty(flag, Boolean.toString(reviewed));
            System.setProperty("coremod." + flag, flag);
        }
        {
            var provider = mods == null ? null : mods.getModFileById("efn");
            String flag = "arcanehorizons.compat.keypoll.com.hm.efn.comboevents.condition.input.EFNAngelKeyCondition";
            boolean reviewed = provider != null && !"false".equals(System.getProperty(flag))
                && matchesHash(provider.getFile().findResource("com/hm/efn/comboevents/condition/input/EFNAngelKeyCondition.class"), "67de14595d1aeee79e52e4a4e69ce0edfe001955da406ae0e05e3b86d5d1c2f1");
            System.setProperty(flag, Boolean.toString(reviewed));
            System.setProperty("coremod." + flag, flag);
        }
        {
            var provider = mods == null ? null : mods.getModFileById("efn");
            String flag = "arcanehorizons.compat.keypoll.com.hm.efn.comboevents.condition.input.EFNDemonKeyCondition";
            boolean reviewed = provider != null && !"false".equals(System.getProperty(flag))
                && matchesHash(provider.getFile().findResource("com/hm/efn/comboevents/condition/input/EFNDemonKeyCondition.class"), "80fe42c0a232d936fb3635a671a317bd0e692c5798b5263d9b325fd05297b937");
            System.setProperty(flag, Boolean.toString(reviewed));
            System.setProperty("coremod." + flag, flag);
        }
        {
            var provider = mods == null ? null : mods.getModFileById("efn");
            String flag = "arcanehorizons.compat.keypoll.com.hm.efn.comboevents.condition.input.EFNDownKeyCondition";
            boolean reviewed = provider != null && !"false".equals(System.getProperty(flag))
                && matchesHash(provider.getFile().findResource("com/hm/efn/comboevents/condition/input/EFNDownKeyCondition.class"), "2bcf6819c348a1182e7a2f50a79dfa5e73797a77c50d9dc130498b2bd806bc2e");
            System.setProperty(flag, Boolean.toString(reviewed));
            System.setProperty("coremod." + flag, flag);
        }
        {
            var provider = mods == null ? null : mods.getModFileById("efn");
            String flag = "arcanehorizons.compat.keypoll.com.hm.efn.comboevents.condition.input.EFNGuardKeyCondition";
            boolean reviewed = provider != null && !"false".equals(System.getProperty(flag))
                && matchesHash(provider.getFile().findResource("com/hm/efn/comboevents/condition/input/EFNGuardKeyCondition.class"), "0d02c2b9b0c7de5e11f56123bb13b7062c446045340876055ef95bf6438e4dab");
            System.setProperty(flag, Boolean.toString(reviewed));
            System.setProperty("coremod." + flag, flag);
        }
        {
            var provider = mods == null ? null : mods.getModFileById("efn");
            String flag = "arcanehorizons.compat.keypoll.com.hm.efn.comboevents.condition.input.EFNJumpKeyCondition";
            boolean reviewed = provider != null && !"false".equals(System.getProperty(flag))
                && matchesHash(provider.getFile().findResource("com/hm/efn/comboevents/condition/input/EFNJumpKeyCondition.class"), "3401c27121647cde168332f7861d893c394d371030c05c9e7bc660ad38c8105f");
            System.setProperty(flag, Boolean.toString(reviewed));
            System.setProperty("coremod." + flag, flag);
        }
        {
            var provider = mods == null ? null : mods.getModFileById("efn");
            String flag = "arcanehorizons.compat.keypoll.com.hm.efn.comboevents.condition.input.EFNKey1Condition";
            boolean reviewed = provider != null && !"false".equals(System.getProperty(flag))
                && matchesHash(provider.getFile().findResource("com/hm/efn/comboevents/condition/input/EFNKey1Condition.class"), "7f001334b5ebb06698834a3329b3f32ab6b32c7d3497e22d19164d75763d4c1b");
            System.setProperty(flag, Boolean.toString(reviewed));
            System.setProperty("coremod." + flag, flag);
        }
        {
            var provider = mods == null ? null : mods.getModFileById("efn");
            String flag = "arcanehorizons.compat.keypoll.com.hm.efn.comboevents.condition.input.EFNKey2Condition";
            boolean reviewed = provider != null && !"false".equals(System.getProperty(flag))
                && matchesHash(provider.getFile().findResource("com/hm/efn/comboevents/condition/input/EFNKey2Condition.class"), "b31b9d26efa53dec056cca6d76473e57b23237393483f11811a8b37a656d841c");
            System.setProperty(flag, Boolean.toString(reviewed));
            System.setProperty("coremod." + flag, flag);
        }
        {
            var provider = mods == null ? null : mods.getModFileById("efn");
            String flag = "arcanehorizons.compat.keypoll.com.hm.efn.comboevents.condition.input.EFNKey3Condition";
            boolean reviewed = provider != null && !"false".equals(System.getProperty(flag))
                && matchesHash(provider.getFile().findResource("com/hm/efn/comboevents/condition/input/EFNKey3Condition.class"), "b1a656e47cd691b5c885e633b9408630359e816cf9efca64d62028fc5e8e43d1");
            System.setProperty(flag, Boolean.toString(reviewed));
            System.setProperty("coremod." + flag, flag);
        }
        {
            var provider = mods == null ? null : mods.getModFileById("efn");
            String flag = "arcanehorizons.compat.keypoll.com.hm.efn.comboevents.condition.input.EFNKey4Condition";
            boolean reviewed = provider != null && !"false".equals(System.getProperty(flag))
                && matchesHash(provider.getFile().findResource("com/hm/efn/comboevents/condition/input/EFNKey4Condition.class"), "651e76fba1d99473d674b8783925c8586b32db79108650ea2c509b250221a5b0");
            System.setProperty(flag, Boolean.toString(reviewed));
            System.setProperty("coremod." + flag, flag);
        }
        {
            var provider = mods == null ? null : mods.getModFileById("efn");
            String flag = "arcanehorizons.compat.keypoll.com.hm.efn.comboevents.condition.input.EFNSneakKeyCondition";
            boolean reviewed = provider != null && !"false".equals(System.getProperty(flag))
                && matchesHash(provider.getFile().findResource("com/hm/efn/comboevents/condition/input/EFNSneakKeyCondition.class"), "2c128f6b3dc7099e2bb6f401048a5fcff5f099ab67f25a2a3e7aaa46fd13d17d");
            System.setProperty(flag, Boolean.toString(reviewed));
            System.setProperty("coremod." + flag, flag);
        }
        {
            var provider = mods == null ? null : mods.getModFileById("efn");
            String flag = "arcanehorizons.compat.keypoll.com.hm.efn.comboevents.condition.input.EFNSprintKeyCondition";
            boolean reviewed = provider != null && !"false".equals(System.getProperty(flag))
                && matchesHash(provider.getFile().findResource("com/hm/efn/comboevents/condition/input/EFNSprintKeyCondition.class"), "54227f2efbcc616621f5e1ee6401fc37de4717c11a2a56b8773c267f835d221f");
            System.setProperty(flag, Boolean.toString(reviewed));
            System.setProperty("coremod." + flag, flag);
        }
        {
            var provider = mods == null ? null : mods.getModFileById("efn");
            String flag = "arcanehorizons.compat.keypoll.com.hm.efn.comboevents.condition.input.EFNUpKeyCondition";
            boolean reviewed = provider != null && !"false".equals(System.getProperty(flag))
                && matchesHash(provider.getFile().findResource("com/hm/efn/comboevents/condition/input/EFNUpKeyCondition.class"), "43b9cdb93a42889abdecb3489650bdcd38972fa3744eecb4a37b8d5508abf84a");
            System.setProperty(flag, Boolean.toString(reviewed));
            System.setProperty("coremod." + flag, flag);
        }
        {
            var provider = mods == null ? null : mods.getModFileById("irons_lib");
            String flag = "arcanehorizons.compat.keypoll.io.redspace.ironslib.internal.client.ClientInputEvents";
            boolean reviewed = provider != null && !"false".equals(System.getProperty(flag))
                && matchesHash(provider.getFile().findResource("io/redspace/ironslib/internal/client/ClientInputEvents.class"), "152b52c5b9885477b3c8cffd36c8c1d4df184179da6cf200d84a4ac574500c97");
            System.setProperty(flag, Boolean.toString(reviewed));
            System.setProperty("coremod." + flag, flag);
        }
        {
            var provider = mods == null ? null : mods.getModFileById("irons_spellbooks");
            String flag = "arcanehorizons.compat.keypoll.io.redspace.ironsspellbooks.player.ClientInputEvents";
            boolean reviewed = provider != null && !"false".equals(System.getProperty(flag))
                && matchesHash(provider.getFile().findResource("io/redspace/ironsspellbooks/player/ClientInputEvents.class"), "4f7ac8e1881536f065cd435ddc8dd8057d9d050a93255cbe6ea350cc51d3b2ec");
            System.setProperty(flag, Boolean.toString(reviewed));
            System.setProperty("coremod." + flag, flag);
        }
        var minecraft = mods == null ? null : mods.getModFileById("minecraft");
        String nativeKeyFlag = "arcanehorizons.compat.keypoll.minecraft";
        boolean nativeKeyPoll = minecraft != null && !"false".equals(System.getProperty(nativeKeyFlag))
            && matchesHash(minecraft.getFile().findResource("com/mojang/blaze3d/platform/InputConstants.class"),
                "1a2b5d04a119ed85ea142929f5295d34ec56c420f79dab57e21c0cb7f81e3e9a");
        System.setProperty(nativeKeyFlag, Boolean.toString(nativeKeyPoll));
        System.setProperty("coremod." + nativeKeyFlag, nativeKeyFlag);
        var dac = mods == null ? null : mods.getModFileById("dac_epicfied");
        String dacFlag = "arcanehorizons.compat.dac.selection";
        boolean dacSelection = dac != null && !"false".equals(System.getProperty(dacFlag))
            && matchesHash(dac.getFile().findResource("com/dhaseal/dac_epicfied/event/CommonEvents.class"),
                "0f30126e8da8b4e9ffe73fd4a68c30116a9c63043be666075046fc777b453cf5");
        System.setProperty(dacFlag, Boolean.toString(dacSelection));
        System.setProperty("coremod." + dacFlag, dacFlag);
        String tetraFlag="arcanehorizons.compat.tetra.crossbow617";
        var tetra=mods==null?null:mods.getModFileById("tetra");var tetraBook=mods==null?null:mods.getModFileById("tetra_spell_book");
        boolean tetraCrossbow=tetra!=null&&tetraBook!=null&&!"false".equals(System.getProperty(tetraFlag))
            &&!Files.exists(tetra.getFile().findResource("se/mickelus/tetra/items/modular/impl/crossbow/ModularCrossbowItem.class"))
            &&matchesHash(tetra.getFile().findResource("se/mickelus/tetra/items/modular/impl/crossbow/ModularCrossbowItemImpl.class"),"26183d4c08ba52ade970fb9877fc4a51e9d429b6f7b761be45b98bae532572c5")
            &&matchesHash(tetraBook.getFile().findResource("com/inolia_zaicek/tetra_spell_book/TetraSpellBook.class"),"c1671e3fdc0ebd54166b11c9e95200837ea11a7a373ccb59c95d9affd6324a3a")
            &&matchesHash(tetraBook.getFile().findResource("com/inolia_zaicek/tetra_spell_book/Modular/ars/ModularArsSpellBow.class"),"37b7d783779be8c6f7bc17d563a1b82e75c2390ce828e66c3bb084a45ea58709")
            &&matchesHash(tetraBook.getFile().findResource("com/inolia_zaicek/tetra_spell_book/Modular/ars/ModularArsSpellCrossBow.class"),"a6b3930dbc969aedd94f953d111777d151ba6bcac0bae5c53dcb43d58c91e7fd");
        System.setProperty(tetraFlag,Boolean.toString(tetraCrossbow));System.setProperty("coremod."+tetraFlag,tetraFlag);
        String tetraPrecisionFlag="arcanehorizons.compat.tetra.rounding617";
        var tetraRebalance=mods==null?null:mods.getModFileById("tetra_attribute_rebalancing");
        boolean tetraPrecision=tetra!=null&&tetraRebalance!=null&&!"false".equals(System.getProperty(tetraPrecisionFlag))
            &&matchesHash(tetra.getFile().findResource("se/mickelus/tetra/properties/AttributeHelper.class"),"3e3ac8924eb984580cd42aa0d3557c5b47a2f06e88562fc50163be58aab18bd2")
            &&matchesHash(tetraRebalance.getFile().findResource("net/yiran/rebalancing/core/mixins/AttributeHelperMixin.class"),"28b7650d1069fa3f8aff3126038bb5f99705c21fc667aab7b9059172c907b7c6");
        System.setProperty(tetraPrecisionFlag,Boolean.toString(tetraPrecision));System.setProperty("coremod."+tetraPrecisionFlag,tetraPrecisionFlag);
        String tetraModelFlag="arcanehorizons.compat.tetra.model_schema617";
        boolean tetraModels=tetra!=null&&tetraBook!=null&&!"false".equals(System.getProperty(tetraModelFlag))
            &&matchesHash(tetra.getFile().findResource("se/mickelus/tetra/module/model/ModuleModelRegistry$Deserializer.class"),"d903b76a4186bc22760ca0beb8b0843e24a9b7564229f16e9073ea5f79d4bda3")
            &&matchesHash(tetra.getFile().findResource("se/mickelus/tetra/module/model/GridTextureModelDeserializer.class"),"b2134843b7cc50b3dccb52e596518283cd1a5e0551b417a365090fd842562559")
            &&matchesHash(tetra.getFile().findResource("se/mickelus/tetra/module/model/FilteredGridTextureModelDeserializer.class"),"1b4df3039314a2f1e95194aa18a29219c7a5806b2860591255e24a443154fa2d");
        System.setProperty(tetraModelFlag,Boolean.toString(tetraModels));System.setProperty("coremod."+tetraModelFlag,tetraModelFlag);
        boolean questTransport=false;
        if(mods!=null){
            var arch=mods.getModFileById("architectury");var ftb=mods.getModFileById("ftbquests");
            if(arch!=null&&ftb!=null)questTransport=
                matchesHash(arch.getFile().findResource("dev/architectury/networking/NetworkManager.class"),"06f780acac4f0b021d642627f767c3dadc0fd0b9b0baef3cc1c96c8af29b5518")&&
                matchesHash(arch.getFile().findResource("dev/architectury/networking/simple/SimpleNetworkManager.class"),"636922e3ac9b24517e102003d54cf6028e99e5547683d5f4286f685bc2ed6185")&&
                matchesHash(arch.getFile().findResource("dev/architectury/networking/transformers/SplitPacketTransformer.class"),"f120bf657ae0a2dd7f49d30803c4306a4c9147409cd121cfdbce365719cd4458")&&
                matchesHash(ftb.getFile().findResource("dev/ftb/mods/ftbquests/net/FTBQuestsNetHandler.class"),"24e949b6054e4cf1355f79aedf5db5b74e449dedbf4d921fa1db1e001c2f7ff3");
        }
        String cottageFlag="arcanehorizons.compat.sigil.cottage_chunk_safety";
        var sigil=mods==null?null:mods.getModFileById("sigilcast");
        boolean cottageSafety=sigil!=null&&!"false".equals(System.getProperty(cottageFlag))
            &&matchesHash(sigil.getFile().findResource("com/myday/sigilcast/event/ServerEvents.class"),"b894bf796322615e1fc5f2bd3a290a69e6fd1c6a2f6aa521e4dac2ccdc31ef70")
            &&matchesHash(sigil.getFile().findResource("com/myday/sigilcast/spell/CottageBooks.class"),"b06a685b7be672a28f9ab5f636ea9f4800e1bbf62404e161854b90a9aef6969a");
        System.setProperty(cottageFlag,Boolean.toString(cottageSafety));System.setProperty("coremod."+cottageFlag,cottageFlag);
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
        String snapshotRecordsFlag="arcanehorizons.compat.jei.compact_snapshot_columns";
        boolean snapshotRecords=sharedSnapshots&&matchesHash(jei.getFile().findResource("mezz/jei/common/ingredients/itemStacks/TypedItemStack.class"),"7823cc0b3c72d2fdbc802cdca32f629334b15327ad875578e858e60c79598d8e")&&matchesHash(jei.getFile().findResource("mezz/jei/library/ingredients/RecipeIngredientSupplier.class"),"aa985dc8bbf2ff388178a6818125ba2163b15109900dc2a4a0a0c91fccd27c30")&&matchesHash(jei.getFile().findResource("mezz/jei/library/ingredients/RecipeIngredientSupplier$FocusLink$Slot.class"),"137d8316a5571eab206d686e3349d0ee1792f535b42c7e4e2e9a48544afe189a");
        System.setProperty(snapshotRecordsFlag,Boolean.toString(snapshotRecords));System.setProperty("coremod."+snapshotRecordsFlag,snapshotRecordsFlag);
        String uidFlag="arcanehorizons.compat.jei.immutable_index_uids";
        var uidIron=mods==null?null:mods.getModFileById("irons_spellbooks");
        boolean indexUids=snapshotRecords&&uidIron!=null&&!"false".equals(System.getProperty(uidFlag))
            &&matchesHash(jei.getFile().findResource("mezz/jei/library/recipes/collect/RecipeMap.class"),"18852a3846bde95b1ed1ec902b80a469a22b608ef7f5defb70e46a7cfe6c6b00")
            &&matchesHash(jei.getFile().findResource("mezz/jei/library/plugins/vanilla/ingredients/ItemStackHelper.class"),"1f3903585e5d29ea1cef7b69207999dc57267c8dc9ffc539a718bbe3bfbdfbf6")
            &&matchesHash(jei.getFile().findResource("mezz/jei/library/ingredients/subtypes/SubtypeManager.class"),"d853693d598a8ea22b86620b9b0986517f459f0aa868725fa542dfd2b9f2723d")
            &&matchesHash(jei.getFile().findResource("mezz/jei/library/ingredients/subtypes/SubtypeInterpreters.class"),"b2d3ca8770af79a6d2383f49c911890dc99fad95322436d6f3736501c45861e9")
            &&matchesHash(jei.getFile().findResource("mezz/jei/library/ingredients/subtypes/LegacyInterpreterAdapter.class"),"9ac7b3eff1f4325adc0435cd8de4a166a7061a41089dbfe2c3bfb7412d9fe04d")
            &&matchesHash(jei.getFile().findResource("mezz/jei/common/util/StackHelper.class"),"acb4e6054538d0493f2a4815e6a8c174b5bdd9465d075b2df36ecc93e3e8381f")
            &&matchesHash(uidIron.getFile().findResource("io/redspace/ironsspellbooks/jei/ScrollJeiInterpreter.class"),"a647d1c6a2a2c0b944f9ce17b668b2683adf48d37a5b4890b89f3e15f1ec08dc");
        System.setProperty(uidFlag,Boolean.toString(indexUids));System.setProperty("coremod."+uidFlag,uidFlag);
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
