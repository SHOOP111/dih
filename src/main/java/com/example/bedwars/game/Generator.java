package com.example.bedwars.game;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class Generator {
    private final Location location;
    private final Material type;
    private int tier;
    private int spawnRate; // Ticks
    private BukkitRunnable task;
    private final Plugin plugin;
    private String name;

    public Generator(Plugin plugin, Location location, Material type, String name) {
        this.plugin = plugin;
        this.location = location;
        this.type = type;
        this.name = name;
        this.tier = 1;
        updateSpawnRate();
    }

    private void updateSpawnRate() {
        if (type == Material.IRON_INGOT) {
             spawnRate = 20; // 1 second
        } else if (type == Material.GOLD_INGOT) {
             spawnRate = 140; // 7 seconds
        } else if (type == Material.DIAMOND) {
             spawnRate = 600; // 30 seconds
        } else if (type == Material.EMERALD) {
             spawnRate = 1200; // 60 seconds
        }
    }

    public void start() {
        if (task != null) task.cancel();

        task = new BukkitRunnable() {
            @Override
            public void run() {
                spawnItem();
            }
        };
        task.runTaskTimer(plugin, 0L, spawnRate);
    }

    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    private void spawnItem() {
        if (location.getWorld() != null) {
            location.getWorld().dropItem(location.clone().add(0, 1, 0), new ItemStack(type))
                    .setVelocity(new Vector(0, 0, 0));
            // Optional: Hologram logic here
        }
    }

    public void setTier(int tier) {
        this.tier = tier;
        updateSpawnRate(); // Should adjust based on tier
        start(); // Restart with new rate
    }
}
