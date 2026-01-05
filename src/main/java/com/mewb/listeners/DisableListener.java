package com.mewb.listeners;


import com.mewb.HCCore;
import com.mewb.util.MessageUtil;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class DisableListener implements Listener {

    private final HCCore plugin;

    public DisableListener(HCCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        Material block = event.getBlock().getType();
        boolean hasGrace = plugin.getGraceManager().hasGrace(player.getUniqueId());
        if (hasGrace && plugin.getDisableManager().isBlockDisabledDuringGrace(block)) {
            event.setCancelled(true);
            sendDisableMessage(player, block, "grace_period");
            logBlockedAction(player, block, "place", "grace_period");
            return;
        }
        if (plugin.getDisableManager().isBlockDisabled(block)) {
            event.setCancelled(true);
            sendDisableMessage(player, block, "globally");
            logBlockedAction(player, block, "place", "global");
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Material block = event.getBlock().getType();
        boolean hasGrace = plugin.getGraceManager().hasGrace(player.getUniqueId());
        if (hasGrace && plugin.getDisableManager().isBlockDisabledDuringGrace(block)) {
            event.setCancelled(true);
            sendDisableMessage(player, block, "grace_period");
            logBlockedAction(player, block, "break", "grace_period");
            return;
        }
        if (plugin.getDisableManager().isBlockDisabled(block)) {
            event.setCancelled(true);
            sendDisableMessage(player, block, "globally");
            logBlockedAction(player, block, "break", "global");
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();
        Block block = event.getClickedBlock();

        boolean hasGrace = plugin.getGraceManager().hasGrace(player.getUniqueId());
        if (item != null && item.getType() != Material.AIR) {
            Material material = item.getType();
            if (hasGrace && plugin.getDisableManager().isItemDisabledDuringGrace(material)) {
                event.setCancelled(true);
                sendDisableMessage(player, material, "grace_period");
                logBlockedAction(player, material, "use", "grace_period");
                return;
            }
            if (plugin.getDisableManager().isItemDisabled(material)) {
                event.setCancelled(true);
                sendDisableMessage(player, material, "globally");
                logBlockedAction(player, material, "use", "global");
                return;
            }
        }
        if (block != null) {
            Material blockType = block.getType();
            if (hasGrace && plugin.getDisableManager().isBlockDisabledDuringGrace(blockType)) {
                event.setCancelled(true);
                sendDisableMessage(player, blockType, "grace_period");
                logBlockedAction(player, blockType, "interact", "grace_period");
                return;
            }
            if (plugin.getDisableManager().isBlockDisabled(blockType)) {
                event.setCancelled(true);
                sendDisableMessage(player, blockType, "globally");
                logBlockedAction(player, blockType, "interact", "global");
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onItemConsume(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();
        Material item = event.getItem().getType();

        boolean hasGrace = plugin.getGraceManager().hasGrace(player.getUniqueId());
        if (hasGrace && plugin.getDisableManager().isItemDisabledDuringGrace(item)) {
            event.setCancelled(true);
            sendDisableMessage(player, item, "grace_period");
            logBlockedAction(player, item, "consume", "grace_period");
            return;
        }
        if (plugin.getDisableManager().isItemDisabled(item)) {
            event.setCancelled(true);
            sendDisableMessage(player, item, "globally");
            logBlockedAction(player, item, "consume", "global");
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        if (!(event.getEntity().getShooter() instanceof Player player)) return;

        Material projectile = event.getEntity().getType().name().equals("ENDER_PEARL") ?
                Material.ENDER_PEARL : Material.AIR;

        if (projectile == Material.AIR) return;

        boolean hasGrace = plugin.getGraceManager().hasGrace(player.getUniqueId());
        if (hasGrace && plugin.getDisableManager().isItemDisabledDuringGrace(projectile)) {
            event.setCancelled(true);
            sendDisableMessage(player, projectile, "grace_period");
            logBlockedAction(player, projectile, "launch", "grace_period");
            return;
        }
        if (plugin.getDisableManager().isItemDisabled(projectile)) {
            event.setCancelled(true);
            sendDisableMessage(player, projectile, "globally");
            logBlockedAction(player, projectile, "launch", "global");
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        List<Block> toRemove = new ArrayList<>();

        for (Block block : event.blockList()) {
            if (plugin.getDisableManager().isBlockDisabled(block.getType())) {
                toRemove.add(block);
            }
        }

        event.blockList().removeAll(toRemove);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onArmorEquip(org.bukkit.event.inventory.InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        ItemStack item = event.getCurrentItem();
        if (item == null || item.getType() == Material.AIR) {
            item = event.getCursor();
        }

        if (item == null || item.getType() == Material.AIR) return;

        Material material = item.getType();
        boolean hasGrace = plugin.getGraceManager().hasGrace(player.getUniqueId());

        if (isArmorSlot(event.getSlotType())) {
            if (hasGrace && plugin.getDisableManager().isItemDisabledDuringGrace(material)) {
                event.setCancelled(true);
                sendDisableMessage(player, material, "grace_period");
                logBlockedAction(player, material, "equip", "grace_period");
                return;
            }
            if (plugin.getDisableManager().isItemDisabled(material)) {
                event.setCancelled(true);
                sendDisableMessage(player, material, "globally");
                logBlockedAction(player, material, "equip", "global");
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onArmorSwap(org.bukkit.event.player.PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        ItemStack offhand = event.getOffHandItem();

        if (offhand == null || offhand.getType() == Material.AIR) return;

        Material material = offhand.getType();
        if (material.name().contains("HELMET") || material.name().contains("CHESTPLATE") ||
                material.name().contains("LEGGINGS") || material.name().contains("BOOTS") ||
                material == Material.ELYTRA) {

            boolean hasGrace = plugin.getGraceManager().hasGrace(player.getUniqueId());
            if (hasGrace && plugin.getDisableManager().isItemDisabledDuringGrace(material)) {
                event.setCancelled(true);
                sendDisableMessage(player, material, "grace_period");
                logBlockedAction(player, material, "equip", "grace_period");
                return;
            }
            if (plugin.getDisableManager().isItemDisabled(material)) {
                event.setCancelled(true);
                sendDisableMessage(player, material, "globally");
                logBlockedAction(player, material, "equip", "global");
            }
        }
    }

    private boolean isArmorSlot(org.bukkit.event.inventory.InventoryType.SlotType slotType) {
        return slotType == org.bukkit.event.inventory.InventoryType.SlotType.ARMOR;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        Player attacker = null;

        if (event.getDamager() instanceof Player) {
            attacker = (Player) event.getDamager();
        } else if (event.getDamager() instanceof Projectile projectile) {
            if (projectile.getShooter() instanceof Player) {
                attacker = (Player) projectile.getShooter();
            } else {
                return;
            }
        } else {
            return;
        }

        if (attacker != null && plugin.getGraceManager().hasGrace(attacker.getUniqueId())) {
            ItemStack weapon = attacker.getInventory().getItemInMainHand();
            if (weapon != null && plugin.getDisableManager().isItemDisabledDuringGrace(weapon.getType())) {
                event.setCancelled(true);
                sendDisableMessage(attacker, weapon.getType(), "grace_period");
                logBlockedAction(attacker, weapon.getType(), "attack", "grace_period");
            }
        }
    }
    private void sendDisableMessage(Player player, Material material, String reason) {
        String type = material.isBlock() ? "block" : "item";
        String message = plugin.getConfigManager().getMessage("disable." + type)
                .replace("{material}", formatMaterialName(material))
                .replace("{reason}", reason);

        player.sendMessage(MessageUtil.format(message));
        if (plugin.getConfig().getBoolean("disable.use-action-bar", false)) {
            player.sendActionBar(MessageUtil.colorComponent(message));
        }
    }
    private void logBlockedAction(Player player, Material material, String action, String reason) {
        if (!plugin.getConfig().getBoolean("disable.log-blocks", true)) return;

        MessageUtil.log("&c[BLOCKED] &f" + player.getName() + " &7tried to " + action + " &e" +
                material.name() + " &7(reason: " + reason + ")");
    }
    private String formatMaterialName(Material material) {
        String name = material.name().toLowerCase().replace("_", " ");
        return name.substring(0, 1).toUpperCase() + name.substring(1);
    }
}

