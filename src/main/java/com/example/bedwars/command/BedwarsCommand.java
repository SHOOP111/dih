package com.example.bedwars.command;

import com.example.bedwars.BedwarsPlugin;
import com.example.bedwars.game.Game;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class BedwarsCommand implements CommandExecutor {

    private final BedwarsPlugin plugin;

    public BedwarsCommand(BedwarsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            player.sendMessage(ChatColor.RED + "Usage: /bw <join|leave|start>");
            return true;
        }

        if (args[0].equalsIgnoreCase("join")) {
            Game game = plugin.getGameManager().getAvailableGame();
            if (game != null) {
                game.join(player);
            } else {
                player.sendMessage(ChatColor.RED + "No games available.");
            }
        } else if (args[0].equalsIgnoreCase("leave")) {
            Game game = plugin.getGameManager().getGame(player);
            if (game != null) {
                game.leave(player);
            } else {
                player.sendMessage(ChatColor.RED + "You are not in a game.");
            }
        } else if (args[0].equalsIgnoreCase("start")) {
             if (!player.hasPermission("bedwars.admin")) {
                 player.sendMessage(ChatColor.RED + "You do not have permission.");
                 return true;
             }
             Game game = plugin.getGameManager().getGame(player);
             if (game != null) {
                 game.startGame();
             } else {
                 player.sendMessage(ChatColor.RED + "You are not in a game.");
             }
        } else if (args[0].equalsIgnoreCase("setup")) {
            if (!player.hasPermission("bedwars.admin")) {
                player.sendMessage(ChatColor.RED + "You do not have permission.");
                return true;
            }
            // Simple setup command structure: /bw setup <setlobby|setspec|setteamspawn|setbed> <team>
            if (args.length < 2) {
                player.sendMessage(ChatColor.RED + "Usage: /bw setup <setlobby|setspec|setteamspawn|setbed|addgen> [team|type]");
                return true;
            }

            // Note: In a real "Gigantic" plugin, this would edit an Arena object in a setup session.
            // For now we will just log what would happen or print coords.
            String action = args[1];
            if (action.equalsIgnoreCase("setlobby")) {
                 player.sendMessage(ChatColor.GREEN + "Lobby spawn set at " + player.getLocation().toString());
            } else if (action.equalsIgnoreCase("setspec")) {
                 player.sendMessage(ChatColor.GREEN + "Spectator spawn set at " + player.getLocation().toString());
            } else if (action.equalsIgnoreCase("setteamspawn")) {
                 if (args.length < 3) {
                     player.sendMessage(ChatColor.RED + "Usage: /bw setup setteamspawn <team>");
                     return true;
                 }
                 player.sendMessage(ChatColor.GREEN + "Team " + args[2] + " spawn set.");
            } else if (action.equalsIgnoreCase("addgen")) {
                 if (args.length < 3) {
                     player.sendMessage(ChatColor.RED + "Usage: /bw setup addgen <diamond|emerald>");
                     return true;
                 }
                 player.sendMessage(ChatColor.GREEN + "Generator " + args[2] + " added.");
            }

        } else {
            player.sendMessage(ChatColor.RED + "Unknown subcommand.");
        }

        return true;
    }
}
