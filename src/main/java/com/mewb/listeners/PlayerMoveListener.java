package com.mewb.listeners;

import com.mewb.HCCore;
import com.mewb.database.PlayerData;
import com.mewb.util.MessageUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

public class PlayerMoveListener implements Listener {

    private final HCCore plugin;

    public PlayerMoveListener(HCCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        if (event.getFrom().getBlockX() == event.getTo().getBlockX() &&
                event.getFrom().getBlockY() == event.getTo().getBlockY() &&
                event.getFrom().getBlockZ() == event.getTo().getBlockZ()) {
            return;
        }

        Player player = event.getPlayer();
        PlayerData data = plugin.getPlayerStateManager().getPlayerData(player.getUniqueId());

        if (data == null) return;

        if (data.isSpectating()) {
            if (!plugin.getSpectatorManager().canMoveToLocation(player, event.getTo())) {
                event.setCancelled(true);

                String msg = plugin.getConfigManager().getMessage("spectator.radius-limit");
                player.sendMessage(MessageUtil.format(msg));
            }
        }
    }
}