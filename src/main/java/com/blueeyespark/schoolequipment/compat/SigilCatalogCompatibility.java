package com.blueeyespark.schoolequipment.compat;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
/** SigilCast deliberately returns null for schools outside its enum. Keep their spells. */
public final class SigilCatalogCompatibility {
 private SigilCatalogCompatibility() {}
 public static <K,V> Map<K,V> schoolSnapshot(Map<K,V> input) {
  Map<K,V> copy=new LinkedHashMap<>();
  input.forEach((key,value)->copy.put(Objects.requireNonNull(key),value));
  return Collections.unmodifiableMap(copy);
 }
}
