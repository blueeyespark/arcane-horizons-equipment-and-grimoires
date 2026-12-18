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
   if(!type.getName().equals("net.stones.enchantment.RuneEnchantment"))return Optional.empty();
   try{return Optional.of(new Access(type.getMethod("isAwake"),type.getMethod("isAllowedOnBooks")));}catch(ReflectiveOperationException|SecurityException exception){return Optional.empty();}
  }
 };
 private JeiRuneIndexing(){}
 public static boolean canIndex(Object enchantment){
  if(enchantment==null)return true;
  Optional<Access> awake=AWAKE.get(enchantment.getClass());if(awake.isEmpty())return true;
  try{
   boolean allowed=!Boolean.FALSE.equals(awake.get().awake().invoke(enchantment))&& !Boolean.FALSE.equals(awake.get().books().invoke(enchantment));
   if(!allowed&&REPORTED.compareAndSet(false,true))System.out.println("AH_JEI_RUNE_BOOK_POLICY native Stones book eligibility respected; rune items and Runestone progression unchanged");
   return allowed;
  }catch(ReflectiveOperationException exception){return true;}
 }
}
