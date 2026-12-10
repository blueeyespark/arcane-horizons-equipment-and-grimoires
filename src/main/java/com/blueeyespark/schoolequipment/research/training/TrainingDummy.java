package com.blueeyespark.schoolequipment.research.training;

import com.blueeyespark.schoolequipment.research.TrainingChamber;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkHooks;

/** An ephemeral non-hostile practice instrument, never a villager or discoverable creature. */
public final class TrainingDummy extends Mob{
   private UUID owner=new UUID(0,0),session=new UUID(0,0);
   public TrainingDummy(EntityType<? extends TrainingDummy> type,Level level){
      super(type,level);setNoAi(true);setNoGravity(true);setSilent(true);setPersistenceRequired();xpReward=0;
      setCustomName(Component.literal("Arcane Training Effigy"));setCustomNameVisible(true);
   }
   public static AttributeSupplier.Builder attributes(){return Mob.createMobAttributes().add(Attributes.MAX_HEALTH,1000).add(Attributes.ARMOR,0).add(Attributes.ARMOR_TOUGHNESS,0).add(Attributes.MOVEMENT_SPEED,0).add(Attributes.KNOCKBACK_RESISTANCE,1);}
   public void bind(UUID owner,UUID session){this.owner=owner;this.session=session;}
   public void configure(TrainingChamber.Preset preset){
      getAttribute(Attributes.MAX_HEALTH).setBaseValue(preset.health);getAttribute(Attributes.ARMOR).setBaseValue(preset.armor);
      getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(preset.toughness);setHealth(getMaxHealth());
   }
   public UUID owner(){return owner;}public UUID session(){return session;}
   @Override protected void registerGoals(){}
   @Override public boolean isPushable(){return false;}
   @Override public void push(Entity entity){}
   @Override protected void doPush(Entity entity){}
   @Override public boolean canBeLeashed(Player player){return false;}
   @Override public boolean canPickUpLoot(){return false;}
   @Override public boolean canTakeItem(ItemStack stack){return false;}
   @Override protected boolean shouldDropLoot(){return false;}
   @Override protected void dropAllDeathLoot(DamageSource source){}
   /** Terminal instrumentation state; bypass creature death/gossip/kill-score bookkeeping. */
   @Override public void die(DamageSource source){dead=true;setHealth(0);}
   @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
   @Override public boolean hurt(DamageSource source,float amount){
      if(level().isClientSide||!Float.isFinite(amount)||amount<=0||!TrainingChamber.allowed(this,source))return false;
      try{float before=getHealth();boolean result=super.hurt(source,amount);
         if(result&&Float.isFinite(getHealth())&&getHealth()<before)TrainingChamber.proposedDamage(this,source,before);return result;
      }catch(RuntimeException|LinkageError unsafe){TrainingChamber.failed(this);return false;}
   }
   @Override public void tick(){super.tick();if(!level().isClientSide&&!TrainingChamber.ownedTarget(this))discard();}
}
