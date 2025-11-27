package com.warlordreign;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class EscapeRitual implements Listener {
    private final WarlordReign plugin;
    private final NamespacedKey keyId;
    private final Map<UUID, BukkitTask> escapeTasks = new HashMap<>();

    public EscapeRitual(WarlordReign plugin) {
        this.plugin = plugin;
        this.keyId = new NamespacedKey(plugin, "ghost_key");
        registerRecipe();
    }

    private void registerRecipe() {
        ItemStack ghostKey = new ItemStack(Material.TRIPWIRE_HOOK);
        ItemMeta meta = ghostKey.getItemMeta();
        meta.setDisplayName("§b§lGHOST KEY");
        meta.getPersistentDataContainer().set(keyId, PersistentDataType.BYTE, (byte) 1);
        ghostKey.setItemMeta(meta);

        ShapedRecipe recipe = new ShapedRecipe(keyId, ghostKey);
        recipe.shape(" N ", " D ", " D ");
        recipe.setIngredient('N', Material.NETHER_STAR);
        recipe.setIngredient('D', Material.DIAMOND_BLOCK);

        Bukkit.addRecipe(recipe);
    }

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent event) {
        if (!event.isSneaking()) {
            cancelEscape(event.getPlayer());
            return;
        }

        Player slave = event.getPlayer();
        SlaveData data = plugin.getSlaveManager().getSlaveData(slave.getUniqueId());

        if (!data.isEnslaved()) return;

        ItemStack hand = slave.getInventory().getItemInMainHand();
        if (isGhostKey(hand)) {
            startEscape(slave, data);
        }
    }

    private boolean isGhostKey(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(keyId, PersistentDataType.BYTE);
    }

    private void startEscape(Player slave, SlaveData data) {
        if (escapeTasks.containsKey(slave.getUniqueId())) return; // Already escaping

        Player master = Bukkit.getPlayer(data.getMasterId());

        // Initial Alert
        if (master != null) {
            master.sendTitle("§c⚠️ SLAVE ESCAPING ⚠️", "Coords: " + slave.getLocation().getBlockX() + ", " + slave.getLocation().getBlockZ(), 10, 70, 20);
        }
        slave.sendMessage("§e§lRITUAL STARTED... §7Hold still (Sneak) for 120s.");

        BukkitTask task = new BukkitRunnable() {
            int timeLeft = 120;

            @Override
            public void run() {
                if (!slave.isOnline() || !data.isEnslaved() || !slave.isSneaking() || !isGhostKey(slave.getInventory().getItemInMainHand())) {
                    cancelEscape(slave);
                    this.cancel();
                    return;
                }

                if (timeLeft % 10 == 0 && master != null) {
                     master.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent("§cSlave Escaping in " + timeLeft + "s! " + slave.getLocation().toVector().toString()));
                }

                slave.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent("§bBreaking Chains... " + timeLeft + "s"));

                if (timeLeft <= 0) {
                    // Success
                    plugin.getSlaveManager().free(slave);
                    slave.getInventory().setItemInMainHand(null); // Consume key
                    slave.sendMessage("§a§lFREEDOM! §7The chains are broken.");
                    slave.getWorld().strikeLightningEffect(slave.getLocation());
                    escapeTasks.remove(slave.getUniqueId());
                    this.cancel();
                }

                timeLeft--;
            }
        }.runTaskTimer(plugin, 0L, 20L);

        escapeTasks.put(slave.getUniqueId(), task);
    }

    private void cancelEscape(Player slave) {
        BukkitTask task = escapeTasks.remove(slave.getUniqueId());
        if (task != null) {
            task.cancel();
            slave.sendMessage("§cRitual Interrupted!");
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        Player player = (Player) event.getEntity();

        if (escapeTasks.containsKey(player.getUniqueId())) {
            cancelEscape(player);
            // Destroy key logic if wanted, prompts says "Key is destroyed" on interruption
            ItemStack hand = player.getInventory().getItemInMainHand();
            if (isGhostKey(hand)) {
                player.getInventory().setItemInMainHand(null);
                player.sendMessage("§cThe Ghost Key shattered!");
            }
        }
    }
}
