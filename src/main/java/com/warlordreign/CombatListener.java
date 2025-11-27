package com.warlordreign;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Arrays;
import java.util.UUID;

public class CombatListener implements Listener {
    private final WarlordReign plugin;
    private final String GUI_TITLE = "§4§lFATE OF THE FALLEN";

    public CombatListener(WarlordReign plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        Player player = (Player) event.getEntity();

        if (player.getHealth() - event.getFinalDamage() <= 0) {
            SlaveData data = plugin.getSlaveManager().getSlaveData(player.getUniqueId());
            if (data.isDowned()) return; // Already downed, let them die or handle differently

            event.setCancelled(true);
            player.setHealth(1.0);
            setDownedState(player, data);
        }
    }

    private void setDownedState(Player player, SlaveData data) {
        data.setDowned(true);
        player.setSwimming(true); // Force crawling animation (1.14+)
        player.sendMessage("§c§lYOU ARE DOWNED! §7You will bleed out in 60 seconds.");
        player.sendTitle("§c§lDOWNED", "§7Crawl away or beg for mercy...", 10, 70, 20);

        // Start Bleed Out Runnable
        BukkitRunnable bleedOut = new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (!player.isOnline() || !data.isDowned()) {
                    this.cancel();
                    return;
                }

                if (ticks >= 60) { // 60 seconds
                    player.setHealth(0); // Kill them
                    data.setDowned(false);
                    this.cancel();
                } else {
                    player.damage(0.01); // Small tick damage effect or red tint
                    // Could add particle effects here
                }
                ticks++;
            }
        };
        // Run every 20 ticks (1 second)
        data.setBleedOutTask(bleedOut.runTaskTimer(plugin, 20L, 20L));
    }

    @EventHandler
    public void onInteract(PlayerInteractEntityEvent event) {
        if (!(event.getRightClicked() instanceof Player)) return;
        Player target = (Player) event.getRightClicked();
        SlaveData targetData = plugin.getSlaveManager().getSlaveData(target.getUniqueId());

        if (targetData.isDowned()) {
            openFateGui(event.getPlayer(), target);
        }
    }

    private void openFateGui(Player master, Player victim) {
        Inventory gui = Bukkit.createInventory(null, 9, GUI_TITLE);

        ItemStack killItem = new ItemStack(Material.REDSTONE_BLOCK);
        ItemMeta killMeta = killItem.getItemMeta();
        killMeta.setDisplayName("§c§lKILL");
        killMeta.setLore(Arrays.asList("§7Execute the victim.", "§7Grants loot + lightning effect."));
        killItem.setItemMeta(killMeta);

        ItemStack enslaveItem = new ItemStack(Material.CHAIN);
        ItemMeta enslaveMeta = enslaveItem.getItemMeta();
        enslaveMeta.setDisplayName("§b§lENSLAVE");
        enslaveMeta.setLore(Arrays.asList("§7Revive and enslave.", "§7They become your property."));
        enslaveItem.setItemMeta(enslaveMeta);

        gui.setItem(2, killItem);
        gui.setItem(6, enslaveItem);

        // Store the victim UUID in the inventory holder or a map if needed,
        // but for simplicity we can assume the clicking player knows who they clicked if only one GUI is open.
        // Better approach: Use a custom Holder or Map. For now, we'll store UUID in a hidden way or just handle logic.
        // Let's use a temporary map in this listener or putting UUID in the ItemMeta (hidden).
        // Actually, let's just create a holder class.

        master.openInventory(gui);
        plugin.getSlaveManager().setInteractionTarget(master.getUniqueId(), victim.getUniqueId());
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().equals(GUI_TITLE)) return;
        event.setCancelled(true);

        Player master = (Player) event.getWhoClicked();
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) return;

        UUID victimId = plugin.getSlaveManager().getInteractionTarget(master.getUniqueId());
        if (victimId == null) {
            master.closeInventory();
            return;
        }

        Player victim = Bukkit.getPlayer(victimId);
        if (victim == null || !victim.isOnline()) {
            master.sendMessage("§cPlayer is no longer online.");
            master.closeInventory();
            return;
        }

        SlaveData victimData = plugin.getSlaveManager().getSlaveData(victimId);
        if (!victimData.isDowned()) {
             master.sendMessage("§cPlayer is no longer downed.");
             master.closeInventory();
             return;
        }

        if (clicked.getType() == Material.REDSTONE_BLOCK) { // KILL
            master.closeInventory();
            victim.setHealth(0); // Kill
            victim.getWorld().strikeLightningEffect(victim.getLocation());
            master.sendMessage("§cYou executed " + victim.getName() + ".");
            victimData.setDowned(false); // Reset state
        } else if (clicked.getType() == Material.CHAIN) { // ENSLAVE
            master.closeInventory();
            plugin.getSlaveManager().enslave(victim, master);
            victim.setHealth(victim.getMaxHealth() * 0.2); // 20% HP
            master.setHealth(master.getMaxHealth()); // Heal Master

            // Register relationship is done in enslave method
        }

        plugin.getSlaveManager().removeInteractionTarget(master.getUniqueId());
    }
}
