package com.blueeyespark.schoolequipment.compat;

import java.lang.reflect.InvocationTargetException;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;

/** Keeps Fantazia's native local-player animation calls out of common item verification. */
public final class FantaziaClientAnimations {
    private FantaziaClientAnimations() {}
    public static boolean isLocalPlayer(Object player) {
        if(FMLEnvironment.dist!=Dist.CLIENT)return false;
        try {return Class.forName("net.minecraft.client.player.LocalPlayer").isInstance(player);}
        catch(ClassNotFoundException failure){throw new IllegalStateException("Native local player unavailable",failure);}
    }
    public static Object getAnimation(Object player){return call("getAnimation",player,null,null);}
    public static void animate(Object player,Object animation){call("animatePlayer",player,animation,"dev.kosmx.playerAnim.api.layered.IAnimation");}
    public static void animateNamed(Object player,String animation){call("animatePlayer",player,animation,"java.lang.String");}
    private static Object call(String name,Object player,Object value,String valueType) {
        if(FMLEnvironment.dist!=Dist.CLIENT)throw new IllegalStateException("Client animation invoked on server");
        try {
            Class<?> owner=Class.forName("net.arkadiyhimself.fantazia.client.models.PlayerAnimations");
            Class<?> type=Class.forName("net.minecraft.client.player.AbstractClientPlayer");
            return valueType==null?owner.getMethod(name,type).invoke(null,player):owner.getMethod(name,type,Class.forName(valueType)).invoke(null,player,value);
        }catch(InvocationTargetException failure){
            if(failure.getCause() instanceof RuntimeException runtime)throw runtime;
            if(failure.getCause() instanceof Error error)throw error;
            throw new IllegalStateException("Native animation failed",failure.getCause());
        }catch(ReflectiveOperationException failure){throw new IllegalStateException("Native Fantazia animation contract changed",failure);}
    }
}
