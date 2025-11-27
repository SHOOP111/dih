package com.example.bedwars.manager;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class ShopManager {

    public void openShop(Player player) {
        Inventory shop = Bukkit.createInventory(null, 27, "Item Shop");

        // Blocks Category
        shop.setItem(10, createGuiItem(Material.WHITE_WOOL, "Wool", ChatColor.WHITE + "Cost: 4 Iron", "Blocks"));
        shop.setItem(11, createGuiItem(Material.OAK_PLANKS, "Wood", ChatColor.GOLD + "Cost: 4 Gold", "Blocks"));
        shop.setItem(12, createGuiItem(Material.END_STONE, "End Stone", ChatColor.WHITE + "Cost: 24 Iron", "Blocks"));

        // Weapons
        shop.setItem(14, createGuiItem(Material.STONE_SWORD, "Stone Sword", ChatColor.WHITE + "Cost: 10 Iron", "Weapons"));
        shop.setItem(15, createGuiItem(Material.IRON_SWORD, "Iron Sword", ChatColor.GOLD + "Cost: 7 Gold", "Weapons"));

        // Armor
        shop.setItem(16, createGuiItem(Material.CHAINMAIL_BOOTS, "Chain Armor", ChatColor.WHITE + "Cost: 40 Iron", "Armor"));

        player.openInventory(shop);
    }

    public void openUpgradeShop(Player player) {
        Inventory shop = Bukkit.createInventory(null, 27, "Upgrade Shop");

        shop.setItem(11, createGuiItem(Material.DIAMOND_SWORD, "Sharpness", ChatColor.AQUA + "Cost: 4 Diamonds", "Team Upgrade"));
        shop.setItem(13, createGuiItem(Material.DIAMOND_CHESTPLATE, "Protection", ChatColor.AQUA + "Cost: 2 Diamonds", "Team Upgrade"));
        shop.setItem(15, createGuiItem(Material.BEACON, "Trap", ChatColor.AQUA + "Cost: 1 Diamond", "Team Upgrade"));

        player.openInventory(shop);
    }

    private ItemStack createGuiItem(Material material, String name, String cost, String type) {
        ItemStack item = new ItemStack(material, 1);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.GREEN + name);
        List<String> lore = new ArrayList<>();
        lore.add(cost);
        lore.add(ChatColor.GRAY + type);
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }
}
