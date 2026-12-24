function initializeCoreMod() {
 var API=Java.type('net.minecraftforge.coremod.api.ASMAPI'),Insn=Java.type('org.objectweb.asm.tree.InsnNode');
 var prefix='com/gametechbc/traveloptics/entity/projectiles/coral_bolt/',nativeName=prefix+'CoralBoltProjectile';
 var variants={};variants[prefix+'BlueCoralBoltProjectile']=0;variants[prefix+'PinkCoralBoltProjectile']=1;variants[prefix+'RedCoralBoltProjectile']=2;variants[prefix+'YellowCoralBoltProjectile']=3;
 var oldDesc='(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)V';
 function remap(s){s=String(s);for(var name in variants)s=s.split(name).join(nativeName);return s;}
 function patchList(list){if(list==null)return;for(var i=0;i<list.size();i++)if(typeof list.get(i)==='string')list.set(i,remap(list.get(i)));}
 return {gaia_coral72:{target:{type:'CLASS',name:'com.rinko1231.gogspells.compat.traveloptics.entity.SummonedSiren'},transformer:function(n){
  if(!API.getSystemPropertyFlag('arcanehorizons.compat.gaia.coral72'))return n;
  var calls=[],news=0,seen=0;
  for(var i=0;i<n.methods.size();i++)for(var op=n.methods.get(i).instructions.getFirst();op!=null;op=op.getNext()){
   if(op.getOpcode()===187 && variants[String(op.desc)]!==undefined)news++;
   if(op.getType()===5 && variants[String(op.owner)]!==undefined){
    if(op.getOpcode()!==183||String(op.name)!=='<init>'||String(op.desc)!==oldDesc)return n;
    seen|=1<<variants[String(op.owner)];calls.push({method:n.methods.get(i),instruction:op,variant:variants[String(op.owner)]});
   }
  }
  if(calls.length!==4||news!==4||seen!==15)return n;
  for(var i=0;i<calls.length;i++){var plan=calls[i];plan.method.instructions.insertBefore(plan.instruction,new Insn(3+plan.variant));plan.instruction.owner=nativeName;plan.instruction.desc=oldDesc.substring(0,oldDesc.length-2)+'I)V';plan.method.maxStack+=1;}
  for(var i=0;i<n.fields.size();i++){var f=n.fields.get(i);f.desc=remap(f.desc);if(f.signature!=null)f.signature=remap(f.signature);}
  for(var i=0;i<n.methods.size();i++){var m=n.methods.get(i);m.desc=remap(m.desc);if(m.signature!=null)m.signature=remap(m.signature);
   for(var op=m.instructions.getFirst();op!=null;op=op.getNext()){
    if(op.getType()===3)op.desc=remap(op.desc);
    if(op.getType()===5||op.getType()===4){op.owner=remap(op.owner);op.desc=remap(op.desc);}
    if(op.getType()===14){patchList(op.local);patchList(op.stack);}
   }
   if(m.localVariables!=null)for(var j=0;j<m.localVariables.size();j++){var v=m.localVariables.get(j);v.desc=remap(v.desc);if(v.signature!=null)v.signature=remap(v.signature);}
  }
  print('AH_GAIA_CORAL_API_COMPOSITION four native colors retained');return n;
 }}};
}
