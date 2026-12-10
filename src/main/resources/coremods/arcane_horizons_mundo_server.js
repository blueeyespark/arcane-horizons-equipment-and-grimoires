/* MundoMagis 1.0.2: keep client tooltip code off dedicated servers. */
function initializeCoreMod() {
    var O=Java.type('org.objectweb.asm.Opcodes');
    var Call=Java.type('org.objectweb.asm.tree.MethodInsnNode');
    var Var=Java.type('org.objectweb.asm.tree.VarInsnNode');
    var API=Java.type('net.minecraftforge.coremod.api.ASMAPI');
    var OWNER='ru/bananus/mundomagis/common/items/base/AbstractMagicWand';
    function patch(node) {
        if(String(node.name)!==OWNER)return node;
        var tooltip=null,use=null,shift=[];
        for(var n=0;n<node.methods.size();n++) {
            var m=node.methods.get(n);
            if(String(m.name)===String(API.mapMethod('m_7373_'))&&String(m.desc)==='(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Ljava/util/List;Lnet/minecraft/world/item/TooltipFlag;)V')tooltip=m;
            if(String(m.name)===String(API.mapMethod('m_7203_'))&&String(m.desc)==='(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResultHolder;')use=m;
        }
        if(tooltip==null||use==null)return node;
        var clientTooltip=false;
        for(var i=tooltip.instructions.getFirst();i!=null;i=i.getNext())
            if(i instanceof Call&&String(i.owner)==='net/minecraft/client/Minecraft')clientTooltip=true;
        for(var i=use.instructions.getFirst();i!=null;i=i.getNext())
            if(i instanceof Call&&String(i.owner)==='net/minecraft/client/gui/screens/Screen'&&String(i.name)===String(API.mapMethod('m_96638_'))&&String(i.desc)==='()Z')shift.push(i);
        if(!clientTooltip||shift.length!==1)return node;
        // Forge's native RuntimeDistCleaner runs AFTER coremods. Retain the exact
        // tooltip body on clients, strip only that client-only override on servers.
        var side=tooltip.visitAnnotation('Lnet/minecraftforge/api/distmarker/OnlyIn;',true);
        side.visitEnum('value','Lnet/minecraftforge/api/distmarker/Dist;','CLIENT');
        // Casting/capabilities remain original; use the actual player's sneak state.
        use.instructions.insertBefore(shift[0],new Var(O.ALOAD,2));
        use.instructions.set(shift[0],new Call(O.INVOKEVIRTUAL,'net/minecraft/world/entity/player/Player',String(API.mapMethod('m_6144_')),'()Z',false));
        use.maxStack++;
        print('AH_MUNDO_SERVER_WAND_APPLIED native client-only tooltip and player input');
        return node;
    }
    return {'mundo_wand_server':{target:{type:'CLASS',name:OWNER.replace(/\//g,'.')},transformer:patch}};
}
