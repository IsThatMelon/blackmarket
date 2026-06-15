package me.blackmarket.blackmarket.commands;

import me.blackmarket.blackmarket.Blackmarket;
import me.blackmarket.blackmarket.Utilities.BlackMarketManager;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class BlackMarketCommand implements CommandExecutor {

    private final Blackmarket plugin;
    private final BlackMarketManager bmManager;

    public BlackMarketCommand(Blackmarket plugin) {
        this.plugin = plugin;
        this.bmManager = new BlackMarketManager(plugin);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can view the Black Market.");
            return true;
        }

        player.playSound(player.getLocation(), Sound.BLOCK_CHEST_OPEN, 0.5f, 1.0f);
        bmManager.openBlackMarket(player);
        return true;
    }
}