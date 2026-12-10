package com.blueeyespark.schoolequipment.research;

public enum ResearchSiteStatus {
    ACTIVE,
    COMPLETED,
    CANCELLED,
    EXPIRED;

    static ResearchSiteStatus safeValue(String value) {
        try {
            return valueOf(value);
        } catch (RuntimeException ignored) {
            return ACTIVE;
        }
    }
}
