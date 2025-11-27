package com.example.bedwars.game;

import com.example.bedwars.BedwarsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class Game {
    private final BedwarsPlugin plugin;
    private final Arena arena;
    private GameState state;
    private final List<UUID> players;
    private final Map<UUID, GamePlayer> gamePlayers;
    private final Map<UUID, Team> playerTeams;
    private final List<Team> teams;
    private final List<Generator> generators;
    private int countdown = 10;

    public Game(BedwarsPlugin plugin, Arena arena) {
        this.plugin = plugin;
        this.arena = arena;
        this.state = GameState.LOBBY;
        this.players = new ArrayList<>();
        this.gamePlayers = new HashMap<>();
        this.playerTeams = new HashMap<>();
        this.teams = new ArrayList<>();
        this.generators = new ArrayList<>();

        // Initialize teams (example hardcoded for now, normally loaded from arena config)
        teams.add(new Team("Red", ChatColor.RED));
        teams.add(new Team("Blue", ChatColor.BLUE));
        teams.add(new Team("Green", ChatColor.GREEN));
        teams.add(new Team("Yellow", ChatColor.YELLOW));
    }

    public void join(Player player) {
        if (state != GameState.LOBBY && state != GameState.STARTING) {
            player.sendMessage(ChatColor.RED + "Game is already running.");
            return;
        }
        if (players.contains(player.getUniqueId())) {
            player.sendMessage(ChatColor.RED + "You are already in the game.");
            return;
        }

        players.add(player.getUniqueId());
        gamePlayers.put(player.getUniqueId(), new GamePlayer(player.getUniqueId()));

        player.teleport(arena.getLobbySpawn());
        player.getInventory().clear();
        player.setGameMode(GameMode.ADVENTURE);

        broadcast(ChatColor.YELLOW + player.getName() + " has joined the game (" + players.size() + "/16)!");

        if (players.size() >= 2 && state == GameState.LOBBY) {
            startCountdown();
        }
    }

    public void leave(Player player) {
        if (players.contains(player.getUniqueId())) {
            players.remove(player.getUniqueId());
            gamePlayers.remove(player.getUniqueId());
            playerTeams.remove(player.getUniqueId());
            player.getInventory().clear();
            player.teleport(Bukkit.getWorlds().get(0).getSpawnLocation()); // Send to main lobby
            broadcast(ChatColor.YELLOW + player.getName() + " has left the game.");

            if (state == GameState.PLAYING && players.size() < 2) {
                endGame();
            }
        }
    }

    private void startCountdown() {
        state = GameState.STARTING;
        new BukkitRunnable() {
            @Override
            public void run() {
                if (state != GameState.STARTING) {
                    this.cancel();
                    return;
                }
                if (players.size() < 2) {
                    state = GameState.LOBBY;
                    broadcast(ChatColor.RED + "Not enough players. Countdown cancelled.");
                    countdown = 10;
                    this.cancel();
                    return;
                }

                if (countdown <= 0) {
                    startGame();
                    this.cancel();
                    return;
                }

                if (countdown <= 5 || countdown % 5 == 0) {
                    broadcast(ChatColor.GREEN + "Game starting in " + countdown + " seconds.");
                }
                countdown--;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    public void startGame() {
        state = GameState.PLAYING;
        broadcast(ChatColor.GREEN + "Game Started!");
        assignTeams();

        for (UUID uuid : players) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                Team team = playerTeams.get(uuid);
                if (team != null) {
                     Location spawn = arena.getTeamSpawn(team.getName());
                     if (spawn != null) {
                         player.teleport(spawn);
                     }
                     player.setGameMode(GameMode.SURVIVAL);
                     player.sendMessage(ChatColor.GREEN + "You are on team " + team.getColor() + team.getName());
                }
            }
        }

        // Start generators
        setupGenerators();
        for (Generator gen : generators) {
            gen.start();
        }
    }

    private void setupGenerators() {
        for (Team team : teams) {
             Location loc = arena.getTeamSpawn(team.getName());
             if (loc != null) {
                 // Iron and Gold at team base
                 generators.add(new Generator(plugin, loc, org.bukkit.Material.IRON_INGOT, "Iron"));
                 generators.add(new Generator(plugin, loc, org.bukkit.Material.GOLD_INGOT, "Gold"));
             }
        }

        for (Location loc : arena.getDiamondGenerators()) {
             generators.add(new Generator(plugin, loc, org.bukkit.Material.DIAMOND, "Diamond"));
        }

        for (Location loc : arena.getEmeraldGenerators()) {
             generators.add(new Generator(plugin, loc, org.bukkit.Material.EMERALD, "Emerald"));
        }
    }

    private void assignTeams() {
        Collections.shuffle(players);
        int teamIndex = 0;
        for (UUID uuid : players) {
            Team team = teams.get(teamIndex);
            team.addPlayer(uuid);
            playerTeams.put(uuid, team);

            teamIndex = (teamIndex + 1) % teams.size();
        }
    }

    public void endGame() {
        state = GameState.ENDING;
        broadcast(ChatColor.RED + "Game Over!");

        // Announce winner logic here

        new BukkitRunnable() {
            @Override
            public void run() {
                 for (UUID uuid : players) {
                     Player p = Bukkit.getPlayer(uuid);
                     if (p != null) {
                         p.teleport(Bukkit.getWorlds().get(0).getSpawnLocation());
                         p.getInventory().clear();
                     }
                 }
                 players.clear();
                 gamePlayers.clear();
                 playerTeams.clear();
                 for (Team team : teams) {
                     team.getPlayers().clear();
                     team.setHasBed(true);
                 }
                 for (Generator gen : generators) {
                     gen.stop();
                 }
                 generators.clear();
                 state = GameState.LOBBY;
                 countdown = 10;
            }
        }.runTaskLater(plugin, 100L); // 5 seconds
    }

    public void broadcast(String message) {
        for (UUID uuid : players) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                player.sendMessage(message);
            }
        }
    }

    public boolean isPlayerInGame(Player player) {
        return players.contains(player.getUniqueId());
    }

    public GameState getState() {
        return state;
    }

    public Team getTeam(Player player) {
        return playerTeams.get(player.getUniqueId());
    }

    public List<Team> getTeams() {
        return teams;
    }

    public Location getSpectatorSpawn() {
        return arena.getSpectatorSpawn();
    }

    public Location getTeamSpawn(String teamName) {
        return arena.getTeamSpawn(teamName);
    }

    public Location getTeamBed(String teamName) {
        return arena.getTeamBed(teamName);
    }

    public GamePlayer getGamePlayer(Player player) {
        return gamePlayers.get(player.getUniqueId());
    }

    public void checkForWinner() {
        if (state != GameState.PLAYING) return;

        List<Team> aliveTeams = new ArrayList<>();
        for (Team team : teams) {
            // Check if team has active players
             boolean hasPlayers = false;
             for (UUID uuid : team.getPlayers()) {
                 GamePlayer gp = gamePlayers.get(uuid);
                 if (gp != null && !gp.isEliminated()) {
                     hasPlayers = true;
                     break;
                 }
             }
             if (hasPlayers) {
                 aliveTeams.add(team);
             }
        }

        if (aliveTeams.size() == 1) {
            broadcast(ChatColor.GOLD + "" + ChatColor.BOLD + "GAME OVER! " + aliveTeams.get(0).getColor() + aliveTeams.get(0).getName() + " Team wins!");
            endGame();
        } else if (aliveTeams.isEmpty()) {
            // Should not happen usually
            broadcast(ChatColor.RED + "Draw!");
            endGame();
        }
    }
}
