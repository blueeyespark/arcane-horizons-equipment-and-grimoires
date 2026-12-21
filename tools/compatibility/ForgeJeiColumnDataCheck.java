package net.minecraftforge.coremod;
import java.nio.file.*;import java.util.*;import java.util.jar.*;import java.util.function.*;import javax.script.*;import org.objectweb.asm.*;import org.objectweb.asm.tree.*;
import com.blueeyespark.schoolequipment.compat.JeiSnapshotColumns;
import net.minecraft.nbt.CompoundTag;import net.minecraft.core.Holder;
public class ForgeJeiColumnDataCheck {
 static void require(boolean value,String message){if(!value)throw new IllegalStateException(message);}
 static class NativeLoader extends ClassLoader implements AutoCloseable {
  final JarFile jar;final Function<ClassNode,ClassNode> bridge,detached;
  NativeLoader(String archive,Function<ClassNode,ClassNode> bridge,Function<ClassNode,ClassNode> detached)throws Exception{super(ForgeJeiColumnDataCheck.class.getClassLoader());jar=new JarFile(archive);this.bridge=bridge;this.detached=detached;}
  @Override protected Class<?> loadClass(String name,boolean resolve)throws ClassNotFoundException{
   if(!name.startsWith("mezz.jei."))return super.loadClass(name,resolve);
   synchronized(getClassLoadingLock(name)){Class<?> loaded=findLoadedClass(name);if(loaded==null)try{
    var entry=jar.getJarEntry(name.replace('.','/')+".class");if(entry==null)throw new ClassNotFoundException(name);byte[] bytes=jar.getInputStream(entry).readAllBytes();ClassNode node=new ClassNode();new ClassReader(bytes).accept(node,0);
    if(name.endsWith(".NormalizedTypedItemStack"))node=bridge.apply(node);if(name.endsWith(".TypedItemStack"))node=detached.apply(node);
    // The original archive uses SRG names; this standalone fixture's Minecraft classpath is Mojmap.
    // Only translate the vanilla NBT-copy call executed by these real native constructors.
    for(var method:node.methods)for(var instruction=method.instructions.getFirst();instruction!=null;instruction=instruction.getNext())if(instruction instanceof MethodInsnNode call&&call.owner.equals("net/minecraft/nbt/CompoundTag")&&call.name.equals("m_6426_"))call.name="copy";
    ClassWriter writer=new ClassWriter(0);node.accept(writer);bytes=writer.toByteArray();loaded=defineClass(name,bytes,0,bytes.length);
   }catch(ClassNotFoundException e){throw e;}catch(Exception e){throw new ClassNotFoundException(name,e);}if(resolve)resolveClass(loaded);return loaded;}
  }
  public void close()throws Exception{jar.close();}
 }
 public static void main(String[] args)throws Exception{
  require(!JeiSnapshotColumns.snapshotEquals(new Object(),new Object()),"Disabled reader lost identity fallback");
  String flag="arcanehorizons.compat.jei.compact_snapshot_columns";System.setProperty(flag,"true");System.setProperty("coremod."+flag,flag);var engine=NashornFactory.createEngine();engine.eval(Files.readString(Path.of(args[0])));var defs=(Bindings)((Invocable)engine).invokeFunction("initializeCoreMod");
  Function<ClassNode,ClassNode> bridge=NashornFactory.getFunction((Bindings)((Bindings)defs.get("jei_snapshot_records")).get("transformer")),detached=NashornFactory.getFunction((Bindings)((Bindings)defs.get("jei_snapshot_detached_reads")).get("transformer"));
  try(var loader=new NativeLoader(args[1],bridge,detached)){
   Class<?> type=Class.forName("mezz.jei.common.ingredients.itemStacks.NormalizedTypedItemStack",true,loader);var ctor=type.getDeclaredConstructor(Holder.class,CompoundTag.class);ctor.setAccessible(true);
   require(JeiSnapshotColumns.FrozenTag.class.getConstructors().length==0,"Foreign callers can create a frozen-tag token");
   Holder<Object> one=Holder.direct(new Object()),two=Holder.direct(new Object());List<Object> first=new ArrayList<>(),second=new ArrayList<>();
   for(int i=0;i<4096;i++){CompoundTag tag=new CompoundTag(),nested=new CompoundTag();nested.putInt("level",i%17);tag.put("test",nested);first.add(ctor.newInstance(one,tag));second.add(ctor.newInstance(two,tag));nested.putInt("level",-1);}
   List<?> a=JeiSnapshotColumns.compactSnapshots(first),b=JeiSnapshotColumns.compactSnapshots(second);require(a.size()==4096&&a.equals(first)&&first.equals(a)&&a.hashCode()==first.hashCode(),"Native row/list equality or ordering lost");
   var originalReader=(JeiSnapshotColumns.Readable)first.get(0);var reconstructed=(JeiSnapshotColumns.Readable)a.get(0);require(originalReader.arcane$tag()==reconstructed.arcane$tag(),"Trusted internal reconstruction copied frozen NBT again");CompoundTag raw=new CompoundTag();raw.putInt("mutable",1);var publicCopy=(JeiSnapshotColumns.Readable)originalReader.arcane$newSnapshot(one,raw);raw.putInt("mutable",2);require(publicCopy.arcane$tag().getInt("mutable")==1,"Defensive public snapshot bridge began aliasing caller data");
   for(int i=0;i<first.size();i++){var left=(JeiSnapshotColumns.Readable)first.get(i);var right=(JeiSnapshotColumns.Readable)a.get(i);require(left.arcane$holder()==right.arcane$holder()&&left.arcane$tag().equals(right.arcane$tag()),"Native holder/NBT row changed at "+i);require(right.arcane$tag().getCompound("test").getInt("level")==i%17,"Caller tag mutation reached snapshot");}
   var tags=a.getClass().getDeclaredField("tags");tags.setAccessible(true);require(tags.get(a)==tags.get(b),"Repeated complete tag column not shared");require(!a.equals(b),"Distinct holders merged");Object retained=a.get(0);first.clear();require(a.size()==4096&&a.get(0).equals(retained),"Mutable input list changed frozen data");
   try{((List)a).set(0,retained);throw new IllegalStateException("Column list mutable");}catch(UnsupportedOperationException expected){}
   require(JeiSnapshotColumns.compactSnapshots(a)==a,"Already compressed data expanded");
   List<Object> nullable=new ArrayList<>(second);nullable.set(0,null);nullable.set(100,null);nullable.set(nullable.size()-1,null);List<?> frozen=Collections.unmodifiableList(new ArrayList<>(nullable));List<?> c=JeiSnapshotColumns.compactNullableSnapshots(frozen);require(c.size()==frozen.size()&&c.equals(frozen)&&frozen.equals(c)&&c.hashCode()==frozen.hashCode(),"Null focus positions or value/hash semantics lost");
   require(c.get(0)==null&&c.get(100)==null&&c.get(c.size()-1)==null,"Null focus placeholders lost");require(JeiSnapshotColumns.compactNullableSnapshots(c)==c,"Nullable columns not idempotent");
   List<?> emptySlots=Collections.nCopies(128,null);List<?> allNull=JeiSnapshotColumns.compactNullableSnapshots(emptySlots);require(allNull.equals(emptySlots)&&emptySlots.equals(allNull)&&allNull.hashCode()==emptySlots.hashCode(),"All-null focus slot changed");
   try{JeiSnapshotColumns.compactSnapshots(nullable);throw new IllegalStateException("Role list began accepting nulls");}catch(NullPointerException expected){}
   try{JeiSnapshotColumns.compactSnapshots(c);throw new IllegalStateException("Role list accepted compressed null focus positions");}catch(NullPointerException expected){}
   List<Object> mixed=new ArrayList<>(second);mixed.set(5,"unknown native ingredient");List<?> fallback=JeiSnapshotColumns.compactSnapshots(mixed);require(fallback.equals(mixed),"Mixed/unknown ingredient lost");require(JeiSnapshotColumns.compactSnapshots(second.subList(0,12)).equals(second.subList(0,12)),"Small list changed");
   System.out.println("PASS: real native snapshot constructors with fixture-only SRG-to-Mojmap NBT-copy translation preserve 4096 rows, holder identity, nested NBT, caller/list mutation isolation, bidirectional equality/hash, shared columns, null focus positions, role-null rejection, immutability, idempotence, small/mixed fallback. Synthetic holder payloads are data-only; no native ItemStack, registry, GUI or gameplay acceptance is claimed.");
  }
 }
}
