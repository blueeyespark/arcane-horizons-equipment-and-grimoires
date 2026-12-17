package com.blueeyespark.schoolequipment.gateway;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("school_equipment_gateway") @PrefixGameTestTemplate(false)
public final class GatewayTravelGameTests {
    private static ServerPlayer player(GameTestHelper h) {
        ServerPlayer player = new ServerPlayer(h.getLevel().getServer(), h.getLevel(), new GameProfile(UUID.randomUUID(), "GatewayTest"));
        player.connection = new ServerGamePacketListenerImpl(player.server, new Connection(PacketFlow.SERVERBOUND), player);
        BlockPos feet = h.absolutePos(new BlockPos(3, 2, 3));
        player.setPos(feet.getX() + .5, feet.getY(), feet.getZ() + .5);
        return player;
    }
    private static void enter(ServerPlayer player) {
        // Simulate touching an actual source veil with a persistent physical ID.
        // The block is above the landing's collision clearance, ensuring an
        // eventual return to the original safe feet location remains possible.
        BlockPos source = player.blockPosition().above(2);
        player.serverLevel().setBlock(source,
                GatewayRunestones.GATEWAY_VEIL.get().defaultBlockState(),3);
        GatewayDimensionTravel.onPortalCollision(player, source);
    }
    private static void returnViaCourt(ServerPlayer player) {
        var level=player.serverLevel();
        var data=level.getDataStorage().computeIfAbsent(GatewayArrival::load,
                GatewayArrival::new,"arcane_horizons_gateway_arrival");
        BlockPos center=BlockPos.of(data.save(new CompoundTag()).getLong("center"));
        GatewayDimensionTravel.onPortalCollision(player,center.above());
    }
    private static BlockPos floor(GameTestHelper h) {
        BlockPos feet = h.absolutePos(new BlockPos(3, 2, 3));
        for(int x=-3;x<=3;x++) for(int z=-3;z<=3;z++) {
            h.getLevel().setBlock(feet.offset(x,-1,z), Blocks.STONE.defaultBlockState(),3);
            for(int y=0;y<4;y++) h.getLevel().setBlock(feet.offset(x,y,z),Blocks.AIR.defaultBlockState(),3);
        }
        return feet;
    }
    @GameTest(template="ritual_arena", timeoutTicks=300)
    public static void realmAndNineBiomesLoad(GameTestHelper h) {
        h.assertTrue(h.getLevel().getServer().getLevel(GatewayDimensionTravel.FORGOTTEN_REALM)!=null,"Realm missing");
        var biomes=h.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        for(String name:new String[]{"pyromancer_highlands","frozen_dominion","storm_peaks","radiant_lands","crimson_expanse","arcane_plains","astral_frontier","verdant_wilds","forbidden_wastes"})
            {
            h.assertTrue(biomes.containsKey(new ResourceLocation("school_equipment_complements",name)),"Missing biome "+name);
            h.assertTrue(h.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE).containsKey(
                    new ResourceLocation("school_equipment_complements", "forgotten/"+name+"_landmark")), "Modern native landmark was incorrectly filtered: "+name);
        }
        h.succeed();
    }
    @GameTest(template="ritual_arena")
    public static void greatEightLoreBooksCarryReadableClues(GameTestHelper h) {
        var library=ForgottenAcademyJournals.libraryNotice();
        var buried=ForgottenAcademyJournals.buriedJournal();
        h.assertTrue(library.is(net.minecraft.world.item.Items.WRITTEN_BOOK)
                && buried.is(net.minecraft.world.item.Items.WRITTEN_BOOK),
                "The expedition clues are not readable written books");
        h.assertTrue(library.getTag()!=null &&
                library.getTag().getList("pages",8).size()==4,
                "Library expedition clue missing pages");
        h.assertTrue(buried.getTag()!=null &&
                buried.getTag().getList("pages",8).size()==3,
                "Ninth School manuscript missing pages");
        h.assertTrue("Eight Foundations".equals(library.getTag().getString("title"))
                && "Scholar's Fragments".equals(buried.getTag().getString("title")),
                "Archive book titles changed unexpectedly");
        h.succeed();
    }
    @GameTest(template="ritual_arena")
    public static void nineSchoolVaultArchivesHaveGenuineDistinctManuscripts(GameTestHelper h) {
        java.util.Set<String> schoolList = java.util.Set.of(
            "fire", "ice", "lightning", "holy", "blood",
            "evocation", "ender", "nature", "eldritch");
        java.util.Set<String> titles = new java.util.HashSet<>();
        for (String school : schoolList) {
            var book = ForgottenAcademyJournals.sanctuaryVaultGuide(school);
            h.assertTrue(book.is(net.minecraft.world.item.Items.WRITTEN_BOOK),
                "No actual readable archive book for " + school);
            var data = book.getTag();
            h.assertTrue(data != null && data.getList("pages", 8).size() >= 3,
                "School vault lacks authored puzzle and lore pages: " + school);
            h.assertTrue(titles.add(data.getString("title")),
                "Different schools reused the same crypt manuscript: " + school);
        }
        var uniqueExhibits = new java.util.HashSet<net.minecraft.world.level.block.Block>();
        for (String school : schoolList) {
            h.assertTrue(uniqueExhibits.add(SanctuaryTrialVault.exhibitBase(school).getBlock()),
                "A school crypt duplicated another school's exhibit: " + school);
        }
        h.assertTrue(uniqueExhibits.size() == 9, "Not all ancient schools have distinct crypt exhibits");
        h.assertTrue(SanctuaryTrialVault.exhibitBase("addon_finality").is(Blocks.AIR),
                "Unimplemented addon school was given invented dungeon artwork");
        h.assertTrue(titles.size() == 9, "Not all schools have authored vault contents");
        h.assertTrue(SanctuaryTrialVault.practiceTools("fire").is(net.minecraft.world.item.Items.FLINT_AND_STEEL)
                && SanctuaryTrialVault.practiceTools("holy").is(net.minecraft.world.item.Items.FLINT_AND_STEEL),
                "A remote Fire/Holy shrine has no means of lighting its focus");
        h.assertTrue(SanctuaryTrialVault.practiceTools("ice").is(net.minecraft.world.item.Items.POWDER_SNOW_BUCKET),
                "The Frozen Dominion vault lacks the powder snow needed for its actual focus");
        h.assertTrue(SanctuaryTrialVault.practiceTools("blood").is(net.minecraft.world.item.Items.REDSTONE_TORCH),
                "Crimson trial has no usable circuit power supply");
        h.assertTrue(SanctuaryTrialVault.practiceTools("ender").is(net.minecraft.world.item.Items.SNOWBALL),
                "Ender focus has no real projectile");
        h.assertTrue(SanctuaryTrialVault.practiceTools("nature").is(net.minecraft.world.item.Items.WHEAT_SEEDS),
                "Nature challenge has no compostable starting supply");
        h.assertTrue(SanctuaryTrialVault.practiceTools("new_addon_school").isEmpty(),
                "Unimplemented addon vault silently handed out free items");
        h.assertTrue(SanctuaryTrialVault.canGenerateSourceFootprint() == 4,
            "Underground annex escaped its original nine-by-nine sanctuary feature footprint");
        h.succeed();
    }

    @GameTest(template="ritual_arena")
    public static void academyArchiveEncounterUsesExistingSpawnerWithoutWorldgenMobSpawn(GameTestHelper h) {
        var level=h.getLevel();
        BlockPos pos=h.absolutePos(new BlockPos(7,2,7));
        var before=level.getBlockState(pos);
        try {
            level.setBlock(pos,Blocks.AIR.defaultBlockState(),3);
            ForgottenAcademyEncounter.placeArchiveGuardian(level,pos);
            h.assertTrue(level.getBlockState(pos).is(Blocks.SPAWNER),
                    "The archive did not place its guarded encounter spawner");
            h.assertTrue(level.getBlockEntity(pos) instanceof
                    net.minecraft.world.level.block.entity.SpawnerBlockEntity,
                    "Archive spawner block entity missing");
            CompoundTag saved=level.getBlockEntity(pos).saveWithFullMetadata();
            CompoundTag spawnData=saved.getCompound("SpawnData");
            var id=spawnData.getCompound("entity").getString("id");
            var expected=net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.containsKey(
                    ForgottenAcademyEncounter.NECROMANCER)
                    ? ForgottenAcademyEncounter.NECROMANCER.toString() : "minecraft:skeleton";
            h.assertTrue(expected.equals(id),"Archive encounter registered incorrect guardian: "+id);
            h.assertTrue(saved.getShort("SpawnCount")==1
                    && saved.getShort("MaxNearbyEntities")<=2
                    && saved.getShort("RequiredPlayerRange")<=10,
                    "Archive combat encounter ignored its spawn limits");
        } finally {
            level.setBlock(pos,before,3);
        }
        h.succeed();
    }

    @GameTest(template="ritual_arena")
    public static void solidDryLandingOnly(GameTestHelper h) {
        BlockPos p=floor(h);var l=h.getLevel();
        h.assertTrue(GatewayDimensionTravel.safeFeet(l,p),"Safe stone floor rejected");
        l.setBlock(p,Blocks.WATER.defaultBlockState(),3);h.assertTrue(!GatewayDimensionTravel.safeFeet(l,p),"Water accepted");
        l.setBlock(p,Blocks.AIR.defaultBlockState(),3);l.setBlock(p.below(),Blocks.MAGMA_BLOCK.defaultBlockState(),3);
        h.assertTrue(!GatewayDimensionTravel.safeFeet(l,p),"Magma accepted");
        l.setBlock(p.below(),Blocks.AIR.defaultBlockState(),3);h.assertTrue(!GatewayDimensionTravel.safeFeet(l,p),"Void accepted");h.succeed();
    }
    @GameTest(template="ritual_arena")
    public static void blockedReturnFindsNearbyWithoutMining(GameTestHelper h) {
        BlockPos p=floor(h);var l=h.getLevel();l.setBlock(p.above(),Blocks.DIAMOND_BLOCK.defaultBlockState(),3);
        BlockPos safe=GatewayDimensionTravel.findSafe(l,p);
        h.assertTrue(safe!=null&&!safe.equals(p)&&l.getBlockState(p.above()).is(Blocks.DIAMOND_BLOCK),"Return mined or accepted blocked headroom");h.succeed();
    }
    @GameTest(template="ritual_arena")
    public static void corruptCoordinatesRejected(GameTestHelper h) {
        CompoundTag tag=new CompoundTag();tag.putDouble("x",Double.NaN);tag.putDouble("y",80);tag.putDouble("z",0);
        h.assertTrue(!GatewayDimensionTravel.finiteCoordinates(tag),"NaN accepted");tag.putDouble("x",Double.POSITIVE_INFINITY);
        h.assertTrue(!GatewayDimensionTravel.finiteCoordinates(tag),"Infinity accepted");tag.putDouble("x",30_000_000);
        h.assertTrue(!GatewayDimensionTravel.finiteCoordinates(tag),"Out-of-world accepted");tag.putDouble("x",12);
        h.assertTrue(GatewayDimensionTravel.finiteCoordinates(tag),"Valid ticket rejected");h.succeed();
    }
    @GameTest(template="ritual_arena")
    public static void legacyTicketMigratesAndClones(GameTestHelper h) {
        var a=player(h);var b=player(h);CompoundTag old=new CompoundTag();old.putString("sentinel","retained");
        a.getPersistentData().put("arcane_horizons_gateway_travel",old);
        h.assertTrue(GatewayDimensionTravel.travelData(a).getString("sentinel").equals("retained"),"Legacy ticket lost");
        GatewayDimensionTravel.clonePlayer(new PlayerEvent.Clone(b,a,true));
        h.assertTrue(GatewayDimensionTravel.travelData(b).getString("sentinel").equals("retained"),"Death clone lost ticket");
        GatewayDimensionTravel.travelData(b).putString("sentinel","new");
        h.assertTrue(GatewayDimensionTravel.travelData(a).getString("sentinel").equals("retained"),"Clones share mutable tickets");h.succeed();
    }
    @GameTest(template="ritual_arena", timeoutTicks=400)
    public static void arrivalReusesAnchorAndPreservesBuilds(GameTestHelper h) {
        var realm=h.getLevel().getServer().getLevel(GatewayDimensionTravel.FORGOTTEN_REALM);
        BlockPos first=GatewayArrival.getOrCreate(realm);h.assertTrue(first!=null,"No arrival");
        BlockPos marker=first.offset(3,0,0);realm.setBlock(marker,Blocks.GOLD_BLOCK.defaultBlockState(),3);
        h.assertTrue(GatewayArrival.getOrCreate(realm)!=null&&realm.getBlockState(marker).is(Blocks.GOLD_BLOCK),"Revisit overwrote build");
        var data=realm.getDataStorage().computeIfAbsent(GatewayArrival::load,GatewayArrival::new,"arcane_horizons_gateway_arrival");
        CompoundTag saved=data.save(new CompoundTag());h.assertTrue(GatewayArrival.load(saved).save(new CompoundTag()).equals(saved),"Anchor persistence changed");h.succeed();
    }
    @GameTest(template="ritual_arena", timeoutTicks=400)
    public static void actualTravelRoundTripAndCooldown(GameTestHelper h) {
        BlockPos original=floor(h);ServerPlayer p=player(h);
        enter(p);
        h.assertTrue(p.serverLevel().dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM),"Entry did not change dimension");
        returnViaCourt(p);
        h.assertTrue(p.serverLevel().dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM),"Immediate portal bounce");
        GatewayDimensionTravel.travelData(p).remove("cooldown");
        returnViaCourt(p);
        h.assertTrue(p.serverLevel()==h.getLevel()&&p.blockPosition().equals(original),"Return did not reach original dimension/site");
        h.assertTrue(!GatewayDimensionTravel.travelData(p).contains("return"),"Successful return left stale ticket");p.discard();h.succeed();
    }
    @GameTest(template="ritual_arena", timeoutTicks=400)
    public static void originalNonOverworldDimensionRestored(GameTestHelper h) {
        var server=h.getLevel().getServer();var end=server.getLevel(Level.END);var p=player(h);
        BlockPos feet=new BlockPos(160,110,160);end.setBlock(feet.below(),Blocks.STONE.defaultBlockState(),3);
        end.setBlock(feet,Blocks.AIR.defaultBlockState(),3);end.setBlock(feet.above(),Blocks.AIR.defaultBlockState(),3);
        p.teleportTo(end,160.5,110,160.5,45,10);
        enter(p);GatewayDimensionTravel.travelData(p).remove("cooldown");
        returnViaCourt(p);
        h.assertTrue(p.serverLevel()==end&&p.blockPosition().equals(feet),"Return forced player into Overworld");p.discard();h.succeed();
    }
    @GameTest(template="ritual_arena", timeoutTicks=400)
    public static void missingDimensionFallsBackAndPlayersKeepOwnTickets(GameTestHelper h) {
        var a=player(h);var b=player(h);BlockPos spawn=floor(h);var overworld=a.server.overworld();
        var oldSpawn=overworld.getSharedSpawnPos();overworld.setDefaultSpawnPos(spawn,0);
        enter(a);
        h.assertTrue(!GatewayDimensionTravel.travelData(b).contains("return"),"Return ticket leaked to second player");
        GatewayDimensionTravel.travelData(a).getCompound("return").putString("dimension","missing:removed_dimension");
        GatewayDimensionTravel.travelData(a).remove("cooldown");returnViaCourt(a);
        h.assertTrue(a.serverLevel()==overworld&&GatewayDimensionTravel.safeFeet(overworld,a.blockPosition()),"Missing dimension fallback unsafe");
        overworld.setDefaultSpawnPos(oldSpawn,0);a.discard();h.succeed();
    }

    @GameTest(template="ritual_arena",timeoutTicks=400)
    public static void samePhysicalPortalLinksPartyToOneRoom(GameTestHelper h) {
        floor(h);
        var a=player(h);
        var b=player(h);
        BlockPos sharedSource=a.blockPosition().above(2);
        h.getLevel().setBlock(sharedSource,
                GatewayRunestones.GATEWAY_VEIL.get().defaultBlockState(),3);
        GatewayDimensionTravel.onPortalCollision(a,sharedSource);
        GatewayDimensionTravel.onPortalCollision(b,sharedSource);
        h.assertTrue(a.serverLevel().dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM)
                && b.serverLevel().dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM),
                "Shared physical source failed to admit party");
        String ar=GatewayDimensionTravel.lastChamber(a);
        String br=GatewayDimensionTravel.lastChamber(b);
        h.assertTrue(!ar.isBlank() && ar.equals(br),
                "One physical portal sent party members to different academy rooms");
        var links=AcademyPortalLinks.get(a.serverLevel());
        var gate=AcademyPortalLinks.identify(h.getLevel(),sharedSource);
        h.assertTrue(gate!=null && ar.equals(links.assigned(gate.source())),
                "Source Gateway-to-room relation was not saved");
        GatewayDimensionTravel.travelData(a).remove("cooldown");
        GatewayDimensionTravel.travelData(b).remove("cooldown");
        returnViaCourt(a);
        returnViaCourt(b);
        h.assertTrue(a.serverLevel()==h.getLevel() && b.serverLevel()==h.getLevel()
                && a.blockPosition().equals(b.blockPosition()),
                "Same-source party did not return to one shared Overworld landing");
        a.discard();b.discard();h.succeed();
    }
    @GameTest(template="ritual_arena",timeoutTicks=400)
    public static void lostExplorerCanRecallAndKeepReturnTicket(GameTestHelper h) {
        floor(h);
        var a=player(h);
        enter(a);
        h.assertTrue(a.serverLevel().dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM),
                "Portal entry failed");
        CompoundTag ticket=GatewayDimensionTravel.travelData(a).getCompound("return").copy();
        var realm=a.serverLevel();
        var anchor=GatewayArrival.existingAcademyOrigin(realm);
        h.assertTrue(anchor!=null,"No version-1 Academy recall anchor");
        a.setPos(anchor.getX()+180.5,anchor.getY()+1,anchor.getZ()+180.5);
        h.assertTrue(GatewayDimensionTravel.recallToAcademy(a),
                "Lost explorer could not recall to academy");
        h.assertTrue(a.serverLevel()==realm && a.blockPosition().distSqr(anchor)<128,
                "Recall missed central school or left realm");
        h.assertTrue(ticket.equals(GatewayDimensionTravel.travelData(a).getCompound("return")),
                "Recall changed departure world ticket");
        a.discard();h.succeed();
    }

    @GameTest(template="ritual_arena")
    public static void sourceGatewayFocusSurvivesVeilReactivation(GameTestHelper h) {
        BlockPos focus=h.absolutePos(new BlockPos(10,2,10));
        BlockPos first=focus.above();
        var level=h.getLevel();
        var originalFocus=level.getBlockState(focus);
        var originalVeil=level.getBlockState(first);
        var originalExtra=level.getBlockState(first.east());
        try {
            level.setBlock(focus,GatewayRunestones.MANA_FOCUS.get().defaultBlockState(),3);
            level.setBlock(first,GatewayRunestones.GATEWAY_VEIL.get().defaultBlockState(),3);
            var a=AcademyPortalLinks.identify(level,first);
            h.assertTrue(a!=null,"Missing source portal key");
            level.setBlock(first.east(),GatewayRunestones.GATEWAY_VEIL.get().defaultBlockState(),3);
            var b=AcademyPortalLinks.identify(level,first.east());
            h.assertTrue(b!=null && b.source().equals(a.source()),
                    "Reshaping a veil at the same Mana Focus rerolled portal identity");
        } finally {
            level.setBlock(first.east(),originalExtra,3);
            level.setBlock(first,originalVeil,3);
            level.setBlock(focus,originalFocus,3);
        }
        h.succeed();
    }
    @GameTest(template="ritual_arena",timeoutTicks=400)
    public static void discoveredCryptPortalRemembersOverworldExit(GameTestHelper h) {
        BlockPos original=floor(h);
        var traveler=player(h);
        enter(traveler);
        var realm=traveler.serverLevel();
        h.assertTrue(realm.dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM),
                "Could not enter Forgotten Realm");
        BlockPos anchor=GatewayArrival.existingAcademyOrigin(realm);
        h.assertTrue(anchor!=null,"New academy anchor missing");
        BlockPos distantPortal=anchor.offset(100,1,0);
        var former=realm.getBlockState(distantPortal);
        realm.setBlock(distantPortal,
                GatewayRunestones.GATEWAY_VEIL.get().defaultBlockState(),3);
        try {
            var link=AcademyPortalLinks.identify(realm,distantPortal);
            h.assertTrue(link!=null,"Could not identify distant source portal");
            var network=AcademyPortalLinks.get(realm);
            h.assertTrue(network.rememberExit(link.source(),original),
                    "Could not save fixed discovered Overworld landing");
            GatewayDimensionTravel.travelData(traveler).remove("cooldown");
            GatewayDimensionTravel.onPortalCollision(traveler,distantPortal);
            h.assertTrue(traveler.serverLevel()==h.getLevel()
                    && traveler.blockPosition().equals(original),
                    "Discovered portal failed to use saved Overworld endpoint");
            CompoundTag persisted=network.save(new CompoundTag());
            h.assertTrue(original.equals(AcademyPortalLinks.load(persisted).exit(link.source())),
                    "Exit coordinate was lost during SaveData serialization");
        } finally {
            realm.setBlock(distantPortal,former,3);
            traveler.discard();
        }
        h.succeed();
    }
    @GameTest(template="ritual_arena",timeoutTicks=400)
    public static void brokenArrivalFailsClosedWithoutOverwriting(GameTestHelper h) {
        var realm=h.getLevel().getServer().getLevel(GatewayDimensionTravel.FORGOTTEN_REALM);
        BlockPos first=GatewayArrival.getOrCreate(realm);
        h.assertTrue(first!=null,"No initial academy anchor");
        var data=realm.getDataStorage().computeIfAbsent(GatewayArrival::load,
                GatewayArrival::new,"arcane_horizons_gateway_arrival");
        BlockPos center=BlockPos.of(data.save(new CompoundTag()).getLong("center"));
        BlockPos marker=center.offset(3,1,0);
        var oldMarker=realm.getBlockState(marker);
        realm.setBlock(marker,Blocks.DIAMOND_BLOCK.defaultBlockState(),3);
        var originalVeil=realm.getBlockState(center.above());
        realm.setBlock(center.above(),Blocks.AIR.defaultBlockState(),3);
        try {
            BlockPos blocked=GatewayArrival.getOrCreate(realm);
            h.assertTrue(blocked==null,"Damaged arrival silently generated a second academy");
            h.assertTrue(realm.getBlockState(marker).is(Blocks.DIAMOND_BLOCK),
                    "Arrival repair overwrote player-built content");
        } finally {
            realm.setBlock(center.above(),originalVeil,3);
            realm.setBlock(marker,oldMarker,3);
        }
        h.succeed();
    }
    @GameTest(template="ritual_arena",timeoutTicks=400)
    public static void fullyBlockedReturnRetainsTicket(GameTestHelper h) {
        var player=player(h);var home=h.getLevel();var overworld=player.server.overworld();var oldSpawn=overworld.getSharedSpawnPos();
        BlockPos blocked=h.absolutePos(new BlockPos(12,2,12));player.setPos(blocked.getX()+.5,blocked.getY(),blocked.getZ()+.5);
        enter(player);
        h.assertTrue(player.serverLevel().dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM),"Entry failed");
        CompoundTag ticket=GatewayDimensionTravel.travelData(player).getCompound("return").copy();
        try {
            for(int x=-8;x<=8;x++)for(int z=-8;z<=8;z++)for(int y=-8;y<=9;y++)
                home.setBlock(blocked.offset(x,y,z),Blocks.BEDROCK.defaultBlockState(),3);
            overworld.setDefaultSpawnPos(blocked,0);GatewayDimensionTravel.travelData(player).remove("cooldown");
            returnViaCourt(player);
            h.assertTrue(player.serverLevel().dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM),"Teleported into completely blocked return area");
            h.assertTrue(GatewayDimensionTravel.travelData(player).getCompound("return").equals(ticket),"Failed return lost ticket");
        } finally {overworld.setDefaultSpawnPos(oldSpawn,0);player.discard();}
        h.succeed();
    }
    @GameTest(template="ritual_arena")
    public static void sanctuarySchoolOfferingsStayDistinct(GameTestHelper h) {
        var expected = java.util.Map.of(
            "fire", net.minecraft.world.item.Items.BLAZE_POWDER,
            "ice", net.minecraft.world.item.Items.PACKED_ICE,
            "lightning", net.minecraft.world.item.Items.COPPER_INGOT,
            "holy", net.minecraft.world.item.Items.GLOWSTONE_DUST,
            "blood", net.minecraft.world.item.Items.REDSTONE,
            "evocation", net.minecraft.world.item.Items.LAPIS_LAZULI,
            "ender", net.minecraft.world.item.Items.ENDER_PEARL,
            "nature", net.minecraft.world.item.Items.MOSS_BLOCK,
            "eldritch", net.minecraft.world.item.Items.ECHO_SHARD
        );
        h.assertTrue(expected.size() == 9, "Nine-school offering catalog incomplete");
        for (var entry : expected.entrySet()) {
            h.assertTrue(ForgottenSanctuaryTrial.offering(entry.getKey()) == entry.getValue(),
                "Incorrect school-specific sanctuary offering: " + entry.getKey());
        }
        h.assertTrue(ForgottenSanctuaryTrial.offering("unregistered_school") == net.minecraft.world.item.Items.AIR,
                "Unknown add-on school wrongly gets a generic sanctuary reward");
        var accents = java.util.Map.of(
            "fire", Blocks.MAGMA_BLOCK,
            "ice", Blocks.SEA_LANTERN,
            "lightning", Blocks.OXIDIZED_COPPER,
            "holy", Blocks.SEA_LANTERN,
            "blood", Blocks.REDSTONE_BLOCK,
            "evocation", Blocks.AMETHYST_BLOCK,
            "ender", Blocks.AMETHYST_BLOCK,
            "nature", Blocks.GLOWSTONE,
            "eldritch", Blocks.CRYING_OBSIDIAN);
        for (var entry : accents.entrySet())
            h.assertTrue(ForgottenSanctuaryTrial.expectedSanctuaryAccent(entry.getKey()) == entry.getValue(),
                "Sanctuary accent is inconsistent with its generated biome: " + entry.getKey());
        h.assertTrue(ForgottenSanctuaryTrial.expectedSanctuaryAccent("finality") == Blocks.AIR,
                "Unimplemented addon school was given a fake authentic sanctuary");
        h.succeed();
    }

    @GameTest(template="ritual_arena")
    public static void sanctuaryProgressRemainsPrivateAndReadOnly(GameTestHelper h) {
        ServerPlayer a = player(h), b = player(h);
        try {
            h.assertTrue(!ForgottenSanctuaryTrial.completed(a, "fire"),
                    "Unattuned player incorrectly marked complete");
            var original = a.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
            original.putString("ownerSentinel", "keep");
            var trials = new CompoundTag();
            trials.putBoolean("irons_spellbooks:fire", true);
            trials.putBoolean("irons_spellbooks:eldritch", true);
            original.put("ArcaneHorizonsSanctuaryTrials", trials);
            a.getPersistentData().put(Player.PERSISTED_NBT_TAG, original);
            h.assertTrue(ForgottenSanctuaryTrial.completed(a, "fire")
                    && ForgottenSanctuaryTrial.completed(a, "eldritch"), "Own trial records lost");
            h.assertTrue(!ForgottenSanctuaryTrial.completed(a, "ice"), "Uncompleted trial appeared");
            h.assertTrue(!ForgottenSanctuaryTrial.completed(b, "fire"), "Trial records leaked to another player");
            h.assertTrue(!ForgottenSanctuaryTrial.completed(a, "unknown_addon"), "Unknown addon auto-attuned");
            h.assertTrue(a.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG)
                    .getString("ownerSentinel").equals("keep"), "Progress read mutated unrelated save data");
        } finally {
            a.discard();
            b.discard();
        }
        h.succeed();
    }

    @GameTest(template="ritual_arena", timeoutTicks=400)
    public static void fourSchoolPavilionsShareOnePersistedAcademy(GameTestHelper h) {
        var realm = h.getLevel().getServer().getLevel(GatewayDimensionTravel.FORGOTTEN_REALM);
        h.assertTrue(AcademyStudyPavilions.insideWard(),
                "Academy rooms escape the proven safe Ward footprint");
        h.assertTrue(AcademyStudyPavilions.PAVILIONS.size() == 4,
                "Eight Foundation study quadrangle incomplete");
        BlockPos arrival = GatewayArrival.getOrCreate(realm);
        h.assertTrue(arrival != null, "No persistent public Academy gateway");
        BlockPos origin = GatewayArrival.existingAcademyOrigin(realm);
        h.assertTrue(origin != null, "No saved Academy origin");
        var schools = new java.util.HashSet<String>();
        for (var pavilion : AcademyStudyPavilions.PAVILIONS) {
            schools.add(pavilion.first());
            schools.add(pavilion.second());
            var chest = realm.getBlockEntity(pavilion.chest(origin));
            h.assertTrue(chest instanceof net.minecraft.world.level.block.entity.ChestBlockEntity,
                    "Study-room library chest was not generated: " + pavilion.name());
            var stack = ((net.minecraft.world.level.block.entity.ChestBlockEntity)chest).getItem(0);
            h.assertTrue(stack.is(net.minecraft.world.item.Items.WRITTEN_BOOK),
                    "Study room missing readable lesson: " + pavilion.name());
            h.assertTrue(realm.getBlockState(pavilion.entrance(origin)).isAir(),
                    "Public study room doorway obstructed: " + pavilion.name());
        }
        h.assertTrue(schools.equals(java.util.Set.of("fire", "ice", "lightning",
                "holy", "blood", "evocation", "ender", "nature")),
                "Missing public school from Academy quadrangle");
        h.assertTrue(AcademySpecialistWings.insidePreflight(),
                "Specialist wings overlap original ward or school study quadrangle");
        for (var gateway : AcademyGatewayWard.CHAMBERS) {
            h.assertTrue(GatewayDimensionTravel.safeFeet(realm, gateway.feet(origin)),
                "Specialist expansion obstructed a public shared arrival: " + gateway.id());
        }
        h.assertTrue(AcademySpecialistWings.WINGS.size() == 3,
                "Observatory, Herbarium and Workshop curriculum incomplete");
        for (var wing : AcademySpecialistWings.WINGS) {
            BlockPos center = wing.center(origin);
            net.minecraft.world.level.block.Block expectedGlass = switch (wing.id()) {
                case "observatory_gate" -> Blocks.LIGHT_BLUE_STAINED_GLASS;
                case "garden_gate" -> Blocks.GREEN_STAINED_GLASS;
                case "workshop_gate" -> Blocks.ORANGE_STAINED_GLASS;
                default -> Blocks.AIR;
            };
            h.assertTrue(realm.getBlockState(center.above(6)).is(expectedGlass),
                "Specialist skylight not school-colored: " + wing.id());
            BlockPos entry = center.offset(0, 1, wing.z() < 0 ? 4 : -4);
            h.assertTrue(realm.getBlockState(entry).isAir(),
                "Specialist wing public front arch obstructed: " + wing.id());
            h.assertTrue(realm.getBlockState(center.offset(2, 1, 0))
                .is(GatewayRunestones.GATEWAY_VEIL.get()),
                "Original return veil destroyed by specialist wing: " + wing.id());
            BlockPos chestPos = center.offset(-1, 1, 2);
            var archive = realm.getBlockEntity(chestPos);
            h.assertTrue(archive instanceof
                net.minecraft.world.level.block.entity.ChestBlockEntity,
                "Specialist guide chest not generated: " + wing.id());
            h.assertTrue(((net.minecraft.world.level.block.entity.ChestBlockEntity)archive)
                    .getItem(0).is(net.minecraft.world.item.Items.WRITTEN_BOOK),
                "Specialist wing has no authored school manuscript: " + wing.id());
            var savedShelf = center.offset(-2, 2, 2);
            var original = realm.getBlockState(savedShelf);
            try {
                realm.setBlock(savedShelf, Blocks.GOLD_BLOCK.defaultBlockState(), 3);
                GatewayArrival.getOrCreate(realm);
                h.assertTrue(realm.getBlockState(savedShelf).is(Blocks.GOLD_BLOCK),
                    "Returning to the Academy rewrote a player's specialist room");
            } finally {
                realm.setBlock(savedShelf, original, 3);
            }
        }
        h.assertTrue(AcademyGrandLibraryWing.insidePreflight(),
                "Expanded library escapes the preflighted Gateway Ward footprint");
        h.assertTrue(realm.getBlockState(origin.offset(-15, 6, -15))
                    .is(Blocks.PURPLE_STAINED_GLASS),
                "Grand Library skylight was not constructed");
        h.assertTrue(realm.getBlockState(origin.offset(-15, 1, -11)).isAir(),
                "Grand Library public entrance was blocked");
        h.assertTrue(realm.getBlockState(origin.offset(-18, 1, -15))
                    .is(Blocks.BOOKSHELF),
                "Expanded library has no deep shelving");
        h.assertTrue(realm.getBlockState(origin.offset(-13, 1, -15))
                    .is(GatewayRunestones.GATEWAY_VEIL.get()),
                "Library expansion destroyed the original shared return veil");
        BlockPos modifiedShelf = origin.offset(-18, 2, -15);
        var originalShelf = realm.getBlockState(modifiedShelf);
        try {
            realm.setBlock(modifiedShelf, Blocks.GOLD_BLOCK.defaultBlockState(), 3);
            GatewayArrival.getOrCreate(realm);
            h.assertTrue(realm.getBlockState(modifiedShelf).is(Blocks.GOLD_BLOCK),
                    "Academy reentry overwrote a player's changes to the Grand Library");
        } finally {
            realm.setBlock(modifiedShelf, originalShelf, 3);
        }
        var firstChest = AcademyStudyPavilions.PAVILIONS.get(0).chest(origin);
        var retained = realm.getBlockEntity(firstChest);
        ((net.minecraft.world.level.block.entity.ChestBlockEntity)retained).setItem(2,
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND));
        h.assertTrue(GatewayArrival.getOrCreate(realm) != null
                        && ((net.minecraft.world.level.block.entity.ChestBlockEntity)
                            realm.getBlockEntity(firstChest)).getItem(2).is(net.minecraft.world.item.Items.DIAMOND),
                "Returning to the Academy overwrote a player's stored supplies");
        h.succeed();
    }

    @GameTest(template="ritual_arena", timeoutTicks=400)
    public static void spellProofExpiresAndCannotTransferAltars(GameTestHelper h) {
        floor(h);
        var p=player(h);
        enter(p);
        try {
            h.assertTrue(p.serverLevel().dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM),
                    "Spell proof player failed to enter the Realm");
            var realm=p.serverLevel();
            var school=new ResourceLocation("irons_spellbooks", "fire");
            var altar=new BlockPos(40,100,40);
            var persisted=p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
            var proofs=new CompoundTag();
            var proof=new CompoundTag();
            proof.putLong("altar",altar.asLong());
            proof.putLong("tick",realm.getGameTime());
            proofs.put(school.toString(),proof);
            persisted.put("ArcaneHorizonsSanctuarySpellProofsV1",proofs);
            p.getPersistentData().put(Player.PERSISTED_NBT_TAG,persisted);
            h.assertTrue(SanctuarySpellProof.recent(p,realm,school,altar),
                    "Fresh genuine school cast proof was not retained");
            h.assertTrue(!SanctuarySpellProof.recent(p,realm,school,altar.east()),
                    "One sanctuary proof transferred to another altar");
            h.assertTrue(!SanctuarySpellProof.recent(p,realm,
                    new ResourceLocation("irons_spellbooks","ice"),altar),
                    "Fire school spell proof incorrectly counted for Ice");
            proof.putLong("tick",realm.getGameTime()-6100);
            proofs.put(school.toString(),proof);
            persisted.put("ArcaneHorizonsSanctuarySpellProofsV1",proofs);
            p.getPersistentData().put(Player.PERSISTED_NBT_TAG,persisted);
            h.assertTrue(!SanctuarySpellProof.recent(p,realm,school,altar),
                    "Expired native magic trial proof was accepted");
            proof.putLong("tick",realm.getGameTime());
            proofs.put(school.toString(),proof);
            persisted.put("ArcaneHorizonsSanctuarySpellProofsV1",proofs);
            p.getPersistentData().put(Player.PERSISTED_NBT_TAG,persisted);
            SanctuarySpellProof.consume(p,school);
            h.assertTrue(!SanctuarySpellProof.recent(p,realm,school,altar),
                    "Successful sanctuary offering failed to consume prior spell proof");
        } finally {
            p.discard();
        }
        h.succeed();
    }

    @GameTest(template="ritual_arena")
    public static void soulboundBookCannotBeClaimedByThief(GameTestHelper h) {
        var owner = player(h);
        var thief = player(h);
        try {
            var original = new net.minecraft.world.item.ItemStack(
                com.blueeyespark.schoolequipment.registry.ModItems.MASTER_GRIMOIRE.get());
            owner.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, original);
            h.assertTrue(com.blueeyespark.schoolequipment.grimoire.GrimoireSoulbind.bind(owner),
                "Book binding failed with book in owner's hand");
            var security = com.blueeyespark.schoolequipment.grimoire.GrimoireSoulbind.class;
            var ownerId = com.blueeyespark.schoolequipment.grimoire.GrimoireSoulbind.boundOwner(original);
            h.assertTrue(owner.getUUID().equals(ownerId), "Book recorded wrong owner");
            h.assertTrue(com.blueeyespark.schoolequipment.grimoire.GrimoireSoulbind.isOwnersBook(owner, original),
                "Physical book failed owner+identity validation");
            owner.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,
                net.minecraft.world.item.ItemStack.EMPTY);
            thief.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, original);
            h.assertTrue(com.blueeyespark.schoolequipment.grimoire.GrimoireLocator.findMaster(thief).isEmpty(),
                "Bound book remained addressable through stolen inventory lookup");
            var result = ((com.blueeyespark.schoolequipment.grimoire.MasterGrimoireItem)original.getItem())
                .use(thief.level(), thief, net.minecraft.world.InteractionHand.MAIN_HAND);
            h.assertTrue(result.getResult() == net.minecraft.world.InteractionResult.FAIL,
                "Thief was allowed to cast or open the soulbound Master Grimoire");
            h.assertTrue(!com.blueeyespark.schoolequipment.grimoire.GrimoireSoulbind.bind(thief),
                "Thief could steal bound ownership by invoking bind");
            h.assertTrue(owner.getUUID().equals(
                    com.blueeyespark.schoolequipment.grimoire.GrimoireSoulbind.boundOwner(original)),
                "Failed bind changed original book owner");
            h.assertTrue(com.blueeyespark.schoolequipment.grimoire.GrimoireSoulbind.ownerBook(thief) == null,
                "Thief obtained a recall claim without original ownership");
            h.assertTrue(!com.blueeyespark.schoolequipment.grimoire.GrimoireSoulbind.bind(owner),
                "Owner was allowed to bind a missing book");
            owner.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, original);
            thief.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,
                net.minecraft.world.item.ItemStack.EMPTY);
            h.assertTrue(com.blueeyespark.schoolequipment.grimoire.GrimoireSoulbind.release(owner),
                "Real owner could not deliberately release a soulbound Grimoire");
            h.assertTrue(com.blueeyespark.schoolequipment.grimoire.GrimoireSoulbind.boundOwner(original) == null,
                "Owner release failed to clear book's soulbind");
            h.assertTrue(com.blueeyespark.schoolequipment.grimoire.GrimoireSoulbind.ownerBook(owner) == null,
                "Owner release left an old pending reclaim identity");
            h.assertTrue(com.blueeyespark.schoolequipment.grimoire.GrimoireData.hasPersistentBookId(original),
                "Releasing a Grimoire erased its distinct physical BookId");
            h.assertTrue(!com.blueeyespark.schoolequipment.grimoire.GrimoireSoulbind.release(owner),
                "Unbound book was allowed to be released twice");
        } finally {
            owner.discard();
            thief.discard();
        }
        h.succeed();
    }

    @GameTest(template="ritual_arena", timeoutTicks=400)
    public static void livingLibraryBooksAreDecorativeAndPersisted(GameTestHelper h) {
        var realm = h.getLevel().getServer().getLevel(GatewayDimensionTravel.FORGOTTEN_REALM);
        h.assertTrue(GatewayArrival.getOrCreate(realm) != null, "Academy not built");
        BlockPos center = GatewayArrival.existingAcademyOrigin(realm);
        h.assertTrue(center != null, "Academy anchor missing");
        var visual = realm.getEntitiesOfClass(net.minecraft.world.entity.Display.ItemDisplay.class,
            new net.minecraft.world.phys.AABB(center).inflate(20D, 8D, 20D),
            d -> d.getTags().contains("arcane_horizons_living_library"));
        h.assertTrue(visual.size() == AcademyStudyPavilions.PAVILIONS.size()
                + AcademySpecialistWings.WINGS.size() + 1,
            "Academy did not create four study books, three specialist books and one library book");
        long written = visual.stream().filter(d ->
                net.minecraft.world.item.ItemStack.of(d.saveWithoutId(new CompoundTag()).getCompound("item")).is(net.minecraft.world.item.Items.WRITTEN_BOOK)).count();
        long enchanted = visual.stream().filter(d ->
                net.minecraft.world.item.ItemStack.of(d.saveWithoutId(new CompoundTag()).getCompound("item")).is(net.minecraft.world.item.Items.ENCHANTED_BOOK)).count();
        h.assertTrue(written == 1 && enchanted == 7,
            "Flying library books have wrong visual stacks; no real Master books belong here");
        GatewayArrival.getOrCreate(realm);
        var again = realm.getEntitiesOfClass(net.minecraft.world.entity.Display.ItemDisplay.class,
            new net.minecraft.world.phys.AABB(center).inflate(20D, 8D, 20D),
            d -> d.getTags().contains("arcane_horizons_living_library"));
        h.assertTrue(again.size() == visual.size(),
            "Returning to the Academy duplicated flying library displays");
        h.succeed();
    }

    @GameTest(template="ritual_arena", timeoutTicks=400)
    public static void requestedSchoolManuscriptRemainsDecorativeAndCannotBeStolen(GameTestHelper h) {
        var realm = h.getLevel().getServer().getLevel(GatewayDimensionTravel.FORGOTTEN_REALM);
        h.assertTrue(GatewayArrival.getOrCreate(realm) != null, "Public Academy missing");
        BlockPos origin = GatewayArrival.existingAcademyOrigin(realm);
        h.assertTrue(origin != null, "Academy not saved");
        ServerPlayer scholar = new ServerPlayer(realm.getServer(), realm,
            new GameProfile(UUID.randomUUID(), "LibraryScholar"));
        ServerPlayer stranger = new ServerPlayer(realm.getServer(), realm,
            new GameProfile(UUID.randomUUID(), "OtherScholar"));
        scholar.setPos(origin.getX() + 0.5, origin.getY() + 1.0, origin.getZ() + 1.5);
        stranger.setPos(origin.getX() + 0.5, origin.getY() + 1.0, origin.getZ() + 1.5);
        try {
            h.assertTrue(!AcademyLivingLibrary.request(scholar, "unknown_addon_school"),
                "Unfinished addon school fabricated a room or manuscript");
            h.assertTrue(AcademyLivingLibrary.request(scholar, "fire"),
                "Real Fire classroom book could not be requested");
            h.assertTrue(!AcademyLivingLibrary.request(stranger, "ice"),
                "Another player displaced an active reader's paired-school manuscript");
            var displays = realm.getEntitiesOfClass(net.minecraft.world.entity.Display.ItemDisplay.class,
                new net.minecraft.world.phys.AABB(origin).inflate(20D, 8D, 20D),
                d -> d.getTags().contains("arcane_horizons_living_library"));
            var fireHall = displays.stream().filter(d ->
                "Hall of Opposites".equals(d.getPersistentData()
                    .getString("ArcaneHorizonsLibraryHall"))).findFirst().orElse(null);
            h.assertTrue(fireHall != null, "Requested bookshelf item display vanished");
            h.assertTrue(fireHall.getPersistentData().getLong(
                "ArcaneHorizonsLibraryRequestedUntil") > realm.getGameTime(),
                "Timed reading session not saved on the existing display");
            h.assertTrue(scholar.getUUID().equals(fireHall.getPersistentData()
                .getUUID("ArcaneHorizonsLibraryRequestedBy")),
                "Reader's temporary reservation was lost");
            h.assertTrue(scholar.getInventory().countItem(
                com.blueeyespark.schoolequipment.registry.ModItems.MASTER_GRIMOIRE.get()) == 0,
                "Decorative books materialized an actual Master Grimoire");
            h.assertTrue(displays.size() == 8,
                "Request created new flying-book entities instead of using the original eight");
            var first = AcademyLivingLibrary.nextStudyPage(scholar, "Hall of Opposites");
            var second = AcademyLivingLibrary.nextStudyPage(scholar, "Hall of Opposites");
            var other = AcademyLivingLibrary.nextStudyPage(stranger, "Hall of Opposites");
            h.assertTrue(first != null && first.getString().contains("Fire and Ice")
                    && second != null && second.getString().contains("Pyromancer")
                    && other != null && other.getString().equals(first.getString()),
                "Living Library pages do not cycle independently per scholar");
            h.assertTrue(AcademyLivingLibrary.nextStudyPage(scholar, "unknown_school") == null,
                "Unregistered addon school gained imaginary Academy lore");
            var notice = AcademyLivingLibrary.nextStudyPage(scholar, "library_gate");
            h.assertTrue(notice != null && notice.getString().contains("Great Eight"),
                "Original public library manuscript cannot be read");
            var archived = scholar.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
            var nine = archived.getCompound("ArcaneHorizonsSanctuaryTrials");
            for (String foundation : java.util.List.of("fire", "ice", "lightning", "holy",
                    "blood", "evocation", "ender", "nature"))
                nine.putBoolean("irons_spellbooks:" + foundation, true);
            archived.put("ArcaneHorizonsSanctuaryTrials", nine);
            scholar.getPersistentData().put(Player.PERSISTED_NBT_TAG, archived);
            var privateChapter = AcademyLivingLibrary.nextStudyPage(scholar, "library_gate");
            h.assertTrue(privateChapter != null
                    && privateChapter.getString().contains("eight foundation signatures"),
                "The qualified scholar did not receive the Ninth Seat manuscript");
            var strangerChapter = AcademyLivingLibrary.nextStudyPage(stranger, "library_gate");
            h.assertTrue(strangerChapter != null
                    && strangerChapter.getString().contains("Great Eight"),
                "Secret ninth research leaked to an unqualified player");
            h.assertTrue(!ForgottenSanctuaryTrial.completed(stranger, "eldritch"),
                "Simply reading the public archive unlocked a forbidden school");
            for (String wing : java.util.List.of("observatory_gate", "garden_gate", "workshop_gate")) {
                var manual = AcademyLivingLibrary.nextStudyPage(stranger, wing);
                h.assertTrue(manual != null && manual.getString().length() > 35,
                    "Specialist wing manuscript has no readable real lore: " + wing);
            }
            h.assertTrue(scholar.getInventory().countItem(
                com.blueeyespark.schoolequipment.registry.ModItems.MASTER_GRIMOIRE.get()) == 0,
                "Reading floating books granted a player a real Master Grimoire");
        } finally {
            scholar.discard();
            stranger.discard();
        }
        h.succeed();
    }

    @GameTest(template="ritual_arena")
    public static void sealedNinthRequiresEightPublicSchoolAttunements(GameTestHelper h) {
        var student = player(h);
        try {
            h.assertTrue(!ForgottenSanctuaryTrial.eightFoundationsComplete(student),
                "An untrained scholar opened the sealed ninth curriculum");
            var data = student.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
            var trials = new CompoundTag();
            var eight = java.util.List.of("fire", "ice", "lightning", "holy",
                "blood", "evocation", "ender", "nature");
            for (int i = 0; i < eight.size() - 1; i++)
                trials.putBoolean("irons_spellbooks:" + eight.get(i), true);
            trials.putBoolean("irons_spellbooks:eldritch", true);
            data.put("ArcaneHorizonsSanctuaryTrials", trials);
            student.getPersistentData().put(Player.PERSISTED_NBT_TAG, data);
            h.assertTrue(!ForgottenSanctuaryTrial.eightFoundationsComplete(student),
                "An Eldritch record or seven schools bypassed the missing eighth");
            trials.putBoolean("irons_spellbooks:nature", true);
            data.put("ArcaneHorizonsSanctuaryTrials", trials);
            student.getPersistentData().put(Player.PERSISTED_NBT_TAG, data);
            h.assertTrue(ForgottenSanctuaryTrial.eightFoundationsComplete(student),
                "Eight authentic Iron school records did not open the sealed ninth");
            trials.putBoolean("addon:finality", true);
            trials.putBoolean("irons_spellbooks:holy", false);
            data.put("ArcaneHorizonsSanctuaryTrials", trials);
            student.getPersistentData().put(Player.PERSISTED_NBT_TAG, data);
            h.assertTrue(!ForgottenSanctuaryTrial.eightFoundationsComplete(student),
                "Addon school incorrectly replaced one of the Great Eight");
        } finally {
            student.discard();
        }
        h.succeed();
    }

    @GameTest(template="ritual_arena")
    public static void nineRealSchoolFocusPuzzlesRequireActualWorldActions(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos rune = h.absolutePos(new BlockPos(2, 3, 2));
        BlockPos focus = SanctuarySchoolFocus.position(rune);
        level.setBlock(focus.below(), Blocks.STONE_BRICKS.defaultBlockState(), 3);
        java.util.Map<String, BlockState> activated = java.util.Map.of(
            "fire", SanctuarySchoolFocus.initial("fire").setValue(
                net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT, true),
            "ice", Blocks.POWDER_SNOW_CAULDRON.defaultBlockState(),
            "lightning", SanctuarySchoolFocus.initial("lightning").setValue(
                net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED, true),
            "holy", SanctuarySchoolFocus.initial("holy").setValue(
                net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT, true),
            "blood", SanctuarySchoolFocus.initial("blood").setValue(
                net.minecraft.world.level.block.state.properties.BlockStateProperties.POWER, 15),
            "evocation", SanctuarySchoolFocus.initial("evocation"),
            "ender", SanctuarySchoolFocus.initial("ender").setValue(
                net.minecraft.world.level.block.state.properties.BlockStateProperties.POWER, 5),
            "nature", SanctuarySchoolFocus.initial("nature").setValue(
                net.minecraft.world.level.block.ComposterBlock.LEVEL, 8),
            "eldritch", SanctuarySchoolFocus.initial("eldritch").setValue(
                net.minecraft.world.level.block.state.properties.BlockStateProperties.SCULK_SENSOR_PHASE,
                net.minecraft.world.level.block.state.properties.SculkSensorPhase.ACTIVE)
        );
        java.util.Set<net.minecraft.world.level.block.Block> kinds = new java.util.HashSet<>();
        for (var entry : activated.entrySet()) {
            String school = entry.getKey();
            BlockState initial = SanctuarySchoolFocus.initial(school);
            h.assertTrue(!initial.is(Blocks.AIR) && kinds.add(initial.getBlock()),
                "School lacks a uniquely authored focus: " + school);
            h.assertTrue(SanctuarySchoolFocus.instruction(school).length() > 25,
                "Student missing a proper school puzzle instruction: " + school);
            level.setBlock(focus, initial, 2);
            h.assertTrue(!SanctuarySchoolFocus.activated(level, rune, school),
                "Unsolved school focus was marked active: " + school);
            level.setBlock(focus, entry.getValue(), 2);
            if ("evocation".equals(school)) {
                var bookshelf = level.getBlockEntity(focus);
                h.assertTrue(bookshelf instanceof
                    net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity,
                    "Evocation's real chiseled bookshelf had no inventory");
                ((net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity)
                    bookshelf).setItem(0, new net.minecraft.world.item.ItemStack(
                        net.minecraft.world.item.Items.BOOK));
            }
            h.assertTrue(SanctuarySchoolFocus.activated(level, rune, school),
                "Activated vanilla school puzzle not recognized: " + school);
        }
        h.assertTrue(kinds.size() == 9, "Not all nine schools have distinct focus mechanics");
        h.assertTrue(SanctuarySchoolFocus.initial("addon_finality").is(Blocks.AIR),
            "Addon school invented an unfinished vanilla focus");
        h.assertTrue(!SanctuarySchoolFocus.activated(level, rune, "addon_finality"),
            "Addon focus bypassed provider-specific challenge requirements");
        h.succeed();
    }


    @GameTest(template="ritual_arena")
    public static void sanctuaryVaultRefusesPlayerBlocksOresAndUnknownTerrain(GameTestHelper h) {
        h.assertTrue(SanctuaryTrialVault.safeNaturalTerrain(Blocks.STONE.defaultBlockState()),
            "Ordinary untouched stone should permit an optional archive");
        h.assertTrue(SanctuaryTrialVault.safeNaturalTerrain(Blocks.DEEPSLATE.defaultBlockState()),
            "Ordinary deepslate should permit an optional archive");
        h.assertTrue(!SanctuaryTrialVault.safeNaturalTerrain(Blocks.CHEST.defaultBlockState()),
            "Player storage must not be carved by sanctuary worldgen");
        h.assertTrue(!SanctuaryTrialVault.safeNaturalTerrain(Blocks.STONE_BRICKS.defaultBlockState()),
            "Existing stone-brick buildings must not be carved");
        h.assertTrue(!SanctuaryTrialVault.safeNaturalTerrain(Blocks.DIAMOND_ORE.defaultBlockState()),
            "Valuable ores must not be overwritten as generic stone");
        h.assertTrue(!SanctuaryTrialVault.safeNaturalTerrain(Blocks.DIAMOND_BLOCK.defaultBlockState()),
            "Player-placed materials must not be replaced");
        h.assertTrue(!SanctuaryTrialVault.safeNaturalTerrain(Blocks.OBSIDIAN.defaultBlockState()),
            "Unrecognized terrain must fail closed");
        h.succeed();
    }


    @GameTest(template="ritual_arena")
    public static void gatewayRitualInspectionReportsRealRunesAndBlockingBlocks(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos focus = h.absolutePos(new BlockPos(3, 2, 3));
        String initial = GatewayManaRitual.inspection(level, focus);
        h.assertTrue(initial.contains("0/9") && initial.contains("fire")
                    && initial.contains("eldritch"),
                "Incomplete Gateway diagnosis must reveal both public and sealed missing schools");
        BlockPos blocked = focus.offset(0, 1, 0);
        level.setBlock(blocked, Blocks.STONE.defaultBlockState(), 3);
        h.assertTrue(blocked.equals(GatewayManaRitual.firstPortalObstruction(level, focus)),
                "Gateway diagnostics missed an obstructed veil opening");
        level.setBlock(blocked, Blocks.AIR.defaultBlockState(), 3);
        h.assertTrue(GatewayManaRitual.firstPortalObstruction(level, focus) == null,
                "Cleared Gateway opening was still reported obstructed");
        h.assertTrue(GatewayManaRitual.inspection(level, focus).contains("Portal opening: clear"),
                "Gateway player feedback did not recognize cleared opening");
        h.succeed();
    }

    @GameTest(template="ritual_arena")
    public static void gatewayConvergenceKeepsNineDistinctSchoolParticleVoices(GameTestHelper h) {
        java.util.Set<net.minecraft.core.particles.ParticleOptions> effects =
                new java.util.HashSet<>();
        for (int school = 0; school < 9; school++) {
            var effect = GatewayManaRitual.schoolParticle(school);
            h.assertTrue(effect != null && effects.add(effect),
                    "School " + school + " lost its distinct Gateway ritual particle");
        }
        h.assertTrue(effects.size() == 9,
                "The convergence must visually represent all nine authentic schools");
        h.succeed();
    }


    @GameTest(template="ritual_arena")
    public static void chalkConnectorSnapsToTheActualRitualCenter(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos center = h.absolutePos(new BlockPos(3, 2, 3));
        level.setBlock(center, GatewayRunestones.CHALK_MARK.get().defaultBlockState()
                .setValue(ChalkMarkBlock.SCHOOL, 5)
                .setValue(ChalkMarkBlock.STROKE, ChalkStroke.GLYPH), 3);
        h.assertTrue(ArcaneChalkItem.snapConnectorFacing(level,
                    center.east(), net.minecraft.core.Direction.NORTH)
                    == net.minecraft.core.Direction.EAST,
                "A west/east ritual connector should automatically align east-west");
        h.assertTrue(ArcaneChalkItem.snapConnectorFacing(level,
                    center.north(), net.minecraft.core.Direction.EAST)
                    == net.minecraft.core.Direction.NORTH,
                "A north/south ritual connector should automatically align north-south");
        h.assertTrue(ArcaneChalkItem.snapConnectorFacing(level,
                    center.east(3), net.minecraft.core.Direction.SOUTH)
                    == net.minecraft.core.Direction.SOUTH,
                "Unrelated freehand chalk lines must retain the player's facing");
        h.succeed();
    }

    @GameTest(template="ritual_arena")
    public static void chapelHasAnActualReadableRitualRepairLesson(GameTestHelper h) {
        var guide = ForgottenAcademyJournals.chapelRitualGuide();
        h.assertTrue(guide.is(net.minecraft.world.item.Items.WRITTEN_BOOK)
                && guide.getTag() != null
                && guide.getTag().getList("pages", 8).size() >= 4,
                "Chapel guide must be a full readable book teaching its broken ritual");
        h.succeed();
    }

    @GameTest(template="ritual_arena")
    public static void gatewayArchRefusesObstructionInsteadOfReplacingPlayerBlocks(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos focus = h.absolutePos(new BlockPos(3, 2, 3));
        BlockPos frameBlock = focus.offset(3, 3, 0);
        level.setBlock(frameBlock, Blocks.CHEST.defaultBlockState(), 3);
        h.assertTrue(!GatewayManaRitual.canCreateGatewayArch(level, focus),
                "Portal arch should refuse to replace an existing chest");
        h.assertTrue(level.getBlockState(frameBlock).is(Blocks.CHEST),
                "Checking an optional arch must leave real player storage alone");
        h.succeed();
    }


    @GameTest(template="ritual_arena")
    public static void chalkGuidesDescribeAllNinePlacementsWithoutFreeProgress(GameTestHelper h) {
        for (ChalkRitualPattern.Pattern pattern : ChalkRitualPattern.Pattern.values()) {
            String guide = ChalkRitualPattern.guide(pattern);
            h.assertTrue(guide.contains("center") && guide.contains("north")
                        && guide.contains("east") && guide.contains("south")
                        && guide.contains("west") && guide.contains("LINE"),
                    "Chalk pattern guide must teach the complete layout for " + pattern);
            h.assertTrue(guide.contains("GLYPH"),
                    "Chalk guide omitted school glyph positions: " + pattern);
        }
        h.succeed();
    }


    @GameTest(template="ritual_arena")
    public static void chalkEyedropperCopiesSchoolAndStrokeWithoutBreakingOldTools(GameTestHelper h) {
        var chalk = new net.minecraft.world.item.ItemStack(GatewayRunestones.ARCANE_CHALK.get());
        var source = GatewayRunestones.CHALK_MARK.get().defaultBlockState()
                .setValue(ChalkMarkBlock.SCHOOL, 2)
                .setValue(ChalkMarkBlock.STROKE, ChalkStroke.ARC);
        h.assertTrue(ArcaneChalkItem.copyExistingStyle(chalk, source, null),
                "Chalk sampling rejected our own valid school mark");
        h.assertTrue(ArcaneChalkItem.selectedSchool(chalk) == 2
                && ArcaneChalkItem.selectedMode(chalk) == 2,
                "Chalk sampling did not retain the correct school or arc mode");
        h.assertTrue(chalk.getDamageValue() == 0,
                "Sampling an existing chalk stroke must be free");
        h.succeed();
    }


    @GameTest(template="ritual_arena")
    public static void gatewayArchCanBeReusedAfterRealPortalReset(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos focus = h.absolutePos(new BlockPos(3, 2, 3));
        BlockPos approvedPiece = focus.offset(3, 2, 0);
        level.setBlock(approvedPiece, Blocks.AMETHYST_BLOCK.defaultBlockState(), 3);
        h.assertTrue(GatewayManaRitual.canCreateGatewayArch(level, focus),
                "Reactivating an intact Gateway arch should reuse existing matching blocks");
        BlockPos obstruction = focus.offset(-3, 2, 0);
        level.setBlock(obstruction, Blocks.CHEST.defaultBlockState(), 3);
        h.assertTrue(!GatewayManaRitual.canCreateGatewayArch(level, focus),
                "Portal must not overwrite adjacent third-party chests on reset");
        h.assertTrue(level.getBlockState(approvedPiece).is(Blocks.AMETHYST_BLOCK),
                "Gateway readiness check altered its existing magical arch");
        h.succeed();
    }


    @GameTest(template="ritual_arena")
    public static void attuningOneRunestoneNeverChargesNeighborsForFree(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos clicked = h.absolutePos(new BlockPos(2, 2, 2));
        BlockPos neighboring = h.absolutePos(new BlockPos(4, 2, 2));
        BlockState initial = GatewayRunestones.BLOCKS.getEntries().stream()
                .map(ref -> ref.get())
                .filter(block -> block instanceof GatewayRunestones.Stone)
                .findFirst().orElseThrow().defaultBlockState();
        level.setBlock(clicked, initial, 3);
        level.setBlock(neighboring, initial, 3);
        GatewayRunestones.Stone.attuneOnlyClicked(level, clicked, initial);
        h.assertTrue(level.getBlockState(clicked).getValue(GatewayRunestones.CHARGE) == 2,
                "Clicked rune failed to charge");
        h.assertTrue(level.getBlockState(neighboring).getValue(GatewayRunestones.CHARGE) == 0,
                "Attuning a rune must not charge nearby runes without their own offerings");
        h.succeed();
    }


    @GameTest(template="ritual_arena")
    public static void unknownAddonChalkNeverFallsBackToTheFireSchool(GameTestHelper h) {
        var fire = com.blueeyespark.schoolequipment.school.SchoolFeatureRegistry.legacySchool(0);
        h.assertTrue(ArcaneChalkItem.supportsGeometricStroke(fire),
                "Native Fire school should retain ordinary chalk geometry");
        h.assertTrue(!ArcaneChalkItem.supportsGeometricStroke(
                        new net.minecraft.resources.ResourceLocation(
                                "uninstalled_chalk_addon", "unavailable_school")),
                "An unknown addon school must not silently draw a Fire line");
        h.succeed();
    }


    @GameTest(template="ritual_arena")
    public static void addonRunestoneRejectsUnknownSchoolsAndKeepsSavedIdentity(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos at = h.absolutePos(new BlockPos(2, 2, 2));
        level.setBlock(at, GatewayRunestones.ADDON_RUNESTONE.get().defaultBlockState(), 3);
        h.assertTrue(level.getBlockEntity(at) instanceof AddonRunestoneBlockEntity,
                "Runestone missing its save-stable block entity");
        var stone = (AddonRunestoneBlockEntity) level.getBlockEntity(at);
        var removedAddon = new net.minecraft.resources.ResourceLocation(
                "removed_optional_addon", "past_school");
        h.assertTrue(!AddonRunestoneBlock.mayBind(removedAddon),
                "Absent optional school must not be newly attuned");
        h.assertTrue(!AddonRunestoneBlock.mayBind(
                com.blueeyespark.schoolequipment.school.SchoolFeatureRegistry.legacySchool(0)),
                "The fixed nine schools must keep their existing dedicated rune blocks");
        stone.bind(removedAddon);
        var saved = stone.saveWithoutMetadata();
        var copy = new AddonRunestoneBlockEntity(at,
                GatewayRunestones.ADDON_RUNESTONE.get().defaultBlockState());
        copy.load(saved);
        h.assertTrue(removedAddon.equals(copy.schoolId()),
                "Missing addon identity was silently replaced by Fire or deleted");
        h.succeed();
    }


    @GameTest(template="ritual_arena")
    public static void boundAddonRunestoneItemPreservesNamespacedSchool(GameTestHelper h) {
        var stack = new net.minecraft.world.item.ItemStack(
                GatewayRunestones.ADDON_RUNESTONE_ITEM.get());
        h.assertTrue(AddonRunestoneItem.boundSchool(stack) == null,
                "Newly crafted addon runestone must start unbound");
        var root = new net.minecraft.nbt.CompoundTag();
        var school = new net.minecraft.resources.ResourceLocation(
                "optional_school_provider", "wind");
        root.putString("SchoolId", school.toString());
        root.putInt("Schema", 1);
        stack.addTagElement("BlockEntityTag", root);
        h.assertTrue(school.equals(AddonRunestoneItem.boundSchool(stack)),
                "Bound runestone inventory item lost its namespaced school ID");
        h.succeed();
    }

}
