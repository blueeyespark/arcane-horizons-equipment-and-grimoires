/* Capacity-only repair: retain native identity maps and all component policies. */
function initializeCoreMod(){
 var API=Java.type('net.minecraftforge.coremod.api.ASMAPI'),O=Java.type('org.objectweb.asm.Opcodes'),Insn=Java.type('org.objectweb.asm.tree.InsnNode');
 return {lyra_compact_component_maps:{target:{type:'CLASS',name:'first.lyra.compat.component.ItemComponentStorage'},transformer:function(n){
  if(!API.getSystemPropertyFlag('arcanehorizons.compat.lyra.compact_component_maps'))return n;
  var edits=[],ctor=null;
  for(var i=0;i<n.methods.size();i++){var m=n.methods.get(i);if(String(m.name)!=='<init>'||String(m.desc)!=='(Ljava/util/function/Supplier;Ljava/util/function/Supplier;Ljava/util/function/Consumer;)V')continue;
   ctor=m;
   for(var x=m.instructions.getFirst();x!=null;x=x.getNext())if(x.getOpcode()===O.INVOKESPECIAL&&String(x.owner)==='java/util/IdentityHashMap'&&String(x.name)==='<init>'&&String(x.desc)==='()V'){
    var field=x.getNext();while(field!=null&&field.getOpcode()<0)field=field.getNext();
    if(field==null||field.getOpcode()!==O.PUTFIELD||String(field.owner)!==String(n.name)||(String(field.name)!=='transientPatch'&&String(field.name)!=='persistentCache'))return n;
    edits.push(x);
   }
  }
  if(ctor==null||edits.length!==2)return n;
  for(var j=0;j<edits.length;j++){ctor.instructions.insertBefore(edits[j],new Insn(O.ICONST_0));edits[j].desc='(I)V';}
  ctor.maxStack++;print('AH_LYRA_COMPACT_COMPONENT_MAPS two native identity maps start small and grow normally; component data unchanged');return n;
 }}};
}
