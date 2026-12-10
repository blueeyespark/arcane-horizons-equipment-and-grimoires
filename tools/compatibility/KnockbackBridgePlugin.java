package com.blueeyespark.compatbridge.cgm;

/** Select one complete gun hook, preserving the gun mod's own plugin checks. */
public final class KnockbackBridgePlugin extends com.mrcrayfish.guns.mixin.MixinPlugin {
    private boolean mineAndSlash;

    @Override
    public void onLoad(String mixinPackage) {
        super.onLoad(mixinPackage);
        try {
            Class<?> loader=Class.forName("net.minecraftforge.fml.loading.FMLLoader",false,getClass().getClassLoader());
            Object mods=loader.getMethod("getLoadingModList").invoke(null);
            if(mods==null)throw new IllegalStateException("Forge mod discovery is not ready");
            mineAndSlash=mods.getClass().getMethod("getModFileById",String.class).invoke(mods,"mmorpg")!=null;
            System.out.println("AH_CGM_KNOCKBACK_BRIDGE mode="+(mineAndSlash?"cooperative":"original"));
        } catch(ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot select a safe CGM/Mine and Slash knockback hook",e);
        }
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName,String mixinClassName) {
        if(!super.shouldApplyMixin(targetClassName,mixinClassName))return false;
        if(mixinClassName.equals("com.mrcrayfish.guns.mixin.common.LivingEntityCooperativeMixin"))return mineAndSlash;
        if(mixinClassName.equals("com.mrcrayfish.guns.mixin.common.LivingEntityMixin"))return !mineAndSlash;
        return true;
    }
}
