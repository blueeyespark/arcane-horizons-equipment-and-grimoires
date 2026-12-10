package com.blueeyespark.schoolequipment.upgrade;

import java.util.Objects;
import java.util.function.Supplier;

/** Thread-local, synchronous inspection scope; normal equipment calculations never use it. */
public final class OrbAttributeInspection {
   private static final ThreadLocal<Boolean> BASELINE=new ThreadLocal<>();
   private OrbAttributeInspection(){}
   public static boolean baseline(){return Boolean.TRUE.equals(BASELINE.get());}
   public static <T> T providerBaseline(Supplier<T> inspection){
      Objects.requireNonNull(inspection);boolean nested=baseline();BASELINE.set(true);
      try{return inspection.get();}finally{if(nested)BASELINE.set(true);else BASELINE.remove();}
   }
}
