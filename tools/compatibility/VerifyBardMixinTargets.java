import java.util.*;
import java.util.jar.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Check caller instructions and handler staticness against the real upstream addon before launch. */
public final class VerifyBardMixinTargets {
    private static Object value(AnnotationNode annotation,String key) {
        for(int i=0;annotation.values!=null&&i<annotation.values.size();i+=2)
            if(annotation.values.get(i).equals(key))return annotation.values.get(i+1);
        return null;
    }
    private static ClassNode read(JarFile jar,String path) throws Exception {
        ClassNode node=new ClassNode();new ClassReader(jar.getInputStream(jar.getJarEntry(path))).accept(node,0);return node;
    }
    public static void main(String[] args) throws Exception {
        if(args.length!=2)throw new IllegalArgumentException("Expected shared product jar and original Bard jar");
        int checks=0;
        Map<String,Integer> contexts=new HashMap<>();
        try(JarFile product=new JarFile(args[0]);JarFile addon=new JarFile(args[1])) {
            for(String mixinName:List.of("BardSoundSchoolRegistryMixin","BardSoundAttributesMixin")) {
                ClassNode mixin=read(product,"com/blueeyespark/schoolequipment/mixin/"+mixinName+".class");
                AnnotationNode config=mixin.invisibleAnnotations.stream().filter(a->a.desc.equals("Lorg/spongepowered/asm/mixin/Mixin;")).findFirst().orElseThrow();
                @SuppressWarnings("unchecked") List<String> targets=(List<String>)value(config,"targets");
                for(String target:targets) {
                    ClassNode nativeClass=read(addon,target.replace('.','/')+".class");
                    for(MethodNode handler:mixin.methods) {
                        List<AnnotationNode> annotations=new ArrayList<>();
                        if(handler.visibleAnnotations!=null)annotations.addAll(handler.visibleAnnotations);
                        if(handler.invisibleAnnotations!=null)annotations.addAll(handler.invisibleAnnotations);
                        for(AnnotationNode redirect:annotations)if(redirect.desc.equals("Lorg/spongepowered/asm/mixin/injection/Redirect;")) {
                            @SuppressWarnings("unchecked") List<String> selectors=(List<String>)value(redirect,"method");
                            AnnotationNode at=(AnnotationNode)value(redirect,"at");String wanted=(String)value(at,"target");
                            for(String selector:selectors) {
                                List<MethodNode> methods=nativeClass.methods.stream().filter(m->m.name.equals(selector)).toList();
                                if(methods.isEmpty())continue;
                                if(methods.size()!=1)throw new IllegalStateException("Ambiguous native method "+target+"."+selector);
                                MethodNode method=methods.get(0);int matches=0,superIndex=-1,targetIndex=-1,index=0;
                                for(AbstractInsnNode instruction:method.instructions) {
                                    if(instruction instanceof MethodInsnNode call) {
                                        if(call.getOpcode()==Opcodes.INVOKESPECIAL&&call.name.equals("<init>")&&call.owner.equals(nativeClass.superName))superIndex=index;
                                        if(wanted.equals("L"+call.owner+";"+call.name+call.desc)){matches++;targetIndex=index;}
                                    } else if(instruction instanceof FieldInsnNode field&&wanted.equals("L"+field.owner+";"+field.name+":"+field.desc)) {matches++;targetIndex=index;}
                                    index++;
                                }
                                if(matches==0)continue;
                                if(matches!=1)throw new IllegalStateException("Expected one native instruction for "+target+"."+selector+": "+wanted);
                                boolean expectedStatic=(method.access&Opcodes.ACC_STATIC)!=0;
                                if(method.name.equals("<init>")) {
                                    if(superIndex<0)throw new IllegalStateException("Constructor delegation needs review");
                                    expectedStatic=targetIndex<superIndex;
                                }
                                if(((handler.access&Opcodes.ACC_STATIC)!=0)!=expectedStatic)
                                    throw new IllegalStateException("Handler staticness differs from actual native injection context: "+mixinName+"."+handler.name);
                                checks++;
                                contexts.merge(handler.name,1,Integer::sum);
                            }
                        }
                    }
                }
            }
        }
        if(checks!=7)throw new IllegalStateException("Expected seven caller/handler checks, got "+checks);
        Map<String,Integer> expected=Map.of("ah$nativeSoundResource",3,"ah$nativeResourceLocation",2,
            "ah$nativeStaticResourceLocation",1,"ah$nativeSoundPower",1);
        if(!contexts.equals(expected))throw new IllegalStateException("Native injection contexts changed: "+contexts);
        System.out.println("PASS 7 native Bard instruction and handler-context checks against the original addon.");
    }
}
