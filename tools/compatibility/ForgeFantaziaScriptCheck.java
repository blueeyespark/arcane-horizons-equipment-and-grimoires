package net.minecraftforge.coremod;

import java.nio.file.*;
import java.util.*;
import java.util.function.Function;
import javax.script.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

/** Actual Fantazia render predicates through Forge's sandbox. Healing uses the shared caller checker. */
public final class ForgeFantaziaScriptCheck {
    static ClassNode read(byte[] b){var n=new ClassNode();new ClassReader(b).accept(n,0);return n;}
    static byte[] bytes(ClassNode n){var w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);return w.toByteArray();}
    static MethodNode method(ClassNode n,String name){return n.methods.stream().filter(m->m.name.equals(name)).findFirst().orElseThrow();}
    static byte[] methodBytes(MethodNode m){var w=new ClassWriter(ClassWriter.COMPUTE_MAXS);w.visit(Opcodes.V17,Opcodes.ACC_PUBLIC,"Check",null,"java/lang/Object",null);m.accept(w);w.visitEnd();return w.toByteArray();}
    static List<String> policy(MethodNode m){var out=new ArrayList<String>();for(var i:m.instructions.toArray())if(i.getOpcode()>=0){String value=""+i.getOpcode();if(i instanceof MethodInsnNode c)value+=" "+c.owner+"."+c.name+c.desc;else if(i instanceof FieldInsnNode f)value+=" "+f.owner+"."+f.name+f.desc;else if(i instanceof VarInsnNode v)value+=" "+v.var;else if(i instanceof TypeInsnNode t)value+=" "+t.desc;else if(i instanceof LdcInsnNode l)value+=" "+l.cst;else if(i instanceof IntInsnNode v)value+=" "+v.operand;out.add(value);}return out;}
    public static void main(String[] args)throws Exception {
        if(Boolean.getBoolean("ah.script.nativeLauncher")){
            var c=cpw.mods.modlauncher.Launcher.class.getDeclaredConstructor();c.setAccessible(true);Object launcher=c.newInstance();
            var field=c.getDeclaringClass().getDeclaredField("nameMappingServiceHandler");field.setAccessible(true);Object mappings=field.get(launcher);
            var bind=mappings.getClass().getDeclaredMethod("bindNamingServices",String.class);bind.setAccessible(true);bind.invoke(mappings,"srg");
        }
        ScriptEngine engine=NashornFactory.createEngine();try(var input=Files.newBufferedReader(Path.of(args[0]))){engine.eval(input);}
        var definitions=(Bindings)((Invocable)engine).invokeFunction("initializeCoreMod");if(definitions.size()!=15)throw new AssertionError("Targets");
        int controls=0,analyses=0,unchanged=0;
        for(String label:new String[]{"renderer","main","hatchet","talents","packet-PlayAnimationS2C","packet-PlaySoundForUIS2C","packet-SwingHandS2C","packet-AddParticleS2C","packet-KickOutOfGuiS2C","packet-SoundExpiredS2C","packet-EntityMadeSoundS2C","particles-registry","particles-doomed","particles-barrier","particles-events"}){
            byte[] raw=Files.readAllBytes(Path.of(args[1]).resolve(label+".class"));var original=read(raw);Function<ClassNode,ClassNode> patch=null;
            for(Object value:definitions.values()){var d=(Bindings)value;if(((Bindings)d.get("target")).get("name").equals(original.name.replace('/','.')))patch=NashornFactory.getFunction((Bindings)d.get("transformer"));}
            if(patch==null)throw new AssertionError("Missing target");var changed=patch.apply(read(raw));
            if(label.equals("talents")){
                var old=method(original,"sendTalentToast");var client=method(changed,"ah$clientTalentToast");
                byte[] once=bytes(changed);client.name=old.name;client.visibleAnnotations=old.visibleAnnotations;
                if(!Arrays.equals(methodBytes(old),methodBytes(client)))throw new AssertionError("Native client toast body changed");
                for(var m:original.methods)if(!m.name.equals("sendTalentToast")){
                    var corresponding=changed.methods.stream().filter(candidate->candidate.name.equals(m.name)&&candidate.desc.equals(m.desc)).findFirst().orElseThrow();
                    if(!Arrays.equals(methodBytes(m),methodBytes(corresponding)))throw new AssertionError("Talent acquisition or synchronization changed: "+m.name+m.desc);
                }
                changed=read(once);var wrapper=policy(method(changed,"sendTalentToast"));
                if(!wrapper.contains(Opcodes.GETSTATIC+" net/minecraftforge/fml/loading/FMLEnvironment.distLnet/minecraftforge/api/distmarker/Dist;")||!wrapper.contains(Opcodes.INVOKEVIRTUAL+" "+original.name+".ah$clientTalentToast"+old.desc))throw new AssertionError("Missing side-checked native toast dispatch");
                if(!Arrays.equals(once,bytes(patch.apply(read(once)))))throw new AssertionError("Talent idempotence");
                for(var m:changed.methods){new Analyzer<BasicValue>(new BasicVerifier()).analyze(changed.name,m);analyses++;}
                for(boolean signature:new boolean[]{false,true}){var future=read(raw);if(!signature)future.name+="_future";else method(future,"sendTalentToast").desc="(Ljava/lang/Object;)V";byte[] frozen=bytes(future);if(!Arrays.equals(frozen,bytes(patch.apply(future))))throw new AssertionError("Unknown talent signature changed");controls++;}
                Files.write(Path.of(args[2]).resolve(label+".class"),once);continue;
            }
            if(label.equals("hatchet")){
                String bridge="com/blueeyespark/schoolequipment/compat/FantaziaClientAnimations";
                int animationCalls=0;
                for(var m:original.methods){
                    var expected=new ArrayList<String>();
                    for(String instruction:policy(m)){
                        if(instruction.equals(Opcodes.INSTANCEOF+" net/minecraft/client/player/LocalPlayer"))expected.add(Opcodes.INVOKESTATIC+" "+bridge+".isLocalPlayer(Ljava/lang/Object;)Z");
                        else if(instruction.equals(Opcodes.CHECKCAST+" net/minecraft/client/player/LocalPlayer"))expected.add(Opcodes.CHECKCAST+" net/minecraft/world/entity/player/Player");
                        else if(instruction.contains("PlayerAnimations.animatePlayer(Lnet/minecraft/client/player/AbstractClientPlayer;")){
                            expected.add(Opcodes.INVOKESTATIC+" "+bridge+(instruction.contains("Ljava/lang/String;")?".animateNamed(Ljava/lang/Object;Ljava/lang/String;)V":".animate(Ljava/lang/Object;Ljava/lang/Object;)V"));animationCalls++;
                        }else if(instruction.contains("PlayerAnimations.getAnimation(Lnet/minecraft/client/player/AbstractClientPlayer;)")){
                            expected.add(Opcodes.INVOKESTATIC+" "+bridge+".getAnimation(Ljava/lang/Object;)Ljava/lang/Object;");expected.add(Opcodes.CHECKCAST+" dev/kosmx/playerAnim/api/layered/IAnimation");animationCalls++;
                        }else expected.add(instruction);
                    }
                    var now=method(changed,m.name);
                    if(!expected.equals(policy(now)))throw new AssertionError("Native hatchet logic changed: "+m.name);
                    if(!m.name.equals("m_5929_")&&!m.name.equals("m_5551_")&&!Arrays.equals(methodBytes(m),methodBytes(now)))throw new AssertionError("Unrelated hatchet method changed");
                }
                if(animationCalls!=4)throw new AssertionError("Hatchet animation coverage");
                byte[] once=bytes(changed);if(!Arrays.equals(once,bytes(patch.apply(read(once)))))throw new AssertionError("Hatchet idempotence");
                for(var m:read(once).methods){new Analyzer<BasicValue>(new BasicVerifier()).analyze(original.name,m);analyses++;}
                for(boolean signature:new boolean[]{false,true}){
                    var future=read(raw);if(!signature)future.name+="_future";
                    else{boolean found=false;for(var m:future.methods)for(var i:m.instructions.toArray())if(!found&&i instanceof MethodInsnNode c&&c.name.equals("getAnimation")){c.desc=c.desc.replace(")","Ljava/lang/Object;)");found=true;}}
                    byte[] frozen=bytes(future);if(!Arrays.equals(frozen,bytes(patch.apply(future))))throw new AssertionError("Unknown hatchet contract changed");controls++;
                }
                Files.write(Path.of(args[2]).resolve(label+".class"),once);continue;
            }
            if(label.startsWith("particles-")){
                int expected=switch(label){case "particles-registry"->18;case "particles-barrier"->4;default->1;};
                byte[] once=bytes(changed);int lookups=0;
                for(var m:changed.methods)for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.owner.equals("com/blueeyespark/schoolequipment/compat/FantaziaParticleLists")){
                    if(!call.name.equals("get")||!call.desc.equals("(Ljava/lang/String;)Ljava/lang/Object;")||!(i.getPrevious() instanceof LdcInsnNode ldc)||!(i.getNext() instanceof TypeInsnNode cast)||cast.getOpcode()!=Opcodes.CHECKCAST)throw new AssertionError("Invalid particle lookup");
                    String key=(String)ldc.cst;int split=key.indexOf('.');m.instructions.remove(ldc);m.instructions.remove(cast);
                    m.instructions.set(i,new FieldInsnNode(Opcodes.GETSTATIC,"net/arkadiyhimself/fantazia/particless/"+key.substring(0,split),key.substring(split+1),"Lnet/arkadiyhimself/fantazia/util/library/RandomList;"));lookups++;
                }
                if(lookups!=expected||!Arrays.equals(bytes(original),bytes(changed)))throw new AssertionError("Particle registry, behavior or identity changed: "+label);
                if(!Arrays.equals(once,bytes(patch.apply(read(once)))))throw new AssertionError("Particle idempotence");
                for(var m:read(once).methods)if((m.access&(Opcodes.ACC_ABSTRACT|Opcodes.ACC_NATIVE))==0){new Analyzer<BasicValue>(new BasicVerifier()).analyze(original.name,m);analyses++;}
                for(boolean count:new boolean[]{false,true}){
                    var future=read(raw);
                    if(!count)future.name+="_future";
                    else {boolean found=false;for(var m:future.methods)for(var i:m.instructions.toArray())if(!found&&i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETSTATIC&&f.owner.startsWith("net/arkadiyhimself/fantazia/particless/")){f.name+="_future";found=true;}}
                    byte[] frozen=bytes(future);if(!Arrays.equals(frozen,bytes(patch.apply(future))))throw new AssertionError("Unknown particle input changed");controls++;
                }
                Files.write(Path.of(args[2]).resolve(label+".class"),once);continue;
            }
            String handler=label.startsWith("packet-")?original.methods.stream().filter(m->m.name.startsWith("lambda$handle$")&&m.desc.equals("()V")).findFirst().orElseThrow().name:label.equals("main")?"getItemsRenderer":"cancelRender";
            var old=method(original,handler);var now=method(changed,handler);
            if(label.equals("renderer")&&!now.desc.endsWith(")Z"))throw new AssertionError("Original handler not adapted: "+label);
            var reviewed=label.equals("main")?Set.of("getItemsRenderer","itemModelRes","<clinit>"):Set.of(handler);
            for(var m:original.methods)if(!reviewed.contains(m.name)){if(!Arrays.equals(methodBytes(m),methodBytes(method(changed,m.name))))throw new AssertionError("Unrelated method changed: "+m.name);unchanged++;}
            var before=policy(old);var after=policy(now);
            if(label.equals("renderer")){
                var expected=new ArrayList<>(before.subList(0,before.size()-12));expected.add(""+Opcodes.IRETURN);
                if(!expected.equals(after))throw new AssertionError("Original evasion/dash predicates changed");
                if(now.visibleAnnotations.size()!=1||!now.visibleAnnotations.get(0).desc.endsWith("/WrapWithCondition;"))throw new AssertionError("Missing cooperative render condition");
                if(changed.methods.size()!=original.methods.size())throw new AssertionError("Unexpected render helper");
            }else if(label.equals("main")){
                var first=policy(method(original,"<clinit>"));var expected=new ArrayList<>(first.subList(0,first.size()-5));expected.add(""+Opcodes.RETURN);
                if(!expected.equals(policy(method(changed,"<clinit>"))))throw new AssertionError("Common initialization changed beyond renderer construction");
                for(String name:new String[]{"getItemsRenderer","itemModelRes"}){
                    var m=method(changed,name);if(m.visibleAnnotations==null||m.visibleAnnotations.stream().filter(a->a.desc.equals("Lnet/minecraftforge/api/distmarker/OnlyIn;")).count()!=1)throw new AssertionError("Client method not isolated");
                }
                var field=changed.fields.stream().filter(f->f.name.equals("CUSTOM_RENDERER")).findFirst().orElseThrow();
                if((field.access&Opcodes.ACC_FINAL)!=0||field.visibleAnnotations==null||field.visibleAnnotations.stream().noneMatch(a->a.desc.endsWith("/OnlyIn;")))throw new AssertionError("Client cache not isolated");
                if((now.access&Opcodes.ACC_SYNCHRONIZED)==0||after.stream().filter(s->s.contains("CustomItemRenderer.<init>")).count()!=1)throw new AssertionError("Original single native renderer not retained");
                if(changed.methods.size()!=original.methods.size())throw new AssertionError("Unexpected startup helper");
            }else{
                if(!before.equals(after)||!now.desc.equals(old.desc))throw new AssertionError("Native packet callback body changed");
                var side=now.visibleAnnotations==null?null:now.visibleAnnotations.stream().filter(a->a.desc.equals("Lnet/minecraftforge/api/distmarker/OnlyIn;")).findFirst().orElse(null);
                if(side==null||!Arrays.equals((String[])side.values.get(1),new String[]{"Lnet/minecraftforge/api/distmarker/Dist;","CLIENT"}))throw new AssertionError("Client packet side missing");
                var annotations=now.visibleAnnotations;now.visibleAnnotations=old.visibleAnnotations;
                if(!Arrays.equals(bytes(original),bytes(changed)))throw new AssertionError("Packet registration, codec, body or direction changed");
                now.visibleAnnotations=annotations;
            }
            byte[] once=bytes(changed);byte[] repeated=bytes(patch.apply(read(once)));if(!Arrays.equals(once,repeated)){Files.write(Path.of(args[2]).resolve(label+"-once.class"),once);Files.write(Path.of(args[2]).resolve(label+"-twice.class"),repeated);throw new AssertionError("Idempotence: "+label+" sizes "+once.length+"/"+repeated.length);}
            for(var m:read(once).methods)if((m.access&(Opcodes.ACC_ABSTRACT|Opcodes.ACC_NATIVE))==0){new Analyzer<BasicValue>(new BasicVerifier()).analyze(changed.name,m);analyses++;}
            for(boolean signature:new boolean[]{false,true}){var future=read(raw);var m=method(future,handler);if(signature)m.desc=m.desc.replace(")","Ljava/lang/Object;)");else m.name+="_future";byte[] frozen=bytes(future);if(!Arrays.equals(frozen,bytes(patch.apply(future))))throw new AssertionError("Unknown input changed");controls++;}
            Files.write(Path.of(args[2]).resolve(label+".class"),once);
        }
        System.out.println("PASS original Fantazia render composition: preserved evasion/dash policies; "+unchanged+" unrelated methods unchanged; "+analyses+" method analyses; "+controls+" unsupported controls and idempotence.");
    }
}
