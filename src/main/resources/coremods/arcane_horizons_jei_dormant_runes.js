/* Respect native Stones activation/book eligibility only in JEI's generated book/anvil index. */
function initializeCoreMod(){
 var API=Java.type('net.minecraftforge.coremod.api.ASMAPI'),O=Java.type('org.objectweb.asm.Opcodes'),Method=Java.type('org.objectweb.asm.tree.MethodNode'),Label=Java.type('org.objectweb.asm.Label');
 return {jei_dormant_runes:{target:{type:'CLASS',name:'mezz.jei.library.plugins.vanilla.anvil.AnvilRecipeMaker$EnchantmentData'},transformer:function(n){
  if(!API.getSystemPropertyFlag('arcanehorizons.compat.jei.dormant_stones_runes'))return n;
  var helper='com/blueeyespark/schoolequipment/compat/JeiRuneIndexing';
  for(var i=0;i<n.methods.size();i++){var m=n.methods.get(i);if(String(m.name)!=='canEnchant'||String(m.desc)!=='(Lnet/minecraft/world/item/ItemStack;)Z')continue;
   for(var x=m.instructions.getFirst();x!=null;x=x.getNext())if(x.getType()===5&&String(x.owner)===helper)return n;
   var field=null;for(var j=0;j<n.fields.size();j++){var f=n.fields.get(j);if(String(f.name)==='enchantment'&&String(f.desc)==='Lnet/minecraft/world/item/enchantment/Enchantment;')field=f;}if(field==null)return n;
   var p=new Method(),original=new Label();p.visitVarInsn(O.ALOAD,0);p.visitFieldInsn(O.GETFIELD,String(n.name),'enchantment','Lnet/minecraft/world/item/enchantment/Enchantment;');p.visitMethodInsn(O.INVOKESTATIC,helper,'canIndex','(Ljava/lang/Object;)Z',false);p.visitJumpInsn(O.IFNE,original);p.visitInsn(O.ICONST_0);p.visitInsn(O.IRETURN);p.visitLabel(original);p.visitFrame(O.F_SAME,0,null,0,null);
   m.instructions.insert(p.instructions);m.maxStack=Math.max(m.maxStack,1);print('AH_JEI_RUNE_BOOK_GUARD native Stones book policy retained; native rune gameplay and other enchantments unchanged');return n;
  }return n;
 }},jei_dormant_grindstone:{target:{type:'CLASS',name:'mezz.jei.library.plugins.vanilla.grindstone.GrindstoneRecipeMaker'},transformer:function(n){
  if(!API.getSystemPropertyFlag('arcanehorizons.compat.jei.dormant_grindstone'))return n;
  var helper='com/blueeyespark/schoolequipment/compat/JeiRuneIndexing';
  for(var i=0;i<n.methods.size();i++){var m=n.methods.get(i);if(String(m.name)!=='getDisenchantRecipes'||String(m.desc)!=='(Lmezz/jei/common/platform/IPlatformRecipeHelper;Lnet/minecraft/world/inventory/GrindstoneMenu;)Ljava/util/stream/Stream;')continue;
   var lists=[],resultCall=null,allocation=null,init=null;for(var x=m.instructions.getFirst();x!=null;x=x.getNext()){
    if(x.getType()===5){if(String(x.owner)===helper)return n;if(String(x.owner)==='java/util/stream/Stream'&&String(x.name)==='toList'&&String(x.desc)==='()Ljava/util/List;')lists.push(x);
     if(String(x.owner)==='mezz/jei/common/platform/IPlatformRecipeHelper'&&String(x.name)==='getGrindstoneResult'&&String(x.desc)==='(Lnet/minecraft/world/inventory/GrindstoneMenu;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;')resultCall=x;
    }
    if(x.getOpcode()===O.ASTORE&&x.var===6){var a=x.getPrevious(),b=a==null?null:a.getPrevious(),c=b==null?null:b.getPrevious();if(a!=null&&a.getType()===5&&String(a.owner)==='java/util/ArrayList'&&String(a.name)==='<init>'&&String(a.desc)==='()V'&&b.getOpcode()===O.DUP&&c.getOpcode()===O.NEW&&String(c.desc)==='java/util/ArrayList'){allocation=c;init=a;}}
   }
   if(lists.length!==2||resultCall==null||allocation==null)return n;
   var outputHelper='com/blueeyespark/schoolequipment/compat/JeiGrindstoneOutputs';allocation.desc=outputHelper;init.owner=outputHelper;
   var share=new Method();share.visitVarInsn(O.ALOAD,6);share.visitMethodInsn(O.INVOKESTATIC,outputHelper,'share','(Lnet/minecraft/world/item/ItemStack;Ljava/lang/Object;)Lnet/minecraft/world/item/ItemStack;',false);m.instructions.insert(resultCall,share.instructions);
   var p=new Method();p.visitMethodInsn(O.INVOKESTATIC,helper,'activeForGrindstone','(Ljava/util/stream/Stream;)Ljava/util/stream/Stream;',false);m.instructions.insertBefore(lists[0],p.instructions);
   print('AH_JEI_GRINDSTONE_GUARD inactive reservations excluded; equal detached display results shared only during construction; active recipes retained');return n;
  }return n;
 }},jei_snapshot_tags:{target:{type:'CLASS',name:'mezz.jei.common.ingredients.itemStacks.NormalizedTypedItemStack'},transformer:function(n){
  if(!API.getSystemPropertyFlag('arcanehorizons.compat.jei.immutable_snapshot_tags'))return n;
  var helper='com/blueeyespark/schoolequipment/compat/JeiSnapshotTags';
  for(var i=0;i<n.methods.size();i++){var m=n.methods.get(i);if(String(m.name)!=='<init>'||String(m.desc)!=='(Lnet/minecraft/core/Holder;Lnet/minecraft/nbt/CompoundTag;)V')continue;
   var copy=null,count=0;for(var x=m.instructions.getFirst();x!=null;x=x.getNext())if(x.getType()===5){if(String(x.owner)===helper)return n;if(String(x.owner)===String(n.name)&&String(x.name)==='copyTag'&&String(x.desc)==='(Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/nbt/CompoundTag;'){copy=x;count++;}}
   if(count!==1)return n;
   var p=new Method();p.visitMethodInsn(O.INVOKESTATIC,helper,'internDetached','(Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/nbt/CompoundTag;',false);m.instructions.insert(copy,p.instructions);
   print('AH_JEI_SNAPSHOT_GUARD weak sharing of equal private defensive tag copies; native copies returned to callers unchanged');return n;
  }return n;
 }}};
}
