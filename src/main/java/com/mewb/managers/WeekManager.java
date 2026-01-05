package com.mewb.managers;

import com.mewb.HCCore;
import com.mewb.enums.DimensionType;
import com.mewb.util.MessageUtil;
import org.bukkit.Bukkit;

import java.util.concurrent.TimeUnit;

public class WeekManager {

    private final HCCore plugin;
    private int lastWeek;

    public WeekManager(HCCore plugin) {
        this.plugin = plugin;
        this.lastWeek = getCurrentWeek();
    }

    public int getCurrentWeek() {
        int override = plugin.getConfigManager().getCurrentWeekOverride();
        if (override > 0) {
            return override;
        }

        if (!plugin.getConfigManager().isAutoWeekProgression()) {
            return 1;
        }

        long startTime = plugin.getConfigManager().getServerStartTime();
        if (startTime == 0) {
            startTime = System.currentTimeMillis();
            plugin.getConfigManager().setServerStartTime(startTime);
        }

        long elapsed = System.currentTimeMillis() - startTime;
        long weekDuration = TimeUnit.DAYS.toMillis(plugin.getConfigManager().getWeekDurationDays());

        int week = (int) (elapsed / weekDuration) + 1;
        return Math.min(week, 4);
    }

    public long getDaysUntilNextWeek() {
        long startTime = plugin.getConfigManager().getServerStartTime();
        if (startTime == 0) return 0;

        long elapsed = System.currentTimeMillis() - startTime;
        long weekDuration = TimeUnit.DAYS.toMillis(plugin.getConfigManager().getWeekDurationDays());

        long currentWeekStart = (getCurrentWeek() - 1) * weekDuration;
        long nextWeekStart = currentWeekStart + weekDuration;
        long timeUntilNext = nextWeekStart - elapsed;

        return TimeUnit.MILLISECONDS.toDays(timeUntilNext);
    }

    public void checkProgression() {
        int currentWeek = getCurrentWeek();

        if (currentWeek != lastWeek) {
            onWeekChange(lastWeek, currentWeek);
            lastWeek = currentWeek;
        }
    }

    private void onWeekChange(int oldWeek, int newWeek) {
        MessageUtil.broadcast("&e&l▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
        MessageUtil.broadcast("");
        MessageUtil.broadcast("          &c&lWEEK " + newWeek + " &7HAS BEGUN");
        MessageUtil.broadcast("");

        DimensionManager dimManager = plugin.getDimensionManager();

        if (newWeek == 2) {
            dimManager.setDimensionEnabled(DimensionType.NETHER, true);
            MessageUtil.broadcast("     &6⚠ &eThe &cNether &ehas been &a&lUNLOCKED &6⚠");
        } else if (newWeek == 3) {
            dimManager.setDimensionEnabled(DimensionType.END, true);
            MessageUtil.broadcast("     &5⚠ &eThe &dEnd &ehas been &a&lUNLOCKED &5⚠");
            MessageUtil.broadcast("     &d✦ &5Respawn Beacons are now available &d✦");
        } else if (newWeek == 4) {
            MessageUtil.broadcast("     &c&l⚔ TOURNAMENT WEEK ⚔");
            MessageUtil.broadcast("     &7The final battle begins...");
        }

        MessageUtil.broadcast("");
        MessageUtil.broadcast("&e&l▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");

        Bukkit.getOnlinePlayers().forEach(player -> {
            player.playSound(player.getLocation(), "entity.ender_dragon.growl", 1.0f, 1.0f);
        });
    }

    public void setWeek(int week) {
        if (week < 1 || week > 4) {
            throw new IllegalArgumentException("Week must be between 1 and 4");
        }

        plugin.getConfigManager().setWeekOverride(week);
        int oldWeek = lastWeek;
        lastWeek = week;

        onWeekChange(oldWeek, week);
    }

    public void resetWeekOverride() {
        plugin.getConfigManager().setWeekOverride(-1);
        checkProgression();
    }

    public void resetServerTime() {
        plugin.getConfigManager().setServerStartTime(System.currentTimeMillis());
        plugin.getConfigManager().setWeekOverride(-1);
        lastWeek = 1;

        MessageUtil.broadcast("&a&lSeason has been reset! Welcome to Week 1!");
    }
}