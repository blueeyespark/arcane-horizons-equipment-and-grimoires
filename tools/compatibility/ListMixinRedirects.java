package com.blueeyespark.tools;

import com.google.gson.Gson;
import java.nio.file.*;
import java.util.*;
import java.util.jar.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Read-only collision leads; no addon class is defined or executed. */
public final class ListMixinRedirects {
    static Object value(AnnotationNode a,String key) {
        if(a!=null&&a.values!=null)for(int i=0;i<a.values.size();i+=2)if(a.values.get(i).equals(key))return a.values.get(i+1);
        return null;
    }
    static List<AnnotationNode> annotations(List<AnnotationNode> a,List<AnnotationNode> b) {
        var out=new ArrayList<AnnotationNode>();if(a!=null)out.addAll(a);if(b!=null)out.addAll(b);return out;
    }
    public static void main(String[] args)throws Exception {
        var rows=new ArrayList<Map<String,Object>>();
        try(var files=Files.list(Path.of(args[0]))) {
            for(Path path:files.filter(p->p.toString().endsWith(".jar")).sorted().toList())try(JarFile jar=new JarFile(path.toFile())) {
                for(var e:Collections.list(jar.entries())) {
                    if(!e.getName().endsWith(".class")||!e.getName().toLowerCase().contains("mixin"))continue;
                    ClassNode node=new ClassNode();new ClassReader(jar.getInputStream(e)).accept(node,ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);
                    AnnotationNode mixin=annotations(node.visibleAnnotations,node.invisibleAnnotations).stream().filter(a->a.desc.equals("Lorg/spongepowered/asm/mixin/Mixin;")).findFirst().orElse(null);
                    if(mixin==null)continue;
                    Object targets=value(mixin,"value");if(targets==null)targets=value(mixin,"targets");
                    if(!(targets instanceof List<?> targetList))continue;
                    for(MethodNode method:node.methods)for(AnnotationNode annotation:annotations(method.visibleAnnotations,method.invisibleAnnotations)) {
                        if(!annotation.desc.equals("Lorg/spongepowered/asm/mixin/injection/Redirect;"))continue;
                        Object atValue=value(annotation,"at");if(!(atValue instanceof AnnotationNode at)||!"INVOKE".equals(value(at,"value")))continue;
                        Object selectors=value(annotation,"method");if(!(selectors instanceof List<?> methods))continue;
                        for(Object target:targetList)for(Object selector:methods) {
                            String owner=target instanceof Type type?type.getClassName():String.valueOf(target);String name=String.valueOf(selector).split("\\(",2)[0];
                            var row=new LinkedHashMap<String,Object>();row.put("jar",path.getFileName().toString());row.put("mixin",node.name);row.put("handler",method.name);row.put("descriptor",method.desc);row.put("owner",owner);row.put("method",name);row.put("at",value(at,"target"));row.put("ordinal",value(at,"ordinal"));rows.add(row);
                        }
                    }
                }
            }
        }
        Files.writeString(Path.of(args[1]),new Gson().toJson(rows));System.out.println("Read "+rows.size()+" native redirect declarations without executing providers.");
    }
}
