/* Compose original healing and render policies; never replace foreign archives. */
function initializeCoreMod() {
    var O=Java.type('org.objectweb.asm.Opcodes');
    var Insn=Java.type('org.objectweb.asm.tree.InsnNode');
    var Call=Java.type('org.objectweb.asm.tree.MethodInsnNode');
    var Var=Java.type('org.objectweb.asm.tree.VarInsnNode');
    var List=Java.type('java.util.ArrayList');
    var Label=Java.type('org.objectweb.asm.Label');
    var Handle=Java.type('org.objectweb.asm.Handle');
    var Ldc=Java.type('org.objectweb.asm.tree.LdcInsnNode');
    var Type=Java.type('org.objectweb.asm.tree.TypeInsnNode');
    var Frame=Java.type('org.objectweb.asm.tree.FrameNode');
    var API=Java.type('net.minecraftforge.coremod.api.ASMAPI');
    var REDIRECT='Lorg/spongepowered/asm/mixin/injection/Redirect;';
    var FANTAZIA='net/arkadiyhimself/fantazia/mixin/MixinLivingEntityRenderer';
    var MAIN='net/arkadiyhimself/fantazia/Fantazia';
    var CUSTOM='net/arkadiyhimself/fantazia/client/models/item/CustomItemRenderer';
    var HATCHET='net/arkadiyhimself/fantazia/items/weapons/Range/HatchetItem';
    var TALENTS='net/arkadiyhimself/fantazia/api/capability/entity/ability/abilities/TalentsHolder';
    function talents(node) {
        if(String(node.name)!==TALENTS)return node;
        var m=null,desc='(Lnet/arkadiyhimself/fantazia/data/talents/BasicTalent;)V';
        for(var n=0;n<node.methods.size();n++){
            var item=node.methods.get(n);if(String(item.name)==='ah$clientTalentToast')return node;
            if(String(item.name)==='sendTalentToast'&&String(item.desc)===desc)m=item;
        }
        if(m==null||m.tryCatchBlocks.size()!==0||annotation(m,'Lnet/minecraftforge/api/distmarker/OnlyIn;')!=null)return node;
        var calls=0,toast=0;
        for(var i=m.instructions.getFirst();i!=null;i=i.getNext()){
            if(i instanceof Call&&String(i.owner)==='net/minecraft/client/Minecraft'&&mapped(i.name,'m_91087_'))calls++;
            if(i instanceof Type&&i.getOpcode()===O.NEW&&String(i.desc)===TALENTS+'$TalentToast')toast++;
        }
        if(calls!==1||toast!==1)return node;
        // Keep the original toast body on clients. Common talent acquisition
        // and synchronization remain unchanged, without verifying GUI classes on servers.
        m.name='ah$clientTalentToast';client(m);
        var wrapper=node.visitMethod(m.access,'sendTalentToast',desc,m.signature,null),end=new Label();
        wrapper.visitFieldInsn(O.GETSTATIC,'net/minecraftforge/fml/loading/FMLEnvironment','dist','Lnet/minecraftforge/api/distmarker/Dist;');
        wrapper.visitFieldInsn(O.GETSTATIC,'net/minecraftforge/api/distmarker/Dist','CLIENT','Lnet/minecraftforge/api/distmarker/Dist;');wrapper.visitJumpInsn(O.IF_ACMPNE,end);
        wrapper.visitVarInsn(O.ALOAD,0);wrapper.visitVarInsn(O.ALOAD,1);wrapper.visitMethodInsn(O.INVOKEVIRTUAL,TALENTS,'ah$clientTalentToast',desc,false);
        wrapper.visitLabel(end);wrapper.visitFrame(O.F_SAME,0,null,0,null);wrapper.visitInsn(O.RETURN);wrapper.visitMaxs(2,2);
        print('AH_FANTAZIA_TALENT_TOAST_SIDE_APPLIED original acquisition and client toast retained');return node;
    }
    function hatchet(node) {
        if(String(node.name)!==HATCHET)return node;
        var checks=[],casts=[],calls=[],frames=[],local='net/minecraft/client/player/LocalPlayer',abstractPlayer='Lnet/minecraft/client/player/AbstractClientPlayer;',animation='Ldev/kosmx/playerAnim/api/layered/IAnimation;';
        var bridge='com/blueeyespark/schoolequipment/compat/FantaziaClientAnimations';
        for(var n=0;n<node.methods.size();n++)for(var i=node.methods.get(n).instructions.getFirst();i!=null;i=i.getNext()){
            var m=node.methods.get(n),reviewed=(mapped(m.name,'m_5929_')&&String(m.desc)==='(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;I)V')||(mapped(m.name,'m_5551_')&&String(m.desc)==='(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;I)V');
            if((i instanceof Type&&String(i.desc)===local)||(i instanceof Call&&String(i.owner)==='net/arkadiyhimself/fantazia/client/models/PlayerAnimations'&&String(i.desc).indexOf(abstractPlayer)>=0))if(!reviewed)return node;
            if(i instanceof Type&&String(i.desc)===local){if(i.getOpcode()===O.INSTANCEOF)checks.push({method:node.methods.get(n),insn:i});else if(i.getOpcode()===O.CHECKCAST)casts.push(i);}
            if(i instanceof Call&&String(i.owner)==='net/arkadiyhimself/fantazia/client/models/PlayerAnimations'&&String(i.desc).indexOf(abstractPlayer)>=0)calls.push({method:node.methods.get(n),insn:i});
            if(i instanceof Frame)frames.push(i);
        }
        if(checks.length!==2||casts.length!==2||calls.length!==4)return node;
        var replacements=[];
        for(var n=0;n<calls.length;n++){
            var c=calls[n],name=String(c.insn.name),desc=String(c.insn.desc),replacement=null;
            if(name==='getAnimation'&&desc==='('+abstractPlayer+')'+animation)replacement={name:'getAnimation',desc:'(Ljava/lang/Object;)Ljava/lang/Object;',cast:true};
            if(name==='animatePlayer'&&desc==='('+abstractPlayer+animation+')V')replacement={name:'animate',desc:'(Ljava/lang/Object;Ljava/lang/Object;)V'};
            if(name==='animatePlayer'&&desc==='('+abstractPlayer+'Ljava/lang/String;)V')replacement={name:'animateNamed',desc:'(Ljava/lang/Object;Ljava/lang/String;)V'};
            if(replacement==null)return node;replacements.push(replacement);
        }
        for(var n=0;n<checks.length;n++)checks[n].method.instructions.set(checks[n].insn,new Call(O.INVOKESTATIC,bridge,'isLocalPlayer','(Ljava/lang/Object;)Z',false));
        for(var n=0;n<casts.length;n++)casts[n].desc='net/minecraft/world/entity/player/Player';
        for(var n=0;n<calls.length;n++){
            var c=calls[n],r=replacements[n];c.insn.owner=bridge;c.insn.name=r.name;c.insn.desc=r.desc;
            if(r.cast)c.method.instructions.insert(c.insn,new Type(O.CHECKCAST,'dev/kosmx/playerAnim/api/layered/IAnimation'));
        }
        for(var n=0;n<frames.length;n++)for(var a=0;a<2;a++){
            var values=a===0?frames[n].local:frames[n].stack;
            if(values!=null)for(var x=0;x<values.size();x++)if(String(values.get(x))===local)values.set(x,'net/minecraft/world/entity/player/Player');
        }
        print('AH_FANTAZIA_HATCHET_SIDE_APPLIED native throw and client animation policies retained');return node;
    }
    var PARTICLES={
        'net/arkadiyhimself/fantazia/registries/FTZParticleTypes':18,
        'net/arkadiyhimself/fantazia/api/capability/entity/effect/effects/DoomedEffect':1,
        'net/arkadiyhimself/fantazia/api/capability/entity/effect/effects/BarrierEffect':4,
        'net/arkadiyhimself/fantazia/events/CommonEvents':1
    };
    function particles(node) {
        var expected=PARTICLES[String(node.name)],found=[],list='net/arkadiyhimself/fantazia/util/library/RandomList';
        if(expected==null)return node;
        for(var n=0;n<node.methods.size();n++) {
            var m=node.methods.get(n);
            for(var i=m.instructions.getFirst();i!=null;i=i.getNext())if(i.getOpcode()===O.GETSTATIC&&String(i.desc)==='L'+list+';'){
                var key=String(i.owner).replace('net/arkadiyhimself/fantazia/particless/','')+'.'+String(i.name);
                if(String(i.owner).indexOf('net/arkadiyhimself/fantazia/particless/')===0&&['BloodParticle.BLOOD','SoulParticle.DOOMED_SOULS','BarrierParticle.PIECES','BarrierParticle.PIECES_FURY'].indexOf(key)>=0)found.push({method:m,insn:i,key:key});
            }
        }
        if(found.length!==expected)return node;
        for(var n=0;n<found.length;n++){
            var f=found[n],insns=f.method.instructions;
            insns.insertBefore(f.insn,new Ldc(f.key));
            insns.insertBefore(f.insn,new Call(O.INVOKESTATIC,'com/blueeyespark/schoolequipment/compat/FantaziaParticleLists','get','(Ljava/lang/String;)Ljava/lang/Object;',false));
            insns.set(f.insn,new Type(O.CHECKCAST,list));
        }
        print('AH_FANTAZIA_PARTICLE_LISTS_APPLIED '+node.name+' lookups='+found.length);return node;
    }
    var PACKETS={
        'net/arkadiyhimself/fantazia/networking/packets/PlayAnimationS2C':'lambda$handle$0',
        'net/arkadiyhimself/fantazia/networking/packets/PlaySoundForUIS2C':'lambda$handle$0',
        'net/arkadiyhimself/fantazia/networking/packets/SwingHandS2C':'lambda$handle$0',
        'net/arkadiyhimself/fantazia/networking/packets/AddParticleS2C':'lambda$handle$0',
        'net/arkadiyhimself/fantazia/networking/packets/KickOutOfGuiS2C':'lambda$handle$0',
        'net/arkadiyhimself/fantazia/networking/packets/capabilityupdate/SoundExpiredS2C':'lambda$handle$1',
        'net/arkadiyhimself/fantazia/networking/packets/capabilityupdate/EntityMadeSoundS2C':'lambda$handle$1'
    };
    function annotation(m,desc) {
        if(m.visibleAnnotations!=null)for(var a=0;a<m.visibleAnnotations.size();a++)
            if(String(m.visibleAnnotations.get(a).desc)===desc)return m.visibleAnnotations.get(a);
        return null;
    }
    function value(a,key) {
        if(a==null||a.values==null)return null;
        for(var i=0;i<a.values.size();i+=2)if(String(a.values.get(i))===key)return a.values.get(i+1);
        return null;
    }
    function code(m) {
        var result=[];
        for(var i=m.instructions.getFirst();i!=null;i=i.getNext())if(i.getOpcode()>=0)result.push(i);
        return result;
    }
    function matches(insns,opcodes) {
        if(insns.length!==opcodes.length)return false;
        for(var i=0;i<insns.length;i++)if(insns[i].getOpcode()!==opcodes[i])return false;
        return true;
    }
    function mapped(name,srg){return String(name)===String(API.mapMethod(srg));}
    function client(member) {
        var a=member.visitAnnotation('Lnet/minecraftforge/api/distmarker/OnlyIn;',true);
        a.visitEnum('value','Lnet/minecraftforge/api/distmarker/Dist;','CLIENT');
    }
    function packet(node) {
        var name=PACKETS[String(node.name)],callback=null,register=null,handle=null;
        if(name==null)return node;
        for(var n=0;n<node.methods.size();n++){
            var m=node.methods.get(n);
            if(String(m.name)===name&&String(m.desc)==='()V')callback=m;
            if(String(m.name)==='register'&&String(m.desc)==='(Lnet/minecraftforge/network/simple/SimpleChannel;I)V')register=m;
            if(String(m.name)==='handle'&&String(m.desc)==='(Lnet/minecraftforge/network/NetworkEvent$Context;)V')handle=m;
        }
        if(callback==null||register==null||handle==null||annotation(callback,'Lnet/minecraftforge/api/distmarker/OnlyIn;')!=null)return node;
        var direction=false,enqueue=false,clientCode=false;
        for(var i=register.instructions.getFirst();i!=null;i=i.getNext())if(i.getOpcode()===O.GETSTATIC&&String(i.owner)==='net/minecraftforge/network/NetworkDirection'&&String(i.name)==='PLAY_TO_CLIENT')direction=true;
        for(var i=handle.instructions.getFirst();i!=null;i=i.getNext())if(i.getOpcode()===O.INVOKEDYNAMIC){
            var args=i.bsmArgs;
            for(var x=0;x<args.length;x++)if(args[x] instanceof Handle&&String(args[x].getOwner())===String(node.name)&&String(args[x].getName())===name&&String(args[x].getDesc())==='()V')enqueue=true;
        }
        for(var i=callback.instructions.getFirst();i!=null;i=i.getNext())if(i instanceof Call&&(String(i.owner).indexOf('net/minecraft/client/')===0||String(i.owner).indexOf('net/arkadiyhimself/fantazia/client/')===0))clientCode=true;
        if(!direction||!enqueue||!clientCode)return node;
        // Only the already client-directed packet callback is client-only.
        // Keep native registration, direction, codec and enqueue/handled code.
        client(callback);print('AH_FANTAZIA_PACKET_SIDE_APPLIED '+node.name);return node;
    }
    function startup(node) {
        if(String(node.name)!==MAIN)return node;
        var init=null,get=null,model=null,field=null;
        for(var n=0;n<node.methods.size();n++){
            var m=node.methods.get(n);
            if(String(m.name)==='<clinit>')init=m;
            if(String(m.name)==='getItemsRenderer'&&String(m.desc)==='()Lnet/minecraft/client/renderer/BlockEntityWithoutLevelRenderer;')get=m;
            if(String(m.name)==='itemModelRes'&&String(m.desc)==='(Ljava/lang/String;)Lnet/minecraft/client/resources/model/ModelResourceLocation;')model=m;
        }
        for(var n=0;n<node.fields.size();n++)if(String(node.fields.get(n).name)==='CUSTOM_RENDERER'&&String(node.fields.get(n).desc)==='L'+CUSTOM+';')field=node.fields.get(n);
        if(init==null||get==null||model==null||field==null||get.tryCatchBlocks.size()!==0)return node;
        var instructions=code(init),tail=instructions.slice(instructions.length-5),getter=code(get);
        if(!matches(tail,[O.NEW,O.DUP,O.INVOKESPECIAL,O.PUTSTATIC,O.RETURN])||String(tail[0].desc)!==CUSTOM||String(tail[2].owner)!==CUSTOM||String(tail[2].name)!=='<init>'||String(tail[2].desc)!=='()V'||String(tail[3].owner)!==MAIN||String(tail[3].name)!=='CUSTOM_RENDERER')return node;
        if(!matches(getter,[O.GETSTATIC,O.ARETURN])||String(getter[0].owner)!==MAIN||String(getter[0].name)!=='CUSTOM_RENDERER')return node;
        // No renderer is constructed during common mod loading. The original
        // client constructor still supplies exactly one lazily initialized value.
        for(var n=0;n<4;n++)init.instructions.remove(tail[n]);
        field.access=field.access&~O.ACC_FINAL;client(field);client(get);client(model);
        get.instructions.clear();if(get.localVariables!=null)get.localVariables.clear();
        get.visibleLocalVariableAnnotations=null;get.invisibleLocalVariableAnnotations=null;
        get.access=get.access|O.ACC_SYNCHRONIZED;
        var ready=new Label();
        get.visitFieldInsn(O.GETSTATIC,MAIN,'CUSTOM_RENDERER','L'+CUSTOM+';');get.visitJumpInsn(O.IFNONNULL,ready);
        get.visitTypeInsn(O.NEW,CUSTOM);get.visitInsn(O.DUP);get.visitMethodInsn(O.INVOKESPECIAL,CUSTOM,'<init>','()V',false);
        get.visitFieldInsn(O.PUTSTATIC,MAIN,'CUSTOM_RENDERER','L'+CUSTOM+';');get.visitLabel(ready);get.visitFrame(O.F_SAME,0,null,0,null);
        get.visitFieldInsn(O.GETSTATIC,MAIN,'CUSTOM_RENDERER','L'+CUSTOM+';');get.visitInsn(O.ARETURN);get.maxStack=2;get.maxLocals=0;
        print('AH_FANTAZIA_SERVER_STARTUP_APPLIED original renderer initialized only on client use');
        return node;
    }
    function renderer(node) {
        if(String(node.name)!==FANTAZIA)return node;
        var descriptor='(Lnet/minecraft/client/model/EntityModel;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;IIFFFF)V',m=null;
        for(var n=0;n<node.methods.size();n++)if(String(node.methods.get(n).name)==='cancelRender'&&String(node.methods.get(n).desc)===descriptor)m=node.methods.get(n);
        if(m==null||m.tryCatchBlocks.size()!==0)return node;
        var a=annotation(m,REDIRECT),at=value(a,'at');
        if(at==null||String(value(at,'target'))!=='Lnet/minecraft/client/model/EntityModel;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;IIFFFF)V')return node;
        var i=code(m),tail=i.slice(i.length-13);
        if(!matches(tail,[O.ILOAD,O.IFEQ,O.ALOAD,O.ALOAD,O.ALOAD,O.ILOAD,O.ILOAD,O.FLOAD,O.FLOAD,O.FLOAD,O.FLOAD,O.INVOKEVIRTUAL,O.RETURN]))return node;
        if(tail[0]['var']!==10)return node;
        for(var s=2;s<=10;s++)if(!(tail[s] instanceof Var)||tail[s]['var']!==s-1)return node;
        if(!(tail[11] instanceof Call)||String(tail[11].owner)!=='net/minecraft/client/model/EntityModel'||!mapped(tail[11].name,'m_7695_')||String(tail[11].desc)!=='(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;IIFFFF)V')return node;
        var checks={};
        for(var x=0;x<i.length;x++)if(i[x] instanceof Call)checks[String(i[x].owner)+'.'+String(i[x].name)+String(i[x].desc)]=true;
        if(!checks['net/arkadiyhimself/fantazia/api/capability/entity/data/newdata/EvasionData.getIFrames()I']||!checks['net/arkadiyhimself/fantazia/api/capability/entity/ability/abilities/Dash.isDashing()Z']||!checks['net/arkadiyhimself/fantazia/api/capability/entity/ability/abilities/Dash.getLevel()I'])return node;
        // Preserve every original evasion/dash guard. Let the native operation
        // chain render only when permitted, so Apoli's wrapper stays reachable.
        var cursor=tail[0].getNext();
        while(cursor!=null){var next=cursor.getNext();m.instructions.remove(cursor);cursor=next;}
        m.instructions.add(new Insn(O.IRETURN));m.desc=descriptor.substring(0,descriptor.length-1)+'Z';m.signature=null;
        if(m.localVariables!=null)m.localVariables.clear();m.visibleLocalVariableAnnotations=null;m.invisibleLocalVariableAnnotations=null;
        a.desc='Lcom/llamalad7/mixinextras/injector/WrapWithCondition;';
        for(var n=0;n<a.values.size();n+=2)if(String(a.values.get(n))==='at'){var ats=new List();ats.add(at);a.values.set(n+1,ats);}
        print('AH_FANTAZIA_RENDER_APPLIED native evasion and dash condition with operation chain');
        return node;
    }
    var targets={
        fantazia_talent_toast_side:{target:{type:'CLASS',name:TALENTS.replace(/\//g,'.')},transformer:talents},
        fantazia_hatchet_side:{target:{type:'CLASS',name:HATCHET.replace(/\//g,'.')},transformer:hatchet},
        fantazia_client_startup:{target:{type:'CLASS',name:MAIN.replace(/\//g,'.')},transformer:startup},
        fantazia_render_condition:{target:{type:'CLASS',name:FANTAZIA.replace(/\//g,'.')},transformer:renderer}
    };
    for(var owner in PACKETS)targets['fantazia_packet_'+owner.replace(/\//g,'_')]={target:{type:'CLASS',name:owner.replace(/\//g,'.')},transformer:packet};
    for(var owner in PARTICLES)targets['fantazia_particles_'+owner.replace(/\//g,'_')]={target:{type:'CLASS',name:owner.replace(/\//g,'.')},transformer:particles};
    return targets;
}
