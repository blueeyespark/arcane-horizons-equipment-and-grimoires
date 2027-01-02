function initializeCoreMod(){
 var O=Java.type('org.objectweb.asm.Opcodes'),Method=Java.type('org.objectweb.asm.tree.MethodNode'),Label=Java.type('org.objectweb.asm.Label');
 return {ysm_epic_player_pass:{target:{type:'CLASS',name:'yesman.epicfight.client.events.engine.RenderEngine$Events'},transformer:function(n){
  for(var i=0;i<n.methods.size();i++){var m=n.methods.get(i);if(String(m.name)!=='renderLivingEvent'||String(m.desc)!=='(Lnet/minecraftforge/client/event/RenderLivingEvent$Pre;)V')continue;
   for(var x=m.instructions.getFirst();x!=null;x=x.getNext())if(x.getType()===9&&String(x.cst)==='com.elfmcys.yesstevemodel.')return n;
   var p=new Method(),original=new Label(),event='net/minecraftforge/client/event/RenderLivingEvent$Pre';
   p.visitVarInsn(O.ALOAD,0);p.visitMethodInsn(O.INVOKEVIRTUAL,event,'getEntity','()Lnet/minecraft/world/entity/LivingEntity;',false);p.visitTypeInsn(O.INSTANCEOF,'net/minecraft/world/entity/player/Player');p.visitJumpInsn(O.IFEQ,original);
   p.visitVarInsn(O.ALOAD,0);p.visitMethodInsn(O.INVOKEVIRTUAL,event,'getRenderer','()Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;',false);p.visitTypeInsn(O.INSTANCEOF,'net/minecraft/client/renderer/entity/player/PlayerRenderer');p.visitJumpInsn(O.IFNE,original);
   p.visitVarInsn(O.ALOAD,0);p.visitMethodInsn(O.INVOKEVIRTUAL,event,'getRenderer','()Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;',false);p.visitMethodInsn(O.INVOKEVIRTUAL,'java/lang/Object','getClass','()Ljava/lang/Class;',false);p.visitMethodInsn(O.INVOKEVIRTUAL,'java/lang/Class','getName','()Ljava/lang/String;',false);p.visitLdcInsn('com.elfmcys.yesstevemodel.');p.visitMethodInsn(O.INVOKEVIRTUAL,'java/lang/String','startsWith','(Ljava/lang/String;)Z',false);p.visitJumpInsn(O.IFEQ,original);p.visitInsn(O.RETURN);
   p.visitLabel(original);p.visitFrame(O.F_SAME,0,null,0,null);m.instructions.insert(p.instructions);m.maxStack=Math.max(m.maxStack,2);print('AH_YSM_EPIC_RENDER_PASS custom YSM player pass retained; native Epic renderers and combat unchanged');return n;
  }return n;
 }}};
}
