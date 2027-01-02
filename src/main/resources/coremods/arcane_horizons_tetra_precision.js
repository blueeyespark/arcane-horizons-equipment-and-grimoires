/* Tetra6.17 stores a rounding step; the reviewed legacy addon supplies its reciprocal factor. */
function initializeCoreMod(){
 var API=Java.type('net.minecraftforge.coremod.api.ASMAPI'),O=Java.type('org.objectweb.asm.Opcodes'),Method=Java.type('org.objectweb.asm.tree.MethodNode'),List=Java.type('java.util.ArrayList');
 function get(a,k){if(a.values!=null)for(var i=0;i<a.values.size();i+=2)if(String(a.values.get(i))===k)return a.values.get(i+1);return null;}
 return {tetra_precision_step:{target:{type:'CLASS',name:'net.yiran.rebalancing.core.mixins.AttributeHelperMixin'},transformer:function(n){
  if(!API.getSystemPropertyFlag('arcanehorizons.compat.tetra.rounding617'))return n;
  for(var i=0;i<n.methods.size();i++){var m=n.methods.get(i);if(String(m.name)!=='multiplier'||String(m.desc)!=='(D)D')continue;
   var ops=[];for(var x=m.instructions.getFirst();x!=null;x=x.getNext())if(x.getOpcode()>=0)ops.push(x);
   if(ops.length!==2||ops[0].getOpcode()!==O.LDC||Number(ops[0].cst)!==1000||ops[1].getOpcode()!==O.DRETURN)return n;
   if(m.visibleAnnotations==null)return n;
   for(var j=0;j<m.visibleAnnotations.size();j++){var a=m.visibleAnnotations.get(j);if(String(a.desc)!=='Lorg/spongepowered/asm/mixin/injection/ModifyVariable;')continue;
    var names=get(a,'name'),methods=get(a,'method'),at=get(a,'at');
    if(names==null||names.size()!==1||String(names.get(0))!=='multiplier'||methods==null||methods.size()!==1||String(methods.get(0))!=='round(Lnet/minecraft/world/entity/ai/attributes/Attribute;Lnet/minecraft/world/entity/ai/attributes/AttributeModifier;)Lnet/minecraft/world/entity/ai/attributes/AttributeModifier;'||at==null||String(get(at,'value'))!=='STORE')return n;
    var values=new List();for(var k=0;k<a.values.size();k+=2)if(String(a.values.get(k))!=='name'){values.add(a.values.get(k));values.add(a.values.get(k+1));}
    values.add('index');values.add(2);values.add('require');values.add(1);a.values=values;
    var one=new Method();one.visitInsn(O.DCONST_1);m.instructions.insertBefore(ops[0],one.instructions);
    var reciprocal=new Method();reciprocal.visitInsn(O.DDIV);m.instructions.insertBefore(ops[1],reciprocal.instructions);m.maxStack=Math.max(m.maxStack,4);
    print('AH_TETRA_PRECISION_STEP original1000factor becomes0.001step; native attribute amounts, UUIDs, operations and other rebalance handlers retained');return n;
   }
  }return n;
 }}};
}
