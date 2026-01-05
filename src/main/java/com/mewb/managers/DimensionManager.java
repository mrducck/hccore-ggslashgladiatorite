package com.mewb.managers;

import com.mewb.HCCore;
import com.mewb.enums.DimensionType;
import org.bukkit.World;

public class DimensionManager {

    private final HCCore plugin;

    public DimensionManager(HCCore plugin) {
        this.plugin = plugin;
    }

    public boolean isDimensionEnabled(DimensionType dimension) {
        String dimName = dimension.name().toLowerCase();
        return plugin.getConfigManager().isDimensionEnabled(dimName);
    }

    public boolean isWorldEnabled(World world) {
        DimensionType dimension = DimensionType.fromEnvironment(world.getEnvironment());
        return isDimensionEnabled(dimension);
    }

    public void setDimensionEnabled(DimensionType dimension, boolean enabled) {
        String dimName = dimension.name().toLowerCase();
        plugin.getConfigManager().setDimensionEnabled(dimName, enabled);
    }

    public boolean isDimensionAccessible(DimensionType dimension) {
        int currentWeek = plugin.getWeekManager().getCurrentWeek();
        return currentWeek >= dimension.getRequiredWeek() && isDimensionEnabled(dimension);
    }

    public String getDimensionName(DimensionType dimension) {
        return switch (dimension) {
            case OVERWORLD -> "&aOverworld";
            case NETHER -> "&cNether";
            case END -> "&dEnd";
        };
    }
}