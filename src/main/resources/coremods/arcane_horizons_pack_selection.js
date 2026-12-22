function initializeCoreMod() {
 var API=Java.type('net.minecraftforge.coremod.api.ASMAPI'), O=Java.type('org.objectweb.asm.Opcodes');
 var Method=Java.type('org.objectweb.asm.tree.MethodNode'), Jump=Java.type('org.objectweb.asm.tree.JumpInsnNode');
 return {dac_replacement_selection:{target:{type:'CLASS',name:'com.dhaseal.dac_epicfied.event.CommonEvents'},transformer:function(n){
  if(!API.getSystemPropertyFlag('arcanehorizons.compat.dac.selection'))return n;
  var helper='com/blueeyespark/schoolequipment/policy/PackControlPolicy';
  for(var i=0;i<n.methods.size();i++){
   var m=n.methods.get(i);if(String(m.name)!=='onJoin'||String(m.desc)!=='(Lnet/minecraftforge/event/entity/EntityJoinLevelEvent;)V')continue;
   var boundary=null, count=0;
   for(var x=m.instructions.getFirst();x!=null;x=x.getNext()){
    if(x.getType()===5&&String(x.owner)===helper)return n;
    if(x.getType()===4&&x.getOpcode()===O.GETSTATIC&&String(x.owner)===String(n.name)&&String(x.name)==='DAC_BLOODYMANCER'){boundary=x;count++;}
   }
   if(count!==1)return n;
   // Original local 4 already holds the source mob registry ID. Its own addon initialization ran above.
   var exit=m.instructions.getLast();while(exit!=null&&exit.getOpcode()!==O.RETURN)exit=exit.getPrevious();
   if(exit==null)return n;
   exit=exit.getPrevious();while(exit!=null&&exit.getType()!==8&&exit.getOpcode()<0)exit=exit.getPrevious();
   if(exit==null||exit.getType()!==8)return n;
   // Reuse the native final return and its existing stack-map frame. No new frame changes later compressed frames.
   var p=new Method();p.visitVarInsn(O.ALOAD,4);
   p.visitMethodInsn(O.INVOKESTATIC,helper,'keepOriginalDacMob','(Lnet/minecraft/resources/ResourceLocation;)Z',false);
   p.instructions.add(new Jump(O.IFNE,exit));m.instructions.insertBefore(boundary,p.instructions);
   print('AH_PACK_SELECTION reviewed DAC future mob replacement is server-selectable; original addon initialization and other event handlers retained');
   return n;
  }return n;
 }}};
}
