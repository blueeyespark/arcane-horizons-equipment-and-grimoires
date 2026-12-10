package com.blueeyespark.schoolequipment.storage;
import java.util.*;
/** Permanent player/world capacity. Labels use binary units; counts are items, not AE2 cell bytes. */
public enum ArchiveCapacityTier {
   K4("4k",0),K8("8k",200),K16("16k",450),K32("32k",900),K64("64k",1800),K128("128k",3000),K256("256k",5000),K512("512k",8500),
   M1("1m",14000),M2("2m",24000),M4("4m",40000),M8("8m",65000),M16("16m",100000),M32("32m",160000),M64("64m",250000),M128("128m",450000),M256("256m",800000),M512("512m",1400000),G1("1g",2400000);
   private final String id;private final int investment;
   ArchiveCapacityTier(String id,int investment){this.id=id;this.investment=investment;}
   public int purchasePrice(){return Math.max(100,investment);}
   public String id(){return id;}public String label(){return id.toUpperCase(Locale.ROOT);}
   public long capacity(){return 4096L<<ordinal();}
   public static final int MAX_VARIANTS=262144,MAX_METADATA=67108864;
   /** Repeat purchases expand all allowances, including between named tiers. */
   public static int variants(long capacity){return (int)Math.min(MAX_VARIANTS,Math.max(128,capacity/32));}
   public static int metadata(long capacity){return (int)Math.min(MAX_METADATA,Math.max(524288,capacity*128));}
   public int variants(){return variants(capacity());}
   public int metadata(){return metadata(capacity());}
   public int priceFrom(ArchiveCapacityTier current){return ordinal()>current.ordinal()?investment-current.investment:0;}
   public ArchiveCapacityTier step(int amount){return values()[Math.max(0,Math.min(values().length-1,ordinal()+amount))];}
   public static ArchiveCapacityTier fromId(String id){return Arrays.stream(values()).filter(t->t.id.equals(id)).findFirst().orElseThrow(()->new IllegalArgumentException("Unknown archive tier"));}
}
