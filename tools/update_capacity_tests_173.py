from pathlib import Path
import re
p=Path(__file__).resolve().parents[1]/'src/main/java/com/blueeyespark/schoolequipment'
file=p/'gametest/ArchiveCapacity172GameTests.java'
s=file.read_text().replace('getCompound(0).remove("Tier");','getCompound(0).remove("Tier");legacy.getList("Owners",Tag.TAG_COMPOUND).getCompound(0).remove("Capacity");').replace('getInt("Version")==2','getInt("Version")==3')
def method(name,body):
    global s
    pattern=r'   @GameTest\(template="empty"\) public static void '+name+r'\(GameTestHelper h\)\{[^\n]*\}'
    s,n=re.subn(pattern,'   @GameTest(template="empty") public static void '+name+'(GameTestHelper h){'+body+'}',s)
    assert n==1,name
method('actualStepPurchasesAndOneJumpLeaveSameBalanceAndTier','var a=fixture(h,100000,true,true);var b=fixture(h,100000,true,true);h.assertTrue(pay(a,ArchiveCapacityTier.K16,a.data.revision(a.actor.getUUID())).success()&&pay(a,ArchiveCapacityTier.K16,a.data.revision(a.actor.getUUID())).success()&&pay(b,ArchiveCapacityTier.K32,b.data.revision(b.actor.getUUID())).success(),"Expansion purchase failed");h.assertTrue(GrimoireData.insight(a.book)==99100&&GrimoireData.insight(b.book)==99100&&a.data.view(a.actor.getUUID()).capacity()==36864&&b.data.view(b.actor.getUUID()).capacity()==36864,"Two 16K expansions and one 32K expansion should add the same capacity at the listed prices");h.succeed();')
method('staleReplayOwnedTierAndDowngradeNeverChargeAgain','var f=fixture(h,10000,true,true);int before=f.data.revision(f.actor.getUUID());h.assertTrue(pay(f,ArchiveCapacityTier.K8,before).success(),"Initial purchase failed");var paid=f.book.save(new CompoundTag());h.assertTrue(!pay(f,ArchiveCapacityTier.K8,before).success()&&paid.equals(f.book.save(new CompoundTag())),"Stale repeated request spent Insight");h.assertTrue(pay(f,ArchiveCapacityTier.K8,f.data.revision(f.actor.getUUID())).success()&&pay(f,ArchiveCapacityTier.K4,f.data.revision(f.actor.getUUID())).success()&&GrimoireData.insight(f.book)==9500&&f.data.view(f.actor.getUUID()).capacity()==24576,"Fresh purchase of the same or smaller expansion must add capacity");h.succeed();')
s=s.replace('ArchiveCapacityTier.G1.priceFrom(ArchiveCapacityTier.M1),"Quoted")','ArchiveCapacityTier.G1.purchasePrice(),"Quoted",ArchiveCapacityTier.M1.capacity())')
file.write_text(s)
# A series of small expansions must also grow the bounded variety allowance.
file=p/'storage/BookArchiveData.java';s=file.read_text().replace('if(pack.ordinal()>a.tier.ordinal())a.tier=pack;','for(var tier:ArchiveCapacityTier.values())if(tier.capacity()<=a.capacity&&tier.ordinal()>a.tier.ordinal())a.tier=tier;');file.write_text(s)
