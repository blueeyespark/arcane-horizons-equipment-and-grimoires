package com.blueeyespark.schoolequipment.client;

/** Connection-scoped presentation cache; only the server owns the actual grant. */
public final class ClientIndexAccess {
   private static Object connection;private static java.util.UUID player;private static boolean unlocked;
   private static void scope(){var client=net.minecraft.client.Minecraft.getInstance();Object next=client.getConnection();var id=client.player==null?null:client.player.getUUID();if(connection!=next||!java.util.Objects.equals(player,id)){connection=next;player=id;unlocked=false;}}
   public static void accept(boolean value){scope();unlocked|=value;}
   public static boolean unlocked(){scope();return unlocked;}
   private ClientIndexAccess(){}
}
