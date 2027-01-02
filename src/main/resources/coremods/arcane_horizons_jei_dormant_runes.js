/* Respect native Stones activation/book eligibility only in JEI's generated book/anvil index. */
function initializeCoreMod(){
 var API=Java.type('net.minecraftforge.coremod.api.ASMAPI'),O=Java.type('org.objectweb.asm.Opcodes'),Method=Java.type('org.objectweb.asm.tree.MethodNode'),Label=Java.type('org.objectweb.asm.Label'),Call=Java.type('org.objectweb.asm.tree.MethodInsnNode');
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
   var copyMethod=null;for(var j=0;j<n.methods.size();j++){var cm=n.methods.get(j);if(String(cm.name)==='copyTag'&&String(cm.desc)==='(Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/nbt/CompoundTag;')copyMethod=cm;}
   if(copyMethod==null)return n;
   var guard=new Method(),original=new Label();guard.visitVarInsn(O.ALOAD,0);guard.visitMethodInsn(O.INVOKESTATIC,helper,'canReuseOwnedCopy','(Lnet/minecraft/nbt/CompoundTag;)Z',false);guard.visitJumpInsn(O.IFEQ,original);guard.visitVarInsn(O.ALOAD,0);guard.visitInsn(O.ARETURN);guard.visitLabel(original);guard.visitFrame(O.F_SAME,0,null,0,null);copyMethod.instructions.insert(guard.instructions);copyMethod.maxStack=Math.max(copyMethod.maxStack,1);
   var p=new Method();p.visitMethodInsn(O.INVOKESTATIC,helper,'internDetached','(Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/nbt/CompoundTag;',false);m.instructions.insert(copy,p.instructions);
   print('AH_JEI_SNAPSHOT_GUARD weak sharing of equal private defensive tag copies; native copies returned to callers unchanged');return n;
  }return n;
 }},jei_normalized_copy_ingress:{target:{type:'CLASS',name:'mezz.jei.common.ingredients.itemStacks.TypedItemStack'},transformer:function(n){
  if(!API.getSystemPropertyFlag('arcanehorizons.compat.jei.immutable_snapshot_tags')||!API.getSystemPropertyFlag('arcanehorizons.compat.jei.compact_snapshot_columns'))return n;
  var helper='com/blueeyespark/schoolequipment/compat/JeiSnapshotTags';
  for(var i=0;i<n.methods.size();i++){var m=n.methods.get(i);if(String(m.name)!=='create'||String(m.desc)!=='(Lnet/minecraft/world/item/ItemStack;)Lmezz/jei/api/ingredients/ITypedIngredient;')continue;
   var call=null,count=0,ends=[];for(var x=m.instructions.getFirst();x!=null;x=x.getNext()){
    if(x.getOpcode()===O.ARETURN)ends.push(x);
    if(x.getType()===5){if(String(x.owner)===helper)return n;
     if(String(x.owner)===String(n.name)&&String(x.name)==='copyTag'&&String(x.desc)==='(Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/nbt/CompoundTag;'){
      var next=x.getNext();while(next!=null&&next.getOpcode()<0)next=next.getNext();
      if(next!=null&&next.getType()===5&&String(next.owner)==='mezz/jei/common/ingredients/itemStacks/NormalizedTypedItemStack'&&String(next.name)==='create'){call=x;count++;}
     }
    }
   }
   if(count!==1||ends.length!==2)return n;
   var load=new Method();load.visitVarInsn(O.ALOAD,0);m.instructions.insertBefore(call,load.instructions);call.owner=helper;call.name='copyForNormalization';call.desc='(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/nbt/CompoundTag;';call.itf=false;
   for(var j=0;j<ends.length;j++){var clear=new Method();clear.visitMethodInsn(O.INVOKESTATIC,helper,'finishNormalization','()V',false);m.instructions.insertBefore(ends[j],clear.instructions);}m.maxStack=Math.max(m.maxStack,3);
   print('AH_JEI_PRIVATE_COPY_INGRESS reviewed count-one native copies reused; full-count and external constructor paths retained');return n;
  }return n;
 }},jei_snapshot_records:{target:{type:'CLASS',name:'mezz.jei.common.ingredients.itemStacks.NormalizedTypedItemStack'},transformer:function(n){
  if(!API.getSystemPropertyFlag('arcanehorizons.compat.jei.compact_snapshot_columns'))return n;
  var helper='com/blueeyespark/schoolequipment/compat/JeiSnapshotColumns',reader=helper+'$Readable';
  if(n.interfaces.contains(reader))return n;
  var tag=false,holder=false,fields=0,ctor=false;
  for(var i=0;i<n.fields.size();i++){var f=n.fields.get(i);if((f.access&O.ACC_STATIC)===0){fields++;if((f.access&(O.ACC_PRIVATE|O.ACC_FINAL))===(O.ACC_PRIVATE|O.ACC_FINAL)){if(String(f.name)==='tag'&&String(f.desc)==='Lnet/minecraft/nbt/CompoundTag;')tag=true;if(String(f.name)==='itemHolder'&&String(f.desc)==='Lnet/minecraft/core/Holder;')holder=true;}}}
  for(var i=0;i<n.methods.size();i++){var m=n.methods.get(i);if(String(m.name).indexOf('arcane$')===0||String(m.name)==='equals'||String(m.name)==='hashCode')return n;if(String(m.name)==='<init>'&&String(m.desc)==='(Lnet/minecraft/core/Holder;Lnet/minecraft/nbt/CompoundTag;)V')ctor=true;}
  if(!tag||!holder||fields!==2||!ctor||n.interfaces.size()!==0)return n;
  function add(name,desc,locals,stack,body){var m=new Method(O.ACC_PUBLIC|O.ACC_SYNTHETIC,name,desc,null,null);body(m);m.maxLocals=locals;m.maxStack=stack;n.methods.add(m);}
  n.interfaces.add(reader);
  add('arcane$holder','()Ljava/lang/Object;',1,1,function(m){m.visitVarInsn(O.ALOAD,0);m.visitFieldInsn(O.GETFIELD,String(n.name),'itemHolder','Lnet/minecraft/core/Holder;');m.visitInsn(O.ARETURN);});
  add('arcane$tag','()Lnet/minecraft/nbt/CompoundTag;',1,1,function(m){m.visitVarInsn(O.ALOAD,0);m.visitFieldInsn(O.GETFIELD,String(n.name),'tag','Lnet/minecraft/nbt/CompoundTag;');m.visitInsn(O.ARETURN);});
  add('arcane$newSnapshot','(Ljava/lang/Object;Lnet/minecraft/nbt/CompoundTag;)Ljava/lang/Object;',3,4,function(m){m.visitTypeInsn(O.NEW,String(n.name));m.visitInsn(O.DUP);m.visitVarInsn(O.ALOAD,1);m.visitTypeInsn(O.CHECKCAST,'net/minecraft/core/Holder');m.visitVarInsn(O.ALOAD,2);m.visitMethodInsn(O.INVOKESPECIAL,String(n.name),'<init>','(Lnet/minecraft/core/Holder;Lnet/minecraft/nbt/CompoundTag;)V',false);m.visitInsn(O.ARETURN);});
  var frozen=helper+'$FrozenTag',frozenDesc='(Lnet/minecraft/core/Holder;L'+frozen+';)V';
  var trusted=new Method(O.ACC_PRIVATE|O.ACC_SYNTHETIC,'<init>',frozenDesc,null,null);
  trusted.visitVarInsn(O.ALOAD,0);trusted.visitMethodInsn(O.INVOKESPECIAL,String(n.superName),'<init>','()V',false);
  trusted.visitVarInsn(O.ALOAD,0);trusted.visitVarInsn(O.ALOAD,1);trusted.visitFieldInsn(O.PUTFIELD,String(n.name),'itemHolder','Lnet/minecraft/core/Holder;');
  trusted.visitVarInsn(O.ALOAD,0);trusted.visitVarInsn(O.ALOAD,2);trusted.visitMethodInsn(O.INVOKEVIRTUAL,frozen,'arcane$tag','()Lnet/minecraft/nbt/CompoundTag;',false);trusted.visitFieldInsn(O.PUTFIELD,String(n.name),'tag','Lnet/minecraft/nbt/CompoundTag;');trusted.visitInsn(O.RETURN);trusted.maxLocals=3;trusted.maxStack=2;n.methods.add(trusted);
  add('arcane$fromFrozen','(Ljava/lang/Object;L'+frozen+';)Ljava/lang/Object;',3,4,function(m){m.visitTypeInsn(O.NEW,String(n.name));m.visitInsn(O.DUP);m.visitVarInsn(O.ALOAD,1);m.visitTypeInsn(O.CHECKCAST,'net/minecraft/core/Holder');m.visitVarInsn(O.ALOAD,2);m.visitMethodInsn(O.INVOKESPECIAL,String(n.name),'<init>',frozenDesc,false);m.visitInsn(O.ARETURN);});
  add('arcane$readIngredient','()Ljava/lang/Object;',1,1,function(m){m.visitVarInsn(O.ALOAD,0);m.visitMethodInsn(O.INVOKEVIRTUAL,'mezz/jei/common/ingredients/itemStacks/TypedItemStack','getIngredient','()Lnet/minecraft/world/item/ItemStack;',false);m.visitInsn(O.ARETURN);});
  add('equals','(Ljava/lang/Object;)Z',2,2,function(m){m.visitVarInsn(O.ALOAD,0);m.visitVarInsn(O.ALOAD,1);m.visitMethodInsn(O.INVOKESTATIC,helper,'snapshotEquals','(Ljava/lang/Object;Ljava/lang/Object;)Z',false);m.visitInsn(O.IRETURN);});
  add('hashCode','()I',1,1,function(m){m.visitVarInsn(O.ALOAD,0);m.visitMethodInsn(O.INVOKESTATIC,helper,'snapshotHash','(Ljava/lang/Object;)I',false);m.visitInsn(O.IRETURN);});
  print('AH_JEI_COLUMN_BRIDGE native snapshot constructors retained; complete immutable data gains value equality and detached reads');return n;
 }},jei_snapshot_detached_reads:{target:{type:'CLASS',name:'mezz.jei.common.ingredients.itemStacks.TypedItemStack'},transformer:function(n){
  if(!API.getSystemPropertyFlag('arcanehorizons.compat.jei.compact_snapshot_columns'))return n;
  var helper='com/blueeyespark/schoolequipment/compat/JeiSnapshotColumns',get=null,init=null,end=null,create=false;
  for(var i=0;i<n.methods.size();i++){var m=n.methods.get(i);if(String(m.name)==='createItemStackUncached'&&String(m.desc)==='()Lnet/minecraft/world/item/ItemStack;')create=true;
   if(String(m.name)==='getIngredient'&&String(m.desc)==='()Lnet/minecraft/world/item/ItemStack;')get=m;
   if(String(m.name)==='<clinit>')init=m;
   for(var x=m.instructions.getFirst();x!=null;x=x.getNext())if(x.getType()===5&&String(x.owner)===helper)return n;
  }
  if(get==null||init==null||!create)return n;
  var returns=0;for(var x=init.instructions.getFirst();x!=null;x=x.getNext())if(x.getOpcode()===O.RETURN){end=x;returns++;}if(returns!==1)return n;
  var p=new Method(),original=new Label();p.visitVarInsn(O.ALOAD,0);p.visitTypeInsn(O.INSTANCEOF,'mezz/jei/common/ingredients/itemStacks/NormalizedTypedItemStack');p.visitJumpInsn(O.IFEQ,original);p.visitVarInsn(O.ALOAD,0);p.visitMethodInsn(O.INVOKEVIRTUAL,String(n.name),'createItemStackUncached','()Lnet/minecraft/world/item/ItemStack;',false);p.visitInsn(O.ARETURN);p.visitLabel(original);p.visitFrame(O.F_SAME,0,null,0,null);get.instructions.insert(p.instructions);get.maxStack=Math.max(get.maxStack,1);
  var ready=new Method();ready.visitMethodInsn(O.INVOKESTATIC,helper,'enableDetachedReads','()V',false);init.instructions.insertBefore(end,ready.instructions);
  print('AH_JEI_DETACHED_READ_GUARD canonical snapshots return independent native stacks; all other ingredient cache paths unchanged');return n;
 }},jei_supplier_columns:{target:{type:'CLASS',name:'mezz.jei.library.ingredients.RecipeIngredientSupplier'},transformer:function(n){
  if(!API.getSystemPropertyFlag('arcanehorizons.compat.jei.compact_snapshot_columns'))return n;
  var helper='com/blueeyespark/schoolequipment/compat/JeiSnapshotColumns';
  for(var i=0;i<n.methods.size();i++){var m=n.methods.get(i);if(String(m.name)!=='lambda$new$0'||String(m.desc)!=='(Ljava/util/EnumMap;Lmezz/jei/api/recipe/RecipeIngredientRole;Ljava/util/List;)V')continue;
   var copy=null,count=0;for(var x=m.instructions.getFirst();x!=null;x=x.getNext())if(x.getType()===5){if(String(x.owner)===helper)return n;if(String(x.owner)==='java/util/List'&&String(x.name)==='copyOf'&&String(x.desc)==='(Ljava/util/Collection;)Ljava/util/List;'){copy=x;count++;}}
   if(count!==1)return n;copy.owner=helper;copy.name='compactSnapshots';copy.itf=false;print('AH_JEI_ROLE_COLUMNS every native ingredient row retained in immutable columns');return n;
  }return n;
 }},jei_focus_columns:{target:{type:'CLASS',name:'mezz.jei.library.ingredients.RecipeIngredientSupplier$FocusLink$Slot'},transformer:function(n){
  if(!API.getSystemPropertyFlag('arcanehorizons.compat.jei.compact_snapshot_columns'))return n;
  var helper='com/blueeyespark/schoolequipment/compat/JeiSnapshotColumns';
  for(var i=0;i<n.methods.size();i++){var m=n.methods.get(i);if(String(m.name)!=='<init>'||String(m.desc)!=='(Lmezz/jei/api/recipe/RecipeIngredientRole;Ljava/util/List;)V')continue;
   var frozen=null,count=0;for(var x=m.instructions.getFirst();x!=null;x=x.getNext())if(x.getType()===5){if(String(x.owner)===helper)return n;if(String(x.owner)==='java/util/Collections'&&String(x.name)==='unmodifiableList'&&String(x.desc)==='(Ljava/util/List;)Ljava/util/List;'){frozen=x;count++;}}
   if(count!==1)return n;var p=new Method();p.visitMethodInsn(O.INVOKESTATIC,helper,'compactNullableSnapshots','(Ljava/util/List;)Ljava/util/List;',false);m.instructions.insert(frozen,p.instructions);print('AH_JEI_FOCUS_COLUMNS native focus positions and null placeholders retained');return n;
  }return n;
 }},jei_index_uids:{target:{type:'CLASS',name:'mezz.jei.library.recipes.collect.RecipeMap'},transformer:function(n){
  if(!API.getSystemPropertyFlag('arcanehorizons.compat.jei.immutable_index_uids'))return n;
  var helper='com/blueeyespark/schoolequipment/compat/JeiImmutableIndexUids',cache=helper+'$Cache',access=helper+'$NativeUidAccess',field='arcane$indexUids';
  if(n.interfaces.contains(access))return n;
  var ctor=null,compact=null,original=null,index=null,add=null,iteratorCall=null,call=null,manager=false;
  for(var i=0;i<n.fields.size();i++){var f=n.fields.get(i);if(String(f.name).indexOf('arcane$')===0)return n;if(String(f.name)==='ingredientManager'&&String(f.desc)==='Lmezz/jei/api/runtime/IIngredientManager;')manager=true;}
  for(var i=0;i<n.methods.size();i++){var m=n.methods.get(i);if(String(m.name).indexOf('arcane$')===0)return n;
   if(String(m.name)==='<init>'&&String(m.desc)==='(Lmezz/jei/api/runtime/IIngredientManager;Lmezz/jei/api/recipe/RecipeIngredientRole;)V')ctor=m;
   if(String(m.name)==='compact'&&String(m.desc)==='()V')compact=m;
   if(String(m.name)==='getIngredientUid'&&String(m.desc)==='(Lmezz/jei/api/ingredients/ITypedIngredient;)Ljava/lang/Object;')original=m;
   if(String(m.name)==='addRecipeIngredient'&&String(m.desc)==='(Lmezz/jei/api/ingredients/ITypedIngredient;Lmezz/jei/library/recipes/collect/IngredientUidIndex;)V')index=m;
   if(String(m.name)==='addRecipe'&&String(m.desc)==='(Lmezz/jei/api/recipe/RecipeType;Ljava/lang/Object;Lmezz/jei/api/ingredients/IIngredientSupplier;)V')add=m;
  }
  if(!manager||ctor==null||compact==null||original==null||index==null||add==null)return n;
  var iterators=0;
  for(var x=add.instructions.getFirst();x!=null;x=x.getNext())if(x.getType()===5&&String(x.owner)==='java/util/List'&&String(x.name)==='iterator'&&String(x.desc)==='()Ljava/util/Iterator;'){iteratorCall=x;iterators++;}
  if(iterators!==1)return n;
  var count=0,ctorEnd=null,compactEnd=null,ctorReturns=0,compactReturns=0;
  for(var x=index.instructions.getFirst();x!=null;x=x.getNext())if(x.getType()===5&&String(x.owner)===String(n.name)&&String(x.name)==='getIngredientUid'&&String(x.desc)==='(Lmezz/jei/api/ingredients/ITypedIngredient;)Ljava/lang/Object;'){count++;call=x;}
  for(var x=ctor.instructions.getFirst();x!=null;x=x.getNext())if(x.getOpcode()===O.RETURN){ctorEnd=x;ctorReturns++;}
  for(var x=compact.instructions.getFirst();x!=null;x=x.getNext())if(x.getOpcode()===O.RETURN){compactEnd=x;compactReturns++;}
  if(count!==1||ctorReturns!==1||compactReturns!==1)return n;
  var Field=Java.type('org.objectweb.asm.tree.FieldNode');n.fields.add(new Field(O.ACC_PRIVATE|O.ACC_FINAL|O.ACC_SYNTHETIC,field,'L'+cache+';',null,null));n.interfaces.add(access);
  var init=new Method();init.visitVarInsn(O.ALOAD,0);init.visitTypeInsn(O.NEW,cache);init.visitInsn(O.DUP);init.visitMethodInsn(O.INVOKESPECIAL,cache,'<init>','()V',false);init.visitFieldInsn(O.PUTFIELD,String(n.name),field,'L'+cache+';');ctor.instructions.insertBefore(ctorEnd,init.instructions);ctor.maxStack=Math.max(ctor.maxStack,3);
  var clear=new Method();clear.visitVarInsn(O.ALOAD,0);clear.visitFieldInsn(O.GETFIELD,String(n.name),field,'L'+cache+';');clear.visitMethodInsn(O.INVOKEVIRTUAL,cache,'clear','()V',false);compact.instructions.insertBefore(compactEnd,clear.instructions);compact.maxStack=Math.max(compact.maxStack,1);
  var nativeUid=new Method(O.ACC_PUBLIC|O.ACC_SYNTHETIC,'arcane$nativeUid','(Ljava/lang/Object;)Ljava/lang/Object;',null,null);nativeUid.visitVarInsn(O.ALOAD,0);nativeUid.visitVarInsn(O.ALOAD,1);nativeUid.visitTypeInsn(O.CHECKCAST,'mezz/jei/api/ingredients/ITypedIngredient');nativeUid.visitMethodInsn(O.INVOKEVIRTUAL,String(n.name),'getIngredientUid','(Lmezz/jei/api/ingredients/ITypedIngredient;)Ljava/lang/Object;',false);nativeUid.visitInsn(O.ARETURN);nativeUid.maxLocals=2;nativeUid.maxStack=2;n.methods.add(nativeUid);
  var indexed=new Method(O.ACC_PRIVATE|O.ACC_SYNTHETIC,'arcane$indexedUid','(Lmezz/jei/api/ingredients/ITypedIngredient;)Ljava/lang/Object;',null,null);indexed.visitVarInsn(O.ALOAD,0);indexed.visitVarInsn(O.ALOAD,1);indexed.visitVarInsn(O.ALOAD,0);indexed.visitFieldInsn(O.GETFIELD,String(n.name),'ingredientManager','Lmezz/jei/api/runtime/IIngredientManager;');indexed.visitVarInsn(O.ALOAD,0);indexed.visitFieldInsn(O.GETFIELD,String(n.name),field,'L'+cache+';');indexed.visitMethodInsn(O.INVOKESTATIC,helper,'indexedUid','(L'+access+';Ljava/lang/Object;Ljava/lang/Object;L'+cache+';)Ljava/lang/Object;',false);indexed.visitInsn(O.ARETURN);indexed.maxLocals=2;indexed.maxStack=4;n.methods.add(indexed);call.name='arcane$indexedUid';
  var walk=new Method(O.ACC_PRIVATE|O.ACC_SYNTHETIC,'arcane$indexIterator','(Ljava/util/List;)Ljava/util/Iterator;',null,null);walk.visitVarInsn(O.ALOAD,0);walk.visitVarInsn(O.ALOAD,1);walk.visitVarInsn(O.ALOAD,0);walk.visitFieldInsn(O.GETFIELD,String(n.name),'ingredientManager','Lmezz/jei/api/runtime/IIngredientManager;');walk.visitVarInsn(O.ALOAD,0);walk.visitFieldInsn(O.GETFIELD,String(n.name),field,'L'+cache+';');walk.visitMethodInsn(O.INVOKESTATIC,helper,'indexIterator','(L'+access+';Ljava/util/List;Ljava/lang/Object;L'+cache+';)Ljava/util/Iterator;',false);walk.visitInsn(O.ARETURN);walk.maxLocals=2;walk.maxStack=4;n.methods.add(walk);
  var stack=new Method();stack.visitVarInsn(O.ALOAD,0);stack.visitInsn(O.SWAP);add.instructions.insertBefore(iteratorCall,stack.instructions);add.instructions.set(iteratorCall,new Call(O.INVOKEVIRTUAL,String(n.name),'arcane$indexIterator','(Ljava/util/List;)Ljava/util/Iterator;',false));add.maxStack=Math.max(add.maxStack,2);
  print('AH_JEI_INDEX_UID_GUARD native matching, queries, visibility and recipe tables retained; registration-local immutable UID memoization');return n;
 }}};
}
