package com.mewb.enums;

public enum DeathbanType {
    NORMAL(0),
    COMBAT_LOG(7 * 24);

    private final int additionalHours;

    DeathbanType(int additionalHours) {
        this.additionalHours = additionalHours;
    }

    public int getAdditionalHours() {
        return additionalHours;
    }
}