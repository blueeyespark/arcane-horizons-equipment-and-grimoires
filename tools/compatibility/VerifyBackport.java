import java.util.jar.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;

/** Verify bytecode stack/type consistency without initializing any addon. */
public final class VerifyBackport {
    public static void main(String[] args) throws Exception {
        int classes=0,methods=0;
        for (String path:args) try(JarFile jar=new JarFile(path)) {
            for (var entry:java.util.Collections.list(jar.entries())) {
                if (!entry.getName().endsWith(".class")) continue;
                ClassNode c=new ClassNode();new ClassReader(jar.getInputStream(entry)).accept(c,ClassReader.EXPAND_FRAMES);
                for(MethodNode m:c.methods) {
                    if ((m.access&(Opcodes.ACC_ABSTRACT|Opcodes.ACC_NATIVE))!=0)continue;
                    try {new Analyzer<BasicValue>(new BasicVerifier()).analyze(c.name,m);}
                    catch(Exception e){throw new IllegalStateException(path+" :: "+c.name+"."+m.name+m.desc,e);}
                    methods++;
                }
                classes++;
            }
        }
        System.out.println("Verified stack/type consistency: "+classes+" classes; "+methods+" methods. Runtime linkage remains a separate check.");
    }
}
