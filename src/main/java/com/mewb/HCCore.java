package com.mewb;

import com.mewb.commands.*;
import com.mewb.config.ConfigManager;
import com.mewb.database.DatabaseManager;
import com.mewb.listeners.*;
import com.mewb.managers.*;
import com.mewb.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class HCCore extends JavaPlugin {

    private static HCCore instance;

    private ConfigManager configManager;
    private DatabaseManager databaseManager;
    private PlayerStateManager playerStateManager;
    private DimensionManager dimensionManager;
    private RespawnBeaconManager respawnBeaconManager;
    private WeekManager weekManager;
    private CombatLogManager combatLogManager;
    private SpectatorManager spectatorManager;
    private DisableManager disableManager;
    private GraceManager graceManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        configManager = new ConfigManager(this);
        databaseManager = new DatabaseManager(this);
        if (!databaseManager.initialize()) {
            getLogger().severe("Failed to initialize database! Disabling plugin...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        playerStateManager = new PlayerStateManager(this);
        dimensionManager = new DimensionManager(this);
        weekManager = new WeekManager(this);
        graceManager = new GraceManager(this);
        combatLogManager = new CombatLogManager(this);
        spectatorManager = new SpectatorManager(this);
        disableManager = new DisableManager(this);
        respawnBeaconManager = new RespawnBeaconManager(this);


        registerListeners();
        registerCommands();
        startTasks();


        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new com.mewb.placeholders.HCCorePlaceholders(this).register();
            MessageUtil.log("&aPlaceholderAPI expansion registered!");
        } else {
            MessageUtil.log("&ePlaceholderAPI not found - placeholders disabled");
        }

        MessageUtil.log("&aHCCore has been enabled successfully!");
        MessageUtil.log("&eServer Week: &f" + weekManager.getCurrentWeek());
        MessageUtil.log("&eAlive Players: &f" + playerStateManager.getAlivePlayers().size());
    }

    @Override
    public void onDisable() {
        // Save all data
        if (respawnBeaconManager != null) {
            respawnBeaconManager.shutdown();
        }

        if (spectatorManager != null) {
            spectatorManager.shutdown();
        }

        if (databaseManager != null) {
            databaseManager.close();
        }

        MessageUtil.log("&cHCCore has been disabled!");
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerDeathListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerQuitListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerMoveListener(this), this);
        getServer().getPluginManager().registerEvents(new DimensionChangeListener(this), this);
        getServer().getPluginManager().registerEvents(new CombatListener(this), this);
        getServer().getPluginManager().registerEvents(new SpectatorListener(this), this);
        getServer().getPluginManager().registerEvents(new DisableListener(this), this);
        getServer().getPluginManager().registerEvents(new GraceListener(this), this);
    }

    private void registerCommands() {
        getCommand("hccore").setExecutor(new HCCoreCommand(this));
        getCommand("week").setExecutor(new WeekCommand(this));
        getCommand("dimension").setExecutor(new DimensionCommand(this));
        getCommand("beacon").setExecutor(new BeaconCommand(this));
        getCommand("revive").setExecutor(new ReviveCommand(this));
        getCommand("deathban").setExecutor(new DeathbanCommand(this));
        getCommand("lives").setExecutor(new LivesCommand(this));
        getCommand("disable").setExecutor(new DisableCommand(this));
        getCommand("grace").setExecutor(new GraceCommand(this));
    }

    private void startTasks() {

        Bukkit.getScheduler().runTaskTimer(this, () -> {
            playerStateManager.updateAllScoreboards();
        }, 20L, 20L);


        Bukkit.getScheduler().runTaskTimer(this, () -> {
            weekManager.checkProgression();
        }, 1200L, 1200L);


        Bukkit.getScheduler().runTaskTimer(this, () -> {
            respawnBeaconManager.checkCaptures();
        }, 20L, 20L);


        Bukkit.getScheduler().runTaskTimer(this, () -> {
            spectatorManager.checkTimeouts();
        }, 20L, 20L);
    }


    public static HCCore getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public PlayerStateManager getPlayerStateManager() {
        return playerStateManager;
    }

    public DimensionManager getDimensionManager() {
        return dimensionManager;
    }

    public RespawnBeaconManager getRespawnBeaconManager() {
        return respawnBeaconManager;
    }

    public WeekManager getWeekManager() {
        return weekManager;
    }

    public CombatLogManager getCombatLogManager() {
        return combatLogManager;
    }

    public GraceManager getGraceManager() {
        return graceManager;
    }

    public DisableManager getDisableManager() {
        return disableManager;
    }

    public SpectatorManager getSpectatorManager() {
        return spectatorManager;
    }
}








// @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@
//@ _   _   ___    ____    ____   _____   ____  @
//@| \ | | |_ _|  / ___|  / ___| | ____| |  _ \ @
//@|  \| |  | |  | |  _  | |  _  |  _|   | |_) |@
//@| |\  |  | |  | |_| | | |_| | | |___  |  _ < @
//@|_| \_| |___|  \____|  \____| |_____| |_| \_\@
//@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@