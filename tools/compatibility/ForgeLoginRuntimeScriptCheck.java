package net.minecraftforge.coremod;
import java.nio.file.*;import java.util.*;import java.util.function.Function;import java.util.jar.*;import javax.script.*;import org.objectweb.asm.*;import org.objectweb.asm.tree.*;import org.objectweb.asm.tree.analysis.*;
public class ForgeLoginRuntimeScriptCheck {
 static ClassNode read(byte[] b){var n=new ClassNode();new ClassReader(b).accept(n,0);return n;}static byte[] bytes(ClassNode n){var w=new ClassWriter(0);n.accept(w);return w.toByteArray();}static void require(boolean b,String m){if(!b)throw new IllegalStateException(m);}
 static void verify(ClassNode n)throws Exception{for(var m:n.methods)new Analyzer<BasicValue>(new BasicVerifier()).analyze(n.name,m);}
 static byte[] entry(String jar,String name)throws Exception{try(var z=new JarFile(jar)){return z.getInputStream(z.getJarEntry(name+".class")).readAllBytes();}}
 @SuppressWarnings("unchecked") static Function<ClassNode,ClassNode> transform(Bindings defs,String key){return NashornFactory.getFunction((Bindings)((Bindings)defs.get(key)).get("transformer"));}
 public static void main(String[] args)throws Exception{
  String flag="arcanehorizons.compat.ftb.large_quest_sync";System.setProperty(flag,"true");System.setProperty("coremod."+flag,flag);
  var engine=NashornFactory.createEngine();engine.eval(Files.readString(Path.of(args[0])));var defs=(Bindings)((Invocable)engine).invokeFunction("initializeCoreMod");
  String[] keys={"ftb_quest_splitter","architectury_quest_bundle"};String[] names={"dev/ftb/mods/ftbquests/net/FTBQuestsNetHandler","dev/architectury/networking/NetworkManager"};
  for(int k=0;k<2;k++){
   var t=transform(defs,keys[k]);byte[] original=entry(args[k+2],names[k]);var before=read(original);var after=t.apply(read(original));verify(after);byte[] once=bytes(after);require(Arrays.equals(once,bytes(t.apply(after))),"Transport not idempotent");int changed=0;
   for(var m:after.methods)for(var x=m.instructions.getFirst();x!=null;){var next=x.getNext();if(x instanceof MethodInsnNode call){
    if(k==0&&call.owner.equals("dev/architectury/networking/simple/SimpleNetworkManager")&&call.name.equals("registerS2C")&&call.desc.contains(";Ljava/util/List;)")){
     for(int q=0;q<4;q++)m.instructions.remove(x.getPrevious());call.desc="(Ljava/lang/String;Ldev/architectury/networking/simple/MessageDecoder;)Ldev/architectury/networking/simple/MessageType;";m.maxStack-=2;changed++;
    }if(k==1&&call.owner.equals("com/blueeyespark/schoolequipment/compat/QuestSyncTransport")){
     require(m.name.equals("toPacket"),"Wrong transport method");call.owner="dev/architectury/networking/NetworkManager";call.name="collectPackets";call.desc="(Ldev/architectury/networking/transformers/PacketSink;Ldev/architectury/networking/NetworkManager$Side;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/network/FriendlyByteBuf;)V";changed++;
    }}x=next;}
   require(changed==1&&Arrays.equals(bytes(before),bytes(after)),"Native codec, registration or unrelated transport changed");System.setProperty(flag,"false");require(Arrays.equals(bytes(before),bytes(t.apply(read(original)))),"Unreviewed/absent companion changed");System.setProperty(flag,"true");
  }
  engine=NashornFactory.createEngine();engine.eval(Files.readString(Path.of(args[1])));defs=(Bindings)((Invocable)engine).invokeFunction("initializeCoreMod");var t=transform(defs,"ysm_epic_player_pass");byte[] original=entry(args[4],"yesman/epicfight/client/events/engine/RenderEngine$Events");var before=read(original);var after=t.apply(read(original));verify(after);byte[] once=bytes(after);require(Arrays.equals(once,bytes(t.apply(after))),"Renderer not idempotent");int changed=0;
  for(int i=0;i<before.methods.size();i++){var a=after.methods.get(i);var b=before.methods.get(i);if(a.instructions.size()!=b.instructions.size()){require(a.name.equals("renderLivingEvent"),"Wrong render callback");int count=a.instructions.size()-b.instructions.size();require(count>0,"Render policy removed");for(int q=0;q<count;q++)a.instructions.remove(a.instructions.getFirst());a.maxStack=b.maxStack;changed++;}}
  require(changed==1&&Arrays.equals(bytes(before),bytes(after)),"Original Epic rendering or other callbacks changed");
  System.out.println("PASS: original FTB registration adds native splitter; only Architectury's collector call changes; YSM-only player-pass guard retains original Epic event body. All three native classes pass frame/idempotence/policy-preservation checks. Native network/render gameplay acceptance is separate.");
 }
}
