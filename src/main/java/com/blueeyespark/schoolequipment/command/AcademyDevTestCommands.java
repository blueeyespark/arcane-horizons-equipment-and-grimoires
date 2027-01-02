package com.blueeyespark.schoolequipment.command;

import com.blueeyespark.schoolequipment.gateway.GatewayDimensionTravel;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.RegisterCommandsEvent;

/** Dev-only commands. Entire class excluded from production artifacts. */
public final class AcademyDevTestCommands {
    private AcademyDevTestCommands() {}

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("arcane_horizons")
            .then(Commands.literal("test").requires(source -> source.hasPermission(2))
                .then(Commands.literal("ritual").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    var focus = player.blockPosition().below();
                    var state = player.serverLevel().getBlockState(focus);
                    if (!state.is(com.blueeyespark.schoolequipment.gateway.GatewayRunestones.MANA_FOCUS.get())) {
                        ctx.getSource().sendFailure(Component.literal(
                            "Stand directly on your real Mana Focus; its block must be beneath your feet."));
                        return 0;
                    }
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        com.blueeyespark.schoolequipment.gateway.GatewayManaRitual
                            .inspection(player.serverLevel(), focus)), false);
                    return 1;
                }))
                .then(Commands.literal("convergence")
                    .executes(ctx -> buildConvergence(ctx.getSource(), false))
                    .then(Commands.literal("original").executes(ctx -> buildConvergence(ctx.getSource(), false)))
                    .then(Commands.literal("redesigned").executes(ctx -> buildConvergence(ctx.getSource(), true)))
                    .then(Commands.literal("redesigned_unmarked").executes(ctx -> buildConvergence(ctx.getSource(), true, false))))
                .then(Commands.literal("runes")
                    .executes(ctx -> writeRuneAudit(ctx.getSource()))
                    .then(Commands.literal("audit").executes(ctx -> writeRuneAudit(ctx.getSource())))
                    .then(Commands.literal("gallery").executes(ctx -> buildAllRuneGallery(ctx.getSource()))))
                .then(Commands.literal("addon_runes")
                    .executes(ctx -> reportAddonRunes(ctx.getSource()))
                    .then(Commands.literal("gallery").executes(ctx -> buildAddonRuneGallery(ctx.getSource()))))
                .then(Commands.literal("schools").executes(ctx -> {
                    // Read actual loaded school IDs, not the 234-archive
                    // manifest's display names, which aren't registry proof.
                    var found = com.blueeyespark.schoolequipment.school.SchoolFeatureRegistry
                            .discovered();
                    long addons = found.stream()
                        .filter(s -> s.legacyChalkIndex().isEmpty()).count();
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "Live Iron school registry: " + found.size()
                        + " school IDs; " + addons + " addon schools. "
                        + "Addon runestones accept only installed IDs."), false);
                    for (var school : found) {
                        if (school.legacyChalkIndex().isPresent()) continue;
                        var profile = com.blueeyespark.schoolequipment.school.AddonRuneCatalog.bySchool(school.id());
                        ctx.getSource().sendSuccess(() -> Component.literal(
                            school.id() + " | native rune=" + profile.filter(
                                com.blueeyespark.schoolequipment.school.AddonRuneCatalog.Profile::loaded)
                                .map(p -> p.rune().toString()).orElse("unverified")
                            + " | runestone=" + school.runestone()
                            + " | chalk=" + school.chalk()), false);
                    }
                    return (int) addons;
                }))
                .then(Commands.literal("tools").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    var inventory = player.getInventory();
                    // No outside items, no other mods: issue one of each
                    // genuine chalk tier and our brush for visual comparison.
                    var samples = new net.minecraft.world.item.ItemStack[]{
                        new net.minecraft.world.item.ItemStack(
                            com.blueeyespark.schoolequipment.gateway.GatewayRunestones.ARCANE_CHALK.get()),
                        new net.minecraft.world.item.ItemStack(
                            com.blueeyespark.schoolequipment.gateway.GatewayRunestones.INFUSED_CHALK.get()),
                        new net.minecraft.world.item.ItemStack(
                            com.blueeyespark.schoolequipment.gateway.GatewayRunestones.ANCIENT_CHALK.get()),
                        new net.minecraft.world.item.ItemStack(
                            com.blueeyespark.schoolequipment.gateway.GatewayRunestones.ARCANE_BRUSH.get())
                    };
                    int added = 0;
                    for (var stack : samples)
                        if (inventory.add(stack)) added++;
                    final int given = added;
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "Gave " + given + "/4 authentic chalk/brush samples. "
                        + "Hold each in first/third person; right-click air to switch school "
                        + "and watch the colored nib update. Check inventory space if incomplete."), false);
                    return added;
                }))
                .then(Commands.literal("chalk").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    var level = player.serverLevel();
                    var origin = player.blockPosition().south(2);
                    // An intentionally tiny, non-invasive 9x4 ink palette.
                    // Every mark must have a rigid floor and empty target
                    // before any drawing happens.
                    for (int x = 0; x < 9; x++) for (int z = 0; z < 4; z++) {
                        var pos = origin.offset(x - 4, 0, z);
                        if (!level.hasChunkAt(pos) || !level.getWorldBorder().isWithinBounds(pos)
                                || !level.getBlockState(pos).isAir()
                                || !com.blueeyespark.schoolequipment.gateway.GatewayRunestones
                                    .CHALK_MARK.get().defaultBlockState().canSurvive(level, pos)) {
                            ctx.getSource().sendFailure(Component.literal(
                                "Chalk palette refused: use an open, level 9x4 plot with a solid floor."));
                            return 0;
                        }
                    }
                    for (int x = 0; x < 9; x++) for (int z = 0; z < 4; z++) {
                        var pos = origin.offset(x - 4, 0, z);
                        var stroke = switch (z) {
                            case 0 -> com.blueeyespark.schoolequipment.gateway.ChalkStroke.GLYPH;
                            case 1 -> com.blueeyespark.schoolequipment.gateway.ChalkStroke.LINE;
                            case 2 -> com.blueeyespark.schoolequipment.gateway.ChalkStroke.ARC;
                            default -> com.blueeyespark.schoolequipment.gateway.ChalkStroke.CIRCLE;
                        };
                        var mark = com.blueeyespark.schoolequipment.gateway.GatewayRunestones
                            .CHALK_MARK.get().defaultBlockState()
                            .setValue(com.blueeyespark.schoolequipment.gateway.ChalkMarkBlock.SCHOOL, x)
                            .setValue(com.blueeyespark.schoolequipment.gateway.ChalkMarkBlock.STROKE, stroke)
                            .setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING,
                                net.minecraft.core.Direction.NORTH);
                        level.setBlock(pos, mark, 3);
                    }
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "Chalk palette generated: nine schools across, glyph/line/arc/circle in four rows. "
                        + "Compare rune art and school-tinted strokes; no mana or ingredients spent."), false);
                    return 1;
                }))
                .then(Commands.literal("chapel").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    if (!player.serverLevel().dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM)) {
                        ctx.getSource().sendFailure(Component.literal(
                            "Chapel preview must run inside the Forgotten Realm in a disposable world."));
                        return 0;
                    }
                    var origin = player.blockPosition();
                    if (!com.blueeyespark.schoolequipment.gateway.ForgottenChapelFeature
                            .build(player.serverLevel(), origin, false)) {
                        ctx.getSource().sendFailure(Component.literal(
                            "No flat, clear 13x13 chapel plot here. Find solid, dry ground with ten clear blocks above."));
                        return 0;
                    }
                    // Report which optional pieces actually passed terrain safety.
                    boolean crypt = player.serverLevel().getBlockState(origin.offset(4, 0, -2))
                        .is(net.minecraft.world.level.block.Blocks.SPRUCE_TRAPDOOR);
                    boolean galleries = player.serverLevel().getBlockState(origin.offset(12, 0, 0))
                        .is(net.minecraft.world.level.block.Blocks.STONE_BRICKS)
                        || player.serverLevel().getBlockState(origin.offset(12, 0, 0))
                        .is(net.minecraft.world.level.block.Blocks.CHISELED_DEEPSLATE);
                    boolean outbuildings = player.serverLevel()
                        .getBlockState(origin.offset(8, 0, 11))
                        .is(net.minecraft.world.level.block.Blocks.SMITHING_TABLE);
                    boolean deeperArchive = player.serverLevel()
                        .getBlockState(origin.offset(-2, -5, -3))
                        .is(net.minecraft.world.level.block.Blocks.CHEST);
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "Chapel preview placed. Library galleries=" + galleries
                        + ", underground scriptorium=" + crypt
                        + ", detached scholar houses=" + outbuildings
                        + ", lower guarded archive=" + deeperArchive
                        + ". Read the cache manuscript and repair the eastern chalk line."), false);
                    return 1;
                }))
                .then(Commands.literal("gateway").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    if (!com.blueeyespark.schoolequipment.gateway.GatewayTestArena.build(player))
                        return 0;
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "Ritual test arena ready. Cast an actual Iron spell while standing on its Mana Focus."), false);
                    return 1;
                }))
                .then(Commands.literal("enter").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    if (!GatewayDimensionTravel.testingEnterAcademy(player)) {
                        ctx.getSource().sendFailure(Component.literal(
                            "Test entry blocked: already in the Realm, missing Realm/Academy, unsafe arrival, or an existing return ticket. Use a disposable world and check the server log."));
                        return 0;
                    }
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "Testing: arrived at the real saved Academy. Use /arcane_horizons test leave to return."), false);
                    return 1;
                }))
                .then(Commands.literal("leave").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    if (!player.serverLevel().dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM)) {
                        ctx.getSource().sendFailure(Component.literal("Test leave only works in the Forgotten Realm."));
                        return 0;
                    }
                    GatewayDimensionTravel.requestReturnHome(player);
                    return 1;
                }))
                .then(Commands.literal("academy").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    if (!GatewayDimensionTravel.recallToAcademy(player)) {
                        ctx.getSource().sendFailure(Component.literal(
                            "The saved Academy is not available or there is no safe landing."));
                        return 0;
                    }
                    ctx.getSource().sendSuccess(() -> Component.literal("Returned to the saved Academy."), false);
                    return 1;
                }))
                .then(Commands.literal("status").executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrException();
                    boolean inRealm = player.serverLevel().dimension().equals(GatewayDimensionTravel.FORGOTTEN_REALM);
                    var realm = player.server.getLevel(GatewayDimensionTravel.FORGOTTEN_REALM);
                    var origin = realm == null ? null :
                        com.blueeyespark.schoolequipment.gateway.GatewayArrival.existingAcademyOrigin(realm);
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "Arcane Horizons test: dimension=" + player.serverLevel().dimension().location()
                        + "; biome=" + player.serverLevel().getBiome(player.blockPosition())
                            .unwrapKey().map(key -> key.location().toString()).orElse("unknown")
                        + "; Academy=" + (origin == null ? "not initialized" : origin.toShortString())
                        + "; inside Realm=" + inRealm), false);
                    return 1;
                }))
                .then(Commands.literal("help").executes(ctx -> {
                    ctx.getSource().sendSuccess(() -> Component.literal(
                        "Testing commands: /arcane_horizons test tools | chalk | chapel | gateway | ritual | convergence original | convergence redesigned | convergence redesigned_unmarked | addon_runes | addon_runes gallery | enter | leave | academy | status. "
                        + "These are operator-only and do not simulate the nine-school ritual."), false);
                    return 1;
                }))));
    }
    /** Uses the real ritual coordinates and recipe. Operator-only; no replacement
     * of existing blocks or block entities, no changes to provider mods. */
    /** Runtime census of the actual loaded registry, even for owner-local mods.
     * Writes only item/school/mod identifiers and visual eligibility, locally.
     */
    /** Examine the actual loaded recipe manager, including local-only mods and
     * custom datapacks. Evidence is diagnostic only; a recipe ingredient is
     * not automatically an Iron's Spells rune (e.g. Botania crossover orbs). */
    private static java.util.Map<net.minecraft.resources.ResourceLocation,com.google.gson.JsonObject> runeRecipeEvidence(
            net.minecraft.commands.CommandSourceStack source,com.google.gson.JsonObject report) {
        var result=new java.util.HashMap<net.minecraft.resources.ResourceLocation,com.google.gson.JsonObject>();
        var blank=new net.minecraft.resources.ResourceLocation("irons_spellbooks","blank_rune");
        var orb=new net.minecraft.resources.ResourceLocation("irons_spellbooks","upgrade_orb");
        int inspected=0,unsupported=0;
        for(var recipe:source.getServer().getRecipeManager().getRecipes()) {
            try {
                var output=recipe.getResultItem(source.getServer().registryAccess());
                if(output.isEmpty()) {unsupported++;continue;}
                var outputId=net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(output.getItem());
                if(outputId==null)continue;
                var inputs=new java.util.HashSet<net.minecraft.resources.ResourceLocation>();
                for(var ingredient:recipe.getIngredients())
                    for(var option:ingredient.getItems()){
                        var id=net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(option.getItem());
                        if(id!=null&&!option.isEmpty())inputs.add(id);
                    }
                inspected++;
                if(inputs.contains(blank)) addRuneRecipeEvidence(result,outputId,"blank_runestone_recipes",recipe.getId(),outputId);
                if(output.getItem() instanceof io.redspace.ironsspellbooks.item.UpgradeOrbItem && !orb.equals(outputId)) {
                    for(var input:inputs) {
                        if(!input.equals(orb)&&!input.equals(blank))
                            addRuneRecipeEvidence(result,input,"upgrade_orb_recipes",recipe.getId(),outputId);
                    }
                }
                if(com.blueeyespark.schoolequipment.school.RuneVisualCatalog.isRune(output)){
                    for(var input:inputs){
                        if(input.equals(outputId)||input.equals(blank))continue;
                        var item=net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(input);
                        if(item!=null && com.blueeyespark.schoolequipment.school.RuneVisualCatalog.isRune(new net.minecraft.world.item.ItemStack(item)))
                            addRuneRecipeEvidence(result,outputId,"rune_derivation_recipes",recipe.getId(),input);
                    }
                }
            }catch(RuntimeException unsupportedRecipe){unsupported++;}
        }
        report.addProperty("recipes_inspected",inspected);
        report.addProperty("recipes_with_unknown_or_dynamic_output",unsupported);
        return result;
    }

    private static void addRuneRecipeEvidence(
            java.util.Map<net.minecraft.resources.ResourceLocation,com.google.gson.JsonObject> evidence,
            net.minecraft.resources.ResourceLocation item,String kind,net.minecraft.resources.ResourceLocation recipe,
            net.minecraft.resources.ResourceLocation relatedItem) {
        var row=evidence.computeIfAbsent(item,ignored->new com.google.gson.JsonObject());
        if(!row.has(kind))row.add(kind,new com.google.gson.JsonArray());
        var entry=new com.google.gson.JsonObject();
        entry.addProperty("recipe",recipe.toString());
        entry.addProperty("related_item",relatedItem.toString());
        row.getAsJsonArray(kind).add(entry);
    }

    private static int writeRuneAudit(net.minecraft.commands.CommandSourceStack source) {
        var root=new com.google.gson.JsonObject();
        var mods=new com.google.gson.JsonArray();
        for(var info:net.minecraftforge.fml.ModList.get().getMods()) {
            var row=new com.google.gson.JsonObject();
            row.addProperty("id",info.getModId());
            row.addProperty("version",info.getVersion().toString());
            mods.add(row);
        }
        root.add("mods",mods);
        var schools=new com.google.gson.JsonArray();
        for(var school:com.blueeyespark.schoolequipment.school.SchoolFeatureRegistry.discovered()) {
            var row=new com.google.gson.JsonObject();
            row.addProperty("school",school.id().toString());
            row.addProperty("runestone",school.runestone().name());
            row.addProperty("chalk",school.chalk().name());
            var profile=com.blueeyespark.schoolequipment.school.AddonRuneCatalog.bySchool(school.id());
            profile.ifPresent(p -> {row.addProperty("native_rune",p.rune().toString());row.addProperty("active",p.loaded());});
            schools.add(row);
        }
        root.add("schools",schools);
        var evidence=runeRecipeEvidence(source,root);
        var items=new com.google.gson.JsonArray();
        int visualCount=0;
        for(var id:net.minecraftforge.registries.ForgeRegistries.ITEMS.getKeys().stream()
                .sorted(java.util.Comparator.comparing(net.minecraft.resources.ResourceLocation::toString)).toList()) {
            var stack=new net.minecraft.world.item.ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(id));
            boolean supported=com.blueeyespark.schoolequipment.school.RuneVisualCatalog.isRune(stack);
            if(!supported && !id.getPath().contains("rune") && !evidence.containsKey(id))continue;
            if(supported)visualCount++;
            var row=new com.google.gson.JsonObject();
            row.addProperty("item",id.toString());
            row.addProperty("visual_supported",supported);
            var recipes=evidence.get(id);
            row.add("recipe_evidence",recipes==null?new com.google.gson.JsonObject():recipes);
            row.addProperty("iron_inscribed_tag",stack.is(net.minecraft.tags.TagKey.create(net.minecraftforge.registries.ForgeRegistries.ITEMS.getRegistryKey(),new net.minecraft.resources.ResourceLocation("irons_spellbooks","inscribed_rune"))));
            row.addProperty("face",supported?com.blueeyespark.schoolequipment.gateway.AddonRunestoneBlock.RuneFace.fromRune(stack).getSerializedName():"unverified");
            com.blueeyespark.schoolequipment.school.AddonRuneCatalog.byRune(id)
                .ifPresent(p -> row.addProperty("verified_school",p.school().toString()));
            items.add(row);
        }
        root.add("rune_candidates",items);
        root.addProperty("visual_count",visualCount);
        root.addProperty("evidence_note","Recipe matches are evidence, not automatic rune eligibility. Dynamic or custom serializers may not expose ingredients. Cross-mod orb ingredients are reported separately by their existing visual_supported flag.");
        var path=source.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
            .resolve("arcane-horizons-rune-audit.json");
        try {
            java.nio.file.Files.writeString(path,new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(root));
        } catch(java.io.IOException e) {
            source.sendFailure(Component.literal("Unable to save rune census: "+e.getMessage()));return 0;
        }
        final int count=visualCount;
        source.sendSuccess(()->Component.literal("Rune audit: "+count+" visual-supported items, "+schools.size()
            +" registered schools. Saved arcane-horizons-rune-audit.json in the current world folder."),false);
        return visualCount;
    }

    private static int buildAllRuneGallery(net.minecraft.commands.CommandSourceStack source)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var player=source.getPlayerOrException();
        var level=player.serverLevel();
        var stacks=com.blueeyespark.schoolequipment.school.RuneVisualCatalog.loadedRunes();
        if(stacks.isEmpty()){source.sendFailure(Component.literal("No supported rune items registered."));return 0;}
        var pedestal=net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(new net.minecraft.resources.ResourceLocation("irons_spellbooks","pedestal"));
        if(pedestal==null||pedestal==net.minecraft.world.level.block.Blocks.AIR)return 0;
        var stone=com.blueeyespark.schoolequipment.gateway.GatewayRunestones.ADDON_RUNESTONE.get();
        var origin=player.blockPosition().south(4);
        var bases=new java.util.ArrayList<net.minecraft.core.BlockPos>();
        for(int i=0;i<stacks.size();i++) {
            var pos=origin.offset((i%8)*3-10,0,(i/8)*3);
            if(!net.minecraft.world.level.block.Block.canSupportRigidBlock(level,pos.below())) {
                source.sendFailure(Component.literal("All-rune gallery requires flat solid ground at "+pos.toShortString()));return 0;
            }
            for(var target:java.util.List.of(pos,pos.above())) {
                if(target.getY()<level.getMinBuildHeight()||target.getY()>=level.getMaxBuildHeight()
                    ||!level.hasChunkAt(target)||!level.getWorldBorder().isWithinBounds(target)
                    ||!player.mayInteract(level,target)||!level.getBlockState(target).isAir()||level.getBlockEntity(target)!=null) {
                    source.sendFailure(Component.literal("Gallery blocked/protected at "+target.toShortString()));return 0;
                }
            }
            bases.add(pos);
        }
        for(int i=0;i<bases.size();i++) {
            var pos=bases.get(i);
            level.setBlockAndUpdate(pos,stone.defaultBlockState());
            level.setBlockAndUpdate(pos.above(),pedestal.defaultBlockState());
            if(level.getBlockEntity(pos.above()) instanceof io.redspace.ironsspellbooks.block.pedestal.PedestalTile tile)
                tile.setHeldItem(stacks.get(i).copy());
        }
        source.sendSuccess(()->Component.literal("Generated "+stacks.size()+" real rune display stations. "
            +"Tagged utility runes are visual only. Remove or swap the offering to check its face."),false);
        return stacks.size();
    }

    private static int reportAddonRunes(net.minecraft.commands.CommandSourceStack source) {
        var catalog = com.blueeyespark.schoolequipment.school.AddonRuneCatalog.profiles();
        int active=0;
        for(var profile:catalog) {
            boolean installed=profile.loaded();
            if(installed)active++;
            source.sendSuccess(()->Component.literal(profile.school()+" -> "+profile.rune()
                +(installed?" [active]":" [optional provider or item absent]")),false);
        }
        final int count=active;
        source.sendSuccess(()->Component.literal("Verified addon rune profiles: "+count+"/"+catalog.size()
            +" active. Other registered schools keep generic focus support; see /arcane_horizons test schools."),false);
        return active;
    }

    private static int buildAddonRuneGallery(net.minecraft.commands.CommandSourceStack source)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var player=source.getPlayerOrException();
        var level=player.serverLevel();
        var profiles=com.blueeyespark.schoolequipment.school.AddonRuneCatalog.loaded();
        if(profiles.isEmpty()) {source.sendFailure(Component.literal("No verified addon school/rune pairs are loaded."));return 0;}
        var pedestal=net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(
            new net.minecraft.resources.ResourceLocation("irons_spellbooks","pedestal"));
        if(pedestal==null||pedestal==net.minecraft.world.level.block.Blocks.AIR) {
            source.sendFailure(Component.literal("Iron's Spells pedestal is absent."));return 0;
        }
        var stone=com.blueeyespark.schoolequipment.gateway.GatewayRunestones.ADDON_RUNESTONE.get();
        var chalk=com.blueeyespark.schoolequipment.gateway.GatewayRunestones.SCHOOL_CHALK_INSCRIPTION.get();
        var origin=player.blockPosition().south(4);
        var plan=new java.util.LinkedHashMap<net.minecraft.core.BlockPos,net.minecraft.world.level.block.state.BlockState>();
        var offerings=new java.util.LinkedHashMap<net.minecraft.core.BlockPos,net.minecraft.world.item.ItemStack>();
        var inscriptions=new java.util.LinkedHashMap<net.minecraft.core.BlockPos,net.minecraft.resources.ResourceLocation>();
        for(int i=0;i<profiles.size();i++) {
            var profile=profiles.get(i);
            var base=origin.offset((i%5)*3-6,0,(i/5)*4);
            var mark=base.north();
            if(!net.minecraft.world.level.block.Block.canSupportRigidBlock(level,base.below())
                ||!chalk.defaultBlockState().canSurvive(level,mark)) {
                source.sendFailure(Component.literal("Gallery requires solid flat ground at "+base.toShortString()));return 0;
            }
            plan.put(base,stone.defaultBlockState());
            plan.put(base.above(),pedestal.defaultBlockState());
            plan.put(mark,chalk.defaultBlockState());
            offerings.put(base.above(),profile.stack());
            inscriptions.put(mark,profile.school());
        }
        for(var pos:plan.keySet()) {
            if(pos.getY()<level.getMinBuildHeight()||pos.getY()>=level.getMaxBuildHeight()
                ||!level.hasChunkAt(pos)||!level.getWorldBorder().isWithinBounds(pos)||!player.mayInteract(level,pos)
                ||!level.getBlockState(pos).isAir()||level.getBlockEntity(pos)!=null) {
                source.sendFailure(Component.literal("Gallery blocked or protected at "+pos.toShortString()+". Use a clear flat plot."));return 0;
            }
        }
        for(var entry:plan.entrySet())level.setBlockAndUpdate(entry.getKey(),entry.getValue());
        for(var entry:offerings.entrySet())
            if(level.getBlockEntity(entry.getKey()) instanceof io.redspace.ironsspellbooks.block.pedestal.PedestalTile tile)
                tile.setHeldItem(entry.getValue());
        for(var entry:inscriptions.entrySet())
            if(level.getBlockEntity(entry.getKey()) instanceof com.blueeyespark.schoolequipment.gateway.SchoolChalkInscriptionBlockEntity mark)
                mark.setSchoolId(entry.getValue());
        source.sendSuccess(()->Component.literal("Generated "+profiles.size()
            +" addon rune stations. Compare the real item, charged stone and flat stencil. Remove/reinsert runes to test."
            +" Existing convergence layout and recipe are unchanged."),false);
        return profiles.size();
    }

    private static int buildConvergence(net.minecraft.commands.CommandSourceStack source, boolean raised)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        return buildConvergence(source, raised, raised);
    }
    private static int buildConvergence(net.minecraft.commands.CommandSourceStack source, boolean raised, boolean chalk)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var player=source.getPlayerOrException();
        var level=player.serverLevel();
        var base=player.blockPosition().south(10);
        var center=raised?base.above():base;
        var inner=com.blueeyespark.schoolequipment.recipe.GrimoireConvergenceRitual.layoutPositions(center,0,true,raised);
        var outer=com.blueeyespark.schoolequipment.recipe.GrimoireConvergenceRitual.layoutAddonPositions(center,0,raised);
        var blocks=net.minecraftforge.registries.ForgeRegistries.BLOCKS;
        var items=net.minecraftforge.registries.ForgeRegistries.ITEMS;
        var pedestal=blocks.getValue(new net.minecraft.resources.ResourceLocation("irons_spellbooks","pedestal"));
        var shelf=blocks.getValue(new net.minecraft.resources.ResourceLocation("irons_spellbooks","wisewood_bookshelf"));
        if(pedestal==null||shelf==null||pedestal==net.minecraft.world.level.block.Blocks.AIR||shelf==net.minecraft.world.level.block.Blocks.AIR) {
            source.sendFailure(Component.literal("Iron's Spells pedestal or Wisewood Bookshelf is unavailable."));return 0;
        }
        var plan=new java.util.LinkedHashMap<net.minecraft.core.BlockPos,net.minecraft.world.level.block.state.BlockState>();
        var offerings=new java.util.LinkedHashMap<net.minecraft.core.BlockPos,net.minecraft.world.item.ItemStack>();
        var recipes=level.getRecipeManager().getAllRecipesFor(com.blueeyespark.schoolequipment.registry.ModRecipes.MASTER_GRIMOIRE_RITUAL.get());
        if(recipes.isEmpty()) {source.sendFailure(Component.literal("Convergence recipe is missing."));return 0;}
        var ingredients=recipes.stream().sorted(java.util.Comparator.comparing(r->r.getId().toString())).findFirst().orElseThrow().getIngredients();
        if(ingredients.size()!=9) {source.sendFailure(Component.literal("Unexpected ritual recipe layout."));return 0;}
        for(int slot=0;slot<9;slot++) {
            var candidates=ingredients.get(slot).getItems();
            if(candidates.length==0) {source.sendFailure(Component.literal("No qualifying test ingredient at slot "+slot));return 0;}
            var stack=candidates[0].copy();stack.setCount(1);
            offerings.put(inner.get(slot),stack);
        }
        var runes=raised?com.blueeyespark.schoolequipment.recipe.GrimoireConvergenceRitual.designedCoreRunes()
            :com.blueeyespark.schoolequipment.recipe.GrimoireConvergenceRitual.CORE_RUNES;
        for(int slot=9;slot<inner.size();slot++) {
            var pos=inner.get(slot);var id=runes.get(slot-9);var item=items.getValue(id);
            if(item==null||item==net.minecraft.world.item.Items.AIR) {
                source.sendFailure(Component.literal("Missing core rune: "+id));return 0;
            }
            var support=shelf;
            if(raised) {
                var name=id.getPath().replace("_rune","_runestone");
                var stone=blocks.getValue(new net.minecraft.resources.ResourceLocation(
                    com.blueeyespark.schoolequipment.gateway.GatewayRunestones.MODID,name));
                support=stone instanceof com.blueeyespark.schoolequipment.gateway.GatewayRunestones.Stone
                    ?stone:com.blueeyespark.schoolequipment.gateway.GatewayRunestones.ADDON_RUNESTONE.get();
            }
            plan.put(pos.below(),support.defaultBlockState());
            offerings.put(pos,new net.minecraft.world.item.ItemStack(item));
        }
        if(raised)plan.put(base,com.blueeyespark.schoolequipment.gateway.GatewayRunestones.MANA_FOCUS.get().defaultBlockState());
        for(int slot=1;slot<outer.size();slot++) {
            var pos=outer.get(slot);
            boolean front=raised&&slot==com.blueeyespark.schoolequipment.recipe.GrimoireConvergenceRitual.FRONT_ELDRITCH_SLOT;
            if(!front)plan.put(pos.below(2),shelf.defaultBlockState());
            var upper=raised?com.blueeyespark.schoolequipment.gateway.GatewayRunestones.ADDON_RUNESTONE.get():shelf;
            if(front) {
                upper=blocks.getValue(new net.minecraft.resources.ResourceLocation(
                    com.blueeyespark.schoolequipment.gateway.GatewayRunestones.MODID,"eldritch_runestone"));
                if(!(upper instanceof com.blueeyespark.schoolequipment.gateway.GatewayRunestones.Stone)) {
                    source.sendFailure(Component.literal("Eldritch runestone unavailable."));return 0;
                }
                offerings.put(pos,new net.minecraft.world.item.ItemStack(com.blueeyespark.schoolequipment.gateway.GatewayRunestones.ELDRITCH_RUNE.get()));
            }
            plan.put(pos.below(),upper.defaultBlockState());
        }
        for(var pos:inner)plan.put(pos,pedestal.defaultBlockState());
        for(int slot=1;slot<outer.size();slot++)plan.put(outer.get(slot),pedestal.defaultBlockState());
        if(raised&&chalk)for(var mark:com.blueeyespark.schoolequipment.gateway.ConvergenceChalkLayout.marks(base,0)) {
            if(plan.containsKey(mark.pos())||!level.hasChunkAt(mark.pos())||!mark.state().canSurvive(level,mark.pos())) {
                source.sendFailure(Component.literal("Chalk circuit requires clear, solid flooring at "+mark.pos().toShortString()
                        +". Use redesigned_unmarked for a scaffold without the circuit."));return 0;
            }
            plan.put(mark.pos(),mark.state());
        }
        for(var pos:plan.keySet()) {
            if(pos.getY()<level.getMinBuildHeight()||pos.getY()>=level.getMaxBuildHeight()
                ||!level.hasChunkAt(pos)||!level.getWorldBorder().isWithinBounds(pos)
                ||!player.mayInteract(level,pos)||!level.getBlockState(pos).isAir()
                ||level.getBlockEntity(pos)!=null) {
                source.sendFailure(Component.literal("Convergence test area blocked or protected at "+pos.toShortString()
                    +". Stand on a clear flat area; layout center is ten blocks south."));return 0;
            }
        }
        // The plan is fully checked before any placement; supports precede pedestals.
        for(var entry:plan.entrySet())level.setBlockAndUpdate(entry.getKey(),entry.getValue());
        for(var entry:offerings.entrySet())
            if(level.getBlockEntity(entry.getKey()) instanceof io.redspace.ironsspellbooks.block.pedestal.PedestalTile tile)
                tile.setHeldItem(entry.getValue());
        source.sendSuccess(()->Component.literal((raised?"Redesigned":"Original")
            +" convergence: "+(raised?"41 pedestals (9 + 11 + 20 + 1 Eldritch seal)":"40 pedestals (9 + 11 + 20)")+", center at "+center.toShortString()
            +". Four valid test books and the original core recipe are provided. "
            +(raised?"Sneak-right-click the Mana Focus four times with a staff (150 mana each). "
                +(chalk?"The optional nine-school chalk circuit is drawn; its Eldritch mark aligns with the front pedestal.":"Sneak-right-click the focus with chalk to guide drawing.")
                :"Sneak-right-click the center pedestal with a staff.")),false);
        return 1;
    }

}
