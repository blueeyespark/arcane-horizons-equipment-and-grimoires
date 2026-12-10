// Runtime-only migration of reviewed original addon classes. Never writes jars.
var AH_REMAINING_SHAPES = {"com/mrcrayfish/guns/mixin/common/LivingEntityMixin":{"compressed":"2772:6f8a3f4c:388b108c","frames":{"<init>()V":[],"capture(Lnet/minecraft/world/damagesource/DamageSource;FLorg/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable;)V":[],"modifyApplyKnockbackArgs(Lnet/minecraft/world/entity/LivingEntity;DDD)V":[1,3]},"mode":"cgm","original":"2962:f5b8abaa:41b455ea","repaired":"2761:13c423bb:d21cd0bb"},"com/recolortablet/mixin/vanilla/EntityRenderDispatcherMixin":{"compressed":"5175:79f31bd1:987c5291","frames":{"<clinit>()V":[],"<init>()V":[],"recolortablet$fireSprite0(Lnet/minecraft/client/resources/model/Material;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;":[1],"recolortablet$fireSprite1(Lnet/minecraft/client/resources/model/Material;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;":[1],"recolortablet$resolveBucket(Lnet/minecraft/world/entity/Entity;)Ljava/lang/String;":[3,1]},"mode":"recolor","original":"5681:c08cde08:9e322068","repaired":"5487:fc621e32:7afc7592"},"com/recolortablet/mixin/vanilla/ScreenEffectRendererMixin":{"compressed":"4903:38a72460:608bca80","frames":{"<clinit>()V":[],"<init>()V":[],"recolortablet$currentBucket(Lnet/minecraft/world/entity/player/Player;)Ljava/lang/String;":[1,3],"recolortablet$fireOverlaySprite(Lnet/minecraft/client/resources/model/Material;Lnet/minecraft/client/Minecraft;Lcom/mojang/blaze3d/vertex/PoseStack;)Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;":[1,2]},"mode":"recolor","original":"5278:368f34c4:d0043a84","repaired":"5192:377f889d:5c00f7bd"},"dev/higurashi/legendary_spellbooks/common/entity/mobs/summoned/SummonedHauntedGuardEntity":{"compressed":"19311:230ace4b:5c46044b","frames":{"<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;)V":[],"<init>(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)V":[],"createAttackGoal(IIF)Lnet/miauczel/legendary_monsters/entity/ai/goal/IAttackGoal;":[],"getSummoner()Lnet/minecraft/world/entity/Entity;":[],"lambda$registerGoals$0(Lnet/minecraft/world/entity/LivingEntity;)Z":[3,4],"m_6469_(Lnet/minecraft/world/damagesource/DamageSource;F)Z":[3],"m_6667_(Lnet/minecraft/world/damagesource/DamageSource;)V":[],"m_7307_(Lnet/minecraft/world/entity/Entity;)Z":[1,3,4],"m_8099_()V":[],"m_8107_()V":[],"onRemovedFromWorld()V":[],"onUnSummon()V":[3],"setupAttributes(IF)V":[]},"mode":"namespace","original":"20217:2ed2e27e:7a44591e","repaired":"20231:bf051010:40d87630"},"dev/higurashi/legendary_spellbooks/common/entity/mobs/summoned/SummonedHauntedKnightEntity":{"compressed":"18840:da2c61e8:84942128","frames":{"<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;)V":[],"<init>(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)V":[],"createAttackGoal(II)Lnet/miauczel/legendary_monsters/entity/ai/goal/IAttackGoal;":[],"getSummoner()Lnet/minecraft/world/entity/Entity;":[],"lambda$registerGoals$0(Lnet/minecraft/world/entity/LivingEntity;)Z":[3,4],"m_6469_(Lnet/minecraft/world/damagesource/DamageSource;F)Z":[3],"m_6667_(Lnet/minecraft/world/damagesource/DamageSource;)V":[],"m_7307_(Lnet/minecraft/world/entity/Entity;)Z":[1,3,4],"m_8099_()V":[],"m_8107_()V":[],"onRemovedFromWorld()V":[],"onUnSummon()V":[3],"setupAttributes(IF)V":[]},"mode":"namespace","original":"19753:4a52bc6b:c8fda5ab","repaired":"19767:89035f1:3af242b1"},"dev/higurashi/legendary_spellbooks/mixin/entity/mobs/summoned/HauntedGuardEntityMixin":{"compressed":"1333:cf8bb5b3:6230ccd3","frames":{"<init>()V":[],"modifyDamage(F)F":[1]},"mode":"namespace","original":"1419:9727c435:c2b06df5","repaired":"1427:9df7fe75:721c4175"},"dev/higurashi/legendary_spellbooks/mixin/entity/mobs/summoned/HauntedKnightEntityMixin":{"compressed":"2069:2a6d83a8:e29a5a68","frames":{"<init>()V":[],"modifyDamage(F)F":[3]},"mode":"namespace","original":"2154:623438b:5c28f94b","repaired":"2168:c530795d:e64e0ddd"},"dev/higurashi/legendary_spellbooks/registry/LSEntityRegistry":{"compressed":"22396:b200002e:c0ed170e","frames":{"<clinit>()V":[],"<init>()V":[],"lambda$static$0()Lnet/minecraft/world/entity/EntityType;":[],"lambda$static$1()Lnet/minecraft/world/entity/EntityType;":[],"lambda$static$2()Lnet/minecraft/world/entity/EntityType;":[],"lambda$static$3()Lnet/minecraft/world/entity/EntityType;":[],"lambda$static$4()Lnet/minecraft/world/entity/EntityType;":[],"lambda$static$5()Lnet/minecraft/world/entity/EntityType;":[],"lambda$static$6()Lnet/minecraft/world/entity/EntityType;":[],"register(Lnet/minecraftforge/eventbus/api/IEventBus;)V":[]},"mode":"namespace","original":"22396:b200002e:c0ed170e","repaired":"22404:90a5dc62:515dde82"}};
function ahRemainingShape(c) {
    function val(v){if(v==null)return 'null';if(typeof v.size==='function'){var text='[';for(var j=0;j<v.size();j++)text+=val(v.get(j))+',';return text+']';}if(typeof v.desc!=='undefined'&&typeof v.values!=='undefined')return String(v.desc)+val(v.values);return String(v);}
    function ann(list){var text='';if(list!=null)for(var j=0;j<list.size();j++)text+=String(list.get(j).desc)+val(list.get(j).values);return text;}
    var s=String(c.name)+'|'+c.access+'|'+c.superName+'|'+c.signature+'|'+val(c.interfaces)+'|'+ann(c.visibleAnnotations)+ann(c.invisibleAnnotations);
    for(var f=0;f<c.fields.size();f++){var field=c.fields.get(f);s+='|'+field.name+':'+field.desc+':'+field.signature+':'+field.access+':'+val(field.value)+ann(field.visibleAnnotations)+ann(field.invisibleAnnotations);}
    for(var k=0;k<c.methods.size();k++) {
        var m=c.methods.get(k);s+='|'+m.name+m.desc+':'+m.access+':'+m.signature+ann(m.visibleAnnotations)+ann(m.invisibleAnnotations);
        for(var n=m.instructions.getFirst();n!=null;n=n.getNext()) {
            var t=n.getType();s+=';'+t+':'+n.getOpcode();
            if(t===1)s+=':'+n.operand;
            else if(t===2)s+=':'+n.var;
            else if(t===3||t===13)s+=':'+n.desc+(t===13?':'+n.dims:'');
            else if(t===4||t===5)s+=':'+n.owner+':'+n.name+':'+n.desc+(t===5?':'+n.itf:'');
            else if(t===6) {s+=':'+n.name+':'+n.desc+':'+n.bsm;for(var b=0;b<n.bsmArgs.length;b++)s+=':'+n.bsmArgs[b];}
            else if(t===7)s+=':'+m.instructions.indexOf(n.label);
            else if(t===14)s+=':'+val(n.local)+':'+val(n.stack);
            else if(t===9)s+=':'+String(n.cst);
            else if(t===10)s+=':'+n.var+':'+n.incr;
            else if(t===11||t===12) {
                s+=':'+m.instructions.indexOf(n.dflt);
                if(t===11)s+=':'+n.min+':'+n.max;else s+=':'+n.keys;
                for(var j=0;j<n.labels.size();j++)s+=':'+m.instructions.indexOf(n.labels.get(j));
            }
        }
    }
    // Structural guard, not a cryptographic archive identity claim. Archive SHA256
    // provenance and exact output equivalence are checked by the offline verifier.
    var a=0,b=0;for(var i=0;i<s.length;i++){a=((a<<5)-a+s.charCodeAt(i))|0;b=((b<<16)-(b<<6)-b+s.charCodeAt(i))|0;}
    return s.length+':'+(a>>>0).toString(16)+':'+(b>>>0).toString(16);
}

function initializeCoreMod() {
    var O=Java.type('org.objectweb.asm.Opcodes'),A=Java.type('net.minecraftforge.coremod.api.ASMAPI');
    var V=Java.type('org.objectweb.asm.tree.VarInsnNode'),I=Java.type('org.objectweb.asm.tree.InsnNode');
    var T=Java.type('org.objectweb.asm.Type'),H=Java.type('org.objectweb.asm.Handle'),L=Java.type('java.util.ArrayList');
    var red='Lorg/spongepowered/asm/mixin/injection/Redirect;';
    function copy(list){var out=new L();if(list!=null)out.addAll(list);return out;}
    function expand(m,owner,types){var frameIndex=0;
        var locals=new L();if((m.access&O.ACC_STATIC)===0)locals.add(String(m.name)==='<init>'?O.UNINITIALIZED_THIS:owner);
        var args=T.getArgumentTypes(String(m.desc));for(var j=0;j<args.length;j++){
            var t=args[j],sort=t.getSort();if(sort===T.OBJECT)locals.add(t.getInternalName());else if(sort===T.ARRAY)locals.add(t.getDescriptor());else if(sort===T.DOUBLE)locals.add(O.DOUBLE);else if(sort===T.FLOAT)locals.add(O.FLOAT);else if(sort===T.LONG)locals.add(O.LONG);else locals.add(O.INTEGER);
        }
        for(var n=m.instructions.getFirst();n!=null;n=n.getNext())if(n.getType()===14){
            var frameType=types==null?O.F_NEW:types[frameIndex++];if(frameType===O.F_NEW||frameType===O.F_FULL)locals=copy(n.local);
            else if(frameType===O.F_APPEND)locals.addAll(n.local);
            else if(frameType===O.F_CHOP)for(var j=0;j<n.local.size();j++)locals.remove(locals.size()-1);
            n.type=O.F_NEW;n.local=copy(locals);n.stack=copy(n.stack);
        }
    }
    function annotations(list){if(list==null)return;for(var i=0;i<list.size();i++){var a=list.get(i);a.desc=rename(a.desc);values(a.values);}}
    function rename(s){if(s==null)return null;var old=String(s),changed=old.replace(/net\/miauczel\/legendary_monsters\/entity\/AnimatedMonster\/Mobs\/AbandonedCrypt\/(HauntedGuardEntity|HauntedKnightEntity)/g,'net/miauczel/legendary_monsters/entity/AnimatedMonster/Mobs/CollapsedKingdom/$1');return changed===old?s:changed;}
    function value(v){
        if(v instanceof T)return T.getType(rename(v.getDescriptor()));
        if(v instanceof H)return new H(v.getTag(),rename(v.getOwner()),v.getName(),rename(v.getDesc()),v.isInterface());
        if(v instanceof L){values(v);return v;}
        if(v!=null&&typeof v.desc!=='undefined'&&typeof v.values!=='undefined'){v.desc=rename(v.desc);values(v.values);return v;}
        return rename(v);
    }
    function values(list){if(list==null)return;for(var i=0;i<list.size();i++)list.set(i,value(list.get(i)));}
    function names(list){if(list==null)return;for(var i=0;i<list.size();i++)list.set(i,rename(list.get(i)));}
    function namespace(c){
        c.superName=rename(c.superName);c.signature=rename(c.signature);c.outerClass=rename(c.outerClass);c.outerMethodDesc=rename(c.outerMethodDesc);
        names(c.interfaces);annotations(c.visibleAnnotations);annotations(c.invisibleAnnotations);annotations(c.visibleTypeAnnotations);annotations(c.invisibleTypeAnnotations);
        for(var k=0;k<c.fields.size();k++){var f=c.fields.get(k);f.desc=rename(f.desc);f.signature=rename(f.signature);f.value=value(f.value);annotations(f.visibleAnnotations);annotations(f.invisibleAnnotations);}
        for(var k=0;k<c.methods.size();k++){
            var m=c.methods.get(k);m.desc=rename(m.desc);m.signature=rename(m.signature);names(m.exceptions);
            annotations(m.visibleAnnotations);annotations(m.invisibleAnnotations);annotations(m.visibleTypeAnnotations);annotations(m.invisibleTypeAnnotations);
            if(m.visibleParameterAnnotations!=null)for(var p=0;p<m.visibleParameterAnnotations.length;p++)annotations(m.visibleParameterAnnotations[p]);
            if(m.invisibleParameterAnnotations!=null)for(var p=0;p<m.invisibleParameterAnnotations.length;p++)annotations(m.invisibleParameterAnnotations[p]);
            if(m.localVariables!=null)for(var j=0;j<m.localVariables.size();j++){var l=m.localVariables.get(j);l.desc=rename(l.desc);l.signature=rename(l.signature);}
            for(var j=0;j<m.tryCatchBlocks.size();j++)m.tryCatchBlocks.get(j).type=rename(m.tryCatchBlocks.get(j).type);
            for(var n=m.instructions.getFirst();n!=null;n=n.getNext()){
                var t=n.getType();
                if(t===3||t===4||t===5||t===13)n.desc=rename(n.desc);
                if(t===4||t===5)n.owner=rename(n.owner);
                if(t===9)n.cst=value(n.cst);
                if(t===6){n.desc=rename(n.desc);n.bsm=value(n.bsm);for(var j=0;j<n.bsmArgs.length;j++)n.bsmArgs[j]=value(n.bsmArgs[j]);}
                if(t===14){names(n.local);names(n.stack);}
            }
        }
        return c;
    }
    function recolor(c,frames){
        var material='Lnet/minecraft/client/resources/model/Material;',sprite='Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;';
        for(var k=0;k<c.methods.size();k++){
            var m=c.methods.get(k),name=String(m.name);if(name!=='recolortablet$fireOverlaySprite'&&name!=='recolortablet$fireSprite0'&&name!=='recolortablet$fireSprite1')continue;
            expand(m,String(c.name),frames==null?null:frames[String(m.name)+String(m.desc)]);
            var arg=(m.access&O.ACC_STATIC)!==0?0:1,insns=m.instructions.toArray();
            for(var j=0;j<insns.length;j++){
                var n=insns[j];if(n.getType()===2&&n.getOpcode()===O.ALOAD&&n.var===arg){var next=n.getNext();while(next!=null&&next.getOpcode()<0)next=next.getNext();m.instructions.remove(next);}
                if(n.getType()===14&&n.local!=null&&n.local.size()>arg&&String(n.local.get(arg))==='net/minecraft/client/resources/model/Material')n.local.set(arg,'net/minecraft/client/renderer/texture/TextureAtlasSprite');
            }
            if(m.localVariables!=null)for(var j=0;j<m.localVariables.size();j++){var l=m.localVariables.get(j);if(l.index===arg&&String(l.desc)===material)l.desc=sprite;}
            for(var j=0;j<m.visibleAnnotations.size();j++)if(String(m.visibleAnnotations.get(j).desc)===red)m.visibleAnnotations.get(j).desc='Lcom/llamalad7/mixinextras/injector/ModifyExpressionValue;';
            m.desc='('+sprite+String(m.desc).substring(1+material.length());
        }
        return c;
    }
    function guns(c,frames){
        var m=null;for(var k=0;k<c.methods.size();k++)if(String(c.methods.get(k).name)==='modifyApplyKnockbackArgs')m=c.methods.get(k);
        expand(m,String(c.name),frames==null?null:frames[String(m.name)+String(m.desc)]);
        var call=null;for(var n=m.instructions.getFirst();n!=null;n=n.getNext())if(n.getType()===5&&String(n.owner)==='net/minecraft/world/entity/LivingEntity'&&String(n.desc)==='(DDD)V')call=n;
        var cursor=call.getPrevious();for(var j=0;j<4;j++){while(cursor!=null&&cursor.getOpcode()<0)cursor=cursor.getPrevious();var prev=cursor.getPrevious();m.instructions.remove(cursor);cursor=prev;}
        m.instructions.set(call,new V(O.DLOAD,8));var map={'0':0,'2':1,'8':3,'10':5};
        for(var n=m.instructions.getFirst();n!=null;n=n.getNext()){
            if(n.getType()===2)n.var=map[String(n.var)];
            else if(n.getType()===14){var locals=new L(),slot=0;for(var j=0;j<n.local.size();j++){var item=n.local.get(j);if(map[String(slot)]!==undefined)locals.add(item);slot+=(String(item)===String(O.DOUBLE)||String(item)===String(O.LONG))?2:1;}n.local=locals;}
            else if(n.getOpcode()===O.RETURN)m.instructions.set(n,new I(O.DRETURN));
        }
        if(m.localVariables!=null)for(var j=m.localVariables.size()-1;j>=0;j--){var local=m.localVariables.get(j);if(map[String(local.index)]===undefined)m.localVariables.remove(j);else local.index=map[String(local.index)];}
        for(var j=0;j<m.visibleAnnotations.size();j++)if(String(m.visibleAnnotations.get(j).desc)===red){var a=m.visibleAnnotations.get(j);a.desc='Lorg/spongepowered/asm/mixin/injection/ModifyArg;';for(var v=a.values.size()-2;v>=0;v-=2)if(String(a.values.get(v))==='require'){a.values.remove(v+1);a.values.remove(v);}a.values.add('index');a.values.add(1);a.values.add('require');a.values.add(1);}
        m.desc='(D)D';m.signature=null;m.maxLocals=7;
        for(var j=0;j<c.invisibleAnnotations.size();j++)if(String(c.invisibleAnnotations.get(j).desc)==='Lorg/spongepowered/asm/mixin/Mixin;'){c.invisibleAnnotations.get(j).values.add('priority');c.invisibleAnnotations.get(j).values.add(1100);}
        return c;
    }
    function patch(c){
        var rule=AH_REMAINING_SHAPES[String(c.name)];if(rule==null)return c;
        var shape=ahRemainingShape(c);if(shape===rule.repaired)return c;
        if(shape!==rule.original&&shape!==rule.compressed){A.log('WARN','[Arcane Horizons] Retained unreviewed addon class '+c.name);return c;}
        if(rule.mode==='cgm'&&!A.getSystemPropertyFlag('arcanehorizons.compat.cgm.mineandslash'))return c;
        if(rule.mode==='namespace'&&!A.getSystemPropertyFlag('arcanehorizons.compat.legendary.collapsedkingdom'))return c;
        var frames=shape===rule.compressed?rule.frames:null;return rule.mode==='cgm'?guns(c,frames):rule.mode==='namespace'?namespace(c):recolor(c,frames);
    }
    var out={};Object.keys(AH_REMAINING_SHAPES).forEach(function(name){out['remaining_'+Object.keys(out).length]={target:{type:'CLASS',name:name.replace(/\//g,'.')},transformer:patch};});return out;
}
