package com.blueeyespark.schoolequipment.item;

import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.UUID;

public final class SlotUpgradeIdentity {
   public static final String MODIFIER_NAME = "Arcane Horizons accessory slot upgrade";
   public static final String LEGACY_MODIFIER_NAME = "SEC accessory slot upgrade";
   private static final String ID_PREFIX = "school_equipment_complements:accessory_slot_upgrade/";

   private SlotUpgradeIdentity() {
   }

   public static UUID id(String slot, int ordinal) {
      String key = "school_equipment_complements:accessory_slot_upgrade/" + slot + "/" + Math.max(0, ordinal);
      return UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8));
   }

   public static UUID nextAvailableId(String slot, int startingOrdinal, Set<UUID> usedIds) {
      int ordinal = Math.max(0, startingOrdinal);

      UUID candidate;
      for(candidate = id(slot, ordinal); usedIds.contains(candidate); candidate = id(slot, ordinal)) {
         ++ordinal;
      }

      return candidate;
   }

   /** Never reuse a sold installation's identity: delayed sale packets must not
    * become valid again when the player buys and installs a replacement. */
   public static UUID newInstallationId(Set<UUID> usedIds) {
      UUID id;
      do { id = UUID.randomUUID(); } while (usedIds.contains(id));
      return id;
   }

   public static boolean isOwnedModifierName(String name) {
      return "Arcane Horizons accessory slot upgrade".equals(name) || "SEC accessory slot upgrade".equals(name);
   }
}
