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

    /** The forbidden ninth is disclosed only to a scholar already attuned
     * to all eight public schools. The text is discovery lore, NEVER a
     * shortcut past Iron's native spell research or mastery requirements.
     */
    public static ItemStack sealedNinthClue() {
        return book("The Ninth Seat", "Veiled Archivist",
            "All eight foundation signatures are present. The living shelves can finally read your record.",
            "There were nine lecterns. The ninth was not destroyed in the Severance. It was hidden behind a title nobody was allowed to speak.",
            "The Forbidden Wastes retain the last sanctuary. Search for a sculk foundation with four black obelisks, then study the ancient runestone.",
            "The ninth rite is not a gift. Only after the Eight Foundations can the hidden school acknowledge your spell and its Echo Shard offering.",
            "No manuscript may waive a spell's native studies, codex requirements, scroll rarity or actual casting cost.",
            "To prove the secret school, awaken the sanctuary's sculk sensor and demonstrate an Eldritch spell while its vibration is active. Only then present the Echo Shard.");
    }

    /** Four public school-pair books. No direct attunement or native research unlock. */
    public static ItemStack studyGuide(String first, String second) {
        return switch (first + ":" + second) {
            case "fire:ice" -> book("Hall of Opposites", "Academy Lecturer",
                "Fire and Ice were taught together: discipline is knowing when to kindle and when to preserve.",
                "Find Fire in the Pyromancer Highlands and Ice in the Frozen Dominion. Each sanctuary has four boundary stones and one ancient rune.",
                "A charged rune begins the lesson. Return with Blaze Powder for Fire or Packed Ice for Ice.",
                "Before casting Fire, ignite the sanctuary's cold campfire. For Ice, fill the rune's cauldron with powdered snow. Demonstrate the matching school spell while the focus is ready.");
            case "lightning:holy" -> book("Hall of Radiance", "Academy Lecturer",
                "Lightning moves before a warning can be spoken. Holy magic was taught beside it as a promise to protect.",
                "The Storm Peaks shelter Lightning's shrine; the Radiant Lands preserve the Holy sanctuary.",
                "Bring a Copper Ingot to the Lightning rite, or Glowstone Dust to the Holy rite.",
                "Switch on Lightning's copper conductor lever before casting; light Holy's candle before demonstrating a Holy spell. The obelisks must match the school.");
            case "blood:evocation" -> book("Hall of Invocation", "Academy Lecturer",
                "Blood remembers consequence. Evocation gives shape to intention. Neither was considered a shortcut to power.",
                "Search Crimson Expanse for Blood and Arcane Plains for Evocation.",
                "The old rite asks for Redstone at Blood's shrine, or Lapis Lazuli at Evocation's.",
                "At Blood, power the unlit redstone circuit before casting. At Evocation, place a written or ordinary book into the ancient chiseled bookshelf, then demonstrate Evocation magic.");
            case "ender:nature" -> book("Hall of Paths", "Academy Lecturer",
                "Ender teaches the distance between places. Nature teaches the path back. The academy did not see these as opposites.",
                "The Astral Frontier preserves Ender; the Verdant Wilds remembers Nature.",
                "An Ender Pearl is offered at Ender's shrine. A Moss Block belongs to Nature's.",
                "Strike Ender's target with a projectile and cast while it is powered. At Nature, fill the composter to completion before demonstrating a Nature spell. Neither trial rewards a foreign spell.");
            default -> book("Uncatalogued Lesson", "Academy Archivist",
                "This school pairing is not listed in the surviving Eight Foundations curriculum.");
        };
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
