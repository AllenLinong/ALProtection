package com.example.preventspawnegg;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;

public final class PreventSpawnerEggPlugin extends JavaPlugin implements Listener, CommandExecutor {

    private File languageFile;
    private FileConfiguration language;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResource("language.yml", false);
        loadLanguage();
        getServer().getPluginManager().registerEvents(this, this);
        if (getCommand("preventspawnegg") != null) {
            getCommand("preventspawnegg").setExecutor(this);
        }
        getLogger().info("PreventSpawnerEgg 已启用，Folia 支持已开启。");
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (!getConfig().getBoolean(\u0022settings.enabled\u0022, true)) {
            return;
        }
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (event.getClickedBlock() == null || event.getClickedBlock().getType() != Material.SPAWNER) {
            return;
        }

        Player player = event.getPlayer();
        if (isBypassAllowed(player)) {
            return;
        }

        ItemStack item = event.getItem();
        if (item == null || !isSpawnEgg(item.getType())) {
            return;
        }

        event.setCancelled(true);
        event.setUseInteractedBlock(PlayerInteractEvent.Result.DENY);
        event.setUseItemInHand(PlayerInteractEvent.Result.DENY);
        sendMessage(player, "blocked");
    }

    private boolean isBypassAllowed(Player player) {
        return getConfig().getBoolean("settings.bypass-enabled", false)
                && player.hasPermission(getConfig().getString(
                "settings.bypass-permission", "preventspawnegg.bypass"));
    }

    private boolean isSpawnEgg(Material material) {
        return material.name().endsWith("_SPAWN_EGG");
    }

    private void loadLanguage() {
        languageFile = new File(getDataFolder(), "language.yml");
        language = YamlConfiguration.loadConfiguration(languageFile);
    }

    private void sendMessage(CommandSender sender, String key) {
        String prefix = language.getString("messages.prefix", "");
        String message = language.getString("messages." + key, "");
        sender.sendMessage(color(prefix + message));
    }

    private String color(String message) {
        return ChatColor.translateAlternateColorCodes('&', message);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("preventspawnegg.admin")) {
            sendMessage(sender, "no-permission");
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            loadLanguage();
            sendMessage(sender, "reloaded");
            return true;
        }
        sendMessage(sender, "usage");
        return true;
    }

    @Override
    public void onDisable() {
        getLogger().info("PreventSpawnerEgg 已关闭。");
    }
}
