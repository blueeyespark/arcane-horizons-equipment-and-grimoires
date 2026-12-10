package com.blueeyespark.schoolequipment.grimoire;

import java.util.Locale;

/** Exact balances for reports; truncated abbreviations only for narrow page headings. */
public final class InsightAmounts {
   public static String exact(long amount) { return String.format(Locale.ROOT, "%,d", amount); }
   public static String compact(int amount) {
      if (amount < 1_000_000) return exact(amount);
      long scale = amount >= 1_000_000_000 ? 1_000_000_000L : 1_000_000L;
      long hundredths = (long)amount * 100 / scale;
      return String.format(Locale.ROOT, "%d.%02d%s", hundredths / 100, hundredths % 100, scale == 1_000_000L ? "M" : "B");
   }
   private InsightAmounts() {}
}
