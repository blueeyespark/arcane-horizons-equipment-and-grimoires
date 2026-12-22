/* Honor a local combat-model preference only at reviewed native model/hand render checks. */
function initializeCoreMod(){
 var API=Java.type('net.minecraftforge.coremod.api.ASMAPI'),O=Java.type('org.objectweb.asm.Opcodes');
 var targets=[
  ['com.elfmcys.yesstevemodel.O000O0O00ooo000O0oOOoo00',1],
  ['com.elfmcys.yesstevemodel.O0oOOo00o0oooOo0OoO0OOo0',2],
  ['com.elfmcys.yesstevemodel.ooOOOoOO000oo0o00o00o000',1],
  ['com.elfmcys.yesstevemodel.o0ooooOo0o000OOo0oO00OoO',2]
 ];
 var out={};
 targets.forEach(function(row,index){out['ysm_player_choice_'+index]={target:{type:'CLASS',name:row[0]},transformer:function(n){
  if(!API.getSystemPropertyFlag('arcanehorizons.compat.ysm.native_player'))return n;
  var changes=[];
  for(var i=0;i<n.methods.size();i++)for(var x=n.methods.get(i).instructions.getFirst();x!=null;x=x.getNext()){
   if(x.getType()===5&&String(x.owner)==='com/blueeyespark/schoolequipment/compat/PlayerModelPresentation')return n;
   if(x.getType()!==4||x.getOpcode()!==O.GETSTATIC||String(x.owner)!=='com/elfmcys/yesstevemodel/OoOoOOoOOoOo0OooOOoO00Oo')continue;
   if(String(x.name)!=='O00OOOooOoooOoo0o0o0oO0O'&&String(x.name)!=='oOOOo0OOO0ooooo0O00OO0o0')continue;
   var call=x.getNext();
   if(call!==null&&call.getType()===5&&call.getOpcode()===O.INVOKEVIRTUAL&&String(call.owner)==='net/minecraftforge/common/ForgeConfigSpec$BooleanValue'&&String(call.name)==='get'&&String(call.desc)==='()Ljava/lang/Object;')changes.push(call);
  }
  if(changes.length!==row[1])return n;
  changes.forEach(function(call){call.setOpcode(O.INVOKESTATIC);call.owner='com/blueeyespark/schoolequipment/compat/PlayerModelPresentation';call.name='disabledForCombat';call.desc='(Lnet/minecraftforge/common/ForgeConfigSpec$BooleanValue;)Ljava/lang/Object;';call.itf=false;});
  print('AH_YSM_PLAYER_CHOICE '+n.name+' reviewed model/hand checks='+changes.length+'; provider selections and other content retained');
  return n;
 }};});
 return out;
}
