package com.blueeyespark.schoolequipment.compat;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

/** Respect the native rune provider's activation and enchantment-book eligibility in JEI only. */
public final class JeiRuneIndexing {
 private static final AtomicBoolean REPORTED=new AtomicBoolean();
 private static final record Access(Method awake,Method books){}
 private static final ClassValue<Optional<Access>> AWAKE=new ClassValue<>(){
  @Override protected Optional<Access> computeValue(Class<?> type){
   boolean rune=type.getName().equals("net.stones.enchantment.RuneEnchantment");
   if(!rune&&!type.getName().equals("net.stones.enchantment.AmplifyEnchantment"))return Optional.empty();
   try{return Optional.of(new Access(rune?type.getMethod("isAwake"):null,type.getMethod("isAllowedOnBooks")));}catch(ReflectiveOperationException|SecurityException exception){return Optional.empty();}
  }
 };
 private JeiRuneIndexing(){}
 /** Grindstone recipes still include every active rune and Amplify, regardless of book policy. */
 public static boolean canDisenchantIndex(Object enchantment){
  if(enchantment==null)return true;
  Optional<Access> access=AWAKE.get(enchantment.getClass());
  if(access.isEmpty()||access.get().awake()==null)return true;
  try{return !Boolean.FALSE.equals(access.get().awake().invoke(enchantment));}
  catch(ReflectiveOperationException exception){return true;}
 }
 public static java.util.stream.Stream<?> activeForGrindstone(java.util.stream.Stream<?> input){
  return input.filter(JeiRuneIndexing::canDisenchantIndex);
 }
 public static boolean canIndex(Object enchantment){
  if(Boolean.getBoolean("arcane.clientStartupProbe"))JeiEnchantmentCensus.report();
  if(enchantment==null)return true;
  Optional<Access> awake=AWAKE.get(enchantment.getClass());if(awake.isEmpty())return true;
  try{
   boolean allowed=(awake.get().awake()==null|| !Boolean.FALSE.equals(awake.get().awake().invoke(enchantment)))&& !Boolean.FALSE.equals(awake.get().books().invoke(enchantment));
   if(!allowed&&REPORTED.compareAndSet(false,true))System.out.println("AH_JEI_RUNE_BOOK_POLICY native Stones book eligibility respected; rune items and Runestone progression unchanged");
   return allowed;
  }catch(ReflectiveOperationException exception){return true;}
 }
}
