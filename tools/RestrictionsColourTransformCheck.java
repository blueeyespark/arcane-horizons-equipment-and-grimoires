import java.nio.file.*;
import java.util.jar.*;
import javax.script.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.openjdk.nashorn.api.scripting.NashornScriptEngineFactory;

/** Exact-original structural acceptance; no provider file is modified. */
public class RestrictionsColourTransformCheck {
    static byte[] bytes(ClassNode node) { var out=new ClassWriter(0);node.accept(out);return out.toByteArray(); }
    static ClassNode read(byte[] raw) { var node=new ClassNode();new ClassReader(raw).accept(node,0);return node; }
    static int count(ClassNode node,String owner,String name) {
        int count=0;for(var m:node.methods)for(var i:m.instructions)if(i instanceof MethodInsnNode call && call.owner.equals(owner)&&call.name.equals(name))count++;return count;
    }
    public static void main(String[] args) throws Exception {
        byte[] original;try(var jar=new JarFile(args[0])) {original=jar.getInputStream(jar.getJarEntry("com/relimer/ironsrestrictions/util/SchoolContainer.class")).readAllBytes();}
        var engine=new NashornScriptEngineFactory().getScriptEngine();engine.eval(Files.readString(Path.of(args[1])));
        engine.eval("var selected=initializeCoreMod().restrictions_colour;");
        var node=read(original);engine.put("candidate",node);engine.eval("selected.transformer(candidate)");
        String helper="com/blueeyespark/schoolequipment/compat/RestrictionsRecipeCompatibility";
        if(count(node,helper,"displayColourOrDefault")!=1||count(node,"java/util/Objects","requireNonNull")!=0)throw new AssertionError("Exact colour hook not applied");
        var repaired=bytes(node);engine.eval("selected.transformer(candidate)");if(!java.util.Arrays.equals(repaired,bytes(node)))throw new AssertionError("Repeated transform changed output");
        // Restoring just this call must reproduce the complete input class.
        for(var m:node.methods)for(var i:m.instructions)if(i instanceof MethodInsnNode c && c.owner.equals(helper)&&c.name.equals("displayColourOrDefault")){c.owner="java/util/Objects";c.name="requireNonNull";}
        if(!java.util.Arrays.equals(bytes(read(original)),bytes(node)))throw new AssertionError("Unrelated provider behavior changed");
        var unsupported=read(original);for(var m:unsupported.methods)if(m.name.equals("getSchoolColour"))m.name="unknownColourApi";
        byte[] before=bytes(unsupported);engine.put("candidate",unsupported);engine.eval("selected.transformer(candidate)");
        if(!java.util.Arrays.equals(before,bytes(unsupported)))throw new AssertionError("Unsupported API shape changed");
        System.out.println("PASS: exact-original hook, repeat stability, unrelated bytecode preservation, unsupported-shape guard");
    }
}
