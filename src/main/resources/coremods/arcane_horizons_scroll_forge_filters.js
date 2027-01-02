// Preserve special-focus providers before applying original recipe filters.
function initializeCoreMod() {
 var O=Java.type('org.objectweb.asm.Opcodes'),InsnList=Java.type('org.objectweb.asm.tree.InsnList'),Var=Java.type('org.objectweb.asm.tree.VarInsnNode'),Call=Java.type('org.objectweb.asm.tree.MethodInsnNode');
 var targets={'com.rpgs.arcana.mixin.GuardianForgeScreenMixin':'guardian$list','io.myf.fortune.mixin.client.BossScrollForgeScreenMixin':'fortune$filterInkTier','cn.blockforge.generated.moyanssuperiorsorcery.mixin.ScrollForgeScreenMixin':'superior$filterAscensionRecipes'},defs={};
 function get(a,k){if(a.values!=null)for(var i=0;i<a.values.size();i+=2)if(String(a.values.get(i))===k)return a.values.get(i+1);return null;}
 function setPriority(n,value){var lists=[n.visibleAnnotations,n.invisibleAnnotations];for(var l=0;l<2;l++)if(lists[l]!=null)for(var i=0;i<lists[l].size();i++){var a=lists[l].get(i);if(String(a.desc)==='Lorg/spongepowered/asm/mixin/Mixin;'){for(var j=0;j<a.values.size();j+=2)if(String(a.values.get(j))==='priority'){a.values.set(j+1,value);return;}a.values.add('priority');a.values.add(value);return;}}}
 function transform(n,name){
  for(var i=0;i<n.methods.size();i++){var m=n.methods.get(i);if(String(m.name)!==name||String(m.desc)!=='(Ljava/util/stream/Stream;)Ljava/util/List;'||(m.access&O.ACC_STATIC)!==0||m.visibleAnnotations==null)continue;
   for(var j=0;j<m.visibleAnnotations.size();j++){var a=m.visibleAnnotations.get(j);if(String(a.desc)!=='Lorg/spongepowered/asm/mixin/injection/Redirect;')continue;
    var at=get(a,'at');if(at==null||String(get(at,'target'))!=='Ljava/util/stream/Stream;toList()Ljava/util/List;')return n;
    var filters=0,lists=0;for(var x=m.instructions.getFirst();x!=null;x=x.getNext())if(x.getType()===5){if(String(x.owner)==='java/util/stream/Stream'&&String(x.name)==='filter')filters++;if(String(x.owner)==='java/util/stream/Stream'&&String(x.name)==='toList')lists++;}
    if((name==='guardian$list'?filters!==0:filters!==1)||lists!==1)return n;
    // Original bytecode continues to receive a stream in local 1; the injector now
    // accepts the collected list. Each policy therefore sees the preceding result.
    var prefix=new InsnList();prefix.add(new Var(O.ALOAD,1));prefix.add(new Call(O.INVOKEINTERFACE,'java/util/List','stream','()Ljava/util/stream/Stream;',true));prefix.add(new Var(O.ASTORE,1));m.instructions.insert(prefix);
    m.desc='(Ljava/util/List;)Ljava/util/List;';m.signature=null;
    if(m.localVariables!=null)for(var k=0;k<m.localVariables.size();k++){var v=m.localVariables.get(k);if(v.index===1){v.desc='Ljava/util/List;';v.signature=null;}}
    a.desc='Lcom/llamalad7/mixinextras/injector/ModifyExpressionValue;';if(name==='guardian$list')setPriority(n,1100);print('AH_SCROLL_FORGE_FILTER_COMPOSITION '+name);return n;
   }
  }return n;
 }
 defs.research={target:{type:'CLASS',name:'com.igoa.issspellresearch.mixin.ScrollForgeScreenMixin'},transformer:function(n){
  var Method=Java.type('org.objectweb.asm.tree.MethodNode'),Label=Java.type('org.objectweb.asm.Label'),ArrayList=Java.type('java.util.ArrayList');
  var report=null,predicate=null,ra=null,pa=null;
  for(var i=0;i<n.methods.size();i++){var m=n.methods.get(i);if(m.visibleAnnotations==null)continue;for(var j=0;j<m.visibleAnnotations.size();j++){var a=m.visibleAnnotations.get(j);if(String(a.desc)!=='Lorg/spongepowered/asm/mixin/injection/Redirect;')continue;if(String(m.name)==='issspell_research$reportSpells'&&String(m.desc)==='(Ljava/util/stream/Stream;)Ljava/util/List;'){report=m;ra=a;}if(String(m.name)==='issspell_research$isReport'&&String(m.desc)==='(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/tags/TagKey;)Z'){predicate=m;pa=a;}}}
  if(report==null||predicate==null)return n;
  if(String(get(get(ra,'at'),'target'))!=='Ljava/util/stream/Stream;toList()Ljava/util/List;'||String(get(get(pa,'at'),'target'))!=='Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/tags/TagKey;)Z')return n;
  function annotation(m,old,desc){var a=m.visitAnnotation(desc,true);a.values=new ArrayList();for(var i=0;i<old.values.size();i++)a.values.add(old.values.get(i));}
  setPriority(n,1200);
  report.visibleAnnotations.remove(ra);report.visitAnnotation('Lorg/spongepowered/asm/mixin/Unique;',true);
  var w=new Method(O.ACC_PRIVATE,'ah$reportSource','(Ljava/util/List;)Ljava/util/List;',null,null);annotation(w,ra,'Lcom/llamalad7/mixinextras/injector/ModifyExpressionValue;');
  // A research report supplies its own spell list. Ordinary foci keep the native list.
  w.visitVarInsn(O.ALOAD,0);w.visitFieldInsn(O.GETFIELD,n.name,'f_97732_','Lnet/minecraft/world/inventory/AbstractContainerMenu;');w.visitTypeInsn(O.CHECKCAST,'io/redspace/ironsspellbooks/gui/scroll_forge/ScrollForgeMenu');w.visitMethodInsn(O.INVOKEVIRTUAL,'io/redspace/ironsspellbooks/gui/scroll_forge/ScrollForgeMenu','getFocusSlot','()Lnet/minecraft/world/inventory/Slot;',false);w.visitMethodInsn(O.INVOKEVIRTUAL,'net/minecraft/world/inventory/Slot','m_7993_','()Lnet/minecraft/world/item/ItemStack;',false);w.visitMethodInsn(O.INVOKESTATIC,'com/igoa/issspellresearch/item/ResearchReportItem','hasSpells','(Lnet/minecraft/world/item/ItemStack;)Z',false);
  var fallback=new Label();w.visitJumpInsn(O.IFEQ,fallback);w.visitVarInsn(O.ALOAD,0);w.visitVarInsn(O.ALOAD,1);w.visitMethodInsn(O.INVOKEINTERFACE,'java/util/List','stream','()Ljava/util/stream/Stream;',true);w.visitMethodInsn(O.INVOKESPECIAL,n.name,report.name,report.desc,false);w.visitInsn(O.ARETURN);w.visitLabel(fallback);w.visitFrame(O.F_SAME,0,null,0,null);w.visitVarInsn(O.ALOAD,1);w.visitInsn(O.ARETURN);w.maxStack=3;w.maxLocals=2;n.methods.add(w);
  predicate.visibleAnnotations.remove(pa);predicate.visitAnnotation('Lorg/spongepowered/asm/mixin/Unique;',true);
  var op='com/llamalad7/mixinextras/injector/wrapoperation/Operation';w=new Method(O.ACC_PRIVATE,'ah$nativeOrReportFocus','(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/tags/TagKey;L'+op+';)Z',null,null);
  annotation(w,pa,'Lcom/llamalad7/mixinextras/injector/wrapoperation/WrapOperation;');var wa=w.visibleAnnotations.get(0);for(var i=0;i<wa.values.size();i+=2)if(String(wa.values.get(i))==='at'){var ats=new ArrayList();ats.add(wa.values.get(i+1));wa.values.set(i+1,ats);}
  w.visitVarInsn(O.ALOAD,3);w.visitInsn(O.ICONST_2);w.visitTypeInsn(O.ANEWARRAY,'java/lang/Object');for(var i=0;i<2;i++){w.visitInsn(O.DUP);w.visitInsn(i===0?O.ICONST_0:O.ICONST_1);w.visitVarInsn(O.ALOAD,i+1);w.visitInsn(O.AASTORE);}w.visitMethodInsn(O.INVOKEINTERFACE,op,'call','([Ljava/lang/Object;)Ljava/lang/Object;',true);w.visitTypeInsn(O.CHECKCAST,'java/lang/Boolean');w.visitMethodInsn(O.INVOKEVIRTUAL,'java/lang/Boolean','booleanValue','()Z',false);
  var reportFocus=new Label();w.visitJumpInsn(O.IFEQ,reportFocus);w.visitInsn(O.ICONST_1);w.visitInsn(O.IRETURN);w.visitLabel(reportFocus);w.visitFrame(O.F_SAME,0,null,0,null);w.visitVarInsn(O.ALOAD,0);w.visitVarInsn(O.ALOAD,1);w.visitVarInsn(O.ALOAD,2);w.visitMethodInsn(O.INVOKESPECIAL,n.name,predicate.name,predicate.desc,false);w.visitInsn(O.IRETURN);w.maxStack=6;w.maxLocals=4;n.methods.add(w);
  print('AH_SCROLL_FORGE_RESEARCH_SOURCE native focus plus report focus retained');return n;
 }};
 Object.keys(targets).forEach(function(t){var method=targets[t];defs[t]={target:{type:'CLASS',name:t},transformer:function(n){return transform(n,method);}};});return defs;
}
