package com.blueeyespark.schoolequipment.client;
import com.blueeyespark.schoolequipment.research.IndexFeature;
public final class ClientFeatureAccess {
   private static Object connection;private static java.util.UUID owner;private static long mask;private static int revision=-1;
   private static void scope(){var c=net.minecraft.client.Minecraft.getInstance();var id=c.player==null?null:c.player.getUUID();if(connection!=c.getConnection()||!java.util.Objects.equals(owner,id)){connection=c.getConnection();owner=id;mask=0;revision=-1;}}
   public static void accept(long next,int rev){scope();if(rev>=revision){mask=next&IndexFeature.validBits();revision=rev;}}
   public static boolean owned(IndexFeature f){scope();return ClientIndexAccess.unlocked()&&f!=null&&(mask&f.bit())!=0;}
   private ClientFeatureAccess(){}
}
