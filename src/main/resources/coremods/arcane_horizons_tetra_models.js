function initializeCoreMod(){
 var API=Java.type('net.minecraftforge.coremod.api.ASMAPI'),O=Java.type('org.objectweb.asm.Opcodes'),Method=Java.type('org.objectweb.asm.tree.MethodNode');
 return {tetra_legacy_model_schema:{target:{type:'CLASS',name:'se.mickelus.tetra.module.model.ModuleModelRegistry$Deserializer'},transformer:function(n){
  if(!API.getSystemPropertyFlag('arcanehorizons.compat.tetra.model_schema617'))return n;
  var helper='com/blueeyespark/schoolequipment/compat/TetraLegacyModelSchema';
  for(var i=0;i<n.methods.size();i++){var m=n.methods.get(i);if(String(m.name)!=='deserialize'||String(m.desc)!=='(Lcom/google/gson/JsonElement;Ljava/lang/reflect/Type;Lcom/google/gson/JsonDeserializationContext;)Lse/mickelus/tetra/module/model/IModuleModel;')continue;
   var reads=0;for(var x=m.instructions.getFirst();x!=null;x=x.getNext())if(x.getType()===5){if(String(x.owner)===helper)return n;if(String(x.owner)==='com/google/gson/JsonElement'&&String(x.name)==='getAsJsonObject')reads++;}if(reads!==1)return n;
   var p=new Method();p.visitVarInsn(O.ALOAD,1);p.visitMethodInsn(O.INVOKESTATIC,helper,'upgrade','(Lcom/google/gson/JsonElement;)Lcom/google/gson/JsonElement;',false);p.visitVarInsn(O.ASTORE,1);m.instructions.insert(p.instructions);m.maxStack=Math.max(m.maxStack,1);
   print('AH_TETRA_MODEL_SCHEMA legacy texture/state discriminators migrated in private JSON copies; all native model parsing and unknown-type errors retained');return n;
  }return n;
 }}};
}
