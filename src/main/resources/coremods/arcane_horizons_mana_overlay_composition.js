function initializeCoreMod() {
 var O=Java.type('org.objectweb.asm.Opcodes'),Method=Java.type('org.objectweb.asm.tree.MethodNode');
 var Type=Java.type('org.objectweb.asm.Type'),ArrayList=Java.type('java.util.ArrayList');
 var OLD='Lorg/spongepowered/asm/mixin/injection/ModifyArg;',NEW='Lcom/llamalad7/mixinextras/injector/wrapoperation/WrapOperation;';
 var OP='com/llamalad7/mixinextras/injector/wrapoperation/Operation';
 function get(a,k){if(a.values!=null)for(var i=0;i<a.values.size();i+=2)if(String(a.values.get(i))===k)return a.values.get(i+1);return null;}
 function box(m,t){var sort=t.getSort();if(sort===Type.INT){m.visitMethodInsn(O.INVOKESTATIC,'java/lang/Integer','valueOf','(I)Ljava/lang/Integer;',false);}else if(sort===Type.FLOAT){m.visitMethodInsn(O.INVOKESTATIC,'java/lang/Float','valueOf','(F)Ljava/lang/Float;',false);}}
 return {recolor_mana_operations:{target:{type:'CLASS',name:'com.recolortablet.mixin.irons.ManaBarOverlayMixin'},transformer:function(n){
  var plans=[];
  for(var i=0;i<n.methods.size();i++){var m=n.methods.get(i);if(m.visibleAnnotations==null)continue;
   for(var j=0;j<m.visibleAnnotations.size();j++){var a=m.visibleAnnotations.get(j);if(String(a.desc)!==OLD)continue;
    var at=get(a,'at'),index=Number(get(a,'index'));if(at==null)return n;var target=String(get(at,'target'));
    if(target.indexOf('Lnet/minecraft/client/gui/GuiGraphics;')!==0||index<0||index>4)return n;
    var desc=target.substring(target.indexOf('(')),args=Type.getArgumentTypes(desc),result=Type.getReturnType(desc),policyArgs=Type.getArgumentTypes(String(m.desc));
    if(policyArgs.length!==1||index>=args.length||!args[index].equals(policyArgs[0])||!Type.getReturnType(String(m.desc)).equals(policyArgs[0]))return n;
    if(result.getSort()!==Type.VOID&&result.getSort()!==Type.INT)return n;
    for(var q=0;q<args.length;q++)if(args[q].getSort()!==Type.OBJECT&&args[q].getSort()!==Type.INT&&args[q].getSort()!==Type.FLOAT)return n;
    plans.push({method:m,annotation:a,index:index,args:args,result:result,desc:desc,at:at});
   }
  }
  if(plans.length!==4)return n;
  for(var i=0;i<plans.length;i++){
   var p=plans[i],m=p.method,stat=(m.access&O.ACC_STATIC)!==0,slot=stat?0:1;
   var inputs=[Type.getObjectType('net/minecraft/client/gui/GuiGraphics')],locals=[];
   for(var q=0;q<p.args.length;q++)inputs.push(p.args[q]);
   for(var q=0;q<inputs.length;q++){locals.push(slot);slot+=inputs[q].getSize();}
   var descriptor='(Lnet/minecraft/client/gui/GuiGraphics;'+p.desc.substring(1,p.desc.indexOf(')'))+'L'+OP+';)'+p.result.getDescriptor();
   var wrapper=new Method(O.ACC_PRIVATE|(stat?O.ACC_STATIC:0),'ah$manaOperation$'+m.name,descriptor,null,null);
   var annotation=wrapper.visitAnnotation(NEW,true);annotation.values=new ArrayList();
   for(var j=0;j<p.annotation.values.size();j+=2)if(String(p.annotation.values.get(j))!=='index'){
    annotation.values.add(p.annotation.values.get(j));
    if(String(p.annotation.values.get(j))==='at'){var ats=new ArrayList();ats.add(p.at);annotation.values.add(ats);}else annotation.values.add(p.annotation.values.get(j+1));
   }
   m.visibleAnnotations.remove(p.annotation);m.visitAnnotation('Lorg/spongepowered/asm/mixin/Unique;',true);
   // Apply the unchanged policy to the original argument, independent of whether
   // another mod redirects the invocation and exposes its receiver explicitly.
   if(!stat)wrapper.visitVarInsn(O.ALOAD,0);
   var selected=p.index+1,t=inputs[selected];wrapper.visitVarInsn(t.getOpcode(O.ILOAD),locals[selected]);
   wrapper.visitMethodInsn(stat?O.INVOKESTATIC:O.INVOKESPECIAL,n.name,m.name,m.desc,false);wrapper.visitVarInsn(t.getOpcode(O.ISTORE),locals[selected]);
   wrapper.visitVarInsn(O.ALOAD,slot);wrapper.visitIntInsn(O.BIPUSH,inputs.length);wrapper.visitTypeInsn(O.ANEWARRAY,'java/lang/Object');
   for(var q=0;q<inputs.length;q++){wrapper.visitInsn(O.DUP);wrapper.visitIntInsn(O.BIPUSH,q);wrapper.visitVarInsn(inputs[q].getOpcode(O.ILOAD),locals[q]);box(wrapper,inputs[q]);wrapper.visitInsn(O.AASTORE);}
   wrapper.visitMethodInsn(O.INVOKEINTERFACE,OP,'call','([Ljava/lang/Object;)Ljava/lang/Object;',true);
   if(p.result.getSort()===Type.VOID){wrapper.visitInsn(O.POP);wrapper.visitInsn(O.RETURN);}else{wrapper.visitTypeInsn(O.CHECKCAST,'java/lang/Integer');wrapper.visitMethodInsn(O.INVOKEVIRTUAL,'java/lang/Integer','intValue','()I',false);wrapper.visitInsn(O.IRETURN);}
   wrapper.maxStack=16;wrapper.maxLocals=slot+1;n.methods.add(wrapper);
  }
  print('AH_RECOLOR_MANA_OPERATION_COMPOSITION original texture/text/color policies retained');return n;
 }}};
}
