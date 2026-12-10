package com.blueeyespark.schoolequipment.research;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;

/** Selects one compatible site before applying any evidence. Input is the service's active site view. */
public final class FieldResearchMatching {
   private FieldResearchMatching() {}

   public static Optional<ResearchSite> nearest(List<ResearchSite> active, BlockPos position,
         ResearchObjectiveType objective, Function<ResearchSite, FieldResearchDefinition> definitions,
         Predicate<FieldResearchDefinition> compatible) {
      return active.stream().filter(ResearchSite::active).filter(site -> site.objective() == objective)
         .filter(site -> {
            FieldResearchDefinition definition = definitions.apply(site);
            return definition != null && definition.objective() == objective
               && site.position().distSqr(position) <= definition.radius() * definition.radius()
               && compatible.test(definition);
         })
         .min(Comparator.<ResearchSite>comparingDouble(site -> site.position().distSqr(position))
            .thenComparing(ResearchSite::id));
   }

   public static boolean matchesItem(FieldResearchDefinition definition, ItemStack stack) {
      return !stack.isEmpty() && definition.matchesItem(BuiltInRegistries.ITEM.getKey(stack.getItem()))
         && (definition.targetItemTag() == null || stack.is(TagKey.create(Registries.ITEM, definition.targetItemTag())));
   }
}
