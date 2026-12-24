import java.util.*;import java.util.jar.*;import org.objectweb.asm.*;import org.objectweb.asm.tree.*;
public class InspectAddonRedirects {
 static Object get(AnnotationNode a,String k){if(a.values!=null)for(int i=0;i<a.values.size();i+=2)if(a.values.get(i).equals(k))return a.values.get(i+1);return null;}
 static String quote(Object s){return "\""+String.valueOf(s).replace("\\","\\\\").replace("\"","\\\"")+"\"";}
 public static void main(String[] args)throws Exception{
  for(String arg:args)try(var z=new JarFile(arg)){for(var f:Collections.list(z.entries())){if(!f.getName().contains("mixin/")||!f.getName().endsWith(".class"))continue;
   var n=new ClassNode();new ClassReader(z.getInputStream(f).readAllBytes()).accept(n,0);
   for(var m:n.methods)if(m.visibleAnnotations!=null)for(var a:m.visibleAnnotations)if(a.desc.endsWith("/Redirect;")){
    var at=(AnnotationNode)get(a,"at");String target=String.valueOf(get(at,"target"));if(!target.startsWith("L"))continue;
    int semi=target.indexOf(';'),paren=target.indexOf('(');if(paren<0)continue;String owner=target.substring(1,semi),desc=target.substring(paren);int count=0;String callName=null;
    for(var ins:m.instructions.toArray())if(ins instanceof MethodInsnNode call && call.owner.equals(owner)&&call.desc.equals(desc)){count++;callName=call.name;}
    System.out.println("{\"class\":"+quote(n.name)+",\"name\":"+quote(m.name)+",\"descriptor\":"+quote(m.desc)+",\"target\":"+quote(target)+",\"callName\":"+quote(callName)+",\"fallbacks\":"+count+"}");
   }
  }}
 }
}
