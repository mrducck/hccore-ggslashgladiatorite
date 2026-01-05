package com.mewb.enums;

public enum DimensionType {
    OVERWORLD(1),
    NETHER(2),
    END(3);

    private final int requiredWeek;

    DimensionType(int requiredWeek) {
        this.requiredWeek = requiredWeek;
    }

    public int getRequiredWeek() {
        return requiredWeek;
    }

    public static DimensionType fromEnvironment(org.bukkit.World.Environment environment) {
        return switch (environment) {
            case NORMAL -> OVERWORLD;
            case NETHER -> NETHER;
            case THE_END -> END;
            default -> OVERWORLD;
        };
    }
}