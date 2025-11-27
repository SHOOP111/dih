package com.warlordreign;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SlaveManager {
    private final WarlordReign plugin;
    private final Map<UUID, SlaveData> slaveMap = new HashMap<>();
    private final Map<UUID, UUID> interactionMap = new HashMap<>(); // Master -> Victim

    public SlaveManager(WarlordReign plugin) {
        this.plugin = plugin;
    }

    public SlaveData getSlaveData(UUID uuid) {
        return slaveMap.computeIfAbsent(uuid, k -> new SlaveData(uuid));
    }

    public void enslave(Player victim, Player master) {
        SlaveData data = getSlaveData(victim.getUniqueId());
        data.setMasterId(master.getUniqueId());
        data.setDowned(false);
        // DB save logic would go here
        victim.sendMessage("§cYou have been ENSLAVED by " + master.getName() + "!");
        master.sendMessage("§aYou have enslaved " + victim.getName() + "!");
    }

    public void free(Player slave) {
        SlaveData data = getSlaveData(slave.getUniqueId());
        UUID masterId = data.getMasterId();
        data.setMasterId(null);
        // DB update logic
        slave.sendMessage("§aYou are now FREE!");
        if (masterId != null) {
            Player master = Bukkit.getPlayer(masterId);
            if (master != null) {
                master.sendMessage("§cYour slave " + slave.getName() + " has escaped!");
            }
        }
    }

    public Map<UUID, SlaveData> getAllData() {
        return slaveMap;
    }

    public void setInteractionTarget(UUID masterId, UUID victimId) {
        interactionMap.put(masterId, victimId);
    }

    public UUID getInteractionTarget(UUID masterId) {
        return interactionMap.get(masterId);
    }

    public void removeInteractionTarget(UUID masterId) {
        interactionMap.remove(masterId);
    }
}
