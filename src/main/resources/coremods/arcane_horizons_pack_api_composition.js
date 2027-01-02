function initializeCoreMod() {
    var O=Java.type('org.objectweb.asm.Opcodes');
    var Method=Java.type('org.objectweb.asm.tree.MethodNode');
    var API=Java.type('net.minecraftforge.coremod.api.ASMAPI');
    var OLD='io/redspace/ironsspellbooks/item/curios/SimpleAttributeCurio';
    var OWN='com/blueeyespark/schoolequipment/compat/LegacyAttributeCurio';
    var DESC='(Lnet/minecraft/world/item/Item$Properties;Lnet/minecraft/world/entity/ai/attributes/Attribute;Lnet/minecraft/world/entity/ai/attributes/AttributeModifier;)V';
    function value(a,k){if(a.values!=null)for(var i=0;i<a.values.size();i+=2)if(String(a.values.get(i))===k)return a.values.get(i+1);return null;}
    var definitions = {
      esoteric_imbued_priority:{target:{type:'CLASS',name:'com.inolia_zaicek.barrier_spell.mixin.compat.AbstractSpellImbuedCompatMixin'},transformer:function(n){
        if(!API.getSystemPropertyFlag('arcanehorizons.compat.esoteric.restrictions')||n.invisibleAnnotations==null)return n;
        for(var i=0;i<n.invisibleAnnotations.size();i++){var a=n.invisibleAnnotations.get(i);if(String(a.desc)!=='Lorg/spongepowered/asm/mixin/Mixin;')continue;
          for(var j=0;a.values!=null&&j<a.values.size();j+=2)if(String(a.values.get(j))==='priority'&&Number(a.values.get(j+1))===500){a.values.set(j+1,1100);print('AH_ESOTERIC_IMBUED_PRIORITY_COMPOSITION');}
        }
        return n;
      }},
      safefall_modern_comet:{target:{type:'CLASS',name:'com.teampotato.safefall.mixin.MixinStarfallSpell'},transformer:function(n){
        if(!API.getSystemPropertyFlag('arcanehorizons.compat.safefall.starfall3164'))return n;
        var old=null,index=-1;
        for(var i=0;i<n.methods.size();i++){var m=n.methods.get(i);if(String(m.name)==='shootComet'&&String(m.desc)==='(Lnet/minecraft/world/level/Level;ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/phys/Vec3;)V'){old=m;index=i;}}
        if(old==null)return n;
        var tagged=false,overwrite=false;
        if(old.visibleAnnotations!=null)for(var j=0;j<old.visibleAnnotations.size();j++)if(String(old.visibleAnnotations.get(j).desc)==='Lorg/spongepowered/asm/mixin/Overwrite;')overwrite=true;
        for(var op=old.instructions.getFirst();op!=null;op=op.getNext())if(op.getOpcode()===18&&String(op.cst)==='safefall')tagged=true;
        if(!tagged||!overwrite)return n;
        var m=new Method(O.ACC_PRIVATE,'ah$safefallTagComet','(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/entity/Entity;',null,null);
        var a=m.visitAnnotation('Lorg/spongepowered/asm/mixin/injection/ModifyArg;',true);
        var methods=a.visitArray('method');methods.visit(null,'shootComet(Lnet/minecraft/world/level/Level;ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)V');methods.visitEnd();
        var at=a.visitAnnotation('at','Lorg/spongepowered/asm/mixin/injection/At;');at.visit('value','INVOKE');at.visit('target','Lnet/minecraft/world/level/Level;m_7967_(Lnet/minecraft/world/entity/Entity;)Z');at.visit('remap',false);at.visitEnd();
        a.visit('index',0);a.visit('require',1);a.visit('remap',false);a.visitEnd();
        m.visitVarInsn(O.ALOAD,1);m.visitLdcInsn('safefall');m.visitMethodInsn(O.INVOKEVIRTUAL,'net/minecraft/world/entity/Entity','m_20049_','(Ljava/lang/String;)Z',false);m.visitInsn(O.POP);m.visitVarInsn(O.ALOAD,1);m.visitInsn(O.ARETURN);m.maxStack=2;m.maxLocals=2;
        n.methods.set(index,m);print('AH_SAFEFALL_MODERN_COMET native trajectory preserved, protection tag retained');return n;
      }},
      atlas_legacy_curio:{target:{type:'CLASS',name:'net.foxelocklear.atlas_additions.item.curios.DescriptiveCurio'},transformer:function(n){
        if(!API.getSystemPropertyFlag('arcanehorizons.compat.atlas.legacycurio')||String(n.superName)!==OLD)return n;
        var ctor=0,hover=0;
        for(var i=0;i<n.methods.size();i++)for(var op=n.methods.get(i).instructions.getFirst();op!=null;op=op.getNext())if(op.getOpcode()===183&&String(op.owner)===OLD){
            if(String(op.name)==='<init>'&&String(op.desc)===DESC)ctor++;
            else if(String(op.desc)==='(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Ljava/util/List;Lnet/minecraft/world/item/TooltipFlag;)V')hover++;
            else return n;
        }
        if(ctor!==1||hover!==1)return n;
        n.superName=OWN;
        for(var i=0;i<n.methods.size();i++)for(var op=n.methods.get(i).instructions.getFirst();op!=null;op=op.getNext())if(op.getOpcode()===183&&String(op.owner)===OLD)op.owner=OWN;
        print('AH_ATLAS_CURIO_API_COMPOSITION');return n;
      }},
      eclipse_render_arguments:{target:{type:'CLASS',name:'com.eclipsearcana.mixin.LivingEntityRendererMixin'},transformer:function(n){
        if(!API.getSystemPropertyFlag('arcanehorizons.compat.eclipse.apoli'))return n;
        var plans=[];
        for(var i=0;i<n.methods.size();i++){var m=n.methods.get(i);if(String(m.desc)!=='(F)F'||m.visibleAnnotations==null)continue;
          for(var j=0;j<m.visibleAnnotations.size();j++){var a=m.visibleAnnotations.get(j);if(String(a.desc)!=='Lorg/spongepowered/asm/mixin/injection/ModifyArg;')continue;
            var at=value(a,'at'),index=Number(value(a,'index'));if(at==null||String(value(at,'target'))!=='Lnet/minecraft/client/model/EntityModel;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;IIFFFF)V')return n;
            if(index<4||index>7)return n;plans.push({annotation:a,index:index});
          }
        }
        var mask=0;for(var i=0;i<plans.length;i++)mask|=1<<plans[i].index;
        var doors=String(n.name)==='com/example/chaotic_world_content/mixin/client/DoorsGweenMixin';
        if(plans.length!==(doors?2:4)||mask!==(doors?80:240))return n;
        for(var i=0;i<plans.length;i++){var a=plans[i].annotation;for(var j=0;j<a.values.size();j+=2)if(String(a.values.get(j))==='index'){if(plans[i].index===4)a.values.set(j+1,5);else if(plans[i].index===5)a.values.set(j+1,6);else if(plans[i].index===6)a.values.set(j+1,7);else a.values.set(j+1,8);}}
        print('AH_RENDER_TINT_COMPOSITION '+n.name);return n;
      }}
    };
    definitions.bielgg_render_arguments={target:{type:'CLASS',name:'com.example.chaotic_world_content.mixin.client.DoorsGweenMixin'},transformer:definitions.eclipse_render_arguments.transformer};
    return definitions;
}
