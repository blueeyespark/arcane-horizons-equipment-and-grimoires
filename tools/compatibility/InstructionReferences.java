import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import com.google.gson.Gson;

/** Reads instructions only; never defines or initializes addon classes. */
public final class InstructionReferences {
    static List<Map<String,String>> rows=new ArrayList<>();
    static void add(String source,String method,String kind,String owner,String name,String descriptor){
        Map<String,String> row=new TreeMap<>();
        row.put("source",source);row.put("method",method);row.put("kind",kind);
        row.put("owner",owner);row.put("name",name);row.put("descriptor",descriptor);rows.add(row);
    }
    static void handle(String source,String method,Object value){
        if(value instanceof Handle h){
            boolean field=h.getTag()<=Opcodes.H_PUTSTATIC;
            add(source,method,field?"field":"method",h.getOwner(),h.getName(),h.getDesc());
        }else if(value instanceof Type t){
            add(source,method,"type",t.getDescriptor(),"","");
        }else if(value instanceof ConstantDynamic d){
            handle(source,method,d.getBootstrapMethod());
            for(int i=0;i<d.getBootstrapMethodArgumentCount();i++)handle(source,method,d.getBootstrapMethodArgument(i));
        }
    }
    public static void main(String[] args)throws Exception{
        try(ZipFile jar=new ZipFile(args[0])){
            Enumeration<? extends ZipEntry> entries=jar.entries();
            while(entries.hasMoreElements()){
                ZipEntry entry=entries.nextElement();
                if(!entry.getName().endsWith(".class")||entry.getName().startsWith("META-INF/"))continue;
                ClassNode c=new ClassNode();new ClassReader(jar.getInputStream(entry)).accept(c,ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);
                if(c.superName!=null)add(c.name,"<class>","type",c.superName,"","");
                for(String parent:c.interfaces)add(c.name,"<class>","type",parent,"","");
                for(MethodNode method:c.methods){
                    String caller=method.name+method.desc;
                    for(AbstractInsnNode instruction:method.instructions){
                        if(instruction instanceof MethodInsnNode call)add(c.name,caller,"method",call.owner,call.name,call.desc);
                        else if(instruction instanceof FieldInsnNode field)add(c.name,caller,"field",field.owner,field.name,field.desc);
                        else if(instruction instanceof TypeInsnNode type)add(c.name,caller,"type",type.desc,"","");
                        else if(instruction instanceof LdcInsnNode ldc)handle(c.name,caller,ldc.cst);
                        else if(instruction instanceof InvokeDynamicInsnNode dynamic){
                            handle(c.name,caller,dynamic.bsm);
                            for(Object value:dynamic.bsmArgs)handle(c.name,caller,value);
                        }
                    }
                }
            }
        }
        Files.writeString(Path.of(args[1]),new Gson().toJson(rows));
    }
}
