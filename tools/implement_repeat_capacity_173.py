from pathlib import Path
p=Path(__file__).resolve().parents[1]
base=p/'src/main/java/com/blueeyespark/schoolequipment'
def edit(name, pairs):
    path=base/name
    s=path.read_text()
    for a,b in pairs:
        assert a in s,(name,a)
        s=s.replace(a,b)
    path.write_text(s)
edit('storage/ArchiveCapacityTier.java', [('public String id()', 'public int purchasePrice(){return Math.max(100,investment);}\n   public String id()')])
edit('storage/BookArchiveData.java',[
('VERSION=2','VERSION=3'),
('public static final long CAPACITY=4096;', 'public static final long CAPACITY=4096,MAX_CAPACITY=1099511627776L;'),
('Account {int revision=1;', 'Account {long capacity=CAPACITY;int revision=1;'),
('List<Item> items,ArchiveCapacityTier tier){public View', 'List<Item> items,ArchiveCapacityTier tier,long capacity){public View(boolean readOnly,int revision,long stored,List<Item> items,ArchiveCapacityTier tier){this(readOnly,revision,stored,items,tier,tier.capacity());}public View'),
('items,ArchiveCapacityTier.K4);','items,ArchiveCapacityTier.K4,CAPACITY);'),
('a==null?ArchiveCapacityTier.K4:a.tier);','a==null?ArchiveCapacityTier.K4:a.tier,a==null?CAPACITY:a.capacity);'),
('a.tier.capacity()-stored','a.capacity-stored'),
('a.tier=target;a.revision++','a.tier=target;a.capacity=Math.max(a.capacity,target.capacity());a.revision++'),
('   @Override public CompoundTag save', '   /** Additive repeatable purchase, revision-bound to prevent replay. */\n   public boolean addCapacity(UUID owner,int revision,ArchiveCapacityTier pack){var a=writable(owner,revision);if(a==null||pack==null||a.capacity>MAX_CAPACITY-pack.capacity())return false;a.capacity+=pack.capacity();if(pack.ordinal()>a.tier.ordinal())a.tier=pack;a.revision++;setDirty();return true;}\n   @Override public CompoundTag save'),
('row.putString("Tier",account.getValue().tier.id());','row.putString("Tier",account.getValue().tier.id());row.putLong("Capacity",account.getValue().capacity);'),
('(root.getInt("Version")!=VERSION&&root.getInt("Version")!=1)','(root.getInt("Version")!=VERSION&&root.getInt("Version")!=2&&root.getInt("Version")!=1)'),
('boolean legacy=root.getInt("Version")==1;', 'boolean legacy=root.getInt("Version")==1, additive=root.getInt("Version")==3;'),
('Set.of("Owner","Revision","Entries","Tier"))','additive?Set.of("Owner","Revision","Entries","Tier","Capacity"):Set.of("Owner","Revision","Entries","Tier"))'),
('if(entries.size()>account.tier.variants())','account.capacity=account.tier.capacity();if(additive){if(!row.contains("Capacity",Tag.TAG_LONG))throw new IllegalArgumentException("Capacity type");account.capacity=row.getLong("Capacity");if(account.capacity<account.tier.capacity()||account.capacity>MAX_CAPACITY||account.capacity%CAPACITY!=0)throw new IllegalArgumentException("Capacity bounds");}if(entries.size()>account.tier.variants())'),
('item.getLong("Amount")>account.tier.capacity()','item.getLong("Amount")>account.capacity'),
('stored>account.tier.capacity()','stored>account.capacity'),
('if(legacy)data.setDirty();','if(!additive)data.setDirty();')])
edit('storage/ArchiveCapacityShop.java',[
('if(target==null||target.ordinal()<=view.tier().ordinal())return new BookServices.Result(false,"That tier is already owned. No Insight spent.");','if(target==null||view.capacity()>BookArchiveData.MAX_CAPACITY-target.capacity())return new BookServices.Result(false,"Storage capacity limit reached. No Insight spent.");'),
('target.priceFrom(view.tier())','target.purchasePrice()'),
('"Archive capacity "+view.tier().label()+" to "+target.label()','"Archive expansion +"+target.label()'),
('data.upgrade(actor.getUUID(),revision,target)','data.addCapacity(actor.getUUID(),revision,target)'),
('"Upgraded to "+target.label()+" for "+price+" Insight. Existing items are unchanged."','"Added "+target.label()+" for "+price+" Insight. Buy this expansion again anytime."')])
edit('network/ArchiveSnapshotPacket.java',[
('ArchiveCapacityTier tier){\n','ArchiveCapacityTier tier,long capacity){\n   public ArchiveSnapshotPacket(int menu,UUID session,int sequence,int revision,boolean readOnly,long stored,int types,int row,int total,List<BookArchiveData.Item> items,String notice,String query,ArchiveGrid.Sort sort,ArchiveCapacityTier tier){this(menu,session,sequence,revision,readOnly,stored,types,row,total,items,notice,query,sort,tier,tier.capacity());}\n'),
('stored>tier.capacity()','stored>capacity||capacity<tier.capacity()||capacity>BookArchiveData.MAX_CAPACITY||capacity%BookArchiveData.CAPACITY!=0'),
('i.amount()>tier.capacity()','i.amount()>capacity'),
('b.writeEnum(p.tier);','b.writeEnum(p.tier);b.writeVarLong(p.capacity);'),
('b.readEnum(ArchiveCapacityTier.class));','b.readEnum(ArchiveCapacityTier.class),b.readVarLong());')])
edit('storage/ArchiveMenu.java',[('notice,query,sort,view.tier());','notice,query,sort,view.tier(),view.capacity());')])
edit('network/ArchiveUpgradeSnapshotPacket.java',[
('int price,String notice){','int price,String notice,long capacity){'),
('stored>current.capacity()','stored>capacity||capacity<current.capacity()||capacity>BookArchiveData.MAX_CAPACITY||capacity%BookArchiveData.CAPACITY!=0'),
('price!=target.priceFrom(current)','price!=target.purchasePrice()'),
('b.writeUtf(p.notice,192);','b.writeUtf(p.notice,192);b.writeVarLong(p.capacity);'),
('b.readUtf(192));','b.readUtf(192),b.readVarLong());')])
edit('network/ArchiveUpgradeRequestPacket.java',[
('Choose a tier. Small steps and large jumps pay the same total difference.','Each purchase adds capacity. Every expansion size is repeatable.'),
('p.target.priceFrom(view.tier()),notice','p.target.purchasePrice(),notice,view.capacity()')])
edit('client/BookArchiveScreen.java',[
('snapshot.tier().capacity()','snapshot.capacity()'),
('amount(snapshot.stored())+" / "+snapshot.tier().label()','amount(snapshot.stored())+" / "+amount(snapshot.capacity())'),
('return count>=1073741824L?', 'return count>=1099511627776L?String.format(Locale.ROOT,"%.1fT",count/1099511627776d):count>=1073741824L?')])
edit('client/ArchiveCapacityScreen.java',[
('target=current.step(1);','target=ArchiveCapacityTier.K4;'),
('button("NEXT STEP",12,91,third,()->select(quote==null?target:quote.current().step(1)))','button("SMALL: 4K",12,91,third,()->select(ArchiveCapacityTier.K4))'),
('button("+4 TIERS",16+third,91,third,()->select(quote==null?target:quote.current().step(4)))','button("MEDIUM: 1M",16+third,91,third,()->select(ArchiveCapacityTier.M1))'),
('button("MAX TIER"','button("LARGE: 1G"'),
('notice=!purchaseIntent&&p.current()==ArchiveCapacityTier.G1?"Maximum tier owned. Your items remain available.":!purchaseIntent&&p.target().ordinal()<=p.current().ordinal()?"Tier owned. Choose a higher target for another upgrade.":p.notice();','notice=p.notice();'),
('"Owned: "+quote.current().label()+"  |  "+String.format(Locale.ROOT,"%,d",quote.stored())+" items"','"Capacity: "+String.format(Locale.ROOT,"%,d",quote.capacity())+" items"'),
('String label=target.label()+"  -  "','String label="ADD "+target.label()+"  -  "'),
('"Target supports "+target.variants()+" distinct variants"','"Variant limit: "+(quote==null?target.variants():Math.max(target.variants(),quote.current().variants()))+" | Repeatable"'),
('quote.target().ordinal()>quote.current().ordinal()&&quote.paymentAvailable()','quote.capacity()<=BookArchiveData.MAX_CAPACITY-target.capacity()&&quote.paymentAvailable()')])
v=p/'gradle.properties';v.write_text(v.read_text().replace('mod_version=5.6.172','mod_version=5.6.173'))
edit('network/ArcaneHorizonsNetwork.java',[('String VERSION = "86"','String VERSION = "87"')])
