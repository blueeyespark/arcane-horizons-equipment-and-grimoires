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

    /** Found in the Chapel itself. A physical clue, not a spell unlock. */
    public static ItemStack chapelRitualGuide() {
        return book("The Broken Convergence", "Chapel Curator",
            "The chapel's first lesson was never combat. Every apprentice learned to repair a broken magical sentence before casting it.",
            "The Evocation glyph stands at the middle. Fire is two steps north, Ice two east, Lightning two south, and Holy two west. Each school must be joined to Evocation by one straight chalk connection.",
            "The eastern connection was deliberately erased. Take the supplied Arcane Chalk. Sneak-right-click the air to select LINE mode, then draw one line immediately east of the center. The chalk will align beside a valid center.",
            "Sneak-click the center with chalk to project all nine required marks for 30 seconds. Sneak-click another mark to copy its style. The Arcane Ritual Brush erases mistakes without breaking the floor.",
            "To try the Ward after repair, keep the main hand empty and put one amethyst shard in your offhand. The active Ward consumes 75 mana in Survival.",
            "The Ward grants nearby scholars Absorption for a short lesson. It is NOT the nine-school Gateway that opens the Forgotten Realm.");
    }

    public static ItemStack buriedJournal() {
        return book("Scholar's Fragments", "Unknown Researcher",
            "I was ordered to remove the ninth lectern from the archive. The request arrived before the Night of Severance, not after it.",
            "The last pages name a division called the Veiled Athenaeum. Some called its art forbidden; its students called it a school like any other.",
            "The great ritual recognized nine signatures even when the Council announced only eight. The records conflict. Search the other sanctuaries before deciding whom to believe.");
    }

    /** Biome-specific crypt journal beneath each real sanctuary. Discovering
     * these pages does not award, upgrade or bypass a native Iron spell.
     */
    public static ItemStack sanctuaryVaultGuide(String school) {
        return switch (school) {
            case "fire" -> book("Embers Below", "Fire Prefect",
                "This archive was carved beneath the pyromancers' court. Kindling is easier than restraint.",
                "The ancient Fire focus asks you to light its campfire before casting a genuine Fire spell. Let the flame burn before your offering.",
                "The school sealed one blaze reagent here for those who remembered the lesson.");
            case "ice" -> book("Still Waters", "Ice Prefect",
                "The Frozen Dominion preserved manuscripts in the frost below the shrine.",
                "Fill the ancient focus cauldron with powder snow. Demonstrate the actual Ice school while the memory of winter holds.",
                "The public Eight taught preservation without cruelty.");
            case "lightning" -> book("Copper Conductors", "Storm Prefect",
                "The electrical court marked its lessons in green copper and dark stone.",
                "Activate the Lightning focus conductor, then cast a registered Lightning spell before offering the copper reagent.",
                "The old Observatory charted each storm before the Severance.");
            case "holy" -> book("A Candle's Vigil", "Holy Prefect",
                "This vault was kept bright even when the Academy fell silent.",
                "Light the ceremonial Holy candle and demonstrate a real Holy spell. The glowstone offering completes the rite.",
                "The vanished ninth seat was debated here, never named.");
            case "blood" -> book("Crimson Circuit", "Blood Prefect",
                "Power flowed through the old crimson conduits, but the lecturers forbade careless sacrifice.",
                "Supply redstone power to the Blood focus wire, then cast a legitimate Blood spell with the rite active.",
                "The small redstone cache is a tool, not a shortcut to mastery.");
            case "evocation" -> book("A Scholar's Shelf", "Evocation Prefect",
                "Not every book should fly. Some belong in the shelf beneath the old evoker's court.",
                "Insert a book into the ancient chiseled bookshelf; the shelf recognizes an authentic Evocation spell.",
                "The permanent Master Grimoire remembers its owner, but this is only a public study archive.");
            case "ender" -> book("Between Distances", "Ender Prefect",
                "The Astral Frontier moves distances without changing their destinations.",
                "Strike the Ender focus target with a projectile, then cast an actual Ender spell during the brief powered interval.",
                "One Ender Pearl remains to assist the next expedition home.");
            case "nature" -> book("A Living Compost", "Nature Prefect",
                "The Verdant Wilds are not a garden under glass. They reclaim every ruin.",
                "Fill the Nature focus composter fully, then demonstrate a living Nature spell. Present moss to complete your record.",
                "The laboratory kept natural materials for students, not fabricated spell scrolls.");
            case "eldritch" -> book("The Sealed Vault", "Veiled Archivist",
                "This archive was hidden beneath the ninth sanctuary for those who had earned the Eight Foundations.",
                "Awaken the sculk sensor through a vibration and cast a genuine Eldritch spell while the sensor listens.",
                "The Echo Shard is an offering after the Eight are proven, never proof of a free forbidden spell.",
                "The Ninth Seat did not vanish. Its history was covered with silence.");
            default -> book("Uncatalogued Ruin", "Forgotten Archivist",
                "No authorized school record survives for this archive.");
        };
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

    /** Lore for the three open specialist wings. Study content grants no
     * school mastery, scroll, addon access or crafting bypass.
     */
    public static ItemStack specialistGuide(String wing) {
        return switch (wing) {
            case "observatory_gate" -> book("Observatory Field Ledger", "Starward Keeper",
                "The observatory charts the Astral Frontier and the Storm Peaks. Their strange distances challenge Ender and Lightning students alike.",
                "At the Ender sanctuary, strike the target with a projectile. Cast the real Ender spell while its redstone pulse remains.",
                "At Lightning's shrine, switch the conductor lever on before a real Lightning cast. No map can substitute for a living spell.");
            case "garden_gate" -> book("Herbarium Ledger", "Verdant Curator",
                "The Verdant Wilds are older than the Academy. Its caretakers once studied Nature alongside Ice and Holy as three kinds of preservation.",
                "The Nature sanctuary's composter must be filled before a Nature spell may be demonstrated. The Ice sanctuary asks for a cauldron of powder snow.",
                "The seal is not a shortcut. Earn your native spells and carry a Moss Block for Nature's offering.");
            case "workshop_gate" -> book("Artificer's Ledger", "Rune Smith",
                "The Artificers maintained the copper conductors, sacred candles and the blood-circuit test stones for the Eight Foundations.",
                "At Fire, light the campfire. At Holy, light the candle. At Blood, power the redstone wire. Each demonstration needs the right living school magic.",
                "Arcane Chalk is for reconstructing ritual grammar, not bypassing another mod's recipes or spell research.");
            default -> book("Unlisted Academy Wing", "Academy Archivist",
                "This room is absent from the original Ward blueprint.");
        };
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
