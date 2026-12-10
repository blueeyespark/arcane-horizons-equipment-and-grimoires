package com.blueeyespark.schoolequipment.gametest;

import com.blueeyespark.schoolequipment.bridge.iron.GrimoireCastingAdapter;
import com.blueeyespark.schoolequipment.bridge.iron.NativeSpellContainers;
import com.blueeyespark.schoolequipment.grimoire.*;
import com.blueeyespark.schoolequipment.registry.ModItems;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Same persisted-book behavior checked against each real supported Iron API family. */
public final class GrimoirePersistenceChecks {
    private GrimoirePersistenceChecks() {}

    public static void unavailableAddonRecordsSurviveRefresh(GameTestHelper h) {
        var spell=SpellRegistry.REGISTRY.get().getValues().stream()
            .filter(s -> s.isEnabled() && GrimoireCatalog.schoolId(s)!=null).findFirst().orElseThrow();
        var school=GrimoireCatalog.schoolId(spell);
        var missing=new ResourceLocation("retired_addon_fixture","stored_spell");
        ItemStack master=new ItemStack(ModItems.MASTER_GRIMOIRE.get());
        GrimoireData.setActiveSchool(master,school);
        GrimoireData.learnSpell(master,school,missing,3);
        GrimoireData.learnSpell(master,school,spell.getSpellResource(),spell.getMaxLevel()+2);
        GrimoireData.discoverSpell(master,school,missing);
        GrimoireData.recordPurchase(master,school,missing,1,3,75);
        GrimoireData.setFavourite(master,school,missing,true);
        ListTag slots=new ListTag();
        slots.add(StringTag.valueOf(missing.toString()));
        slots.add(StringTag.valueOf(""));
        slots.add(StringTag.valueOf(spell.getSpellResource().toString()));
        slots.add(StringTag.valueOf(missing.toString()));
        slots.add(StringTag.valueOf("not a valid identifier"));
        GrimoireData.page(master,school).put("ActiveLoadoutSlots",slots);

        for(int refresh=0;refresh<3;refresh++) {
            var result=GrimoireRepairService.repair(master);
            GrimoireCastingAdapter.materialize(master);
            h.assertTrue(result.removedSpells()==0 && GrimoireData.spellLevel(master,school,missing)==3,
                "Ordinary refresh deleted unavailable addon ownership");
            h.assertTrue(GrimoireData.refundableSpent(master,school,missing)==75
                && GrimoireData.discoveredSpells(master,school).contains(missing)
                && GrimoireData.favouriteSpells(master,school).contains(missing),
                "Dormant payment, discovery or favourite was lost");
            h.assertTrue(GrimoireData.spellLevel(master,school,spell.getSpellResource())==spell.getMaxLevel()+2,
                "Lower live max level destructively clamped stored ownership");
            var saved=GrimoireData.page(master,school).getList("ActiveLoadoutSlots",Tag.TAG_STRING);
            h.assertTrue(saved.size()==10 && saved.getString(0).equals(missing.toString())
                && saved.getString(1).equals(spell.getSpellResource().toString()),
                "Repair lost dormant loadout order or retained duplicate/malformed entries");
            var live=GrimoireData.activeLoadoutSlots(master,school);
            h.assertTrue(live.get(0).equals(spell.getSpellResource()) && live.stream().noneMatch(missing::equals),
                "Dormant reference entered the live circle or left a casting hole");
            var container=ISpellContainer.get(master);
            var entry=NativeSpellContainers.entry(container.getSpellAtIndex(0));
            h.assertTrue(container.getActiveSpellCount()==1 && entry!=null && entry.level()==spell.getMaxLevel(),
                "Native container cast unavailable content or exceeded the live native level cap");
            master=ItemStack.of(master.save(new CompoundTag()));
        }
        h.succeed();
    }
}
