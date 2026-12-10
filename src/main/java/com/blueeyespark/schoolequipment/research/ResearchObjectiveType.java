package com.blueeyespark.schoolequipment.research;

public enum ResearchObjectiveType {
    SURVEY,
    DEFEND,
    CAST,
    DISCOVER,
    CRAFT,
    COLLECT;

    static ResearchObjectiveType safeValue(String value) {
        try {
            return valueOf(value);
        } catch (RuntimeException ignored) {
            return SURVEY;
        }
    }
}
