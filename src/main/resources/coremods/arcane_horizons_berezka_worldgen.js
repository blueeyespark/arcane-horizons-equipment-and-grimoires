/* Only the reviewed extension's four modern-only structure/set registrations. */
function initializeCoreMod(){
    var O=Java.type('org.objectweb.asm.Opcodes');
    var Call=Java.type('org.objectweb.asm.tree.MethodInsnNode');
    var Var=Java.type('org.objectweb.asm.tree.VarInsnNode');
    var Ldc=Java.type('org.objectweb.asm.tree.LdcInsnNode');
    var Field=Java.type('org.objectweb.asm.tree.FieldInsnNode');
    var OWNER='org/berezka/berezka_api_for_irons_spellbooks/Config';
    var API='org/berezka/berezka_api/API';
    var DESC='(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V';
    var H='com/blueeyespark/schoolequipment/compat/BerezkaIronWorldgenCompatibility';
    function previous(i){i=i.getPrevious();while(i!=null&&i.getOpcode()<0)i=i.getPrevious();return i;}
    function patch(node){
        if(String(node.name)!==OWNER)return node;
        var method=null;for(var n=0;n<node.methods.size();n++){var m=node.methods.get(n);if(String(m.name)==='registerStructures'&&String(m.desc)==='()V')method=m;}
        if(method==null)return node;
        var total=0,plans=[],keys={};
        for(var i=method.instructions.getFirst();i!=null;i=i.getNext()){
            if(!(i instanceof Call))continue;
            if(String(i.owner)===H)return node;
            if(String(i.owner)!==API||String(i.name)!=='registerResourcePackData'||String(i.desc)!==DESC)continue;
            total++;
            var data=previous(i),name=previous(data),path=previous(name),namespace=previous(path);
            if(!(name instanceof Ldc)||['citadel.json','ice_spider_den.json'].indexOf(String(name.cst))<0)continue;
            if(!(data instanceof Var)||data.getOpcode()!==O.ALOAD||!(path instanceof Field)||path.getOpcode()!==O.GETSTATIC
                ||String(path.owner)!=='org/berezka/berezka_api/LoaderCompat'||String(path.desc)!=='Ljava/lang/String;'
                ||['structuresPaths','structureSetsPaths'].indexOf(String(path.name))<0
                ||!(namespace instanceof Ldc)||String(namespace.cst)!=='irons_spellbooks')return node;
            var key=String(name.cst)+'/'+String(path.name);if(keys[key])return node;keys[key]=true;plans.push(i);
        }
        if(total!==19||plans.length!==4){print('AH_BEREZKA_WORLDGEN_UNSUPPORTED native registration shape');return node;}
        for(var n=0;n<plans.length;n++)method.instructions.set(plans[n],new Call(O.INVOKESTATIC,H,'register',DESC,false));
        print('AH_BEREZKA_WORLDGEN_APPLIED four reviewed native-pool registrations');return node;
    }
    function factories(node){
        if(String(node.name)!=='org/berezka/berezka_api/LoaderCompat')return node;
        var plans=[];
        for(var n=0;n<node.methods.size();n++){
            var m=node.methods.get(n);if(String(m.name)!=='createResourceLocation')continue;
            var dual=String(m.desc)==='(Ljava/lang/String;Ljava/lang/String;)Lnet/minecraft/resources/ResourceLocation;';
            if(!dual&&String(m.desc)!=='(Ljava/lang/String;)Lnet/minecraft/resources/ResourceLocation;')return node;
            var code=[];for(var i=m.instructions.getFirst();i!=null;i=i.getNext())if(i.getOpcode()>=0)code.push(i);
            if(code.length!==(dual?4:3))return node;
            for(var l=0;l<(dual?2:1);l++)if(!(code[l] instanceof Var)||code[l].getOpcode()!==O.ALOAD||code[l]['var']!==l)return node;
            var call=code[dual?2:1];
            if(!(call instanceof Call)||call.getOpcode()!==O.INVOKESTATIC||String(call.owner)!=='net/minecraft/resources/ResourceLocation'
                ||String(call.name)!==(dual?'fromNamespaceAndPath':'parse')||String(call.desc)!==String(m.desc)
                ||code[code.length-1].getOpcode()!==O.ARETURN)return node;
            plans.push({method:m,call:call,name:dual?'resourceLocation':'parseResourceLocation'});
        }
        if(plans.length!==2)return node;
        for(var n=0;n<plans.length;n++){var p=plans[n];p.method.instructions.set(p.call,new Call(O.INVOKESTATIC,H,p.name,String(p.method.desc),false));}
        print('AH_BEREZKA_RESOURCE_FACTORIES_APPLIED native constructor semantics');return node;
    }
    return {
        'berezka_iron_resources':{target:{type:'CLASS',name:OWNER.replace(/\//g,'.')},transformer:patch},
        'berezka_resource_factories':{target:{type:'CLASS',name:'org.berezka.berezka_api.LoaderCompat'},transformer:factories}
    };
}
