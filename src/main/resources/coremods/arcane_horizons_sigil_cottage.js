/* Defer only the reviewed cottage callback; preserve native stocking and all other event policies. */
function initializeCoreMod(){
 var API=Java.type('net.minecraftforge.coremod.api.ASMAPI'),O=Java.type('org.objectweb.asm.Opcodes');
 return {sigil_cottage_chunk_safety:{target:{type:'CLASS',name:'com.myday.sigilcast.event.ServerEvents'},transformer:function(n){
  if(!API.getSystemPropertyFlag('arcanehorizons.compat.sigil.cottage_chunk_safety'))return n;
  var calls=[];
  for(var i=0;i<n.methods.size();i++){
   var m=n.methods.get(i);
   if(String(m.name)!=='onChunkLoad'||String(m.desc)!=='(Lnet/minecraftforge/event/level/ChunkEvent$Load;)V')continue;
   for(var x=m.instructions.getFirst();x!=null;x=x.getNext())
    if(x.getType()===5&&x.getOpcode()===O.INVOKESTATIC&&String(x.owner)==='com/myday/sigilcast/spell/CottageBooks'&&String(x.name)==='onChunkLoaded'&&String(x.desc)==='(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/chunk/LevelChunk;)V')calls.push(x);
  }
  if(calls.length!==1)return n;
  calls[0].owner='com/blueeyespark/schoolequipment/compat/SigilCottageChunkSafety';calls[0].name='defer';
  print('AH_SIGIL_COTTAGE_CHUNK_GUARD native bookshelf stocking deferred until server tick END');
  return n;
 }}};
}
