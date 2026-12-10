package com.blueeyespark.schoolequipment.compat;

import com.mojang.logging.LogUtils;
import com.blueeyespark.schoolequipment.bridge.iron.NativeSchoolDefinitions;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;

public final class AddonCompatibility {
   private static final Logger LOGGER = LogUtils.getLogger();

   private AddonCompatibility() {
   }

   public static void check() {
      var schools = NativeSchoolDefinitions.snapshot(null);
      LOGGER.info("Arcane Horizons: observed {} native school definitions from installed registries", schools.definitions().size());
      for (var school : schools.definitions()) if (!school.unresolved().isEmpty())
         LOGGER.warn("Arcane Horizons: school {} has unresolved native metadata: {}", school.registeredId(), school.unresolved());
      if (!schools.rejected().isEmpty()) LOGGER.warn("Arcane Horizons: unreadable native school definitions: {}", schools.rejected());

      for (var finding : AddonNativeApiDiagnostics.inspectInstalled())
         LOGGER.warn("Arcane Horizons: addon {} {} requires native API review: {}. Registered content is retained; this is not gameplay certification.",
            finding.mod(), finding.version(), finding.detail());

      if (ModList.get().isLoaded("traveloptics") && ModList.get().isLoaded("cataclysm")) {
         LOGGER.info("Arcane Horizons: Travel Optics/Cataclysm compatibility detected; using installed mods and dedicated compatibility patches without class spoofing");
      }

   }

}
