package com.warlordreign;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketContainer;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.UUID;

public class PhysicsManager implements Listener {
    private final WarlordReign plugin;
    private final ProtocolManager protocolManager;
    private final double MAX_DISTANCE = 30.0;

    public PhysicsManager(WarlordReign plugin) {
        this.plugin = plugin;
        this.protocolManager = ProtocolLibrary.getProtocolManager();
        plugin.getServer().getPluginManager().registerEvents(this, plugin); // Register self as listener
    }

    public void start() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (SlaveData data : plugin.getSlaveManager().getAllData().values()) {
                    if (!data.isEnslaved() || data.isDowned()) continue;

                    Player slave = Bukkit.getPlayer(data.getSlaveId());
                    Player master = Bukkit.getPlayer(data.getMasterId());

                    if (slave == null || !slave.isOnline() || master == null || !master.isOnline()) {
                        continue;
                    }

                    if (slave.getWorld() != master.getWorld()) {
                        // TP slave to master if different world (simple fallback)
                        slave.teleport(master);
                    }

                    double distance = slave.getLocation().distance(master.getLocation());

                    // Rubber-banding
                    if (distance > MAX_DISTANCE) {
                        Vector direction = master.getLocation().toVector().subtract(slave.getLocation().toVector()).normalize();
                        slave.setVelocity(direction.multiply(1.5)); // Launch back
                        slave.sendMessage("§cYou are tethered to your master!");
                    }

                    // Leash Visuals
                    sendLeashPacket(slave, master);
                }
            }
        }.runTaskTimer(plugin, 0L, 5L); // Every 5 ticks
    }

    private void sendLeashPacket(Player slave, Player master) {
        PacketContainer packet = protocolManager.createPacket(PacketType.Play.Server.ATTACH_ENTITY);
        packet.getIntegers().write(0, slave.getEntityId());
        packet.getIntegers().write(1, master.getEntityId());

        try {
            // Send to everyone tracking the slave (including slave and master)
            for (Player p : slave.getWorld().getPlayers()) {
                 protocolManager.sendServerPacket(p, packet);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @EventHandler
    public void onMount(PlayerInteractEntityEvent event) {
        if (!(event.getRightClicked() instanceof Player)) return;
        Player master = event.getPlayer();
        Player slave = (Player) event.getRightClicked();

        if (!master.isSneaking()) return;

        SlaveData data = plugin.getSlaveManager().getSlaveData(slave.getUniqueId());
        if (data.isEnslaved() && data.getMasterId().equals(master.getUniqueId())) {
             slave.addPassenger(master);
             master.sendMessage("§aYou mounted your slave.");
        }
    }
}
