package com.mewb.listeners;


import com.mewb.HCCore;
import com.mewb.util.MessageUtil;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

public class GraceListener implements Listener {

    private final HCCore plugin;

    public GraceListener(HCCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim)) return;

        Player attacker = null;
        if (event.getDamager() instanceof Player) {
            attacker = (Player) event.getDamager();
        } else if (event.getDamager() instanceof Projectile projectile) {
            if (projectile.getShooter() instanceof Player) {
                attacker = (Player) projectile.getShooter();
            }
        }
        if (plugin.getGraceManager().hasGrace(victim.getUniqueId())) {
            event.setCancelled(true);

            if (attacker != null) {
                String msg = plugin.getConfigManager().getMessage("grace.cannot-attack-protected")
                        .replace("{player}", victim.getName());
                attacker.sendMessage(MessageUtil.format(msg));
            }
            return;
        }
        if (attacker != null && plugin.getGraceManager().hasGrace(attacker.getUniqueId())) {
            event.setCancelled(true);

            String msg = plugin.getConfigManager().getMessage("grace.cannot-attack");
            attacker.sendMessage(MessageUtil.format(msg));
            return;
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        Player player = event.getPlayer();

        if (plugin.getCombatLogManager().isInCombat(player.getUniqueId())) {
            if (!plugin.getGraceManager().hasGrace(player.getUniqueId())) {
                if (!player.hasPermission("hccore.admin")) {
                    event.setCancelled(true);

                    String msg = plugin.getConfigManager().getMessage("combat.no-teleport");
                    player.sendMessage(MessageUtil.format(msg));
                }
            }
        }
    }
}