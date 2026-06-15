package me.blackmarket.blackmarket.commands;

import me.blackmarket.blackmarket.Blackmarket;
import me.blackmarket.blackmarket.Utilities.BlackMarketManager;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class AdminCommands implements CommandExecutor {

    private final Blackmarket plugin;
    private final BlackMarketManager bmManager;

    public AdminCommands(Blackmarket plugin) {
        this.plugin = plugin;
        this.bmManager = new BlackMarketManager(plugin);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("op")) {
            sender.sendMessage(plugin.colorize("&cYou don't have permission to execute this command."));
            return true;
        }

        if (command.getName().equalsIgnoreCase("bmfstart") || command.getName().equalsIgnoreCase("bmstart")) {
            bmManager.restockBM();
            Bukkit.broadcastMessage(" ");
            Bukkit.broadcastMessage(plugin.colorize("  &8[&4&lʙʟᴀᴄᴋ ᴍᴀʀᴋᴇᴛ&8] » &fAn illegal shipment has arrived!"));
            Bukkit.broadcastMessage(plugin.colorize("  &7Check &e/bm &7to see the current contraband."));
            Bukkit.broadcastMessage(" ");

            Bukkit.getOnlinePlayers().forEach(p -> p.playSound(p.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 0.5f, 0.5f));
        }

        else if (command.getName().equalsIgnoreCase("bmfstop") || command.getName().equalsIgnoreCase("bmstop")) {
            plugin.setBmActive(false);
            plugin.getBmItems().clear();
            plugin.getBmStock().clear();

            Bukkit.broadcastMessage(" ");
            Bukkit.broadcastMessage(plugin.colorize("  &8[&4&lʙʟᴀᴄᴋ ᴍᴀʀᴋᴇᴛ&8] » &7The market has been &cclosed &7forcefully!"));
            Bukkit.broadcastMessage(" ");

            Bukkit.getOnlinePlayers().forEach(p -> p.playSound(p.getLocation(), Sound.BLOCK_ANVIL_LAND, 0.5f, 1.0f));
        }
        return true;
    }
}