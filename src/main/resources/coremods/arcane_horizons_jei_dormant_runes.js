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
 }}};
}
