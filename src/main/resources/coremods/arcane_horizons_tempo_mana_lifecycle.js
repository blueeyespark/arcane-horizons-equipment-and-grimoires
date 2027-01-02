/* On removed players, leave Iron's underlying mana getter intact instead of querying dead capabilities. */
function initializeCoreMod(){
 var API=Java.type('net.minecraftforge.coremod.api.ASMAPI'),O=Java.type('org.objectweb.asm.Opcodes');
 var List=Java.type('org.objectweb.asm.tree.InsnList'),Var=Java.type('org.objectweb.asm.tree.VarInsnNode'),Field=Java.type('org.objectweb.asm.tree.FieldInsnNode');
 var Call=Java.type('org.objectweb.asm.tree.MethodInsnNode'),Jump=Java.type('org.objectweb.asm.tree.JumpInsnNode'),Label=Java.type('org.objectweb.asm.tree.LabelNode'),Frame=Java.type('org.objectweb.asm.tree.FrameNode'),Insn=Java.type('org.objectweb.asm.tree.InsnNode');
 return {tempo_removed_mana_read:{target:{type:'CLASS',name:'com.cappleapple.temponottime.mixin.MagicDataMixin'},transformer:function(n){
  if(!API.getSystemPropertyFlag('arcanehorizons.compat.tempo.removed_mana_read'))return n;
  var m=null,count=0;
  for(var i=0;i<n.methods.size();i++){
   var candidate=n.methods.get(i);
   if(String(candidate.name)!=='temponottime$reportAvailableCastingReserve'||String(candidate.desc)!=='(Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable;)V')continue;
   for(var x=candidate.instructions.getFirst();x!=null;x=x.getNext()){
    if(x.getType()===5&&String(x.owner)==='com/blueeyespark/schoolequipment/compat/PlayerTickLifecycle')return n;
    if(x.getType()===5&&String(x.owner)==='com/cappleapple/temponottime/casting/CooldownManager'&&String(x.name)==='manaCompatibility')count++;
   }
   m=candidate;
  }
  if(m===null||count!==1)return n;
  var done=new Label(),guard=new List();
  guard.add(new Var(O.ALOAD,0));guard.add(new Field(O.GETFIELD,String(n.name),'serverPlayer','Lnet/minecraft/server/level/ServerPlayer;'));
  guard.add(new Call(O.INVOKESTATIC,'com/blueeyespark/schoolequipment/compat/PlayerTickLifecycle','removedPlayer','(Lnet/minecraft/world/entity/player/Player;)Z',false));
  guard.add(new Jump(O.IFNE,done));m.instructions.insert(guard);
  m.instructions.add(done);m.instructions.add(new Frame(O.F_FULL,2,[String(n.name),'org/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable'],0,null));m.instructions.add(new Insn(O.RETURN));
  print('AH_TEMPO_MANA_LIFECYCLE removed-player reads retain underlying Iron mana; live reserve hook unchanged');return n;
 }}};
}
