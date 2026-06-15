package me.blackmarket.blackmarket.EventListeners;

import me.blackmarket.blackmarket.Blackmarket;
import me.blackmarket.blackmarket.Utilities.BlackMarketManager;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class InventoryListeners implements Listener {

    private final Blackmarket plugin;

    public InventoryListeners(Blackmarket plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        String title = plugin.colorize("<##424242>ʙʟᴀᴄᴋ ᴍᴀʀᴋᴇᴛ");
        if (!event.getView().getTitle().equals(title)) return;

        event.setCancelled(true);
        if (event.getClickedInventory() == null || event.getClickedInventory().equals(event.getWhoClicked().getInventory())) return;

        Player player = (Player) event.getWhoClicked();
        if (!plugin.isBmActive()) return;

        int rawSlot = event.getSlot();
        int itemIndex = -1;

        if (rawSlot == 10) itemIndex = 0;
        else if (rawSlot == 11) itemIndex = 1;
        else if (rawSlot == 12) itemIndex = 2;
        else if (rawSlot == 13) itemIndex = 3;

        if (itemIndex == -1 || itemIndex >= plugin.getBmItems().size()) return;
        if (plugin.getBmStock().get(itemIndex) <= 0) {
            player.sendActionBar(plugin.colorize("&cᴏᴜᴛ ᴏꜰ sᴛᴏᴄᴋ"));
            return;
        }

        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR || !clickedItem.hasItemMeta()) return;

        String itemName = clickedItem.getItemMeta().getDisplayName();
        int price = 15;

        if (itemName.contains("ꜱʜᴀᴅᴏᴡ ʙʟᴀᴅᴇ")) price = 42;
        else if (itemName.contains("ʟɪꜰᴇ ᴛʜʀᴇᴀᴅ")) price = 22;
        else if (itemName.contains("ᴍᴇʟᴏɴ ꜱᴡᴏʀᴅ")) price = 24;
        else if (itemName.contains("ᴅᴀꜱʜ ꜱᴡᴏʀᴅ")) price = 54;

        int totalTokens = 0;
        String tokenIdentifier = plugin.colorize("&6ᴊᴜɴɢʟᴇ ᴛᴏᴋᴇɴ &8[&aɪɪ&8]");

        for (ItemStack invItem : player.getInventory().getContents()) {
            if (invItem != null && invItem.hasItemMeta() && invItem.getItemMeta().getDisplayName().equals(tokenIdentifier)) {
                totalTokens += invItem.getAmount();
            }
        }

        if (totalTokens >= price) {
            int remainingToRemove = price;
            ItemStack[] contents = player.getInventory().getContents();

            for (int i = 0; i < contents.length; i++) {
                ItemStack invItem = contents[i];
                if (invItem != null && invItem.hasItemMeta() && invItem.getItemMeta().getDisplayName().equals(tokenIdentifier)) {
                    if (invItem.getAmount() >= remainingToRemove) {
                        invItem.setAmount(invItem.getAmount() - remainingToRemove);
                        remainingToRemove = 0;
                    } else {
                        remainingToRemove -= invItem.getAmount();
                        contents[i] = null;
                    }
                }
                if (remainingToRemove <= 0) break;
            }
            player.getInventory().setContents(contents);

            int updatedStock = plugin.getBmStock().get(itemIndex) - 1;
            plugin.getBmStock().set(itemIndex, updatedStock);

            ItemStack rewardItem = plugin.getBmItems().get(itemIndex).clone();
            ItemMeta rewardMeta = rewardItem.getItemMeta();
            if (rewardMeta.hasLore()) {
                List<String> cleanLore = new ArrayList<>();
                for (String line : rewardMeta.getLore()) {
                    if (!line.contains("ᴘʀɪᴄᴇ:") && !line.contains("Stock:") && !line.contains("Status:")) {
                        cleanLore.add(line);
                    }
                }
                rewardMeta.setLore(cleanLore);
            }
            rewardItem.setItemMeta(rewardMeta);

            player.getInventory().addItem(rewardItem);
            player.sendActionBar(plugin.colorize("<##55FF55>ᴘᴜʀᴄʜᴀsᴇᴅ ɪʟʟᴇɢᴀʟ ɪᴛᴇᴍ"));
            player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.0f);

            new BlackMarketManager(plugin).openBlackMarket(player);
        } else {
            player.sendActionBar(plugin.colorize("&cʏᴏᴜ ɴᴇᴇᴅ " + price + " ᴊᴜɴɢʟᴇ ᴛᴏᴋᴇɴꜱ [ɪɪ]"));
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 1.0f);
        }
    }
}