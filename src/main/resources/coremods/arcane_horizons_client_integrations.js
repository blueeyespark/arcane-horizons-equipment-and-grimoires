/* Optional provider API adapters. Provider files and settings remain intact. */
function initializeCoreMod() {
    var O=Java.type('org.objectweb.asm.Opcodes');
    var Method=Java.type('org.objectweb.asm.tree.MethodNode');
    var Var=Java.type('org.objectweb.asm.tree.VarInsnNode');
    var Call=Java.type('org.objectweb.asm.tree.MethodInsnNode');
    var Field=Java.type('org.objectweb.asm.tree.FieldInsnNode');
    var Insn=Java.type('org.objectweb.asm.tree.InsnNode');
    var Type=Java.type('org.objectweb.asm.Type');
    var Handle=Java.type('org.objectweb.asm.Handle');
    var List=Java.type('java.util.ArrayList');
    var OLD='mezz/jei/api/ingredients/subtypes/ISubtypeInterpreter';
    var LEGACY='mezz/jei/api/ingredients/subtypes/IIngredientSubtypeInterpreter';
    var CURIO='io/redspace/ironsspellbooks/item/curios/SimpleAttributeCurio';
    var OWN_CURIO='com/blueeyespark/schoolequipment/compat/OsmiumAttributeCurio';
    var erased='(Ljava/lang/Object;Lmezz/jei/api/ingredients/subtypes/UidContext;)Ljava/lang/String;';
    function rename(value){if(value==null)return null;var text=String(value),changed=text.split(OLD).join(LEGACY).split(CURIO).join(OWN_CURIO);return changed===text?value:changed;}
    function names(list){if(list!=null)for(var i=0;i<list.size();i++)list.set(i,rename(list.get(i)));}
    function mapped(value){
        if(value instanceof Type)return Type.getType(rename(value.getDescriptor()));
        if(value instanceof Handle)return new Handle(value.getTag(),rename(value.getOwner()),value.getName(),rename(value.getDesc()),value.isInterface());
        if(value instanceof List){values(value);return value;}
        if(value!=null&&typeof value.desc!=='undefined'&&typeof value.values!=='undefined'){value.desc=rename(value.desc);values(value.values);return value;}
        return rename(value);
    }
    function values(list){if(list!=null)for(var i=0;i<list.size();i++)list.set(i,mapped(list.get(i)));}
    function annotations(list){if(list!=null)for(var i=0;i<list.size();i++){var a=list.get(i);a.desc=rename(a.desc);values(a.values);}}
    function retarget(node){
        node.signature=rename(node.signature);names(node.interfaces);
        for(var f=0;f<node.fields.size();f++){var field=node.fields.get(f);field.desc=rename(field.desc);field.signature=rename(field.signature);}
        for(var m=0;m<node.methods.size();m++){
            var method=node.methods.get(m);method.desc=rename(method.desc);method.signature=rename(method.signature);
            annotations(method.visibleAnnotations);annotations(method.invisibleAnnotations);
            if(method.localVariables!=null)for(var l=0;l<method.localVariables.size();l++){var local=method.localVariables.get(l);local.desc=rename(local.desc);local.signature=rename(local.signature);}
            for(var i=method.instructions.getFirst();i!=null;i=i.getNext()){
                var type=i.getType();
                if(type===3||type===13)i.desc=rename(i.desc);
                else if(type===4||type===5){i.owner=rename(i.owner);i.desc=rename(i.desc);}
                else if(type===6){i.desc=rename(i.desc);i.bsm=mapped(i.bsm);for(var a=0;a<i.bsmArgs.length;a++)i.bsmArgs[a]=mapped(i.bsmArgs[a]);}
                else if(type===9)i.cst=mapped(i.cst);
                else if(type===14){names(i.local);names(i.stack);}
            }
        }
    }
    function bookbinder(node) {
        var interpreter=node.interfaces.contains(OLD),eligible=interpreter;
        var legacy=null,existing=false;
        for(var m=0;m<node.methods.size();m++) {
            var method=node.methods.get(m);
            if(String(method.name)==='getLegacyStringSubtypeInfo'&&String(method.desc)===erased)legacy=method;
            if(String(method.name)==='apply'&&String(method.desc)===erased)existing=true;
            for(var i=method.instructions.getFirst();i!=null;i=i.getNext())
                if(i instanceof Call&&String(i.desc).indexOf(OLD)>=0)eligible=true;
        }
        if(!eligible)return node;
        if(interpreter&&(legacy==null||existing)){print('AH_CLIENT_ADAPTER_UNSUPPORTED '+node.name);return node;}
        retarget(node);var result=node;
        if(interpreter) {
            var apply=new Method(O.ASM9,O.ACC_PUBLIC|O.ACC_BRIDGE|O.ACC_SYNTHETIC,'apply',erased,null,null);
            apply.instructions.add(new Var(O.ALOAD,0));apply.instructions.add(new Var(O.ALOAD,1));apply.instructions.add(new Var(O.ALOAD,2));
            apply.instructions.add(new Call(O.INVOKEVIRTUAL,result.name,'getLegacyStringSubtypeInfo',erased,false));
            apply.instructions.add(new Insn(O.ARETURN));apply.maxLocals=3;apply.maxStack=3;result.methods.add(apply);
        }
        print('AH_CLIENT_ADAPTER_APPLIED '+result.name);return result;
    }
    function spirit(node) {
        var owner=String(node.name),method=null,reads=0,booleanCalls=[],latest=0,legacy=0;
        for(var m=0;m<node.methods.size();m++)if(String(node.methods.get(m).name)==='registerCataclysm')method=node.methods.get(m);
        if(method==null)return node;
        for(var i=method.instructions.getFirst();i!=null;i=i.getNext()) {
            if(i instanceof Field&&String(i.owner)==='com/inolia_zaicek/spirit_mediumship_spell/config/SummonConfig'&&String(i.name)==='CATACLYSM_COMPAT_LATEST')reads++;
            if(i instanceof Call) {
                if(String(i.owner)==='com/blueeyespark/schoolequipment/client/SpiritRendererCompatibility')return node;
                if(String(i.owner)==='java/lang/Boolean'&&String(i.name)==='booleanValue'&&String(i.desc)==='()Z')booleanCalls.push(i);
                if(String(i.owner)===owner&&String(i.name)==='registerCataclysmAncientRemnantLatest')latest++;
                if(String(i.owner)===owner&&String(i.name)==='registerCataclysmAncientRemnantLegacy')legacy++;
            }
        }
        if(reads!==1||booleanCalls.length!==1||latest!==1||legacy!==1){print('AH_CLIENT_ADAPTER_UNSUPPORTED '+owner);return node;}
        method.instructions.insert(booleanCalls[0],new Call(O.INVOKESTATIC,'com/blueeyespark/schoolequipment/client/SpiritRendererCompatibility','useLatest','(Z)Z',false));
        print('AH_CLIENT_ADAPTER_APPLIED '+owner);return node;
    }
    function osmium(node) {
        var allocations=0,constructors=0,bad=false;
        var expected='(Lnet/minecraft/world/item/Item$Properties;Lnet/minecraft/world/entity/ai/attributes/Attribute;Lnet/minecraft/world/entity/ai/attributes/AttributeModifier;)V';
        for(var m=0;m<node.methods.size();m++)for(var i=node.methods.get(m).instructions.getFirst();i!=null;i=i.getNext()){
            if(i.getType()===3&&i.getOpcode()===O.NEW&&String(i.desc)===CURIO)allocations++;
            if(i instanceof Call&&String(i.owner)===CURIO&&String(i.name)==='<init>'){constructors++;if(String(i.desc)!==expected)bad=true;}
        }
        if(allocations===0&&constructors===0)return node;
        if(bad||allocations!==constructors){print('AH_CLIENT_ADAPTER_UNSUPPORTED '+node.name);return node;}
        retarget(node);print('AH_OSMIUM_CURIO_ADAPTER_APPLIED '+node.name+' constructors='+constructors);return node;
    }
    function restrictions(node) {
        var reads=[],writes=[],paths=[],H='com/blueeyespark/schoolequipment/compat/RestrictionsRecipeCompatibility';
        for(var m=0;m<node.methods.size();m++)for(var i=node.methods.get(m).instructions.getFirst();i!=null;i=i.getNext())if(i instanceof Call){
            if(String(i.owner)===H)return node;
            var owner=String(i.owner),name=String(i.name),desc=String(i.desc);
            if(owner==='net/minecraft/world/item/crafting/RecipeManager'){
                if((name==='getRecipes'||name==='m_44051_')&&desc==='()Ljava/util/Collection;')reads.push(i);
                if((name==='replaceRecipes'||name==='m_44024_')&&desc==='(Ljava/lang/Iterable;)V')writes.push(i);
            }
            if(owner==='net/minecraft/resources/ResourceLocation'&&(name==='getPath'||name==='m_135815_')&&desc==='()Ljava/lang/String;')paths.push(i);
        }
        if(reads.length!==1||writes.length!==1||paths.length!==1){print('AH_CLIENT_ADAPTER_UNSUPPORTED '+node.name);return node;}
        [[reads[0],'rawSnapshot','(Lnet/minecraft/world/item/crafting/RecipeManager;)Ljava/util/Collection;'],
         [writes[0],'replaceGenerated','(Lnet/minecraft/world/item/crafting/RecipeManager;Ljava/lang/Iterable;)V'],
         [paths[0],'schoolRecipePath','(Lnet/minecraft/resources/ResourceLocation;)Ljava/lang/String;']].forEach(function(plan){
            var call=plan[0];call.setOpcode(O.INVOKESTATIC);call.owner=H;call.name=plan[1];call.desc=plan[2];call.itf=false;
        });
        print('AH_RESTRICTIONS_RECIPE_ADAPTER_APPLIED '+node.name);return node;
    }
    function restrictionsColour(node) {
        var calls=[];
        for(var m=0;m<node.methods.size();m++) {
            var method=node.methods.get(m);
            if(String(method.name)!=='getSchoolColour'||String(method.desc)!=='()I')continue;
            for(var i=method.instructions.getFirst();i!=null;i=i.getNext())if(i instanceof Call&&String(i.owner)==='java/util/Objects'&&String(i.name)==='requireNonNull'&&String(i.desc)==='(Ljava/lang/Object;)Ljava/lang/Object;')calls.push(i);
        }
        if(calls.length!==1){print('AH_RESTRICTIONS_COLOUR_UNSUPPORTED '+node.name);return node;}
        calls[0].owner='com/blueeyespark/schoolequipment/compat/RestrictionsRecipeCompatibility';calls[0].name='displayColourOrDefault';
        print('AH_RESTRICTIONS_COLOUR_ADAPTER_APPLIED '+node.name);return node;
    }
    var result={};
    ['com/soljodowana/bookbinder/integration/BookbinderJei','com/soljodowana/bookbinder/integration/BookbinderJei$1','com/soljodowana/bookbinder/integration/BookbinderJei$2'].forEach(function(name){
        result[name.replace(/[\/$]/g,'_')]={target:{type:'CLASS',name:name.replace(/\//g,'.')},optional:true,transformer:bookbinder};
    });
    result.spirit_renderer={target:{type:'CLASS',name:'com.inolia_zaicek.spirit_mediumship_spell.client.OptionalClients'},optional:true,transformer:spirit};
    result.osmium_curios={target:{type:'CLASS',name:'com.Osmium.OsmiumsMagic.regi.ModItems'},optional:true,transformer:osmium};
    result.restrictions_recipes={target:{type:'CLASS',name:'com.relimer.ironsrestrictions.setup.DynamicRecipeGenerator'},optional:true,transformer:restrictions};
    result.restrictions_colour={target:{type:'CLASS',name:'com.relimer.ironsrestrictions.util.SchoolContainer'},optional:true,transformer:restrictionsColour};
    return result;
}
