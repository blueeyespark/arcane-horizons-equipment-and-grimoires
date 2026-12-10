import java.nio.file.*;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Inspect the actual transformed addon classes from the native production client. */
public final class VerifyBardComposition {
    private static final String BRIDGE="com/blueeyespark/schoolequipment/compat/BardFamiliarsRegistryBridge";
    public static void main(String[] args) throws Exception {
        if(args.length!=1) throw new IllegalArgumentException("Expected native exported-class directory");
        Path root=Path.of(args[0]);
        for(String spell:List.of("BardInspirationSpell","ManaRegenSpell","ViciousMockerySpell"))
            check(root,"net/chixozhmix/chiarmor/spells/custom/"+spell,"<init>","soundResource",true);
        check(root,"net/chixozhmix/chiarmor/item/BardArmor","<clinit>","soundPower",false);
        System.out.println("PASS actual native Bard composition: three spell constructors and the armor initializer reach the shared registry bridge; native 1.20.1 resource constructors retained.");
    }
    private static void check(Path root,String name,String entry,String bridgeCall,boolean resource) throws Exception {
        ClassNode c=new ClassNode();new ClassReader(Files.readAllBytes(root.resolve(name+".class"))).accept(c,0);
        Map<String,MethodNode> methods=new HashMap<>();
        for(MethodNode m:c.methods) {
            methods.put(m.name+m.desc,m);
            for(AbstractInsnNode instruction:m.instructions) {
                if(instruction instanceof FieldInsnNode field && field.getOpcode()==Opcodes.GETSTATIC
                    && ((field.owner.equals("net/alshanex/alshanex_familiars/registry/AFSchoolRegistry") && field.name.equals("SOUND_RESOURCE"))
                        || (field.owner.equals("net/alshanex/alshanex_familiars/registry/AttributeRegistry") && field.name.equals("SOUND_SPELL_POWER"))))
                    throw new IllegalStateException("Unrepaired old registry read in "+name+"."+m.name);
                if(instruction instanceof MethodInsnNode call && call.owner.equals("net/minecraft/resources/ResourceLocation")
                    && call.name.equals("fromNamespaceAndPath"))
                    throw new IllegalStateException("Non-native resource helper remains in "+name+"."+m.name);
            }
        }
        List<MethodNode> roots=c.methods.stream().filter(m->m.name.equals(entry)).toList();
        if(roots.size()!=1)throw new IllegalStateException("Ambiguous native entry point "+name);
        Set<String> visited=new HashSet<>();Deque<MethodNode> queue=new ArrayDeque<>(roots);
        if(resource)for(MethodNode method:c.methods)if(method.name.equals("<clinit>"))queue.add(method);
        int registryCalls=0,resourceConstructors=0;
        while(!queue.isEmpty()) {
            MethodNode m=queue.remove();if(!visited.add(m.name+m.desc))continue;
            for(AbstractInsnNode instruction:m.instructions)if(instruction instanceof MethodInsnNode call) {
                if(call.owner.equals(BRIDGE)&&call.name.equals(bridgeCall))registryCalls++;
                if(call.owner.equals("net/minecraft/resources/ResourceLocation")&&call.name.equals("<init>")
                    &&call.desc.equals("(Ljava/lang/String;Ljava/lang/String;)V"))resourceConstructors++;
                if(call.owner.equals(c.name)) {
                    MethodNode target=methods.get(call.name+call.desc);if(target!=null)queue.add(target);
                }
            }
        }
        if(registryCalls!=1 || (resource && resourceConstructors!=1))
            throw new IllegalStateException("Shared adapter not reachable exactly once in "+name+": registry="+registryCalls+", resource="+resourceConstructors);
    }
}
