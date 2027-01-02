/* Preserve AutoConfig policies while making its private shared maps safe at parallel mod setup. */
function initializeCoreMod(){
 var API=Java.type('net.minecraftforge.coremod.api.ASMAPI'),O=Java.type('org.objectweb.asm.Opcodes'),Call=Java.type('org.objectweb.asm.tree.MethodInsnNode');
 return {autoconfig_parallel_registration:{target:{type:'CLASS',name:'me.shedaniel.autoconfig.AutoConfig'},transformer:function(n){
  if(!API.getSystemPropertyFlag('arcanehorizons.compat.autoconfig.parallel_registration'))return n;
  var fields=[],method=null;
  for(var i=0;i<n.methods.size();i++){var m=n.methods.get(i);if(String(m.name)!=='<clinit>')continue;method=m;
   for(var x=m.instructions.getFirst();x!=null;x=x.getNext())if(x.getOpcode()===O.PUTSTATIC&&String(x.owner)===String(n.name)&&(String(x.name)==='holders'||String(x.name)==='guiRegistries')&&String(x.desc)==='Ljava/util/Map;'){
    var prev=x.getPrevious();while(prev!=null&&prev.getOpcode()<0)prev=prev.getPrevious();
    if(prev==null||prev.getOpcode()!==O.INVOKESPECIAL||String(prev.owner)!=='java/util/HashMap'||String(prev.name)!=='<init>'||String(prev.desc)!=='()V')return n;
    fields.push(x);
   }
  }
  if(method==null||fields.length!==2)return n;
  for(var j=0;j<fields.length;j++)method.instructions.insertBefore(fields[j],new Call(O.INVOKESTATIC,'java/util/Collections','synchronizedMap','(Ljava/util/Map;)Ljava/util/Map;',false));
  print('AH_AUTOCONFIG_PARALLEL_MAPS native registration/lookup/serialization policies retained; shared map operations synchronized');return n;
 }}};
}
