// Shared runtime repairs. Original addon archives remain untouched.
var AH_SPECIAL_SHAPES = {"com/oblivioussp/spartanweaponry/util/Config":{"mode":"spartan","repaired":"153338:2b71c1c7:480b55a7","original":"153337:e49bffa7:15c472c7"},"com/userofbricks/expanded_combat/ExpandedCombat":{"mode":"expanded","repaired":"34582:34881e7c:e3e8f47c","original":"33652:59f5e177:b6c1bc77"},"dev/anima/AnimaClient":{"mode":"anima","repaired":"75425:be9dadb5:db95cbb5","original":"74953:42cbdc71:a19ec6f1"},"dev/higurashi/legendary_spellbooks/setups/ClientSetup":{"mode":"skin","repaired":"29685:e92c770e:d80e338e","original":"29685:f31bbb38:b7c5418"},"zettasword/wizardry_require/Config":{"mode":"wizardry-defaults","repaired":"27894:1f8ca77e:3a437be","original":"28086:9f8b546a:3c8f672a"},"zettasword/wizardry_require/WizardryRequire":{"mode":"wizardry-loader","repaired":"3682:1cb1b992:e7ecf932","original":"2874:83b71ea0:bbcd62a0"}};

function ahSpecialShape(c) {
    var s=String(c.name)+'|'+c.access+'|'+c.superName;
    for(var k=0;k<c.methods.size();k++) {
        var m=c.methods.get(k);s+='|'+m.name+m.desc+':'+m.access;
        for(var n=m.instructions.getFirst();n!=null;n=n.getNext()) {
            var t=n.getType();s+=';'+t+':'+n.getOpcode();
            if(t===1)s+=':'+n.operand;
            else if(t===2)s+=':'+n.var;
            else if(t===3||t===13)s+=':'+n.desc+(t===13?':'+n.dims:'');
            else if(t===4||t===5)s+=':'+n.owner+':'+n.name+':'+n.desc+(t===5?':'+n.itf:'');
            else if(t===6) {s+=':'+n.name+':'+n.desc+':'+n.bsm;for(var b=0;b<n.bsmArgs.length;b++)s+=':'+n.bsmArgs[b];}
            else if(t===7)s+=':'+m.instructions.indexOf(n.label);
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
    var O=Java.type('org.objectweb.asm.Opcodes'),MN=Java.type('org.objectweb.asm.tree.MethodNode');
    var MI=Java.type('org.objectweb.asm.tree.MethodInsnNode'),VI=Java.type('org.objectweb.asm.tree.VarInsnNode');
    var IN=Java.type('org.objectweb.asm.tree.InsnNode'),LN=Java.type('org.objectweb.asm.tree.LabelNode');
    var FN=Java.type('org.objectweb.asm.tree.FrameNode'),TC=Java.type('org.objectweb.asm.tree.TryCatchBlockNode');
    var DY=Java.type('org.objectweb.asm.tree.InvokeDynamicInsnNode'),H=Java.type('org.objectweb.asm.Handle'),T=Java.type('org.objectweb.asm.Type');
    var AS=Java.type('net.minecraftforge.coremod.api.ASMAPI');
    var E='net/minecraftforge/client/event/EntityRenderersEvent$AddLayers',L='net/minecraft/client/renderer/entity/LivingEntityRenderer';
    var C='net/minecraftforge/fml/javafmlmod/FMLJavaModLoadingContext';
    function invoke(m,op,owner,name,desc){m.instructions.add(new MI(op,owner,name,desc,false));}
    function patch(c) {
        var contract=AH_SPECIAL_SHAPES[String(c.name)];if(contract==null)return c;
        var shape=ahSpecialShape(c);if(shape===contract.repaired)return c;
        if(shape!==contract.original){AS.log('WARN','[Arcane Horizons] Unreviewed optional-addon shape retained: '+c.name);return c;}
        // Every structural check occurs before changing the supplied node.
        if(contract.mode==='spartan') {
            for(var i=0;i<c.methods.size();i++){var m=c.methods.get(i);if(String(m.name)==='onConfigLoad'&&String(m.desc)==='(Lnet/minecraftforge/fml/event/config/ModConfigEvent;)V')m.access|=O.ACC_SYNCHRONIZED;}
        } else if(contract.mode==='wizardry-defaults') {
            for(var i=0;i<c.methods.size();i++)if(String(c.methods.get(i).name)==='<clinit>') {
                var m=c.methods.get(i),calls=m.instructions.toArray();
                for(var n=0;n<calls.length;n++) {
                    var call=calls[n];if(call.getType()!==5||String(call.owner)!=='java/util/List'||String(call.name)!=='of'||String(call.desc)!=='(Ljava/lang/Object;)Ljava/util/List;')continue;
                    var value=call.getPrevious();while(value!=null&&value.getOpcode()<0)value=value.getPrevious();
                    m.instructions.remove(value);call.desc='()Ljava/util/List;';
                }
            }
        } else if(contract.mode==='wizardry-loader') {
            var configs={};
            for(var i=0;i<c.methods.size();i++)for(var call=c.methods.get(i).instructions.getFirst();call!=null;call=call.getNext()) {
                if(call.getType()!==5||String(call.owner)!==C||String(call.name)!=='registerConfig')continue;
                var desc=String(call.desc);configs[desc]=true;call.setOpcode(O.INVOKESTATIC);call.owner=c.name;call.name='ahcompat$registerConfig';call.desc='(L'+C+';'+desc.substring(1);call.itf=false;
            }
            Object.keys(configs).forEach(function(desc){
                var m=new MN(O.ACC_PUBLIC|O.ACC_STATIC|O.ACC_SYNTHETIC,'ahcompat$registerConfig','(L'+C+';'+desc.substring(1),null,null),active='net/minecraftforge/fml/ModLoadingContext';
                invoke(m,O.INVOKESTATIC,active,'get','()L'+active+';');
                var args=T.getArgumentTypes(desc),index=1;
                for(var i=0;i<args.length;i++){m.instructions.add(new VI(args[i].getOpcode(O.ILOAD),index));index+=args[i].getSize();}
                invoke(m,O.INVOKEVIRTUAL,active,'registerConfig',desc);m.instructions.add(new IN(O.RETURN));c.methods.add(m);
            });
            var ctor=new MN(O.ACC_PUBLIC,'<init>','()V',null,null);ctor.instructions.add(new VI(O.ALOAD,0));
            invoke(ctor,O.INVOKESTATIC,C,'get','()L'+C+';');invoke(ctor,O.INVOKESPECIAL,c.name,'<init>','(L'+C+';)V');ctor.instructions.add(new IN(O.RETURN));c.methods.add(ctor);
        } else if(contract.mode==='expanded') {
            var event='net/minecraftforge/fml/event/lifecycle/FMLClientSetupEvent',desc='(L'+event+';)V',original=null;
            for(var i=0;i<c.methods.size();i++)if(String(c.methods.get(i).name)==='clientSetup'&&String(c.methods.get(i).desc)===desc)original=c.methods.get(i);
            var wrapper=new MN(original.access,'clientSetup',desc,null,null);
            wrapper.visibleAnnotations=original.visibleAnnotations;wrapper.invisibleAnnotations=original.invisibleAnnotations;original.visibleAnnotations=null;original.invisibleAnnotations=null;
            original.name='ahcompat$clientSetupOnMainThread';original.desc='(L'+c.name+';L'+event+';)V';original.access=O.ACC_PRIVATE|O.ACC_STATIC|O.ACC_SYNTHETIC;
            wrapper.instructions.add(new VI(O.ALOAD,1));wrapper.instructions.add(new VI(O.ALOAD,0));wrapper.instructions.add(new VI(O.ALOAD,1));
            var bootstrap=new H(O.H_INVOKESTATIC,'java/lang/invoke/LambdaMetafactory','metafactory','(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite;',false);
            wrapper.instructions.add(new DY('run','(L'+c.name+';L'+event+';)Ljava/lang/Runnable;',bootstrap,T.getMethodType('()V'),new H(O.H_INVOKESTATIC,c.name,original.name,original.desc,false),T.getMethodType('()V')));
            invoke(wrapper,O.INVOKEVIRTUAL,event,'enqueueWork','(Ljava/lang/Runnable;)Ljava/util/concurrent/CompletableFuture;');wrapper.instructions.add(new IN(O.POP));wrapper.instructions.add(new IN(O.RETURN));c.methods.add(wrapper);
        } else if(contract.mode==='skin'||contract.mode==='anima') {
            for(var i=0;i<c.methods.size();i++)for(var call=c.methods.get(i).instructions.getFirst();call!=null;call=call.getNext()) {
                if(call.getType()!==5||String(call.owner)!==E)continue;
                if(contract.mode==='skin'&&String(call.name)==='getPlayerSkin'&&String(call.desc)==='(Ljava/lang/String;)Lnet/minecraft/client/renderer/entity/EntityRenderer;') {call.name='getSkin';call.desc='(Ljava/lang/String;)L'+L+';';}
                if(contract.mode==='anima'&&String(call.name)==='getRenderer'&&String(call.desc)==='(Lnet/minecraft/world/entity/EntityType;)L'+L+';') {
                    call.setOpcode(O.INVOKESTATIC);call.desc='(L'+E+';'+String(call.desc).substring(1);call.owner=c.name;call.name='ahcompat$livingRenderer';call.itf=false;
                }
            }
            if(contract.mode==='anima') {
                var m=new MN(O.ACC_PUBLIC|O.ACC_STATIC|O.ACC_SYNTHETIC,'ahcompat$livingRenderer','(L'+E+';Lnet/minecraft/world/entity/EntityType;)L'+L+';',null,null),start=new LN(),end=new LN(),handler=new LN();
                m.tryCatchBlocks.add(new TC(start,end,handler,'java/lang/ClassCastException'));
                m.instructions.add(start);m.instructions.add(new VI(O.ALOAD,0));m.instructions.add(new VI(O.ALOAD,1));invoke(m,O.INVOKEVIRTUAL,E,'getRenderer','(Lnet/minecraft/world/entity/EntityType;)L'+L+';');
                m.instructions.add(end);m.instructions.add(new IN(O.ARETURN));m.instructions.add(handler);m.instructions.add(new FN(O.F_SAME1,0,null,1,['java/lang/ClassCastException']));
                m.instructions.add(new IN(O.POP));m.instructions.add(new IN(O.ACONST_NULL));m.instructions.add(new IN(O.ARETURN));c.methods.add(m);
            }
        }
        return c;
    }
    var defs={};Object.keys(AH_SPECIAL_SHAPES).forEach(function(name,index){defs['ah_special_'+index]={target:{type:'CLASS',name:name.replace(/\//g,'.')},transformer:patch};});return defs;
}
