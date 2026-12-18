// Keep both original rules. MixinExtras composes constant expressions instead of
// letting two exclusive ModifyConstant injectors claim the same instruction.
function initializeCoreMod() {
    var MethodNode = Java.type('org.objectweb.asm.tree.MethodNode');
    var ArrayList = Java.type('java.util.ArrayList');
    function fingerprint(method) {
        var text='';var list=method.instructions.toArray();
        for(var i=0;i<list.length;i++){var n=list[i],op=n.getOpcode();if(op<0)continue;text+=op+':';
            var t=n.getType();if(t===5||t===4)text+=n.owner+':'+n.name+':'+n.desc;
            else if(t===2)text+=n['var'];else if(t===1)text+=n.operand;else if(t===3)text+=n.desc;
            else if(t===9)text+=n.cst;else if(t===10)text+=n['var']+':'+n.incr;text+=';';}
        var a=1,b=0;for(var i=0;i<text.length;i++){a=(a+text.charCodeAt(i))%65521;b=(b+a)%65521;}return text.length+':'+(b*65536+a);
    }
    var OLD = 'Lorg/spongepowered/asm/mixin/injection/ModifyConstant;';
    var NEW = 'Lcom/llamalad7/mixinextras/injector/ModifyExpressionValue;';
    function get(a,k) { if(a.values!=null) for(var i=0;i<a.values.size();i+=2) if(String(a.values.get(i))===k) return a.values.get(i+1); return null; }
    function set(a,k,v) { if(a.values==null)a.values=new ArrayList(); for(var i=0;i<a.values.size();i+=2)if(String(a.values.get(i))===k){a.values.set(i+1,v);return;}a.values.add(k);a.values.add(v); }
    function change(node,name,descriptor,priority) {
        var found=null,annotation=null;
        for(var i=0;i<node.methods.size();i++) {var m=node.methods.get(i);if(String(m.name)!==name)continue;if(found!=null)return node;found=m;}
        if(found==null || String(found.desc)!==descriptor)return node;
        if(found.visibleAnnotations==null)return node;
        for(var i=0;i<found.visibleAnnotations.size();i++){var a=found.visibleAnnotations.get(i);if(String(a.desc)===NEW)return node;if(String(a.desc)===OLD)annotation=a;}
        if(annotation==null)return node;
        var expected=priority===null?'354:1920561260':'1300:1177998074';
        if(fingerprint(found)!==expected){print('AH_STACK_LIMIT_UNREVIEWED '+node.name);return node;}
        var constants=get(annotation,'constant');
        if(constants==null || constants.size()!==1 || Number(get(constants.get(0),'intValue'))!==64)return node;
        var methods=get(annotation,'method');
        if(methods==null || methods.size()!==1 || String(methods.get(0)).indexOf('handleSetCreativeModeSlot')!==0)return node;
        // Validate the original injection point before mutating any node.
        var at=new MethodNode().visitAnnotation('Lorg/spongepowered/asm/mixin/injection/At;',true);
        set(at,'value','CONSTANT');var args=new ArrayList();args.add('intValue=64');set(at,'args',args);
        var values=new ArrayList();values.add('method');values.add(methods);values.add('at');values.add(at);values.add('require');values.add(1);
        annotation.desc=NEW;annotation.values=values;
        // Runic reads the real slot capacity, including other mods' slot hooks.
        // Apply it last so the packet guard cannot multiply an already-expanded
        // slot limit a second time. The original handler body remains intact.
        if(priority!==null && node.invisibleAnnotations!=null) for(var i=0;i<node.invisibleAnnotations.size();i++) {
            var a=node.invisibleAnnotations.get(i);if(String(a.desc)==='Lorg/spongepowered/asm/mixin/Mixin;')set(a,'priority',priority);
        }
        print('AH_STACK_LIMIT_COMPOSITION '+node.name);
        return node;
    }
    return {
      runic_slot_guard:{target:{type:'CLASS',name:'com.otectus.runicskills.mixin.MixPackMulePacketListener'},transformer:function(n){return change(n,'runicskills$creativeLimit','(ILnet/minecraft/network/protocol/game/ServerboundSetCreativeModeSlotPacket;)I',900);}},
      unholy_stack_limit:{target:{type:'CLASS',name:'com.freezen.unholyhexcraft.mixin.CreativeSlotStackLimitMixin'},transformer:function(n){return change(n,'unholyhexcraft$boostCreativeCountLimit','(I)I',null);}}
    };
}
