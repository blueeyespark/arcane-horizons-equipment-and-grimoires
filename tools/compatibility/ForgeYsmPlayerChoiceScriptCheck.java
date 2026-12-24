package net.minecraftforge.coremod;

import java.nio.file.*;
import java.util.*;
import java.util.function.Function;
import java.util.jar.JarFile;
import javax.script.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;
import com.blueeyespark.schoolequipment.compat.PlayerModelPresentation;
import com.blueeyespark.schoolequipment.config.ClientPresentationConfig;
import com.electronwill.nightconfig.core.CommentedConfig;
import net.minecraftforge.common.ForgeConfigSpec;

/** Native render decisions remain byte-identical except their six reversible preference reads. */
public final class ForgeYsmPlayerChoiceScriptCheck {
    static ClassNode read(byte[] bytes){var n=new ClassNode();new ClassReader(bytes).accept(n,0);return n;}
    static byte[] bytes(ClassNode n){var w=new ClassWriter(0);n.accept(w);return w.toByteArray();}
    static void require(boolean value,String message){if(!value)throw new IllegalStateException(message);}
    public static void main(String[] args)throws Exception {
        String flag=PlayerModelPresentation.FLAG;
        System.setProperty(flag,"true");System.setProperty("coremod."+flag,flag);
        var engine=NashornFactory.createEngine();engine.eval(Files.readString(Path.of(args[0])));
        var defs=(Bindings)((Invocable)engine).invokeFunction("initializeCoreMod");
        String[] names={"O000O0O00ooo000O0oOOoo00","O0oOOo00o0oooOo0OoO0OOo0","ooOOOoOO000oo0o00o00o000","o0ooooOo0o000OOo0oO00OoO"};
        int[] expected={1,2,1,2};int total=0;
        try(var jar=new JarFile(args[1])) {
            for(int index=0;index<names.length;index++) {
                byte[] original=jar.getInputStream(jar.getJarEntry("com/elfmcys/yesstevemodel/"+names[index]+".class")).readAllBytes();
                Function<ClassNode,ClassNode> transform=NashornFactory.getFunction((Bindings)((Bindings)defs.get("ysm_player_choice_"+index)).get("transformer"));
                var before=read(original);var after=transform.apply(read(original));
                for(var m:after.methods)new Analyzer<BasicValue>(new BasicVerifier()).analyze(after.name,m);
                require(!Arrays.equals(bytes(before),bytes(after)),"Native target unchanged");
                require(Arrays.equals(bytes(after),bytes(transform.apply(after))),"Not idempotent");
                int calls=0;
                for(var m:after.methods)for(var x:m.instructions)if(x instanceof MethodInsnNode c&&c.owner.equals("com/blueeyespark/schoolequipment/compat/PlayerModelPresentation")) {
                    require(c.getOpcode()==Opcodes.INVOKESTATIC&&c.name.equals("disabledForCombat")&&c.desc.equals("(Lnet/minecraftforge/common/ForgeConfigSpec$BooleanValue;)Ljava/lang/Object;"),"Wrong replacement");
                    require(c.getPrevious() instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETSTATIC&&f.owner.equals("com/elfmcys/yesstevemodel/OoOoOOoOOoOo0OooOOoO00Oo")&&(f.name.equals("O00OOOooOoooOoo0o0o0oO0O")||f.name.equals("oOOOo0OOO0ooooo0O00OO0o0")),"Non-player preference changed");
                    c.setOpcode(Opcodes.INVOKEVIRTUAL);c.owner="net/minecraftforge/common/ForgeConfigSpec$BooleanValue";c.name="get";c.desc="()Ljava/lang/Object;";calls++;
                }
                require(calls==expected[index]&&Arrays.equals(bytes(before),bytes(after)),"Native content, animation, config UI or rendering body changed");total+=calls;
                System.setProperty(flag,"false");require(Arrays.equals(bytes(before),bytes(transform.apply(read(original)))),"Disabled transform changed native code");System.setProperty(flag,"true");
                var unknown=read(original);
                outer:for(var m:unknown.methods)for(var x:m.instructions)if(x instanceof FieldInsnNode f&&f.owner.equals("com/elfmcys/yesstevemodel/OoOoOOoOOoOo0OooOOoO00Oo")&&f.name.equals("O00OOOooOoooOoo0o0o0oO0O")){f.name="unknownPreference";break outer;}
                var untouched=bytes(unknown);require(Arrays.equals(untouched,bytes(transform.apply(unknown))),"Unknown layout changed");
            }
        }
        require(total==6,"Incomplete player presentation coverage");

        // Exercise the real helper with native Forge values, without writing either provider config.
        var builder=new ForgeConfigSpec.Builder();var nativeValue=builder.define("disabled",false);var nativeSpec=builder.build();nativeSpec.setConfig(CommentedConfig.inMemory());
        require(Boolean.FALSE.equals(PlayerModelPresentation.disabledForCombat(nativeValue)),"Unloaded owned config changed provider preference");
        ClientPresentationConfig.SPEC.setConfig(CommentedConfig.inMemory());
        require(Boolean.TRUE.equals(PlayerModelPresentation.disabledForCombat(nativeValue))&&!nativeValue.get(),"Native-mode selection mutated provider state");
        ClientPresentationConfig.NATIVE_COMBAT_PLAYER_MODELS.set(false);
        require(Boolean.FALSE.equals(PlayerModelPresentation.disabledForCombat(nativeValue)),"Provider rendering did not restore live");
        nativeValue.set(true);require(Boolean.TRUE.equals(PlayerModelPresentation.disabledForCombat(nativeValue)),"Provider's explicit opt-out was overridden");
        nativeValue.set(false);ClientPresentationConfig.NATIVE_COMBAT_PLAYER_MODELS.set(true);System.setProperty(flag,"false");
        require(Boolean.FALSE.equals(PlayerModelPresentation.disabledForCombat(nativeValue))&&!nativeValue.get(),"Unavailable integration changed rendering");
        System.out.println("PASS: four native YSM2.6.5 classes/six player-model and hand reads; byte-exact reversal, frames/idempotence/disabled/unknown controls; real Forge preference switches restore without mutating provider values. Other content and selections retained.");
    }
}
