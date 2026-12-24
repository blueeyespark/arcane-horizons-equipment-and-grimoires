function initializeCoreMod() {
 var O=Java.type('org.objectweb.asm.Opcodes');
 return {monster_native_raids:{target:{type:'CLASS',name:'net.redreaper.monsterspellbooks.mixins.entity.AddCustomRaidMemberMixin'},transformer:function(n){
  var field=null,invoker=null,handler=null,calls=0;
  for(var i=0;i<n.fields.size();i++){var f=n.fields.get(i);if(String(f.name)==='$VALUES'&&String(f.desc)==='[Lnet/minecraft/world/entity/raid/Raid$RaiderType;')field=f;}
  for(var i=0;i<n.methods.size();i++){var m=n.methods.get(i);
   if(String(m.name)==='newRaidMember'&&String(m.desc)==='(Ljava/lang/String;ILnet/minecraft/world/entity/EntityType;[I)Lnet/minecraft/world/entity/raid/Raid$RaiderType;')invoker=m;
   if(String(m.name)==='takesapillage$addCustomRaidMembers'&&String(m.desc)==='(Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfo;)V')handler=m;
  }
  if(field==null||invoker==null||handler==null||(handler.access&O.ACC_STATIC)===0)return n;
  for(var op=handler.instructions.getFirst();op!=null;op=op.getNext())if(op.getOpcode()===O.INVOKESTATIC&&String(op.owner)===String(n.name)&&String(op.name)==='newRaidMember')calls++;
  if(calls!==3)return n;
  // The Mutable shadow removes FINAL from the compiler enum array and breaks
  // Forge's EnumExtender. Let Forge create sequential entries from original data.
  n.fields.remove(field);n.methods.remove(invoker);handler.instructions.clear();handler.tryCatchBlocks.clear();
  if(handler.localVariables!=null)handler.localVariables.clear();handler.visibleLocalVariableAnnotations=null;handler.invisibleLocalVariableAnnotations=null;
  handler.visitMethodInsn(O.INVOKESTATIC,'com/blueeyespark/schoolequipment/compat/MonsterRaidCompatibility','register','()V',false);handler.visitInsn(O.RETURN);handler.maxStack=0;handler.maxLocals=1;
  print('AH_MONSTER_RAID_COMPOSITION original mobs and wave data use Forge enum registration');return n;
 }}};
}
