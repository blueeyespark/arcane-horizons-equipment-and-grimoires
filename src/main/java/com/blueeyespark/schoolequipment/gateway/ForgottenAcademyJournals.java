package com.blueeyespark.schoolequipment.gateway;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Two short, diegetic journals for the Academy's first exploration loop.
 * Clues are readable vanilla books: no extra progression registry or addon
 * dependencies. The true cause of the Severance is deliberately unresolved.
 */
public final class ForgottenAcademyJournals {
    private ForgottenAcademyJournals() {}

    public static ItemStack libraryNotice() {
        return book("Eight Foundations", "Academy Archivist",
            "The Great Eight endure: Fire, Ice, Lightning, Holy, Blood, Evocation, Ender and Nature. Their halls remain open to every scholar.",
            "An older registry lists nine seats at the founding table. The ninth name has been removed. Do not mistake an absence in the records for an absence in history.",
            "Garden maintenance: the southern courtyard stairs descend to the buried scholar's archive. The central glyph circle has one broken connection to the north.",
            "An apprentice's note: use Arcane Chalk in CONNECTION mode for the missing northern line. Sneak-click the center glyph with chalk to inspect the pattern. The old archive may still open even if you ignore the ritual.");
    }

    public static ItemStack buriedJournal() {
        return book("Scholar's Fragments", "Unknown Researcher",
            "I was ordered to remove the ninth lectern from the archive. The request arrived before the Night of Severance, not after it.",
            "The last pages name a division called the Veiled Athenaeum. Some called its art forbidden; its students called it a school like any other.",
            "The great ritual recognized nine signatures even when the Council announced only eight. The records conflict. Search the other sanctuaries before deciding whom to believe.");
    }

    private static ItemStack book(String title,String author,String... pages) {
        ItemStack stack=new ItemStack(Items.WRITTEN_BOOK);
        CompoundTag tag=stack.getOrCreateTag();
        tag.putString("title",title);
        tag.putString("author",author);
        tag.putInt("generation",0);
        ListTag text=new ListTag();
        for(String page:pages)
            text.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal(page))));
        tag.put("pages",text);
        return stack;
    }
}
