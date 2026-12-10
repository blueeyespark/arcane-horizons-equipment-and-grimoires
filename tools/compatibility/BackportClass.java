import java.nio.file.*;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Local, explicit API backports. Does not remove events, mixins, or content. */
public final class BackportClass implements Opcodes {
    private static final String CONTEXT = "net/minecraftforge/fml/javafmlmod/FMLJavaModLoadingContext";
    private static final String RESOURCE = "net/minecraft/resources/ResourceLocation";
    public static void main(String[] args) throws Exception {
        Set<String> modes = new HashSet<>(Arrays.asList(args[2].split(",")));
        ClassNode c = new ClassNode();
        new ClassReader(Files.readAllBytes(Path.of(args[0]))).accept(c, modes.contains("cgm-knockback-argument") || modes.contains("recolor-fire-compose")?ClassReader.EXPAND_FRAMES:0);
        boolean resource = false, renderer = false, changed = false;
        if(modes.contains("recolor-fire-compose")) {
            boolean overlay=c.name.equals("com/recolortablet/mixin/vanilla/ScreenEffectRendererMixin");
            if(!overlay && !c.name.equals("com/recolortablet/mixin/vanilla/EntityRenderDispatcherMixin"))throw new IllegalArgumentException("Unexpected recolor renderer");
            String material="Lnet/minecraft/client/resources/model/Material;";
            String sprite="Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;";
            Set<String> wanted=overlay?Set.of("recolortablet$fireOverlaySprite"):Set.of("recolortablet$fireSprite0","recolortablet$fireSprite1");
            int handlers=0;
            for(MethodNode method:c.methods)if(wanted.contains(method.name)) {
                if(!method.desc.startsWith("("+material) || !method.desc.endsWith(")"+sprite))throw new IllegalArgumentException("Changed fire handler signature");
                int argument=(method.access&ACC_STATIC)!=0?0:1, fallback=0;
                for(AbstractInsnNode instruction:method.instructions.toArray()) {
                    if(instruction instanceof VarInsnNode load && load.getOpcode()==ALOAD && load.var==argument) {
                        AbstractInsnNode next=load.getNext();while(next!=null && next.getOpcode()<0)next=next.getNext();
                        if(!(next instanceof MethodInsnNode call) || !call.owner.equals("net/minecraft/client/resources/model/Material") || !call.name.equals("m_119204_") || !call.desc.equals("()"+sprite))
                            throw new IllegalArgumentException("Review use of original material");
                        // The original expression has already produced a sprite,
                        // possibly through another mod's redirect. Return it intact.
                        method.instructions.remove(call);fallback++;
                    }
                    if(instruction instanceof FrameNode frame && frame.local.size()>argument && frame.local.get(argument).equals("net/minecraft/client/resources/model/Material"))
                        frame.local.set(argument,"net/minecraft/client/renderer/texture/TextureAtlasSprite");
                }
                if(fallback!=1)throw new IllegalArgumentException("Expected exactly one unchanged fire fallback");
                if(method.localVariables!=null)for(LocalVariableNode local:method.localVariables)if(local.index==argument && local.desc.equals(material))local.desc=sprite;
                int annotations=0;
                if(method.visibleAnnotations!=null)for(AnnotationNode annotation:method.visibleAnnotations)if(annotation.desc.equals("Lorg/spongepowered/asm/mixin/injection/Redirect;")) {
                    annotation.desc="Lcom/llamalad7/mixinextras/injector/ModifyExpressionValue;";annotations++;
                }
                if(annotations!=1)throw new IllegalArgumentException("Expected one original fire redirect");
                method.desc="("+sprite+method.desc.substring(1+material.length());handlers++;
            }
            if(handlers!=wanted.size())throw new IllegalArgumentException("Missing original fire handlers");
            changed=true;
        }
        if(modes.contains("illage-dist-factory")) {
            if(!c.name.equals("com/yellowbrossproductions/illageandspillage/IllageAndSpillage"))throw new IllegalArgumentException("Unexpected proxy provider");
            int factories=0;
            for(MethodNode method:c.methods)for(AbstractInsnNode instruction:method.instructions) {
                if(instruction instanceof MethodInsnNode call && call.owner.equals("net/minecraftforge/fml/DistExecutor") && call.name.equals("safeRunForDist")) {
                    if(!method.name.equals("<init>") || !call.desc.equals("(Ljava/util/function/Supplier;Ljava/util/function/Supplier;)Ljava/lang/Object;"))
                        throw new IllegalArgumentException("Review upstream side factory change");
                    // Same lazy client/server factories and side dispatch. Avoid
                    // development validation invoking the opposite-side factory.
                    call.name="unsafeRunForDist";factories++;
                }
            }
            if(factories!=1)throw new IllegalArgumentException("Expected exactly one proxy side factory");
            changed=true;
        }
        if(modes.contains("wizardry-empty-defaults")) {
            if(!c.name.equals("zettasword/wizardry_require/Config"))throw new IllegalArgumentException("Unexpected wizardry config class");
            int defaults=0;
            MethodNode init=c.methods.stream().filter(m -> m.name.equals("<clinit>")).findFirst().orElseThrow();
            for(AbstractInsnNode instruction:init.instructions.toArray()) {
                if(!(instruction instanceof MethodInsnNode call) || !call.owner.equals("java/util/List")
                    || !call.name.equals("of") || !call.desc.equals("(Ljava/lang/Object;)Ljava/util/List;"))continue;
                AbstractInsnNode value=call.getPrevious();
                while(value!=null && value.getOpcode()<0)value=value.getPrevious();
                if(!(value instanceof LdcInsnNode literal) || !literal.cst.equals(""))throw new IllegalArgumentException("Review nonempty configured item default");
                init.instructions.remove(value);call.desc="()Ljava/util/List;";defaults++;
            }
            if(defaults!=8)throw new IllegalArgumentException("Expected exactly eight empty item-list defaults");
            changed=true;
        }
        if(modes.contains("summon-owner-supplier")) {
            String getter="Lio/redspace/ironsspellbooks/entity/mobs/goals/OwnerGetter;";
            String supplier="Ljava/util/function/Supplier;";
            String goalPrefix="io/redspace/ironsspellbooks/entity/mobs/goals/";
            Set<String> goals=Set.of("GenericOwnerHurtByTargetGoal","GenericOwnerHurtTargetGoal","GenericCopyOwnerTargetGoal","GenericFollowOwnerGoal");
            if(!c.name.startsWith("com/gametechbc/iasspellbooks/entity/summons/"))throw new IllegalArgumentException("Unexpected summon provider");
            if(c.methods.stream().noneMatch(m -> m.name.equals("getSummoner") && m.desc.equals("()Lnet/minecraft/world/entity/LivingEntity;")))
                throw new IllegalArgumentException("Summon has no verified live owner getter");
            int adapted=0,factories=0;
            for(MethodNode method:c.methods)for(AbstractInsnNode instruction:method.instructions.toArray()) {
                if(instruction instanceof InvokeDynamicInsnNode dynamic && dynamic.desc.endsWith(getter)) {
                    if(!dynamic.name.equals("get") || !dynamic.bsm.getOwner().equals("java/lang/invoke/LambdaMetafactory")
                        || !dynamic.bsm.getName().equals("metafactory") || dynamic.bsmArgs.length!=3
                        || !(dynamic.bsmArgs[1] instanceof Handle handle) || !handle.getOwner().equals(c.name)
                        || !handle.getName().equals("getSummoner") || !handle.getDesc().equals("()Lnet/minecraft/world/entity/LivingEntity;"))
                        throw new IllegalArgumentException("Review nonstandard owner lambda");
                    // Retain the addon's original live getSummoner method
                    // reference, adapting only Supplier's erased return type.
                    dynamic.desc=dynamic.desc.replace(getter,supplier);
                    dynamic.bsmArgs=dynamic.bsmArgs.clone();
                    dynamic.bsmArgs[0]=Type.getMethodType("()Ljava/lang/Object;");
                    factories++;
                }
                if(!(instruction instanceof MethodInsnNode call) || !call.name.equals("<init>") || !call.desc.contains(getter))continue;
                if(!call.owner.startsWith(goalPrefix) || !goals.contains(call.owner.substring(goalPrefix.length())))
                    throw new IllegalArgumentException("Review unexpected owner-taking goal: "+call.owner);
                Type[] arguments=Type.getArgumentTypes(call.desc);
                if(arguments.length<2 || !arguments[1].getDescriptor().equals(getter))throw new IllegalArgumentException("Owner argument position changed");
                for(int i=2;i<arguments.length;i++)if(arguments[i].getSort()==Type.OBJECT || arguments[i].getSort()==Type.ARRAY)
                    throw new IllegalArgumentException("Review reference arguments after owner");
                call.desc=call.desc.replace(getter,supplier);adapted++;
            }
            if(adapted<3 || factories!=adapted)throw new IllegalArgumentException("Expected one original live owner lambda per native goal");
            changed=true;
        }
        if(modes.contains("cgm-knockback-argument")) {
            if(!c.name.equals("com/mrcrayfish/guns/mixin/common/LivingEntityMixin"))throw new IllegalArgumentException("Unexpected gun mixin");
            MethodNode m=c.methods.stream().filter(x -> x.name.equals("modifyApplyKnockbackArgs") && x.desc.equals("(Lnet/minecraft/world/entity/LivingEntity;DDD)V")).findFirst().orElseThrow();
            MethodInsnNode invoke=null;
            for(AbstractInsnNode i:m.instructions)if(i instanceof MethodInsnNode call && call.owner.equals("net/minecraft/world/entity/LivingEntity") && call.desc.equals("(DDD)V")) {
                if(invoke!=null)throw new IllegalArgumentException("Multiple knockback calls");invoke=call;
            }
            if(invoke==null)throw new IllegalArgumentException("Missing original knockback call");
            // Original tail: instance.knockback(modified, x, z). Preserve the
            // complete preceding damage-source/config calculation, returning
            // only its strength so another mod can own the actual operation.
            int[] slots={6,4,8,1};int[] loads={DLOAD,DLOAD,DLOAD,ALOAD};
            AbstractInsnNode cursor=invoke.getPrevious();
            for(int j=0;j<slots.length;j++) {
                while(cursor!=null && cursor.getOpcode()<0)cursor=cursor.getPrevious();
                if(!(cursor instanceof VarInsnNode v) || v.var!=slots[j] || v.getOpcode()!=loads[j])throw new IllegalArgumentException("Unexpected knockback tail");
                AbstractInsnNode previous=cursor.getPrevious();m.instructions.remove(cursor);cursor=previous;
            }
            m.instructions.set(invoke,new VarInsnNode(DLOAD,8));
            Map<Integer,Integer> locals=Map.of(0,0,2,1,8,3,10,5);
            for(AbstractInsnNode i:m.instructions) {
                if(i instanceof VarInsnNode v) {
                    if(!locals.containsKey(v.var))throw new IllegalArgumentException("Unexpected live gun local "+v.var);
                    v.var=locals.get(v.var);
                } else if(i instanceof FrameNode frame) {
                    if(frame.type!=F_NEW)throw new IllegalArgumentException("Expected expanded frame");
                    List<Object> mapped=new ArrayList<>();int slot=0;
                    for(Object entry:frame.local) {
                        if(locals.containsKey(slot))mapped.add(entry);
                        else if(slot!=1 && slot!=4 && slot!=6)throw new IllegalArgumentException("Unexpected frame local "+slot);
                        slot+=(entry.equals(DOUBLE)||entry.equals(LONG))?2:1;
                    }
                    frame.local=mapped;
                } else if(i.getOpcode()==RETURN)m.instructions.set(i,new InsnNode(DRETURN));
            }
            if(m.localVariables!=null) {
                m.localVariables.removeIf(v -> !locals.containsKey(v.index));
                for(LocalVariableNode v:m.localVariables)v.index=locals.get(v.index);
            }
            AnnotationNode injection=m.visibleAnnotations.stream().filter(a -> a.desc.equals("Lorg/spongepowered/asm/mixin/injection/Redirect;")).findFirst().orElseThrow();
            injection.desc="Lorg/spongepowered/asm/mixin/injection/ModifyArg;";
            for(int j=injection.values.size()-2;j>=0;j-=2)if(injection.values.get(j).equals("require")) {injection.values.remove(j+1);injection.values.remove(j);}
            // This variant is selected only with Mine and Slash. Its redirect
            // supplies the victim as argument zero, so strength is argument one.
            injection.values.add("index");injection.values.add(1);injection.values.add("require");injection.values.add(1);
            m.desc="(D)D";m.signature=null;m.maxLocals=7;
            // Keep the damage-source capture early. Mixin redirects rewrite the
            // invocation descriptor before the argument modifier is applied.
            AnnotationNode mixin=c.invisibleAnnotations.stream().filter(a -> a.desc.equals("Lorg/spongepowered/asm/mixin/Mixin;")).findFirst().orElseThrow();
            if(mixin.values.contains("priority"))throw new IllegalArgumentException("Review nondefault original gun priority");
            mixin.values.add("priority");mixin.values.add(1100);changed=true;
        }
        if(modes.contains("client-setup-queue")) {
            if(!c.name.equals("com/userofbricks/expanded_combat/ExpandedCombat"))throw new IllegalArgumentException("Unexpected client setup class");
            String event="net/minecraftforge/fml/event/lifecycle/FMLClientSetupEvent";
            String desc="(L"+event+";)V";
            MethodNode original=c.methods.stream().filter(m -> m.name.equals("clientSetup") && m.desc.equals(desc)).findFirst().orElseThrow();
            if((original.access&ACC_STATIC)!=0)throw new IllegalArgumentException("Expected instance client setup");
            MethodNode wrapper=new MethodNode(original.access,"clientSetup",desc,null,null);
            wrapper.visibleAnnotations=original.visibleAnnotations;wrapper.invisibleAnnotations=original.invisibleAnnotations;
            original.visibleAnnotations=null;original.invisibleAnnotations=null;
            original.name="ahcompat$clientSetupOnMainThread";
            original.desc="(L"+c.name+";L"+event+";)V";
            original.access=ACC_PRIVATE|ACC_STATIC|ACC_SYNTHETIC;
            wrapper.instructions.add(new VarInsnNode(ALOAD,1));
            wrapper.instructions.add(new VarInsnNode(ALOAD,0));wrapper.instructions.add(new VarInsnNode(ALOAD,1));
            wrapper.instructions.add(new InvokeDynamicInsnNode("run","(L"+c.name+";L"+event+";)Ljava/lang/Runnable;",
                new Handle(H_INVOKESTATIC,"java/lang/invoke/LambdaMetafactory","metafactory",
                    "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite;",false),
                Type.getMethodType("()V"),new Handle(H_INVOKESTATIC,c.name,original.name,original.desc,false),Type.getMethodType("()V")));
            wrapper.instructions.add(new MethodInsnNode(INVOKEVIRTUAL,event,"enqueueWork","(Ljava/lang/Runnable;)Ljava/util/concurrent/CompletableFuture;",false));
            wrapper.instructions.add(new InsnNode(POP));wrapper.instructions.add(new InsnNode(RETURN));
            c.methods.add(wrapper);changed=true;
        }
        if(modes.contains("spartan-config-lock")) {
            if(!c.name.equals("com/oblivioussp/spartanweaponry/util/Config"))throw new IllegalArgumentException("Unexpected config class");
            MethodNode callback=c.methods.stream().filter(m -> m.name.equals("onConfigLoad") && m.desc.equals("(Lnet/minecraftforge/fml/event/config/ModConfigEvent;)V")).findFirst().orElseThrow();
            if((callback.access&ACC_STATIC)==0)throw new IllegalArgumentException("Expected static config callback");
            callback.access|=ACC_SYNCHRONIZED;changed=true;
        }
        Set<String> configDescriptors = new HashSet<>();
        Set<String> resourceFactories = new HashSet<>();
        for (MethodNode m : new ArrayList<>(c.methods)) {
            for (AbstractInsnNode i : m.instructions) {
                if (!(i instanceof MethodInsnNode call)) continue;
                if(modes.contains("player-skin") && call.owner.equals("net/minecraftforge/client/event/EntityRenderersEvent$AddLayers")
                    && call.name.equals("getPlayerSkin") && call.desc.equals("(Ljava/lang/String;)Lnet/minecraft/client/renderer/entity/EntityRenderer;")) {
                    call.name="getSkin";call.desc="(Ljava/lang/String;)Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;";changed=true;
                }
                if (modes.contains("constructor") && call.owner.equals(CONTEXT) && call.name.equals("registerConfig")) {
                    if (!call.desc.equals("(Lnet/minecraftforge/fml/config/ModConfig$Type;Lnet/minecraftforge/fml/config/IConfigSpec;)V")
                        && !call.desc.equals("(Lnet/minecraftforge/fml/config/ModConfig$Type;Lnet/minecraftforge/fml/config/IConfigSpec;Ljava/lang/String;)V"))
                        throw new IllegalArgumentException("Unknown registerConfig overload " + call.desc);
                    String desc=call.desc; configDescriptors.add(desc);
                    call.setOpcode(INVOKESTATIC); call.owner=c.name; call.name="ahcompat$registerConfig";
                    call.desc="(L"+CONTEXT+";"+desc.substring(1); call.itf=false; changed=true;
                }
                if (modes.contains("resource") && call.getOpcode() == INVOKESTATIC
                    && call.owner.equals(RESOURCE) && call.name.equals("fromNamespaceAndPath")
                    && call.desc.equals("(Ljava/lang/String;Ljava/lang/String;)L" + RESOURCE + ";")) {
                    call.owner = c.name; call.name = "ahcompat$resourceLocation";
                    resource = changed = true;
                }
                if (modes.contains("resource") && call.getOpcode()==INVOKESTATIC && call.owner.equals(RESOURCE)
                    && (call.name.equals("parse") || call.name.equals("withDefaultNamespace"))
                    && call.desc.equals("(Ljava/lang/String;)L"+RESOURCE+";")) {
                    resourceFactories.add(call.name);call.owner=c.name;call.name="ahcompat$"+call.name;changed=true;
                }
                if (modes.contains("renderer") && call.owner.equals("net/minecraftforge/client/event/EntityRenderersEvent$AddLayers")
                    && call.name.equals("getRenderer")
                    && call.desc.equals("(Lnet/minecraft/world/entity/EntityType;)Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;")) {
                    call.setOpcode(INVOKESTATIC);
                    call.desc = "(L" + call.owner + ";" + call.desc.substring(1);
                    call.owner = c.name; call.name = "ahcompat$livingRenderer"; call.itf = false;
                    renderer = changed = true;
                }
            }
        }
        for(String factory:resourceFactories) {
            MethodNode m=new MethodNode(ACC_PUBLIC|ACC_STATIC|ACC_SYNTHETIC,"ahcompat$"+factory,"(Ljava/lang/String;)L"+RESOURCE+";",null,null);
            m.instructions.add(new TypeInsnNode(NEW,RESOURCE));m.instructions.add(new InsnNode(DUP));
            if(factory.equals("withDefaultNamespace"))m.instructions.add(new LdcInsnNode("minecraft"));
            m.instructions.add(new VarInsnNode(ALOAD,0));
            m.instructions.add(new MethodInsnNode(INVOKESPECIAL,RESOURCE,"<init>",factory.equals("parse")?"(Ljava/lang/String;)V":"(Ljava/lang/String;Ljava/lang/String;)V",false));
            m.instructions.add(new InsnNode(ARETURN));c.methods.add(m);
        }
        for (String desc : configDescriptors) {
            MethodNode m=new MethodNode(ACC_PUBLIC|ACC_STATIC|ACC_SYNTHETIC,"ahcompat$registerConfig","(L"+CONTEXT+";"+desc.substring(1),null,null);
            String active="net/minecraftforge/fml/ModLoadingContext";
            m.instructions.add(new MethodInsnNode(INVOKESTATIC,active,"get","()L"+active+";",false));
            int index=1;
            for (Type t:Type.getArgumentTypes(desc)) {m.instructions.add(new VarInsnNode(t.getOpcode(ILOAD),index));index+=t.getSize();}
            m.instructions.add(new MethodInsnNode(INVOKEVIRTUAL,active,"registerConfig",desc,false));
            m.instructions.add(new InsnNode(RETURN));c.methods.add(m);
        }
        if (resource) {
            MethodNode m = new MethodNode(ACC_PUBLIC|ACC_STATIC|ACC_SYNTHETIC, "ahcompat$resourceLocation",
                "(Ljava/lang/String;Ljava/lang/String;)L" + RESOURCE + ";", null, null);
            m.instructions.add(new TypeInsnNode(NEW, RESOURCE)); m.instructions.add(new InsnNode(DUP));
            m.instructions.add(new VarInsnNode(ALOAD, 0)); m.instructions.add(new VarInsnNode(ALOAD, 1));
            m.instructions.add(new MethodInsnNode(INVOKESPECIAL, RESOURCE, "<init>", "(Ljava/lang/String;Ljava/lang/String;)V", false));
            m.instructions.add(new InsnNode(ARETURN)); c.methods.add(m);
        }
        if (renderer) {
            String event = "net/minecraftforge/client/event/EntityRenderersEvent$AddLayers";
            String result = "net/minecraft/client/renderer/entity/LivingEntityRenderer";
            MethodNode m = new MethodNode(ACC_PUBLIC|ACC_STATIC|ACC_SYNTHETIC, "ahcompat$livingRenderer",
                "(L" + event + ";Lnet/minecraft/world/entity/EntityType;)L" + result + ";", null, null);
            LabelNode start = new LabelNode(), end = new LabelNode(), handler = new LabelNode();
            m.tryCatchBlocks.add(new TryCatchBlockNode(start, end, handler, "java/lang/ClassCastException"));
            m.instructions.add(start); m.instructions.add(new VarInsnNode(ALOAD,0)); m.instructions.add(new VarInsnNode(ALOAD,1));
            m.instructions.add(new MethodInsnNode(INVOKEVIRTUAL,event,"getRenderer","(Lnet/minecraft/world/entity/EntityType;)L"+result+";",false));
            m.instructions.add(end); m.instructions.add(new InsnNode(ARETURN)); m.instructions.add(handler);
            m.instructions.add(new FrameNode(F_SAME1,0,null,1,new Object[]{"java/lang/ClassCastException"}));
            m.instructions.add(new InsnNode(POP)); m.instructions.add(new InsnNode(ACONST_NULL)); m.instructions.add(new InsnNode(ARETURN));
            c.methods.add(m);
        }
        boolean mod = c.visibleAnnotations != null && c.visibleAnnotations.stream().anyMatch(a -> a.desc.equals("Lnet/minecraftforge/fml/common/Mod;"));
        if (modes.contains("constructor") && mod && c.methods.stream().noneMatch(m -> m.name.equals("<init>") && m.desc.equals("()V"))) {
            String desc = "(L"+CONTEXT+";)V";
            if (c.methods.stream().noneMatch(m -> m.name.equals("<init>") && m.desc.equals(desc)))
                throw new IllegalArgumentException("Unsupported constructor: " + c.name);
            MethodNode m = new MethodNode(ACC_PUBLIC, "<init>", "()V", null, null);
            m.instructions.add(new VarInsnNode(ALOAD,0));
            m.instructions.add(new MethodInsnNode(INVOKESTATIC,CONTEXT,"get","()L"+CONTEXT+";",false));
            m.instructions.add(new MethodInsnNode(INVOKESPECIAL,c.name,"<init>",desc,false));
            m.instructions.add(new InsnNode(RETURN)); c.methods.add(m); changed = true;
        }
        if (changed) {
            ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
            c.accept(writer); Files.write(Path.of(args[1]),writer.toByteArray());
            System.out.println(c.name + " resource=" + resource + " renderer=" + renderer);
        } else Files.write(Path.of(args[1]),Files.readAllBytes(Path.of(args[0])));
    }
}
