import java.nio.file.*;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Read actual native exports; do not substitute fixtures for mixin composition. */
public final class VerifyCastingComposition {
    public static void main(String[] args)throws Exception {
        Path root=Path.of(args[0]);
        boolean ticksOnly=args.length>1&&args[1].equals("--world-ticks-only");
        if(!ticksOnly) {
        check(root,"io/redspace/ironsspellbooks/api/spells/AbstractSpell","castSpell",
            List.of("wrapOnCast","apprentice_codex$wrapSpellgunPowerOverride"));
        check(root,"io/redspace/ironsspellbooks/api/spells/AbstractSpell","canBeCastedBy",
            List.of("temponottime$useTempoCooldownGate","apprentice_codex$checkCastingCooldown"));
        check(root,"io/redspace/ironsspellbooks/util/TooltipsUtils","formatActiveSpellTooltip",
            List.of("temponottime$showChargeCooldown","apprentice_codex$redirectActiveSpellTooltipCooldown"));
        }
        boolean tenshoOnly=args.length>1&&args[1].equals("--world-ticks-tensho-only");
        if(ticksOnly||tenshoOnly||(args.length>1&&args[1].equals("--world-ticks"))) {
            String owner="net/minecraft/server/level/ServerLevel";
            ClassNode node=new ClassNode();new ClassReader(Files.readAllBytes(root.resolve(owner+".class"))).accept(node,0);
            List<String> entries=node.methods.stream().filter(m->m.desc.equals("(Ljava/util/function/BooleanSupplier;)V")).map(m->m.name).toList();
            if(entries.size()!=1)throw new IllegalStateException("Ambiguous native ServerLevel tick entry: "+entries);
            check(root,owner,entries.get(0),tenshoOnly?List.of("tensho$freezeScheduledSrg"):List.of("orderQuarter$pauseScheduledTicks","tensho$freezeScheduledSrg"));
            System.out.println("PASS native world-tick composition: "+(tenshoOnly?"Tensho pause handler remains":"both pause handlers remain")+" reachable from the transformed ServerLevel tick entry. World tick behavior remains untested.");
        }
        if(!ticksOnly)System.out.println("PASS native casting composition: both addons' cast, cooldown and tooltip handlers remain reachable from the transformed Iron entry points. Gameplay semantics remain untested.");
    }
    private static void check(Path root,String owner,String entry,List<String> required)throws Exception {
        ClassNode node=new ClassNode();new ClassReader(Files.readAllBytes(root.resolve(owner+".class"))).accept(node,0);
        Map<String,MethodNode> methods=new HashMap<>();Deque<MethodNode> queue=new ArrayDeque<>();
        for(MethodNode m:node.methods){methods.put(m.name+m.desc,m);if(m.name.equals(entry))queue.add(m);}
        if(queue.isEmpty())throw new IllegalStateException("Native entry missing: "+entry);
        Set<String> visited=new HashSet<>();
        while(!queue.isEmpty()) {
            MethodNode method=queue.remove();if(!visited.add(method.name+method.desc))continue;
            for(AbstractInsnNode instruction:method.instructions) {
                if(instruction instanceof MethodInsnNode call&&call.owner.equals(owner))add(queue,methods,call.name,call.desc);
                if(instruction instanceof InvokeDynamicInsnNode dynamic)
                    for(Object arg:dynamic.bsmArgs)if(arg instanceof Handle handle&&handle.getOwner().equals(owner))add(queue,methods,handle.getName(),handle.getDesc());
            }
        }
        for(String name:required) {
            boolean found=visited.stream().anyMatch(method->method.contains(name+"("));
            if(!found)throw new IllegalStateException("Native handler disconnected from "+owner+"."+entry+": "+name+"; reachable="+visited);
        }
        System.out.println(entry+": reachable native handlers "+required);
    }
    private static void add(Deque<MethodNode> queue,Map<String,MethodNode> methods,String name,String desc) {
        MethodNode next=methods.get(name+desc);if(next!=null)queue.add(next);
    }
}
