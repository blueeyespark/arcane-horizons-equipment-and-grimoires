function initializeCoreMod(){
 var O=Java.type('org.objectweb.asm.Opcodes');
 return {colony_discovery_seen:{target:{type:'CLASS',name:'com.minecolonies.api.compatibility.CompatibilityManager'},transformer:function(n){
  for(var i=0;i<n.methods.size();i++){var m=n.methods.get(i);if(String(m.name)!=='discoverAllItems'||String(m.desc)!=='(Lnet/minecraft/world/level/Level;)V')continue;
   for(var x=m.instructions.getFirst();x!=null;x=x.getNext())if(x.getOpcode()===O.NEW&&String(x.desc)==='java/util/HashSet'){
    var dup=x.getNext(),ctor=dup==null?null:dup.getNext(),store=ctor==null?null:ctor.getNext();
    if(dup==null||dup.getOpcode()!==O.DUP||ctor.getOpcode()!==O.INVOKESPECIAL||String(ctor.owner)!=='java/util/HashSet'||String(ctor.desc)!=='()V'||store.getOpcode()!==O.ASTORE||store.var!==2)return n;
    x.desc='com/blueeyespark/schoolequipment/compat/MinecoloniesDiscoverySet';ctor.owner=x.desc;print('AH_COLONY_DISCOVERY_INDEX temporary seen set indexed; native discovery limits and matching retained');return n;
   }
  }return n;
 }}};
}
