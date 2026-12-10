package com.blueeyespark.schoolequipment.bridge;

import com.blueeyespark.schoolequipment.compat.AdaptiveBalanceProfile;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import com.blueeyespark.schoolequipment.bridge.iron.NativeOrbCatalog;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.IForgeRegistry;

public final class IronSpellBridge {
   public static final IronSpellBridge INSTANCE = new IronSpellBridge();
   private final Map<ResourceLocation, SchoolDescriptor> schools = new ConcurrentHashMap();
   private final Map<ResourceLocation, Integer> spellsBySchool = new ConcurrentHashMap();
   private final Map<String, Integer> spellsByNamespace = new ConcurrentHashMap();
   private final Set<ResourceLocation> candidateBooks = ConcurrentHashMap.newKeySet();
   private final Set<ResourceLocation> orbTypes = ConcurrentHashMap.newKeySet();
   private final Map<ResourceLocation, String> rejectedSpells = new ConcurrentHashMap<>();
   private final Map<ResourceLocation, String> rejectedItems = new ConcurrentHashMap<>();
   private volatile com.blueeyespark.schoolequipment.bridge.iron.NativeSchoolDefinitions.Snapshot schoolDefinitions =
      com.blueeyespark.schoolequipment.bridge.iron.NativeSchoolDefinitions.Snapshot.empty();

   private IronSpellBridge() {
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   public synchronized void refresh(RegistryAccess registryAccess) {
      this.schools.clear();
      this.spellsBySchool.clear();
      this.spellsByNamespace.clear();
      this.candidateBooks.clear();
      this.orbTypes.clear();
      this.rejectedSpells.clear();
      this.rejectedItems.clear();
      BookSchoolHints.registerDefaults();
      this.schoolDefinitions = com.blueeyespark.schoolequipment.bridge.iron.NativeSchoolDefinitions.snapshot(registryAccess);
      IForgeRegistry<?> schoolRegistry = (IForgeRegistry<?>) SchoolRegistry.REGISTRY.get();
      schoolRegistry.getEntries().forEach((entry) -> this.registerSchool(entry.getKey().location()));
      IForgeRegistry<AbstractSpell> spellRegistry = (IForgeRegistry<AbstractSpell>) SpellRegistry.REGISTRY.get();
      spellRegistry.getEntries().forEach((entry) -> {
         ResourceLocation spellId = entry.getKey().location();
         try {
            AbstractSpell spell = entry.getValue();
            ResourceLocation schoolId = spell == null || spell.getSchoolType() == null ? null : spell.getSchoolType().getId();
            if (schoolId == null || !spell.isEnabled()) return;
            this.registerSchool(schoolId);
            this.spellsBySchool.merge(schoolId, 1, Integer::sum);
            this.spellsByNamespace.merge(spellId.getNamespace(), 1, Integer::sum);
         } catch (Throwable failure) {
            this.rejectedSpells.put(spellId, failureName(failure));
         }
      });
      BuiltInRegistries.ITEM.entrySet().forEach((entry) -> {
         ResourceLocation id = ((ResourceKey)entry.getKey()).location();
         String path = id.getPath();
         boolean namedLikeBook = path.contains("spellbook") || path.contains("spell_book") || path.contains("grimoire") || path.contains("codex") || path.contains("tome") || path.contains("manual");
         boolean spellContainer = false;

         try {
            spellContainer = ISpellContainer.isSpellContainer(new ItemStack((ItemLike)entry.getValue()));
         } catch (Throwable failure) {
            this.rejectedItems.put(id, failureName(failure));
         }

         if (!id.getNamespace().equals("minecraft") && (namedLikeBook || spellContainer)) {
            this.candidateBooks.add(id);
         }

      });
      this.orbTypes.addAll(NativeOrbCatalog.ids(registryAccess));
      if (NativeOrbCatalog.usesDatapackRegistry()) {
         AdaptiveBalanceProfile.refreshOrbProfile((net.minecraft.core.Registry)
            NativeOrbCatalog.modernRegistry(registryAccess).orElse(null));
      } else {
         AdaptiveBalanceProfile.refreshHistoricalOrbProfile(registryAccess);
      }
   }

   public void registerSchool(ResourceLocation id) {
      if (id != null) {
         this.schools.put(id, new SchoolDescriptor(id, id.getNamespace(), true));
      }

   }

   public Collection<SchoolDescriptor> schools() {
      return Collections.unmodifiableCollection(this.schools.values());
   }

   public Map<ResourceLocation, Integer> spellsBySchool() {
      return Collections.unmodifiableMap(this.spellsBySchool);
   }

   public Map<String, Integer> spellsByNamespace() {
      return Collections.unmodifiableMap(this.spellsByNamespace);
   }

   public Set<ResourceLocation> candidateBooks() {
      return Collections.unmodifiableSet(this.candidateBooks);
   }

   public Set<ResourceLocation> orbTypes() {
      return Collections.unmodifiableSet(this.orbTypes);
   }

   public Map<ResourceLocation, String> rejectedSpells() {
      return Collections.unmodifiableMap(this.rejectedSpells);
   }

   public Map<ResourceLocation, String> rejectedItems() {
      return Collections.unmodifiableMap(this.rejectedItems);
   }

   public boolean healthy() {
      return this.rejectedSpells.isEmpty() && this.rejectedItems.isEmpty() && this.schoolDefinitions.rejected().isEmpty();
   }

   public com.blueeyespark.schoolequipment.bridge.iron.NativeSchoolDefinitions.Snapshot schoolDefinitions() {
      return this.schoolDefinitions;
   }

   public int spellCount() {
      return this.spellsByNamespace.values().stream().mapToInt(Integer::intValue).sum();
   }

   public Optional<ResourceLocation> guessSchoolForBook(ResourceLocation book) {
      Optional<ResourceLocation> exact = BookSchoolHints.schoolFor(book);
      if (exact.isPresent()) {
         return exact;
      } else {
         String path = book.getPath();
         return this.schools.keySet().stream().sorted(Comparator.comparing(ResourceLocation::toString)).filter((school) -> path.contains(school.getPath())).findFirst();
      }
   }

   private static String failureName(Throwable failure) {
      String message = failure.getMessage();
      return failure.getClass().getSimpleName() + (message == null || message.isBlank() ? "" : ": " + message);
   }
}
