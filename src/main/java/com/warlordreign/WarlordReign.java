package com.warlordreign;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Logger;

public class WarlordReign extends JavaPlugin {

    private static WarlordReign instance;
    private SlaveManager slaveManager;
    private Economy economy;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        if (!setupEconomy()) {
            Logger.getLogger("WarlordReign").severe("Disabled due to no Vault dependency found!");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        this.slaveManager = new SlaveManager(this);

        // Register Managers
        PhysicsManager physicsManager = new PhysicsManager(this);
        physicsManager.start();

        CombatListener combatListener = new CombatListener(this);
        getServer().getPluginManager().registerEvents(combatListener, this);

        EscapeRitual escapeRitual = new EscapeRitual(this);
        getServer().getPluginManager().registerEvents(escapeRitual, this);

        getLogger().info("WarlordReign enabled successfully!");
    }

    @Override
    public void onDisable() {
        // Cleanup logic
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }
        economy = rsp.getProvider();
        return economy != null;
    }

    public static WarlordReign getInstance() {
        return instance;
    }

    public SlaveManager getSlaveManager() {
        return slaveManager;
    }

    public Economy getEconomy() {
        return economy;
    }
}
