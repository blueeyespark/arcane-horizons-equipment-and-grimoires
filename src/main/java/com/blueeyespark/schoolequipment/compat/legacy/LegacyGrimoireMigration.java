package com.blueeyespark.schoolequipment.compat.legacy;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

public final class LegacyGrimoireMigration {
   private LegacyGrimoireMigration() {
   }

   public static LegacyGrimoireMigration.Result migrate(CompoundTag itemTag) {
      String key = "SEC_MasterGrimoire";
      if (!itemTag.contains(key)) {
         return new LegacyGrimoireMigration.Result(LegacyGrimoireMigration.Status.ABSENT, 0, 0, "absent");
      } else if (!itemTag.contains(key, 10)) {
         return new LegacyGrimoireMigration.Result(LegacyGrimoireMigration.Status.REJECTED, 0, 0, "legacy_root_is_not_a_compound");
      } else {
         CompoundTag original = itemTag.getCompound(key);
         int from = original.contains("Format", 3) ? original.getInt("Format") : 0;
         if (from > 3) {
            return new LegacyGrimoireMigration.Result(LegacyGrimoireMigration.Status.REJECTED, from, from, "newer_unknown_format");
         } else {
            LegacyGrimoireMigration.Counts before = count(original);
            if (before == null) {
               return new LegacyGrimoireMigration.Result(LegacyGrimoireMigration.Status.REJECTED, from, from, "invalid_legacy_shape");
            } else {
               CompoundTag working = original.copy();
               if (!working.contains("Pages")) {
                  working.put("Pages", new CompoundTag());
               }

               if (!working.contains("Pages", 10)) {
                  return new LegacyGrimoireMigration.Result(LegacyGrimoireMigration.Status.REJECTED, from, from, "pages_is_not_a_compound");
               } else {
                  CompoundTag pages = working.getCompound("Pages");

                  for(String pageId : pages.getAllKeys()) {
                     if (!pages.contains(pageId, 10)) {
                        return new LegacyGrimoireMigration.Result(LegacyGrimoireMigration.Status.REJECTED, from, from, "page_is_not_a_compound:" + pageId);
                     }

                     CompoundTag page = pages.getCompound(pageId);
                     if (!page.contains("Sources")) {
                        page.put("Sources", new ListTag());
                     }

                     if (!page.contains("LearnedSpells")) {
                        page.put("LearnedSpells", new CompoundTag());
                     }

                     if (!page.contains("Sources", 9) || !page.contains("LearnedSpells", 10)) {
                        return new LegacyGrimoireMigration.Result(LegacyGrimoireMigration.Status.REJECTED, from, from, "invalid_page_shape:" + pageId);
                     }
                  }

                  working.putInt("Format", 3);
                  LegacyGrimoireMigration.Counts after = count(working);
                  if (after != null && after.pages >= before.pages && after.sources >= before.sources && after.learnedSpells >= before.learnedSpells) {
                     if (working.equals(original)) {
                        return new LegacyGrimoireMigration.Result(LegacyGrimoireMigration.Status.CURRENT, from, from, "already_current");
                     } else {
                        itemTag.put(key, working);
                        return new LegacyGrimoireMigration.Result(LegacyGrimoireMigration.Status.MIGRATED, from, 3, "ok");
                     }
                  } else {
                     return new LegacyGrimoireMigration.Result(LegacyGrimoireMigration.Status.REJECTED, from, from, "preservation_validation_failed");
                  }
               }
            }
         }
      }
   }

   private static LegacyGrimoireMigration.Counts count(CompoundTag root) {
      if (root.contains("Pages") && !root.contains("Pages", 10)) {
         return null;
      } else {
         CompoundTag pages = root.getCompound("Pages");
         int sources = 0;
         int spells = 0;

         for(String pageId : pages.getAllKeys()) {
            if (!pages.contains(pageId, 10)) {
               return null;
            }

            CompoundTag page = pages.getCompound(pageId);
            if (page.contains("Sources") && !page.contains("Sources", 9)) {
               return null;
            }

            if (page.contains("LearnedSpells") && !page.contains("LearnedSpells", 10)) {
               return null;
            }

            sources += page.getList("Sources", 10).size();
            spells += page.getCompound("LearnedSpells").size();
         }

         return new LegacyGrimoireMigration.Counts(pages.size(), sources, spells);
      }
   }

   private static record Counts(int pages, int sources, int learnedSpells) {
   }

   public static record Result(LegacyGrimoireMigration.Status status, int fromVersion, int toVersion, String reason) {
      public boolean usable() {
         return this.status != LegacyGrimoireMigration.Status.REJECTED;
      }
   }

   public static enum Status {
      ABSENT,
      CURRENT,
      MIGRATED,
      REJECTED;
   }
}
