package com.example.bedwars;

import com.example.bedwars.manager.GameManager;
import com.example.bedwars.command.BedwarsCommand;
import com.example.bedwars.listener.GameListener;
import com.example.bedwars.listener.ShopListener;
import org.bukkit.plugin.java.JavaPlugin;

public class BedwarsPlugin extends JavaPlugin {

    private static BedwarsPlugin instance;
    private GameManager gameManager;

    @Override
    public void onEnable() {
        instance = this;

        // Initialize Managers
        this.gameManager = new GameManager(this);

        // Register Commands
        getCommand("bw").setExecutor(new BedwarsCommand(this));

        // Register Listeners
        getServer().getPluginManager().registerEvents(new GameListener(this), this);
        getServer().getPluginManager().registerEvents(new ShopListener(this), this);

        getLogger().info("AdvancedBedwars has been enabled!");
    }

    @Override
    public void onDisable() {
        if (gameManager != null) {
            gameManager.cleanup();
        }
        getLogger().info("AdvancedBedwars has been disabled!");
    }

    public static BedwarsPlugin getInstance() {
        return instance;
    }

    public GameManager getGameManager() {
        return gameManager;
    }
}
