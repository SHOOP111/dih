package com.example.bedwars.game;

import org.bukkit.Location;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Arena {
    private String name;
    private Location lobbySpawn;
    private Location spectatorSpawn;
    private Map<String, Location> teamSpawns;
    private Map<String, Location> teamBeds;
    private List<Location> diamondGenerators;
    private List<Location> emeraldGenerators;
    private boolean enabled;

    // Additional properties like bounds, generator locations, etc.

    public Arena(String name) {
        this.name = name;
        this.teamSpawns = new HashMap<>();
        this.teamBeds = new HashMap<>();
        this.diamondGenerators = new ArrayList<>();
        this.emeraldGenerators = new ArrayList<>();
        this.enabled = false;
    }

    public String getName() {
        return name;
    }

    public void setLobbySpawn(Location lobbySpawn) {
        this.lobbySpawn = lobbySpawn;
    }

    public Location getLobbySpawn() {
        return lobbySpawn;
    }

    public void setSpectatorSpawn(Location spectatorSpawn) {
        this.spectatorSpawn = spectatorSpawn;
    }

    public Location getSpectatorSpawn() {
        return spectatorSpawn;
    }

    public void setTeamSpawn(String teamName, Location location) {
        teamSpawns.put(teamName, location);
    }

    public Location getTeamSpawn(String teamName) {
        return teamSpawns.get(teamName);
    }

    public void setTeamBed(String teamName, Location location) {
        teamBeds.put(teamName, location);
    }

    public Location getTeamBed(String teamName) {
        return teamBeds.get(teamName);
    }

    public void addDiamondGenerator(Location loc) {
        diamondGenerators.add(loc);
    }

    public List<Location> getDiamondGenerators() {
        return diamondGenerators;
    }

    public void addEmeraldGenerator(Location loc) {
        emeraldGenerators.add(loc);
    }

    public List<Location> getEmeraldGenerators() {
        return emeraldGenerators;
    }

    public boolean isEnabled() {
        return enabled && lobbySpawn != null && spectatorSpawn != null && !teamSpawns.isEmpty() && !teamBeds.isEmpty();
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
