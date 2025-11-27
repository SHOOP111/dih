package com.example.bedwars.manager;

import com.example.bedwars.BedwarsPlugin;
import com.example.bedwars.game.Arena;
import com.example.bedwars.game.Game;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class GameManager {
    private final BedwarsPlugin plugin;
    private final List<Game> games;

    public GameManager(BedwarsPlugin plugin) {
        this.plugin = plugin;
        this.games = new ArrayList<>();

        // For testing, create a dummy arena and game
        createDummyGame();
    }

    private void createDummyGame() {
        Arena arena = new Arena("TestArena");
        // In a real scenario, we would load these from config or file
        // For now, we will assume the server has a world named "world"
        if (plugin.getServer().getWorld("world") != null) {
            Location spawn = plugin.getServer().getWorld("world").getSpawnLocation();
            arena.setLobbySpawn(spawn);
            arena.setSpectatorSpawn(spawn);

            // Just offset spawns for teams for testing
            arena.setTeamSpawn("Red", spawn.clone().add(10, 0, 0));
            arena.setTeamSpawn("Blue", spawn.clone().add(-10, 0, 0));
            arena.setTeamSpawn("Green", spawn.clone().add(0, 0, 10));
            arena.setTeamSpawn("Yellow", spawn.clone().add(0, 0, -10));

            arena.setTeamBed("Red", spawn.clone().add(12, 0, 0));
            arena.setTeamBed("Blue", spawn.clone().add(-12, 0, 0));
            arena.setTeamBed("Green", spawn.clone().add(0, 0, 12));
            arena.setTeamBed("Yellow", spawn.clone().add(0, 0, -12));

            arena.setEnabled(true);

            Game game = new Game(plugin, arena);
            games.add(game);
            plugin.getLogger().info("Created test game with arena 'TestArena'");
        }
    }

    public Game getGame(Player player) {
        for (Game game : games) {
            if (game.isPlayerInGame(player)) {
                return game;
            }
        }
        return null;
    }

    public Game getAvailableGame() {
        // Find a game that is in LOBBY state
        for (Game game : games) {
            if (game.getState() == com.example.bedwars.game.GameState.LOBBY) {
                return game;
            }
        }
        return null;
    }

    public void cleanup() {
        for (Game game : games) {
            game.endGame();
        }
        games.clear();
    }
}
