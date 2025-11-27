package com.example.bedwars.listener;

import com.example.bedwars.BedwarsPlugin;
import com.example.bedwars.manager.ShopManager;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;

public class ShopListener implements Listener {
    private final BedwarsPlugin plugin;
    private final ShopManager shopManager;

    public ShopListener(BedwarsPlugin plugin) {
        this.plugin = plugin;
        this.shopManager = new ShopManager(); // ideally injected
    }

    @EventHandler
    public void onEntityInteract(PlayerInteractEntityEvent event) {
        if (event.getRightClicked() instanceof Villager) {
            Villager villager = (Villager) event.getRightClicked();
            if (villager.getCustomName() != null && villager.getCustomName().contains("Shop")) {
                event.setCancelled(true);
                shopManager.openShop(event.getPlayer());
            } else if (villager.getCustomName() != null && villager.getCustomName().contains("Upgrades")) {
                event.setCancelled(true);
                shopManager.openUpgradeShop(event.getPlayer());
            }
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getView().getTitle().equals("Item Shop")) {
            event.setCancelled(true);
            if (event.getCurrentItem() == null || event.getCurrentItem().getType() == Material.AIR) return;

            Player player = (Player) event.getWhoClicked();
            handlePurchase(player, event.getCurrentItem());
        }
    }

    private void handlePurchase(Player player, ItemStack item) {
        // Simplified purchase logic
        String displayName = item.getItemMeta().getDisplayName();

        if (displayName.contains("Wool")) {
            if (removeItems(player, Material.IRON_INGOT, 4)) {
                player.getInventory().addItem(new ItemStack(Material.WHITE_WOOL, 16));
                player.sendMessage(ChatColor.GREEN + "Purchased Wool!");
            } else {
                player.sendMessage(ChatColor.RED + "Not enough Iron!");
            }
        } else if (displayName.contains("Wood")) {
            if (removeItems(player, Material.GOLD_INGOT, 4)) {
                player.getInventory().addItem(new ItemStack(Material.OAK_PLANKS, 16));
                player.sendMessage(ChatColor.GREEN + "Purchased Wood!");
            } else {
                 player.sendMessage(ChatColor.RED + "Not enough Gold!");
            }
        } else if (displayName.contains("Stone Sword")) {
            if (removeItems(player, Material.IRON_INGOT, 10)) {
                player.getInventory().addItem(new ItemStack(Material.STONE_SWORD));
                player.sendMessage(ChatColor.GREEN + "Purchased Stone Sword!");
            } else {
                player.sendMessage(ChatColor.RED + "Not enough Iron!");
            }
        }
        // ... Add more items
    }

    private boolean removeItems(Player player, Material material, int amount) {
        if (player.getInventory().contains(material, amount)) {
            // Remove logic is tricky with piles, doing simple scan
             // Using helper method or looping
             // Simplified removal:
             player.getInventory().removeItem(new ItemStack(material, amount));
             return true;
        }
        return false;
    }
}
