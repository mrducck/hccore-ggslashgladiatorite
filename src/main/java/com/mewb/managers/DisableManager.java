package com.mewb.managers;


import com.mewb.HCCore;
import com.mewb.util.MessageUtil;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class DisableManager {

    private final HCCore plugin;
    private final Set<Material> disabledBlocks;
    private final Set<Material> disabledItems;
    private final Set<Material> graceDisabledBlocks;
    private final Set<Material> graceDisabledItems;
    private final Map<Material, Long> timedDisables; // Material -> Expiry time

    private File disableFile;
    private FileConfiguration disableConfig;

    public DisableManager(HCCore plugin) {
        this.plugin = plugin;
        this.disabledBlocks = new HashSet<>();
        this.disabledItems = new HashSet<>();
        this.graceDisabledBlocks = new HashSet<>();
        this.graceDisabledItems = new HashSet<>();
        this.timedDisables = new HashMap<>();

        loadDisables();
    }

    // Load disabled items/blocks from config
    private void loadDisables() {
        // Create disable.yml if it doesn't exist
        disableFile = new File(plugin.getDataFolder(), "disable.yml");
        if (!disableFile.exists()) {
            plugin.saveResource("disable.yml", false);
        }

        disableConfig = YamlConfiguration.loadConfiguration(disableFile);

        // Load global disables
        disabledBlocks.clear();
        disabledItems.clear();

        List<String> blocks = disableConfig.getStringList("disabled.blocks");
        for (String block : blocks) {
            try {
                Material mat = Material.valueOf(block.toUpperCase());
                disabledBlocks.add(mat);
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid block in disable.yml: " + block);
            }
        }

        List<String> items = disableConfig.getStringList("disabled.items");
        for (String item : items) {
            try {
                Material mat = Material.valueOf(item.toUpperCase());
                disabledItems.add(mat);
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid item in disable.yml: " + item);
            }
        }
        graceDisabledBlocks.clear();
        graceDisabledItems.clear();

        List<String> graceBlocks = disableConfig.getStringList("grace_restrictions.blocks");
        for (String block : graceBlocks) {
            try {
                Material mat = Material.valueOf(block.toUpperCase());
                graceDisabledBlocks.add(mat);
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid grace block in disable.yml: " + block);
            }
        }

        List<String> graceItems = disableConfig.getStringList("grace_restrictions.items");
        for (String item : graceItems) {
            try {
                Material mat = Material.valueOf(item.toUpperCase());
                graceDisabledItems.add(mat);
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid grace item in disable.yml: " + item);
            }
        }

        MessageUtil.log("&aLoaded " + (disabledBlocks.size() + disabledItems.size()) + " disabled materials");
        MessageUtil.log("&aLoaded " + (graceDisabledBlocks.size() + graceDisabledItems.size()) + " grace-restricted materials");
    }
    private void saveDisables() {
        // Save global disables
        List<String> blocks = new ArrayList<>();
        for (Material mat : disabledBlocks) {
            blocks.add(mat.name().toLowerCase());
        }
        disableConfig.set("disabled.blocks", blocks);

        List<String> items = new ArrayList<>();
        for (Material mat : disabledItems) {
            items.add(mat.name().toLowerCase());
        }
        disableConfig.set("disabled.items", items);

        // Save grace disables
        List<String> graceBlocks = new ArrayList<>();
        for (Material mat : graceDisabledBlocks) {
            graceBlocks.add(mat.name().toLowerCase());
        }
        disableConfig.set("grace_restrictions.blocks", graceBlocks);

        List<String> graceItems = new ArrayList<>();
        for (Material mat : graceDisabledItems) {
            graceItems.add(mat.name().toLowerCase());
        }
        disableConfig.set("grace_restrictions.items", graceItems);

        try {
            disableConfig.save(disableFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save disable.yml: " + e.getMessage());
        }
    }
    public void disableBlock(Material material) {
        disabledBlocks.add(material);
        saveDisables();
    }

    // You literally dont need this retard.
    // shut up nigger - smum :D
    public void disableItem(Material material) {
        disabledItems.add(material);
        saveDisables();
    }
    public void enableBlock(Material material) {
        disabledBlocks.remove(material);
        saveDisables();
    }
    public void enableItem(Material material) {
        disabledItems.remove(material);
        saveDisables();
    }
    public boolean isBlockDisabled(Material material) {
        // Check timed disables first
        if (timedDisables.containsKey(material)) {
            if (System.currentTimeMillis() > timedDisables.get(material)) {
                timedDisables.remove(material);
                return false;
            }
            return true;
        }

        return disabledBlocks.contains(material);
    }
    public boolean isItemDisabled(Material material) {
        // Check timed disables first
        if (timedDisables.containsKey(material)) {
            if (System.currentTimeMillis() > timedDisables.get(material)) {
                timedDisables.remove(material);
                return false;
            }
            return true;
        }

        return disabledItems.contains(material);
    }
    public boolean isBlockDisabledDuringGrace(Material material) {
        return graceDisabledBlocks.contains(material);
    }
    public boolean isItemDisabledDuringGrace(Material material) {
        return graceDisabledItems.contains(material);
    }
    public void disableTemporarily(Material material, long durationMillis, boolean isBlock) {
        long expiry = System.currentTimeMillis() + durationMillis;
        timedDisables.put(material, expiry);

        if (isBlock) {
            disabledBlocks.add(material);
        } else {
            disabledItems.add(material);
        }
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            timedDisables.remove(material);
            if (isBlock) {
                disabledBlocks.remove(material);
            } else {
                disabledItems.remove(material);
            }
        }, durationMillis / 50); // Convert to ticks
    }

    public Set<Material> getDisabledBlocks() {
        return new HashSet<>(disabledBlocks);
    }
    public Set<Material> getDisabledItems() {
        return new HashSet<>(disabledItems);
    }
    public String getDisableReason(Material material, boolean isGrace) {
        if (isGrace && (graceDisabledBlocks.contains(material) || graceDisabledItems.contains(material))) {
            return "grace_period";
        }

        if (timedDisables.containsKey(material)) {
            long remaining = timedDisables.get(material) - System.currentTimeMillis();
            return "temporarily (" + formatTime(remaining) + " remaining)";
        }

        return "globally";
    }

    private String formatTime(long millis) {
        long minutes = millis / 60000;
        long seconds = (millis % 60000) / 1000;

        if (minutes > 0) {
            return minutes + "m " + seconds + "s";
        } else {
            return seconds + "s";
        }
    }

    // Reload these nuts
    public void reload() {
        loadDisables();
    }
}