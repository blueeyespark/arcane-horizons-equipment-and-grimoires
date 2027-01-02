/* Skip only a removed player's late tick. All live cooldown/accounting code remains native. */
function initializeCoreMod() {
 var API=Java.type('net.minecraftforge.coremod.api.ASMAPI'), O=Java.type('org.objectweb.asm.Opcodes');
 var InsnList=Java.type('org.objectweb.asm.tree.InsnList'), VarInsnNode=Java.type('org.objectweb.asm.tree.VarInsnNode');
 var MethodInsnNode=Java.type('org.objectweb.asm.tree.MethodInsnNode'), JumpInsnNode=Java.type('org.objectweb.asm.tree.JumpInsnNode');
 var LabelNode=Java.type('org.objectweb.asm.tree.LabelNode'), FrameNode=Java.type('org.objectweb.asm.tree.FrameNode'), InsnNode=Java.type('org.objectweb.asm.tree.InsnNode');
 return {tempo_removed_player_tick:{target:{type:'CLASS',name:'com.cappleapple.temponottime.casting.CooldownManager'},transformer:function(n){
  if(!API.getSystemPropertyFlag('arcanehorizons.compat.tempo.removed_player_tick'))return n;
  var target=null,lookups=0;
  for(var i=0;i<n.methods.size();i++){
   var m=n.methods.get(i);
   if(String(m.name)!=='onPlayerTick'||String(m.desc)!=='(Lnet/minecraftforge/event/TickEvent$PlayerTickEvent;)V')continue;
   for(var x=m.instructions.getFirst();x!=null;x=x.getNext()){
    if(x.getType()===5&&String(x.owner)==='com/blueeyespark/schoolequipment/compat/PlayerTickLifecycle')return n;
    if(x.getType()===5&&String(x.owner)===String(n.name)&&String(x.name)==='data'&&String(x.desc)==='(Lnet/minecraft/world/entity/player/Player;)Lcom/cappleapple/temponottime/data/PlayerCooldownData;')lookups++;
   }
   target=m;
  }
  if(target===null||lookups!==1||(target.access&O.ACC_STATIC)!==0)return n;
  var done=new LabelNode(),guard=new InsnList();
  guard.add(new VarInsnNode(O.ALOAD,1));
  guard.add(new MethodInsnNode(O.INVOKESTATIC,'com/blueeyespark/schoolequipment/compat/PlayerTickLifecycle','removed','(Lnet/minecraftforge/event/TickEvent$PlayerTickEvent;)Z',false));
  guard.add(new JumpInsnNode(O.IFNE,done));
  target.instructions.insert(guard);
  // FULL at the end cannot alter the interpretation of native compressed frames.
  target.instructions.add(done);
  target.instructions.add(new FrameNode(O.F_FULL,2,[String(n.name),'net/minecraftforge/event/TickEvent$PlayerTickEvent'],0,null));
  target.instructions.add(new InsnNode(O.RETURN));
  print('AH_TEMPO_PLAYER_TICK removed entities skip invalidated capability access; native live cooldown state retained');
  return n;
 }}};
}
