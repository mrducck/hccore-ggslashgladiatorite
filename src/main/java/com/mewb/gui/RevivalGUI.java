package com.mewb.gui;

import com.mewb.HCCore;
import com.mewb.database.PlayerData;
import com.mewb.enums.PlayerState;
import com.mewb.managers.RespawnBeaconManager;
import com.mewb.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.List;

public class RevivalGUI implements Listener {

    private final HCCore plugin;
    private final Player opener;
    private final RespawnBeaconManager.RespawnBeacon beacon;
    private final Inventory inventory;
    private boolean isOpen = false;

    public RevivalGUI(HCCore plugin, Player opener, RespawnBeaconManager.RespawnBeacon beacon) {
        this.plugin = plugin;
        this.opener = opener;
        this.beacon = beacon;
        this.inventory = Bukkit.createInventory(null, 54, MessageUtil.color("&d&lRevive a Player"));

        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        populateGUI();
    }

    private void populateGUI() {
        // Get all deathbanned players
        List<PlayerData> deathbanned = plugin.getPlayerStateManager().getDeathbannedPlayers();

        if (deathbanned.isEmpty()) {
            // No one to revive
            ItemStack noPlayers = new ItemStack(Material.BARRIER);
            ItemMeta meta = noPlayers.getItemMeta();
            meta.setDisplayName(MessageUtil.color("&cNo players to revive"));
            List<String> lore = new ArrayList<>();
            lore.add(MessageUtil.color("&7All players are alive or spectating!"));
            meta.setLore(lore);
            noPlayers.setItemMeta(meta);

            inventory.setItem(22, noPlayers);

            // Auto-close and cleanup
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (isOpen) {
                    opener.closeInventory();
                    opener.sendMessage(MessageUtil.format("{prefix}&eNo deathbanned players to revive. Beacon cleaned up."));
                    plugin.getRespawnBeaconManager().deactivateBeacon(beacon.getId());
                }
            }, 60L);

        } else {
            int slot = 0;
            for (PlayerData data : deathbanned) {
                if (slot >= 45) break;

                if (data.getState() != PlayerState.DEATHBANNED) {
                    continue;
                }

                Player target = Bukkit.getPlayer(data.getUuid());
                String playerName = target != null ? target.getName() : data.getUsername();

                long deathbanTime = data.getDeathbanExpiry() - System.currentTimeMillis();
                String timeLeft = formatTime(deathbanTime);

                ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
                SkullMeta skullMeta = (SkullMeta) skull.getItemMeta();
                skullMeta.setOwningPlayer(Bukkit.getOfflinePlayer(data.getUuid()));
                skullMeta.setDisplayName(MessageUtil.color("&e" + playerName));

                List<String> lore = new ArrayList<>();
                lore.add(MessageUtil.color("&7State: &c" + data.getState().name()));
                lore.add(MessageUtil.color("&7Deaths: &c" + data.getDeaths()));
                lore.add(MessageUtil.color("&7Kills: &a" + data.getKills()));
                lore.add(MessageUtil.color("&7Deathban Type: &e" + data.getDeathbanType().name()));
                lore.add(MessageUtil.color("&7Time Remaining: &e" + timeLeft));
                lore.add("");
                lore.add(MessageUtil.color("&a&lClick to revive!"));
                skullMeta.setLore(lore);

                skull.setItemMeta(skullMeta);
                inventory.setItem(slot, skull);
                slot++;
            }
        }
        ItemStack cancel = new ItemStack(Material.RED_STAINED_GLASS_PANE);
        ItemMeta cancelMeta = cancel.getItemMeta();
        cancelMeta.setDisplayName(MessageUtil.color("&cCancel"));
        List<String> cancelLore = new ArrayList<>();
        cancelLore.add(MessageUtil.color("&7Close without reviving anyone"));
        cancelMeta.setLore(cancelLore);
        cancel.setItemMeta(cancelMeta);

        inventory.setItem(49, cancel);
    }

    private String formatTime(long millis) {
        if (millis <= 0) {
            return "Expired";
        }

        long days = millis / (1000 * 60 * 60 * 24);
        long hours = (millis % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60);
        long minutes = (millis % (1000 * 60 * 60)) / (1000 * 60);

        if (days > 0) {
            return days + "d " + hours + "h";
        } else if (hours > 0) {
            return hours + "h " + minutes + "m";
        } else {
            return minutes + "m";
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!event.getInventory().equals(inventory)) return;
        if (!(event.getWhoClicked() instanceof Player)) return;

        event.setCancelled(true);

        Player clicker = (Player) event.getWhoClicked();
        if (!clicker.equals(opener)) return;

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR) return;
        if (clicked.getType() == Material.RED_STAINED_GLASS_PANE) {
            clicker.closeInventory();
            clicker.sendMessage(MessageUtil.format("{prefix}&cRevival cancelled. Beacon remains active."));
            return;
        }
        if (clicked.getType() == Material.PLAYER_HEAD) {
            SkullMeta skullMeta = (SkullMeta) clicked.getItemMeta();
            if (skullMeta.getOwningPlayer() == null) return;
            List<PlayerData> deathbanned = plugin.getPlayerStateManager().getDeathbannedPlayers();
            for (PlayerData data : deathbanned) {
                if (data.getUuid().equals(skullMeta.getOwningPlayer().getUniqueId())) {
                    revivePlayer(data);
                    return;
                }
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!event.getInventory().equals(inventory)) return;
        if (!(event.getPlayer() instanceof Player)) return;

        Player player = (Player) event.getPlayer();
        if (!player.equals(opener)) return;

        isOpen = false;
        InventoryClickEvent.getHandlerList().unregister(this);
        InventoryCloseEvent.getHandlerList().unregister(this);
    }

    private void revivePlayer(PlayerData data) {
        Player target = Bukkit.getPlayer(data.getUuid());
        String playerName = data.getUsername();
        data.setState(PlayerState.ALIVE);
        data.setDeathbanExpiry(0);
        data.setSpectatorExpiry(0);
        plugin.getPlayerStateManager().savePlayer(data.getUuid());
        if (target != null && target.isOnline()) {
            target.setGameMode(GameMode.SURVIVAL);
            target.teleport(beacon.getLocation());
            plugin.getGraceManager().startGrace(target.getUniqueId(), 10, "Revived by " + opener.getName());

            MessageUtil.send(target, "{prefix}&a&lYOU HAVE BEEN REVIVED!");
            MessageUtil.send(target, "{prefix}&eYou have been given &a10 minutes &eof grace period!");
        }
        String msg = plugin.getConfigManager().getMessage("beacon.revived")
                .replace("{player}", playerName)
                .replace("{reviver}", opener.getName());
        MessageUtil.broadcast(msg);
        plugin.getRespawnBeaconManager().deactivateBeacon(beacon.getId());

        opener.sendMessage(MessageUtil.format("{prefix}&aYou revived &e" + playerName + "&a!"));
        opener.sendMessage(MessageUtil.format("{prefix}&7The beacon has been deactivated."));

        opener.closeInventory();
        opener.playSound(opener.getLocation(), "ui.toast.challenge_complete", 1.0f, 1.0f);
    }

    public void open() {
        isOpen = true;
        opener.openInventory(inventory);
    }
}