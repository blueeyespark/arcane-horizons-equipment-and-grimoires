from pathlib import Path
root=Path(__file__).resolve().parents[1]
base=root/'src/main/java/com/blueeyespark/schoolequipment/client'
def edit(name,pairs):
    path=base/name;s=path.read_text()
    for old,new in pairs:
        assert old in s,(name,old)
        s=s.replace(old,new)
    path.write_text(s)
edit('ArchiveSidePanels.java',[
('private final BookArchiveScreen screen;', 'private int pointerX,pointerY;private final BookArchiveScreen screen;'),
('if(yy>=30&&yy<50)screen.cycleSort();else if(yy>=55&&yy<75)screen.openCapacityShop();else if(yy>=82&&yy<108)resetLayout();','if(yy>=29&&yy<49&&!screen.requestsBusy())screen.cycleSort();else if(yy>=54&&yy<74&&!screen.requestsBusy())screen.openCapacityShop();else if(yy>=86&&yy<106)resetLayout();'),
('else if(yy>=86&&yy<110){','else if(yy>=86&&yy<106){if(WorkshopDockState.busy())return true;'),
('g.fill(x,y,x+width,y+20,enabled?0xFF60345E:0xFFD3C6A6);g.drawString(f,GrimoirePageStyle.ellipsis(f,label,width-8),x+4,y+6,enabled?0xFFFFEAB4:0xFF78674C,false);','boolean hover=pointerX>=x&&pointerX<x+width&&pointerY>=y&&pointerY<y+20;GrimoirePageStyle.control(g,x,y,width,20,false,hover,enabled);String text=GrimoirePageStyle.ellipsis(f,label,width-8);g.drawString(f,text,x+(width-f.width(text))/2,y+6,enabled?0xFFFFEAB4:0xFF78674C,false);'),
('void render(GuiGraphics g,Font font,int mx,int my){if(modal!=null)', 'void render(GuiGraphics g,Font font,int mx,int my){pointerX=mx;pointerY=my;if(modal!=null)'),
('}else g.fill(b.x(),b.y(),b.x()+b.width(),b.y()+2,0xFF977096);g.renderItem', '}else{boolean hovered=b.contains(mx,my);g.fill(b.x(),b.y(),b.x()+b.width(),b.y()+2,hovered?0xFFFFD86A:0xFF977096);if(hovered)g.fill(b.x()+1,b.y()+2,b.x()+b.width()-1,b.y()+b.height()-1,0x33FFFFFF);}g.renderItem'),
('g.fill(b.x()+23,b.y()+5,b.x()+25,b.y()+22,0xFFD4AA4B);continue;', 'g.fill(b.x()+23,b.y()+5,b.x()+25,b.y()+22,0xFFD4AA4B);g.fill(b.x()+23,b.y()+10,b.x()+25,b.y()+11,0xFF977096);g.fill(b.x()+23,b.y()+16,b.x()+25,b.y()+17,0xFF977096);continue;')])
edit('BookArchiveScreen.java',[
('int x=leftPos,y=topPos;g.fill(x-3,y-3,x+187,y+243,BookCoverTheme.palette().border());g.fillGradient(x,y,x+184,y+240,0xFFF5E9CC,0xFFE9DAB4);g.fill(x,y,x+184,y+15,BookCoverTheme.palette().header());GrimoirePageStyle.panel(g,x+7,y+18,99,16);',
 'int x=leftPos,y=topPos;g.fill(x-5,y-5,x+189,y+245,0x99000000);g.fill(x-3,y-3,x+187,y+243,0xFF191426);g.fill(x-2,y-2,x+186,y+242,BookCoverTheme.palette().border());g.fillGradient(x,y,x+184,y+240,0xFFF5E9CC,0xFFE9DAB4);g.fill(x,y,x+184,y+15,BookCoverTheme.palette().header());g.fill(x,y+15,x+184,y+16,BookCoverTheme.palette().border());for(int spine=y+22;spine<y+232;spine+=16)g.fill(x+2,spine,x+4,spine+5,0xFF977096);GrimoirePageStyle.panel(g,x+7,y+18,99,16);'),
('g.fill(sx-1,sy-1,sx+17,sy+17,0xFFCCB88D);g.fillGradient(sx,sy,sx+16,sy+16,0xFFF0E3C4,0xFFE5D5AE);',
 'g.fill(sx-1,sy-1,sx+17,sy+17,0xFFCAB78D);g.fillGradient(sx,sy,sx+16,sy+16,i/9%2==0?0xFFF5E9CC:0xFFF0E3C4,0xFFEADBB9);if(overGrid(mx,my)&&index(mx,my)==i&&(panels==null||!panels.contains(mx,my)))g.fill(sx,sy,sx+16,sy+16,0x44FFFFFF);'),
('g.fill(x+174,sy,x+180,sy+thumb,0xFF743568);', 'g.fill(x+174,sy,x+180,sy+thumb,max==0?0xFFB6A27C:0xFFB79558);if(max>0)g.fill(x+175,sy+1,x+179,sy+thumb-1,0xFF743568);'),
('g.fill(x+slot.x,y+slot.y,x+slot.x+16,y+slot.y+16,0xFFE4D4AD);','g.fillGradient(x+slot.x,y+slot.y,x+slot.x+16,y+slot.y+16,0xFFEFE1BF,0xFFE2D0A7);'),
('g.fill(x+8,y+235,x+170,y+237,0xFFD0BE96);if(snapshot!=null)g.fill(x+8,y+235,x+8+(int)(162*Math.min(snapshot.capacity(),snapshot.stored())/snapshot.capacity()),y+237,0xFF977096);',
 'g.fill(x+8,y+235,x+86,y+237,0xFFD0BE96);g.fill(x+90,y+235,x+170,y+237,0xFFD0BE96);if(snapshot!=null){g.fill(x+8,y+235,x+8+(int)(78*Math.min(snapshot.capacity(),snapshot.stored())/snapshot.capacity()),y+237,0xFF977096);g.fill(x+90,y+235,x+90+80*snapshot.types()/snapshot.tier().variants(),y+237,0xFFB79558);}'),
('if(panels!=null){panels.render(g,font,mx,my);int craft=panels.craftingSlot(mx,my);',
 'if(snapshot!=null&&(panels==null||!panels.contains(mx,my))){if(my>=topPos+234&&my<topPos+240&&mx>=leftPos+8&&mx<leftPos+170){String limits=String.format(Locale.ROOT,"Items: %,d / %,d\\nExact variants: %,d / %,d\\nMetadata budget: %,d KiB\\nItem count and item variety are separate limits.",snapshot.stored(),snapshot.capacity(),snapshot.types(),snapshot.tier().variants(),snapshot.tier().metadata()/1024);g.renderTooltip(font,font.split(Component.literal(limits),240),mx,my);}if(mx>=leftPos+172&&mx<leftPos+183&&my>=topPos+36&&my<topPos+144){String range=snapshot.total()==0?"No matching items":(snapshot.row()*9+1)+"-"+Math.min(snapshot.total(),snapshot.row()*9+54)+" / "+snapshot.total()+" matches";g.renderTooltip(font,Component.literal(range),mx,my);}}\n      if(panels!=null){panels.render(g,font,mx,my);int craft=panels.craftingSlot(mx,my);')])
version=root/'gradle.properties';version.write_text(version.read_text().replace('mod_version=5.6.173','mod_version=5.6.174'))
