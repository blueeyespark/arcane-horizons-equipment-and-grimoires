package ah.fixture.iasowner;

import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraftforge.gametest.*;
import net.minecraftforge.registries.ForgeRegistries;

/** Calls real addon constructors and real native AI goals in a disposable server world. */
@GameTestHolder("ah_ias_owner_fixture") @PrefixGameTestTemplate(false)
public final class IasOwnerGameTests {
    @GameTest(template="empty")
    public static void nativeSummonsRetainLiveOwnersAndPersistence(GameTestHelper h) throws Exception {
        LivingEntity first=EntityType.VILLAGER.create(h.getLevel());
        LivingEntity second=EntityType.VILLAGER.create(h.getLevel());
        h.assertTrue(first!=null && second!=null,"Native owner fixtures could not be created");
        var pos=h.absolutePos(net.minecraft.core.BlockPos.ZERO);
        first.setPos(pos.getX()+0.5,pos.getY()+1,pos.getZ()+0.5);
        second.setPos(first.position());
        h.assertTrue(h.getLevel().addFreshEntity(first) && h.getLevel().addFreshEntity(second),"Native owners did not enter the isolated world");
        Set<String> expected=new HashSet<>(Set.of("SummonedChagrinSentry","SummonedMobSpirit","SummonedRagno","SummonedSpiritHand"));
        try {
            for(var type:ForgeRegistries.ENTITY_TYPES.getValues()) {
                var id=ForgeRegistries.ENTITY_TYPES.getKey(type);
                if(id==null || !id.getNamespace().equals("ias_spellbooks"))continue;
                Entity entity=type.create(h.getLevel());
                if(!(entity instanceof Mob mob) || !expected.contains(entity.getClass().getSimpleName()))continue;
                expected.remove(entity.getClass().getSimpleName());
                var setter=entity.getClass().getMethod("setSummoner",LivingEntity.class);
                var getter=entity.getClass().getMethod("getSummoner");
                setter.invoke(entity,first);
                List<Supplier<?>> owners=new ArrayList<>();
                Set<String> goals=new HashSet<>();
                for(Field field:Mob.class.getDeclaredFields()) {
                    if(!GoalSelector.class.isAssignableFrom(field.getType()))continue;
                    field.setAccessible(true);
                    for(var wrapped:((GoalSelector)field.get(mob)).getAvailableGoals()) {
                        var goal=wrapped.getGoal();String name=goal.getClass().getSimpleName();
                        if(!Set.of("GenericOwnerHurtByTargetGoal","GenericOwnerHurtTargetGoal","GenericCopyOwnerTargetGoal","GenericFollowOwnerGoal").contains(name))continue;
                        goals.add(name);
                        for(Field owner:goal.getClass().getDeclaredFields())if(Supplier.class.isAssignableFrom(owner.getType())) {
                            owner.setAccessible(true);var supplier=(Supplier<?>)owner.get(goal);owners.add(supplier);
                            h.assertTrue(supplier.get()==first,"Native goal did not resolve its real summoner");
                        }
                        goal.canUse();
                    }
                }
                h.assertTrue(goals.containsAll(Set.of("GenericOwnerHurtByTargetGoal","GenericOwnerHurtTargetGoal","GenericCopyOwnerTargetGoal"))
                    && owners.size()==goals.size(),"Addon lost native owner-targeting goals");
                setter.invoke(entity,second);
                h.assertTrue(getter.invoke(entity)==second && owners.stream().allMatch(s -> s.get()==second),
                    "Adapter captured an obsolete owner instead of the live getter");
                CompoundTag saved=entity.saveWithoutId(new CompoundTag());
                Entity restored=type.create(h.getLevel());
                h.assertTrue(restored!=null,"Summon could not be recreated");
                restored.load(saved);
                h.assertTrue(getter.invoke(restored)==second,"Native owner UUID did not recover after save/reload");
            }
            h.assertTrue(expected.isEmpty(),"Untested summon classes: "+expected);
        } finally { first.discard();second.discard(); }
        h.succeed();
    }
}
