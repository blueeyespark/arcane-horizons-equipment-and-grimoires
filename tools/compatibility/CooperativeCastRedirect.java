import java.nio.file.*;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Isolated proof transform: retain native handler branches/scopes, delegate fallbacks. */
public final class CooperativeCastRedirect implements Opcodes {
    private static final String OP="com/llamalad7/mixinextras/injector/wrapoperation/Operation";
    private static final String WRAP="Lcom/llamalad7/mixinextras/injector/wrapoperation/WrapOperation;";
    private static int width(Object type){return type.equals(LONG)||type.equals(DOUBLE)?2:1;}
    private static void insertFrame(FrameNode frame,int slot) {
        if(frame.type!=F_NEW)throw new IllegalStateException("Expanded frames required");
        int cursor=0,index=0;
        while(index<frame.local.size()&&cursor<slot)cursor+=width(frame.local.get(index++));
        if(cursor>slot)throw new IllegalStateException("Operation bisects a wide local");
        while(cursor<slot){frame.local.add(TOP);index++;cursor++;}
        frame.local.add(index,OP);
    }
    private static void box(InsnList code,Type type) {
        String owner=switch(type.getSort()) {
            case Type.BOOLEAN -> "java/lang/Boolean"; case Type.INT -> "java/lang/Integer";
            case Type.FLOAT -> "java/lang/Float"; case Type.DOUBLE -> "java/lang/Double";
            case Type.LONG -> "java/lang/Long"; default -> null;
        };
        if(owner!=null)code.add(new MethodInsnNode(INVOKESTATIC,owner,"valueOf","("+type.getDescriptor()+")L"+owner+";",false));
        else if(type.getSort()!=Type.OBJECT&&type.getSort()!=Type.ARRAY)throw new IllegalStateException("Unsupported primitive");
    }
    private static MethodNode helper(String name,Type[] inputs,Type result) {
        Type[] parameters=Arrays.copyOf(inputs,inputs.length+1);parameters[inputs.length]=Type.getObjectType(OP);
        MethodNode method=new MethodNode(ASM9,ACC_PRIVATE|ACC_STATIC|ACC_SYNTHETIC,name,Type.getMethodDescriptor(result,parameters),null,null);
        method.visibleAnnotations=new ArrayList<>();method.visibleAnnotations.add(new AnnotationNode("Lorg/spongepowered/asm/mixin/Unique;"));
        int slot=0;for(Type type:inputs)slot+=type.getSize();
        InsnList code=method.instructions;code.add(new VarInsnNode(ALOAD,slot));
        code.add(new LdcInsnNode(inputs.length));code.add(new TypeInsnNode(ANEWARRAY,"java/lang/Object"));
        slot=0;
        for(int i=0;i<inputs.length;i++) {
            code.add(new InsnNode(DUP));code.add(new LdcInsnNode(i));
            code.add(new VarInsnNode(inputs[i].getOpcode(ILOAD),slot));box(code,inputs[i]);code.add(new InsnNode(AASTORE));slot+=inputs[i].getSize();
        }
        code.add(new MethodInsnNode(INVOKEINTERFACE,OP,"call","([Ljava/lang/Object;)Ljava/lang/Object;",true));
        if(result.getSort()==Type.VOID){code.add(new InsnNode(POP));code.add(new InsnNode(RETURN));}
        else if(result.getSort()==Type.BOOLEAN||result.getSort()==Type.INT) {
            String owner=result.getSort()==Type.BOOLEAN?"java/lang/Boolean":"java/lang/Integer";
            code.add(new TypeInsnNode(CHECKCAST,owner));code.add(new MethodInsnNode(INVOKEVIRTUAL,owner,result.getSort()==Type.BOOLEAN?"booleanValue":"intValue","()"+result.getDescriptor(),false));
            code.add(new InsnNode(IRETURN));
        } else throw new IllegalStateException("Unexpected casting return type");
        return method;
    }
    public static void main(String[] args)throws Exception {
        if(args.length!=3)throw new IllegalArgumentException("input output comma-separated exact handlers");
        Set<String> wanted=new HashSet<>(List.of(args[2].split(",")));int changed=0;
        ClassNode node=new ClassNode();new ClassReader(Files.readAllBytes(Path.of(args[0]))).accept(node,ClassReader.EXPAND_FRAMES);
        for(MethodNode method:new ArrayList<>(node.methods))if(wanted.contains(method.name)) {
            List<AnnotationNode> annotations=new ArrayList<>();
            if(method.visibleAnnotations!=null)annotations.addAll(method.visibleAnnotations);
            if(method.invisibleAnnotations!=null)annotations.addAll(method.invisibleAnnotations);
            AnnotationNode redirect=annotations.stream().filter(a->a.desc.equals("Lorg/spongepowered/asm/mixin/injection/Redirect;")).findFirst().orElseThrow();
            AnnotationNode at=(AnnotationNode)redirect.values.get(redirect.values.indexOf("at")+1);
            String target=(String)at.values.get(at.values.indexOf("target")+1);
            int semi=target.indexOf(';'),paren=target.indexOf('(');
            String owner=target.substring(1,semi),name=target.substring(semi+1,paren),desc=target.substring(paren);
            List<MethodInsnNode> calls=new ArrayList<>();
            for(AbstractInsnNode i:method.instructions)if(i instanceof MethodInsnNode call&&call.owner.equals(owner)&&call.name.equals(name)&&call.desc.equals(desc))calls.add(call);
            if(calls.isEmpty())throw new IllegalStateException("Native fallback missing: "+method.name);
            boolean isStatic=calls.get(0).getOpcode()==INVOKESTATIC;
            List<Type> inputs=new ArrayList<>();if(!isStatic)inputs.add(Type.getObjectType(owner));inputs.addAll(List.of(Type.getArgumentTypes(desc)));
            Type[] original=Type.getArgumentTypes(method.desc);if(original.length<inputs.size())throw new IllegalStateException("Handler prefix too short");
            for(int i=0;i<inputs.size();i++)if(!original[i].equals(inputs.get(i)))throw new IllegalStateException("Handler prefix differs");
            int opSlot=(method.access&ACC_STATIC)!=0?0:1;for(Type type:inputs)opSlot+=type.getSize();
            for(AbstractInsnNode i:method.instructions) {
                if(i instanceof VarInsnNode var&&var.var>=opSlot)var.var++;
                if(i instanceof IincInsnNode increment&&increment.var>=opSlot)increment.var++;
                if(i instanceof FrameNode frame)insertFrame(frame,opSlot);
            }
            if(method.localVariables!=null)for(LocalVariableNode local:method.localVariables)if(local.index>=opSlot)local.index++;
            if(method.visibleLocalVariableAnnotations!=null||method.invisibleLocalVariableAnnotations!=null)throw new IllegalStateException("Review local type annotations");
            List<Type> extended=new ArrayList<>(List.of(original));extended.add(inputs.size(),Type.getObjectType(OP));
            method.desc=Type.getMethodDescriptor(Type.getReturnType(method.desc),extended.toArray(Type[]::new));method.signature=null;
            method.parameters=null;method.visibleParameterAnnotations=null;method.invisibleParameterAnnotations=null;
            redirect.desc=WRAP;
            String helperName="ah$cooperative$"+method.name.replace('$','_');
            MethodNode helper=helper(helperName,inputs.toArray(Type[]::new),Type.getReturnType(desc));node.methods.add(helper);
            for(MethodInsnNode call:calls) {
                if((call.getOpcode()==INVOKESTATIC)!=isStatic)throw new IllegalStateException("Mixed invocation kinds");
                method.instructions.insertBefore(call,new VarInsnNode(ALOAD,opSlot));
                method.instructions.set(call,new MethodInsnNode(INVOKESTATIC,node.name,helperName,helper.desc,false));
            }
            method.maxLocals++;changed++;
            System.out.println(method.name+": retained branches and "+method.tryCatchBlocks.size()+" exception scopes; delegated "+calls.size()+" native fallback call(s)");
        }
        if(changed!=wanted.size())throw new IllegalStateException("Missing requested handlers");
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);Files.write(Path.of(args[1]),writer.toByteArray());
    }
}
