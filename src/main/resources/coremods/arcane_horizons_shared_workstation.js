/* Preserve both reviewed enchanting professions and one native workstation ticket pool. */
function initializeCoreMod() {
    var O=Java.type('org.objectweb.asm.Opcodes');
    var InsnList=Java.type('org.objectweb.asm.tree.InsnList');
    var Var=Java.type('org.objectweb.asm.tree.VarInsnNode');
    var Call=Java.type('org.objectweb.asm.tree.MethodInsnNode');
    var Jump=Java.type('org.objectweb.asm.tree.JumpInsnNode');
    var Label=Java.type('org.objectweb.asm.tree.LabelNode');
    var Frame=Java.type('org.objectweb.asm.tree.FrameNode');
    var Insn=Java.type('org.objectweb.asm.tree.InsnNode');
    var Ldc=Java.type('org.objectweb.asm.tree.LdcInsnNode');
    var Field=Java.type('org.objectweb.asm.tree.FieldInsnNode');
    var H='com/blueeyespark/schoolequipment/compat/SharedEnchantingWorkstation';
    var POI='Lnet/minecraft/world/entity/ai/village/poi/PoiType;';
    var KEY='Lnet/minecraft/resources/ResourceKey;';
    var REG='Lnet/minecraftforge/registries/IForgeRegistryInternal;';
    var PROF='Lnet/minecraft/world/entity/npc/VillagerProfession;';
    var VILL='Lnet/minecraft/world/entity/npc/Villager;';
    var FORGE='net/minecraftforge/registries/GameData$PointOfInterestTypeCallbacks';
    var MUNDO='ru/bananus/mundomagis/common/registry/VillagerRegistry';
    var MORE='moremagic/init/MoreMagicModVillagerProfessions';
    var ASSIGN='net/minecraft/world/entity/ai/behavior/AssignProfessionFromJobSite';
    var TYPE='net/minecraft/world/entity/ai/village/poi/PoiType';
    var RECORD='net/minecraft/world/entity/ai/village/poi/PoiRecord';
    function calls(m,owner,name,desc){
        var out=[];
        for(var i=m.instructions.getFirst();i!=null;i=i.getNext())
            if(i instanceof Call&&String(i.owner)===owner&&(name==null||String(i.name)===name)
                &&(desc==null||String(i.desc)===desc))out.push(i);
        return out;
    }
    function comparisons(m){
        var out=[];for(var i=m.instructions.getFirst();i!=null;i=i.getNext())
            if(i instanceof Jump&&i.getOpcode()===O.IF_ACMPNE)out.push(i);
        return out;
    }
    function predicatePlans(node,more){
        var methods=[];
        for(var n=0;n<node.methods.size();n++){
            var m=node.methods.get(n);
            if(String(m.desc)===(more?'(Ljava/lang/String;Lnet/minecraft/core/Holder;)Z':'(Lnet/minecraft/core/Holder;)Z'))methods.push(m);
        }
        if(methods.length!==(more?1:2))return null;
        var plans=[];
        for(var n=0;n<methods.length;n++){
            var m=methods[n],found=comparisons(m);
            if(found.length!==1||calls(m,'net/minecraft/core/Holder','get','()Ljava/lang/Object;').length!==(more?2:1))return null;
            (function(m,j){plans.push(function(){
                m.instructions.insertBefore(j,new Call(O.INVOKESTATIC,H,'matches','(Ljava/lang/Object;Ljava/lang/Object;)Z',false));
                m.instructions.set(j,new Jump(O.IFEQ,j.label));
            });})(m,found[0]);
        }
        return plans;
    }
    function morePlan(node){
        var m=null;
        for(var n=0;n<node.methods.size();n++)if(String(node.methods.get(n).name)==='lambda$registerProfessionPointsOfInterest$4')m=node.methods.get(n);
        if(m==null||String(m.desc)!=='(Lnet/minecraftforge/registries/RegisterEvent$RegisterHelper;)V')return null;
        var matches=calls(m,'java/util/Optional','isPresent','()Z');
        var ctors=calls(m,TYPE,'<init>','(Ljava/util/Set;II)V');
        if(matches.length!==1||ctors.length!==1)return null;
        var store=ctors[0].getNext();if(!(store instanceof Var)||store.getOpcode()!==O.ASTORE||store['var']!==6)return null;
        var call=matches[0],load=call.getPrevious();
        if(!(load instanceof Var)||load.getOpcode()!==O.ALOAD||load['var']!==5)return null;
        return function(){
            var add=new InsnList();add.add(new Var(O.ALOAD,4));add.add(new Var(O.ALOAD,3));
            m.instructions.insertBefore(call,add);
            m.instructions.set(call,new Call(O.INVOKESTATIC,H,'shouldSkipMoreRegistration','(Ljava/util/Optional;Ljava/lang/String;Lnet/minecraft/world/level/block/Block;)Z',false));
            var mark=new InsnList();mark.add(new Var(O.ALOAD,6));mark.add(new Ldc('more_magic:mage'));
            mark.add(new Call(O.INVOKESTATIC,H,'reviewedDefinition','('+POI+'Ljava/lang/String;)'+POI,false));mark.add(new Var(O.ASTORE,6));m.instructions.insert(store,mark);
            m.maxStack+=2;
        };
    }
    function mundoDefinition(node){
        var m=null;for(var n=0;n<node.methods.size();n++)if(String(node.methods.get(n).name)==='lambda$static$0')m=node.methods.get(n);
        if(m==null||String(m.desc)!=='()'+POI||calls(m,TYPE,'<init>','(Ljava/util/Set;II)V').length!==1)return null;
        var returns=[];for(var i=m.instructions.getFirst();i!=null;i=i.getNext())if(i.getOpcode()===O.ARETURN)returns.push(i);
        if(returns.length!==1)return null;
        return function(){var mark=new InsnList();mark.add(new Ldc('mundomagis:wizard_poi'));mark.add(new Call(O.INVOKESTATIC,H,'reviewedDefinition','('+POI+'Ljava/lang/String;)'+POI,false));m.instructions.insertBefore(returns[0],mark);m.maxStack++;};
    }
    function identityPlan(node){
        var m=null;for(var n=0;n<node.methods.size();n++)if(String(node.methods.get(n).name)==='equals'&&String(node.methods.get(n).desc)==='(Ljava/lang/Object;)Z')m=node.methods.get(n);
        if(m==null)return null;
        return function(){var add=new InsnList(),nativePath=new Label();
            add.add(new Var(O.ALOAD,0));add.add(new Var(O.ALOAD,1));
            add.add(new Call(O.INVOKESTATIC,'com/blueeyespark/schoolequipment/compat/ReviewedWorkstationIdentity','comparison','(Ljava/lang/Object;Ljava/lang/Object;)I',false));
            add.add(new Insn(O.DUP));add.add(new Insn(O.ICONST_M1));add.add(new Jump(O.IF_ICMPEQ,nativePath));add.add(new Insn(O.IRETURN));
            add.add(nativePath);add.add(new Frame(O.F_SAME1,0,null,1,[O.INTEGER]));add.add(new Insn(O.POP));m.instructions.insert(add);m.maxStack=Math.max(m.maxStack,3);
        };
    }
    function recordPlan(node){
        var m=null;for(var n=0;n<node.methods.size();n++)if(String(node.methods.get(n).name)==='<init>'&&String(node.methods.get(n).desc)==='(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Holder;ILjava/lang/Runnable;)V')m=node.methods.get(n);
        if(m==null)return null;var fields=[];
        for(var i=m.instructions.getFirst();i!=null;i=i.getNext())if(i instanceof Field&&i.getOpcode()===O.PUTFIELD&&String(i.owner)===RECORD&&String(i.desc)==='Lnet/minecraft/core/Holder;')fields.push(i);
        if(fields.length!==1)return null;
        return function(){m.instructions.insertBefore(fields[0],new Call(O.INVOKESTATIC,H,'normalizeStoredHolder','(Lnet/minecraft/core/Holder;)Lnet/minecraft/core/Holder;',false));};
    }
    function forgePlan(node){
        var desc='('+REG+'Lnet/minecraftforge/registries/RegistryManager;I'+KEY+POI+POI+')V',m=null;
        for(var n=0;n<node.methods.size();n++)if(String(node.methods.get(n).name)==='onAdd'&&String(node.methods.get(n).desc)===desc)m=node.methods.get(n);
        if(m==null||calls(m,'net/minecraftforge/registries/IForgeRegistryInternal','getSlaveMap',null).length!==1
            ||calls(m,'net/minecraft/world/entity/ai/village/poi/PoiType',null,'()Ljava/util/Set;').length!==2)return null;
        return function(){
            var add=new InsnList(),eligible=new Label(),done=new Label();
            add.add(new Var(O.ALOAD,4));add.add(new Call(O.INVOKEVIRTUAL,'java/lang/Object','toString','()Ljava/lang/String;',false));
            add.add(new Ldc('mundomagis:wizard_poi'));add.add(new Call(O.INVOKEVIRTUAL,'java/lang/String','contains','(Ljava/lang/CharSequence;)Z',false));
            add.add(new Jump(O.IFNE,eligible));
            add.add(new Var(O.ALOAD,4));add.add(new Call(O.INVOKEVIRTUAL,'java/lang/Object','toString','()Ljava/lang/String;',false));
            add.add(new Ldc('more_magic:mage'));add.add(new Call(O.INVOKEVIRTUAL,'java/lang/String','contains','(Ljava/lang/CharSequence;)Z',false));
            add.add(new Jump(O.IFEQ,done));add.add(eligible);add.add(new Frame(O.F_SAME,0,null,0,null));
            add.add(new Var(O.ALOAD,1));add.add(new Var(O.ALOAD,4));add.add(new Var(O.ALOAD,5));add.add(new Var(O.ALOAD,6));
            add.add(new Call(O.INVOKESTATIC,H,'retainCanonical','('+REG+KEY+POI+POI+')Z',false));
            add.add(new Jump(O.IFEQ,done));add.add(new Insn(O.RETURN));
            add.add(done);add.add(new Frame(O.F_SAME,0,null,0,null));
            m.instructions.insert(add);m.maxStack=Math.max(m.maxStack,4);
        };
    }
    function assignmentPlan(node){
        var methods=[];
        for(var n=0;n<node.methods.size();n++)if(String(node.methods.get(n).desc)==='('+VILL+'Lnet/minecraft/server/level/ServerLevel;'+PROF+')V')methods.push(node.methods.get(n));
        if(methods.length!==1)return null;
        var m=methods[0],found=calls(m,'net/minecraft/world/entity/npc/VillagerData',null,'('+PROF+')Lnet/minecraft/world/entity/npc/VillagerData;');
        if(found.length!==1)return null;
        return function(){
            var add=new InsnList();add.add(new Var(O.ALOAD,0));add.add(new Call(O.INVOKESTATIC,H,'chooseNewProfession','('+PROF+VILL+')'+PROF,false));
            m.instructions.insertBefore(found[0],add);m.maxStack++;
        };
    }
    function patch(node){
        var name=String(node.name),plans=[];
        for(var n=0;n<node.methods.size();n++)if(calls(node.methods.get(n),H,null,null).length>0||calls(node.methods.get(n),'com/blueeyespark/schoolequipment/compat/ReviewedWorkstationIdentity',null,null).length>0)return node;
        if(name===MUNDO){plans=predicatePlans(node,false);var p=mundoDefinition(node);if(plans==null||p==null)plans=null;else plans.push(p);}
        else if(name===MORE){plans=predicatePlans(node,true);var p=morePlan(node);if(plans==null||p==null)plans=null;else plans.push(p);}
        else if(name===FORGE){var p=forgePlan(node);plans=p==null?null:[p];}
        else if(name===ASSIGN){var p=assignmentPlan(node);plans=p==null?null:[p];}
        else if(name===TYPE){var p=identityPlan(node);plans=p==null?null:[p];}
        else if(name===RECORD){var p=recordPlan(node);plans=p==null?null:[p];}
        else return node;
        if(plans==null){print('AH_WORKSTATION_UNSUPPORTED '+name);return node;}
        for(var n=0;n<plans.length;n++)plans[n]();
        print('AH_WORKSTATION_APPLIED '+name);return node;
    }
    var out={};
    [FORGE,MUNDO,MORE,ASSIGN,TYPE,RECORD].forEach(function(name){out[name.replace(/[\/$]/g,'_')]={target:{type:'CLASS',name:name.replace(/\//g,'.')},optional:true,transformer:patch};});
    return out;
}
