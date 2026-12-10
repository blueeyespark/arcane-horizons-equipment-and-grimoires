from pathlib import Path
root=Path('src/main/java/com/blueeyespark/schoolequipment')
def derive(folder,source,target,changes):
    text=(root/folder/source).read_text()
    for a,b in changes:
        assert a in text,a
        text=text.replace(a,b)
    (root/folder/target).write_text(text)
derive('network','RequestPlanMaterialsPacket.java','RequestBuildOverviewPacket.java',[
 ('RequestPlanMaterialsPacket','RequestBuildOverviewPacket'),('PlanMaterialsSnapshotPacket','BuildOverviewSnapshotPacket'),('PlanMaterials','BuildPlanOverview'),
 ('int revision){','int revision,BuildPlanOverview.Mode mode){'),
 ('Objects.requireNonNull(bookId);','Objects.requireNonNull(mode);Objects.requireNonNull(bookId);'),
 ('b.writeVarInt(p.revision);','b.writeVarInt(p.revision);b.writeEnum(p.mode);'),
 ('b.readVarInt());','b.readVarInt(),b.readEnum(BuildPlanOverview.Mode.class));'),
 ('BuildPlanOverview.unavailable("','BuildPlanOverview.unavailable(p.mode,"'),
 ('p.planId,p.revision);','p.planId,p.revision,p.mode);')])
derive('network','PlanMaterialsSnapshotPacket.java','BuildOverviewSnapshotPacket.java',[
 ('PlanMaterialsSnapshotPacket','BuildOverviewSnapshotPacket'),('PlanMaterialsScreen','BuildOverviewScreen'),('PlanMaterials','BuildPlanOverview'),
 ('b.writeBoolean(p.report.available());','b.writeEnum(p.report.mode());b.writeBoolean(p.report.available());'),
 ('boolean available=b.readBoolean();','var mode=b.readEnum(BuildPlanOverview.Mode.class);boolean available=b.readBoolean();'),
 ('new BuildPlanOverview.Report(available,title,lines)','new BuildPlanOverview.Report(available,title,mode,lines)')])
derive('client','PlanMaterialsScreen.java','BuildOverviewScreen.java',[
 ('PlanMaterialsScreen','BuildOverviewScreen'),('PlanMaterialsSnapshotPacket','BuildOverviewSnapshotPacket'),('RequestPlanMaterialsPacket','RequestBuildOverviewPacket'),
 ('PlanMaterials.Report','BuildPlanOverview.Report'),
 ('private UUID requestId;','private BuildPlanOverview.Mode mode=BuildPlanOverview.Mode.OWNED_UNIQUE;private Button scenario;private UUID requestId;'),
 ('"Plan Materials"','"Build Preview"'),
 ('if(pending<=0||!packet.matches(bookId,requestId,planId,revision))return;','if(pending<=0||!packet.matches(bookId,requestId,planId,revision)||packet.report().mode()!=mode)return;'),
 ('"Snapshot only. Native crafting unverified; refresh after inventory changes."','"Equipment snapshot. Refresh after inventory changes; native equip rules still apply."'),
 ('"Materials unavailable. Return and refresh the plan if its revision changed."','"Preview unavailable. Return and refresh the saved plan."'),
 ('new RequestBuildOverviewPacket(bookId,requestId,planId,revision)','new RequestBuildOverviewPacket(bookId,requestId,planId,revision,mode)'),
 ('button("RETURN",w-14-rw,10,rw,this::onClose);','button("RETURN",w-14-rw,10,rw,this::onClose);scenario=button("OWNED",w-22-rw-90,10,90,()->{if(pending>0)return;mode=mode==BuildPlanOverview.Mode.OWNED_UNIQUE?BuildPlanOverview.Mode.BASE_EXAMPLES:BuildPlanOverview.Mode.OWNED_UNIQUE;request();});'),
 ('"PLAN MATERIALS",w-116','"BUILD PREVIEW",w-220'),
 ('previous.active=offset>0;','scenario.active=pending==0;scenario.setMessage(Component.literal(mode==BuildPlanOverview.Mode.OWNED_UNIQUE?"OWNED":"BASE EXAMPLES"));previous.active=offset>0;'),
 ('Filter item, recipe, or ingredient...','Filter goal, slot, attribute, or restriction...'),
 ('plan materials','the build preview'),('material counts','build totals'),('shared material preview','combined build preview'),
 ('registered recipes','equipment modifiers')])
p=root/'client/BuildPlanningScreen.java'
s=p.read_text().replace('materialsButton,plansButton;','materialsButton,plansButton,previewButton;')
marker='      if(!received && pending==0)send(GrimoireBuildPlans.Action.REQUEST, "", 0);'
assert marker in s
s=s.replace(marker,'''      previewButton=button("PREVIEW",214,pagerY(),70,()->{
         var plan=view();if(plan==null||!received||pending>0||needsRefresh||snapshot.readOnly())return;
         received=false;requestId=null;pending=0;painted=List.of();requestedAction=null;
         minecraft.setScreen(new BuildOverviewScreen(this,bookId,plan.id(),snapshot.revision()));
      });
'''+marker)
s=s.replace('materialsButton.active=editable&&plan!=null;','materialsButton.active=editable&&plan!=null;previewButton.active=editable&&plan!=null;')
p.write_text(s)
p=root/'network/ArcaneHorizonsNetwork.java'
s=p.read_text().replace('VERSION = "64"','VERSION = "65"')
marker='         CHANNEL.registerMessage(78,'
assert marker in s
s=s.replace(marker,'''         CHANNEL.registerMessage(80,RequestBuildOverviewPacket.class,RequestBuildOverviewPacket::encode,RequestBuildOverviewPacket::decode,
            RequestBuildOverviewPacket::handle,java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
         CHANNEL.registerMessage(81,BuildOverviewSnapshotPacket.class,BuildOverviewSnapshotPacket::encode,BuildOverviewSnapshotPacket::decode,
            BuildOverviewSnapshotPacket::handle,java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
'''+marker)
p.write_text(s)
