package com.example.bedwars.game;

import org.bukkit.ChatColor;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Team {
    private String name;
    private ChatColor color;
    private boolean hasBed;
    private List<UUID> players;

    public Team(String name, ChatColor color) {
        this.name = name;
        this.color = color;
        this.hasBed = true;
        this.players = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public ChatColor getColor() {
        return color;
    }

    public boolean hasBed() {
        return hasBed;
    }

    public void setHasBed(boolean hasBed) {
        this.hasBed = hasBed;
    }

    public List<UUID> getPlayers() {
        return players;
    }

    public void addPlayer(UUID uuid) {
        players.add(uuid);
    }

    public boolean isAlive() {
        return players.size() > 0; // Simplified for now
    }
}
