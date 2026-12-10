import java.lang.reflect.*;
import java.util.*;
import java.util.jar.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Compare the generated helpers with the real old-Minecraft constructors. */
public final class NativeResourceBackportCheck extends ClassLoader implements Opcodes {
    private static String outcome(Executable executable,Object...args) throws Exception {
        try {
            Object result=executable instanceof Method m?m.invoke(null,args):((Constructor<?>)executable).newInstance(args);
            return "value:"+result;
        } catch(InvocationTargetException e) {
            return "exception:"+e.getCause().getClass().getName()+":"+e.getCause().getMessage();
        }
    }
    public static void main(String[] args) throws Exception {
        ClassNode fixture=new ClassNode();fixture.version=V17;fixture.access=ACC_PUBLIC;
        fixture.name="ahcompat/verification/ResourceHelpers";fixture.superName="java/lang/Object";
        Set<String> names=new HashSet<>();
        for(String path:args)try(JarFile jar=new JarFile(path)) {
            for(var entry:Collections.list(jar.entries())) {
                if(!entry.getName().endsWith(".class"))continue;
                ClassNode c=new ClassNode();new ClassReader(jar.getInputStream(entry)).accept(c,0);
                for(MethodNode m:c.methods)
                    if(Set.of("ahcompat$resourceLocation","ahcompat$parse","ahcompat$withDefaultNamespace").contains(m.name) && names.add(m.name))fixture.methods.add(m);
            }
        }
        if(names.size()!=3)throw new AssertionError("Expected all three real generated helpers: "+names);
        ClassWriter writer=new ClassWriter(0);fixture.accept(writer);byte[] bytes=writer.toByteArray();
        Class<?> helper=new NativeResourceBackportCheck().defineClass("ahcompat.verification.ResourceHelpers",bytes,0,bytes.length);
        Class<?> nativeId=Class.forName("net.minecraft.resources.ResourceLocation");
        Constructor<?> pair=nativeId.getConstructor(String.class,String.class),single=nativeId.getConstructor(String.class);
        Method from=helper.getMethod("ahcompat$resourceLocation",String.class,String.class),parse=helper.getMethod("ahcompat$parse",String.class),defaults=helper.getMethod("ahcompat$withDefaultNamespace",String.class);
        int checks=0;
        for(String[] input:new String[][]{{"minecraft","stone"},{"addon","spells/fire"},{"UPPER","stone"},{"addon","bad path"},{"addon","a:b"},{"","stone"}}) {
            if(!outcome(pair,(Object[])input).equals(outcome(from,(Object[])input)))throw new AssertionError(Arrays.toString(input));checks++;
        }
        for(String input:new String[]{"stone","addon:fire","minecraft:block/stone","UPPER:stone","bad path",":stone","addon:a:b",""}) {
            if(!outcome(single,input).equals(outcome(parse,input)))throw new AssertionError("parse: "+input);checks++;
            if(!outcome(pair,"minecraft",input).equals(outcome(defaults,input)))throw new AssertionError("default namespace: "+input);checks++;
        }
        System.out.println(checks+" real-native ResourceLocation behavior checks passed, including invalid IDs and namespace distinctions.");
    }
}
