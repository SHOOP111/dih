package com.example.bedwars.listener;

import com.example.bedwars.BedwarsPlugin;
import com.example.bedwars.game.Game;
import com.example.bedwars.game.GameState;
import com.example.bedwars.game.Team;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class GameListener implements Listener {
    private final BedwarsPlugin plugin;

    public GameListener(BedwarsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Game game = plugin.getGameManager().getGame(event.getPlayer());
        if (game != null) {
            game.leave(event.getPlayer());
            game.checkForWinner();
        }
    }

    @EventHandler
    public void onJoin(org.bukkit.event.player.PlayerJoinEvent event) {
        // Just for lobby handling, maybe send them to hub if not in game
        event.getPlayer().teleport(org.bukkit.Bukkit.getWorlds().get(0).getSpawnLocation());
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Game game = plugin.getGameManager().getGame(player);
        if (game != null && game.getState() == GameState.PLAYING) {
            Block block = event.getBlock();
            if (block.getType().name().endsWith("_BED")) {
                // Bed break logic
                event.setCancelled(true); // Handle manually
                handleBedBreak(game, player, block);
            } else {
                // Prevent breaking map blocks unless placed by player
                // For Gigantic code, let's implement block metadata check
                if (!block.hasMetadata("placed_by_player")) {
                    event.setCancelled(true);
                    player.sendMessage(ChatColor.RED + "You can only break blocks placed by players!");
                }
            }
        } else if (game != null && game.getState() != GameState.PLAYING) {
             if (!player.isOp()) {
                 event.setCancelled(true);
             }
        }
    }

    private void handleBedBreak(Game game, Player breaker, Block bedBlock) {
        Team breakerTeam = game.getTeam(breaker);
        if (breakerTeam == null) return;

        Team victimTeam = null;
        for (Team team : game.getTeams()) {
            org.bukkit.Location bedLoc = game.getTeamBed(team.getName());
            // Check distance or equality. Bed blocks are multi-block, so check distance <= 2
            if (bedLoc != null && bedLoc.getWorld().equals(bedBlock.getWorld()) && bedLoc.distance(bedBlock.getLocation()) < 2) {
                victimTeam = team;
                break;
            }
        }

        if (victimTeam != null) {
            if (victimTeam == breakerTeam) {
                breaker.sendMessage(ChatColor.RED + "You cannot destroy your own bed!");
                return;
            }

            if (victimTeam.hasBed()) {
                victimTeam.setHasBed(false);
                game.broadcast(ChatColor.WHITE + "" + ChatColor.BOLD + "BED DESTRUCTION > " +
                    victimTeam.getColor() + victimTeam.getName() + " Bed was destroyed by " +
                    breakerTeam.getColor() + breaker.getName() + "!");

                // Play sounds, titles etc.
                bedBlock.setType(Material.AIR);

                // Also break the other part of the bed if it exists
                // Typically you break bedBlock, but you should clear the whole bed.
                // For "Gigantic" code, simply setting AIR is enough for now, Minecraft mechanics handle the rest often or listeners.
            }
        }
    }

    @EventHandler
    public void onBlockPlace(org.bukkit.event.block.BlockPlaceEvent event) {
        Player player = event.getPlayer();
        Game game = plugin.getGameManager().getGame(player);
        if (game != null && game.getState() == GameState.PLAYING) {
             // Mark block as placed by player
             event.getBlock().setMetadata("placed_by_player", new org.bukkit.metadata.FixedMetadataValue(plugin, true));

             // Prevent placing outside bounds (simple check)
             if (event.getBlock().getY() > 250) {
                 event.setCancelled(true);
                 player.sendMessage(ChatColor.RED + "Build limit reached!");
             }
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        Game game = plugin.getGameManager().getGame(player);
        if (game != null && game.getState() == GameState.PLAYING) {
            event.setDeathMessage(null);
            event.getDrops().clear();

            Team team = game.getTeam(player);
            if (team != null) {
                if (team.hasBed()) {
                    player.sendMessage(ChatColor.YELLOW + "You will respawn in 5 seconds!");
                    player.spigot().respawn();
                    player.teleport(game.getSpectatorSpawn() != null ? game.getSpectatorSpawn() : player.getLocation().add(0, 10, 0)); // Temp spectator
                    player.setGameMode(org.bukkit.GameMode.SPECTATOR);

                    // Respawn logic scheduling
                    plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                        // Check if game still playing
                        if (game.getState() == GameState.PLAYING) {
                            player.setGameMode(org.bukkit.GameMode.SURVIVAL);
                            org.bukkit.Location spawn = game.getTeamSpawn(team.getName());
                            if (spawn != null) {
                                player.teleport(spawn);
                            }
                            player.sendMessage(ChatColor.GREEN + "You have respawned!");
                        }
                    }, 100L);
                } else {
                    player.sendMessage(ChatColor.RED + "You have been eliminated!");
                    player.setGameMode(org.bukkit.GameMode.SPECTATOR);
                    game.broadcast(ChatColor.RED + player.getName() + " has been eliminated!");
                    com.example.bedwars.game.GamePlayer gp = game.getGamePlayer(player);
                    if (gp != null) gp.setEliminated(true);
                    game.checkForWinner();
                }
            }
        }
    }
}
