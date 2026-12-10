package com.blueeyespark.schoolequipment.grimoire;

/** Four readable profile cards per page, including the final partial page. */
public final class LoadoutProfileLayout {
   public static final int PAGE_SIZE=4;
   private LoadoutProfileLayout(){}
   public static int start(int requested,int count){int last=Math.max(0,(Math.max(0,count)-1)/PAGE_SIZE*PAGE_SIZE);return Math.min(last,Math.max(0,requested)/PAGE_SIZE*PAGE_SIZE);}
   public static int end(int requested,int count){return Math.min(Math.max(0,count),start(requested,count)+PAGE_SIZE);}
   public static int chipWidth(int width){return Math.max(1,(width-46)/PAGE_SIZE);}
   /** A shared school alone is not proof that this profile is currently equipped. */
   public static boolean matchesCurrent(GrimoireLoadoutProfiles.Profile profile,net.minecraft.resources.ResourceLocation school,java.util.List<net.minecraft.resources.ResourceLocation> slots,net.minecraft.resources.ResourceLocation nativeSpell){
      return java.util.Objects.equals(profile.school(),school)&&profile.slots().equals(slots.stream().filter(java.util.Objects::nonNull).toList())&&java.util.Objects.equals(profile.selectedNativeSpell(),nativeSpell);
   }
}
