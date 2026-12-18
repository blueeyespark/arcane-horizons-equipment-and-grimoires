function initializeCoreMod(){
 var O=Java.type('org.objectweb.asm.Opcodes');
 return {sigil_school_snapshot:{target:{type:'CLASS',name:'com.myday.sigilcast.spell.SpellCatalog'},transformer:function(n){
  for(var i=0;i<n.methods.size();i++){var m=n.methods.get(i);if(String(m.name)!=='rebuild'||String(m.desc)!=='()V'||(m.access&O.ACC_STATIC)===0)continue;
   var found=[];
   for(var x=m.instructions.getFirst();x!=null;x=x.getNext())if(x.getType()===5&&String(x.owner)==='java/util/Map'&&String(x.name)==='copyOf'&&String(x.desc)==='(Ljava/util/Map;)Ljava/util/Map;'){
    var next=x.getNext();while(next!=null&&next.getOpcode()<0)next=next.getNext();
    if(next!=null&&next.getOpcode()===O.PUTSTATIC&&String(next.owner)===String(n.name)&&String(next.name)==='schoolById'&&String(next.desc)==='Ljava/util/Map;')found.push(x);
   }
   if(found.length!==1)return n;
   found[0].owner='com/blueeyespark/schoolequipment/compat/SigilCatalogCompatibility';found[0].name='schoolSnapshot';found[0].itf=false;
   print('AH_SIGIL_CATALOG_NULL_SCHOOL_SNAPSHOT unknown-school spells retained without false classification');return n;
  }return n;
 }}};
}
