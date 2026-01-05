
package com.mewb.enums;

public enum PlayerState {
    ALIVE("&a&lALIVE", "✔"),
    SPECTATING("&e&lSPECTATING", "👁"),
    DEATHBANNED("&c&lDEATHBANNED", "✖");

    private final String display;
    private final String icon;

    PlayerState(String display, String icon) {
        this.display = display;
        this.icon = icon;
    }

    public String getDisplay() {
        return display;
    }

    public String getIcon() {
        return icon;
    }
}