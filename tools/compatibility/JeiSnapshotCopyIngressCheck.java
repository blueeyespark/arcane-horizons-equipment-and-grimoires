package com.blueeyespark.schoolequipment.compat;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.nbt.CompoundTag;

/** Real native NBT; no fabricated ItemStack or game registry bootstrap. */
public final class JeiSnapshotCopyIngressCheck {
 static void require(boolean value,String message){if(!value)throw new IllegalStateException(message);}
 static CompoundTag normalize(CompoundTag source,boolean memoize){
  CompoundTag prepared=JeiSnapshotTags.copyForNormalization(source,memoize);
  CompoundTag detached=prepared==null?null:JeiSnapshotTags.canReuseOwnedCopy(prepared)?prepared:prepared.copy();
  CompoundTag result=JeiSnapshotTags.internDetached(detached);JeiSnapshotTags.finishNormalization();return result;
 }
 static final class CustomTag extends CompoundTag {}
 public static void main(String[] args)throws Exception{
  JeiSnapshotTags.clearSourceCopies();CompoundTag source=new CompoundTag(),nested=new CompoundTag();nested.putInt("level",1);source.put("spell",nested);
  CompoundTag first=normalize(source,true);require(first!=source&&first.equals(source),"First snapshot not detached");
  require(normalize(source,true)==first,"Unchanged source not reused");nested.putInt("level",2);
  CompoundTag second=normalize(source,true);require(second!=first&&second.equals(source)&&first.getCompound("spell").getInt("level")==1,"Nested mutation not refreshed or old snapshot mutated");
  CompoundTag caller=second.copy();caller.getCompound("spell").putInt("level",3);require(second.getCompound("spell").getInt("level")==2,"Caller mutation reached private snapshot");
  require(!JeiSnapshotTags.canReuseOwnedCopy(second),"Private marker escaped normalization");
  CompoundTag prepared=JeiSnapshotTags.copyForNormalization(source,false);require(prepared!=source&&JeiSnapshotTags.canReuseOwnedCopy(prepared),"Nonmemo ingress not detached");
  AtomicReference<Throwable> failure=new AtomicReference<>();Thread thread=new Thread(()->{try{require(!JeiSnapshotTags.canReuseOwnedCopy(prepared),"Marker leaked between threads");normalize(new CompoundTag(),true);}catch(Throwable t){failure.set(t);}});thread.start();thread.join();if(failure.get()!=null)throw new AssertionError(failure.get());
  require(JeiSnapshotTags.canReuseOwnedCopy(prepared),"Other thread cleared marker");JeiSnapshotTags.finishNormalization();require(!JeiSnapshotTags.canReuseOwnedCopy(prepared),"Finish left marker");
  CustomTag custom=new CustomTag();custom.putInt("custom",4);CompoundTag customCopy=JeiSnapshotTags.copyForNormalization(custom,true);require(customCopy.equals(custom)&&!JeiSnapshotTags.canReuseOwnedCopy(customCopy),"Unknown tag bypassed native second copy");JeiSnapshotTags.finishNormalization();
  JeiSnapshotTags.clearSourceCopies();for(int i=0;i<20;i++)normalize(source,false);require(JeiSnapshotTags.sourceCopyCount()==0,"Nonmemo ingress retained source");
  require(normalize(null,true)==null&&!JeiSnapshotTags.canReuseOwnedCopy(null),"Null changed");
  var liveSources=new ArrayList<CompoundTag>();for(int i=0;i<70000;i++){CompoundTag tag=new CompoundTag();tag.putInt("unique",i);liveSources.add(tag);normalize(tag,true);}
  require(JeiSnapshotTags.sourceCopyCount()<=65536,"Source cache exceeded weight bound");require(normalize(liveSources.get(0),true).equals(liveSources.get(0)),"Eviction lost full values");
  JeiSnapshotTags.clearSourceCopies();require(JeiSnapshotTags.sourceCopyCount()==0,"Disconnect cleanup retained cache");
  System.out.println("PASS: native nested NBT mutation/returned-copy isolation, validated source reuse, thread isolation, null/custom-tag fallback, nonmemo behavior, bounded eviction and disconnect cleanup");
 }
}
