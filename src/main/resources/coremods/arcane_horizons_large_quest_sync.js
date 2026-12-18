function initializeCoreMod(){
 var API=Java.type('net.minecraftforge.coremod.api.ASMAPI');
 var O=Java.type('org.objectweb.asm.Opcodes'),Call=Java.type('org.objectweb.asm.tree.MethodInsnNode'),New=Java.type('org.objectweb.asm.tree.TypeInsnNode'),Insn=Java.type('org.objectweb.asm.tree.InsnNode'),List=Java.type('org.objectweb.asm.tree.InsnList');
 return {
  ftb_quest_splitter:{target:{type:'CLASS',name:'dev.ftb.mods.ftbquests.net.FTBQuestsNetHandler'},transformer:function(n){
   if(!API.getSystemPropertyFlag('arcanehorizons.compat.ftb.large_quest_sync'))return n;
   for(var i=0;i<n.methods.size();i++){var m=n.methods.get(i);if(String(m.name)!=='<clinit>')continue;
    for(var x=m.instructions.getFirst();x!=null;x=x.getNext())if(x.getType()===5&&String(x.owner)==='dev/architectury/networking/simple/SimpleNetworkManager'&&String(x.name)==='registerS2C'&&String(x.desc)==='(Ljava/lang/String;Ldev/architectury/networking/simple/MessageDecoder;)Ldev/architectury/networking/simple/MessageType;'){
     var next=x.getNext();while(next!=null&&next.getOpcode()<0)next=next.getNext();if(next==null||next.getOpcode()!==O.PUTSTATIC||String(next.name)!=='SYNC_QUESTS')continue;
     var split='dev/architectury/networking/transformers/SplitPacketTransformer',p=new List();p.add(new New(O.NEW,split));p.add(new Insn(O.DUP));p.add(new Call(O.INVOKESPECIAL,split,'<init>','()V',false));p.add(new Call(O.INVOKESTATIC,'java/util/List','of','(Ljava/lang/Object;)Ljava/util/List;',true));m.instructions.insertBefore(x,p);x.desc='(Ljava/lang/String;Ldev/architectury/networking/simple/MessageDecoder;Ljava/util/List;)Ldev/architectury/networking/simple/MessageType;';m.maxStack+=2;print('AH_FTB_QUEST_SPLITTER native quest codec uses Architectury fragmentation');return n;
    }
   }return n;
  }},
  architectury_quest_bundle:{target:{type:'CLASS',name:'dev.architectury.networking.NetworkManager'},transformer:function(n){
   if(!API.getSystemPropertyFlag('arcanehorizons.compat.ftb.large_quest_sync'))return n;
   for(var i=0;i<n.methods.size();i++){var m=n.methods.get(i);if(String(m.name)!=='toPacket'||String(m.desc)!=='(Ldev/architectury/networking/NetworkManager$Side;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/network/FriendlyByteBuf;)Lnet/minecraft/network/protocol/Packet;')continue;
    for(var x=m.instructions.getFirst();x!=null;x=x.getNext())if(x.getType()===5&&String(x.owner)===String(n.name)&&String(x.name)==='collectPackets'&&String(x.desc)==='(Ldev/architectury/networking/transformers/PacketSink;Ldev/architectury/networking/NetworkManager$Side;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/network/FriendlyByteBuf;)V'){
     x.owner='com/blueeyespark/schoolequipment/compat/QuestSyncTransport';x.name='collect';x.desc='(Ljava/lang/Object;Ljava/lang/Object;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/network/FriendlyByteBuf;)V';print('AH_FTB_QUEST_BUNDLE only FTB quest sync collects native parts into a vanilla bundle');return n;
    }
   }return n;
  }}
 };
}
