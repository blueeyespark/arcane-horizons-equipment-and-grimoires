function initializeCoreMod(){
 var API=Java.type('net.minecraftforge.coremod.api.ASMAPI');
 var names=["yesman/epicfight/api/client/input/InputManager", "yesman/epicfight/client/events/engine/ControlEngine", "com/hm/efn/comboevents/condition/input/EFNAngelKeyCondition", "com/hm/efn/comboevents/condition/input/EFNDemonKeyCondition", "com/hm/efn/comboevents/condition/input/EFNDownKeyCondition", "com/hm/efn/comboevents/condition/input/EFNGuardKeyCondition", "com/hm/efn/comboevents/condition/input/EFNJumpKeyCondition", "com/hm/efn/comboevents/condition/input/EFNKey1Condition", "com/hm/efn/comboevents/condition/input/EFNKey2Condition", "com/hm/efn/comboevents/condition/input/EFNKey3Condition", "com/hm/efn/comboevents/condition/input/EFNKey4Condition", "com/hm/efn/comboevents/condition/input/EFNSneakKeyCondition", "com/hm/efn/comboevents/condition/input/EFNSprintKeyCondition", "com/hm/efn/comboevents/condition/input/EFNUpKeyCondition", "io/redspace/ironslib/internal/client/ClientInputEvents", "io/redspace/ironsspellbooks/player/ClientInputEvents"];
 var result={};
 names.forEach(function(name,index){result['safe_key_poll_'+index]={target:{type:'CLASS',name:name.replace(/\//g,'.')},transformer:function(n){
  if(!API.getSystemPropertyFlag('arcanehorizons.compat.keypoll.'+name.replace(/\//g,'.')))return n;
  var changed=0;
  for(var i=0;i<n.methods.size();i++)for(var x=n.methods.get(i).instructions.getFirst();x!=null;x=x.getNext()){
   if(x.getType()===5&&x.getOpcode()===184&&String(x.owner)==='org/lwjgl/glfw/GLFW'&&String(x.name)==='glfwGetKey'&&String(x.desc)==='(JI)I'){
    x.owner='com/blueeyespark/schoolequipment/client/compat/SafeKeyboardPoll';x.name='getKey';changed++;
   }
  }
  if(changed)print('AH_SAFE_KEY_POLL '+name+' protected '+changed+' native polling sites; key assignments and valid GLFW calls retained');
  return n;
 }}});
 return result;
}
