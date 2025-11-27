package com.example.bedwars.game;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import java.util.UUID;

public class GamePlayer {
    private final UUID uuid;
    private int kills;
    private int deaths;
    private int finalKills;
    private int bedsBroken;
    private boolean isSpectator;
    private boolean isEliminated;

    public GamePlayer(UUID uuid) {
        this.uuid = uuid;
        this.kills = 0;
        this.deaths = 0;
        this.finalKills = 0;
        this.bedsBroken = 0;
        this.isSpectator = false;
        this.isEliminated = false;
    }

    public Player getPlayer() {
        return Bukkit.getPlayer(uuid);
    }

    public UUID getUniqueId() {
        return uuid;
    }

    public int getKills() { return kills; }
    public void addKill() { this.kills++; }

    public int getDeaths() { return deaths; }
    public void addDeath() { this.deaths++; }

    public int getFinalKills() { return finalKills; }
    public void addFinalKill() { this.finalKills++; }

    public int getBedsBroken() { return bedsBroken; }
    public void addBedBroken() { this.bedsBroken++; }

    public boolean isSpectator() { return isSpectator; }
    public void setSpectator(boolean spectator) { this.isSpectator = spectator; }

    public boolean isEliminated() { return isEliminated; }
    public void setEliminated(boolean eliminated) { this.isEliminated = eliminated; }
}
