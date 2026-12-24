function initializeCoreMod(){
 var API=Java.type('net.minecraftforge.coremod.api.ASMAPI');
 return {native_keyboard_poll:{target:{type:'CLASS',name:'com.mojang.blaze3d.platform.InputConstants'},transformer:function(n){
  if(!API.getSystemPropertyFlag('arcanehorizons.compat.keypoll.minecraft'))return n;
  for(var i=0;i<n.methods.size();i++){
   var m=n.methods.get(i);if((String(m.name)!=='m_84830_'&&String(m.name)!=='isKeyDown')||String(m.desc)!=='(JI)Z')continue;
   var call=null,count=0;
   for(var x=m.instructions.getFirst();x!=null;x=x.getNext())if(x.getType()===5&&x.getOpcode()===184&&String(x.owner)==='org/lwjgl/glfw/GLFW'&&String(x.name)==='glfwGetKey'&&String(x.desc)==='(JI)I'){call=x;count++;}
   if(count!==1)return n;
   call.owner='com/blueeyespark/schoolequipment/client/compat/SafeKeyboardPoll';call.name='getKey';
   print('AH_NATIVE_KEY_POLL vanilla keyboard query rejects unassigned/out-of-range codes before GLFW; native valid-key and mouse behavior unchanged');return n;
  }return n;
 }}};
}
