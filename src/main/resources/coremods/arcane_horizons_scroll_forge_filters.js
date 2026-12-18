// Both original policies are pure filters. Compose their intersection after native collection.
function initializeCoreMod() {
 var O=Java.type('org.objectweb.asm.Opcodes'),InsnList=Java.type('org.objectweb.asm.tree.InsnList'),Var=Java.type('org.objectweb.asm.tree.VarInsnNode'),Call=Java.type('org.objectweb.asm.tree.MethodInsnNode');
 var targets={'io.myf.fortune.mixin.client.BossScrollForgeScreenMixin':'fortune$filterInkTier','cn.blockforge.generated.moyanssuperiorsorcery.mixin.ScrollForgeScreenMixin':'superior$filterAscensionRecipes'},defs={};
 function get(a,k){if(a.values!=null)for(var i=0;i<a.values.size();i+=2)if(String(a.values.get(i))===k)return a.values.get(i+1);return null;}
 function transform(n,name){
  for(var i=0;i<n.methods.size();i++){var m=n.methods.get(i);if(String(m.name)!==name||String(m.desc)!=='(Ljava/util/stream/Stream;)Ljava/util/List;'||(m.access&O.ACC_STATIC)!==0||m.visibleAnnotations==null)continue;
   for(var j=0;j<m.visibleAnnotations.size();j++){var a=m.visibleAnnotations.get(j);if(String(a.desc)!=='Lorg/spongepowered/asm/mixin/injection/Redirect;')continue;
    var at=get(a,'at');if(at==null||String(get(at,'target'))!=='Ljava/util/stream/Stream;toList()Ljava/util/List;')return n;
    var filters=0,lists=0;for(var x=m.instructions.getFirst();x!=null;x=x.getNext())if(x.getType()===5){if(String(x.owner)==='java/util/stream/Stream'&&String(x.name)==='filter')filters++;if(String(x.owner)==='java/util/stream/Stream'&&String(x.name)==='toList')lists++;}
    if(filters!==1||lists!==1)return n;
    // Original bytecode continues to receive a stream in local 1; the injector now
    // accepts the collected list. Each policy therefore sees the preceding result.
    var prefix=new InsnList();prefix.add(new Var(O.ALOAD,1));prefix.add(new Call(O.INVOKEINTERFACE,'java/util/List','stream','()Ljava/util/stream/Stream;',true));prefix.add(new Var(O.ASTORE,1));m.instructions.insert(prefix);
    m.desc='(Ljava/util/List;)Ljava/util/List;';m.signature=null;
    if(m.localVariables!=null)for(var k=0;k<m.localVariables.size();k++){var v=m.localVariables.get(k);if(v.index===1){v.desc='Ljava/util/List;';v.signature=null;}}
    a.desc='Lcom/llamalad7/mixinextras/injector/ModifyExpressionValue;';print('AH_SCROLL_FORGE_FILTER_COMPOSITION '+name);return n;
   }
  }return n;
 }
 Object.keys(targets).forEach(function(t){var method=targets[t];defs[t]={target:{type:'CLASS',name:t},transformer:function(n){return transform(n,method);}};});return defs;
}
