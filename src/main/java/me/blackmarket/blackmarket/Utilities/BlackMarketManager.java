package me.blackmarket.blackmarket.Utilities;

import me.blackmarket.blackmarket.Blackmarket;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;
import java.util.concurrent.TimeUnit;

public class BlackMarketManager {

    private final Blackmarket plugin;
    private final Random random = new Random();

    public BlackMarketManager(Blackmarket plugin) {
        this.plugin = plugin;
    }

    public void openBlackMarket(Player player) {
        UUID sessionID = UUID.randomUUID();
        plugin.getActiveSessions().put(player.getUniqueId(), sessionID);

        String title = plugin.colorize("<##424242>ʙʟᴀᴄᴋ ᴍᴀʀᴋᴇᴛ");
        Inventory gui = Bukkit.createInventory(null, 36, title);
        long now = System.currentTimeMillis();
        long waited = now - plugin.getNextRestockTime();

        long cooldownMillis = TimeUnit.MINUTES.toMillis(150);
        long restockMillis = TimeUnit.MINUTES.toMillis(30);

        ItemStack dark = createFrameItem(Material.BLACK_STAINED_GLASS_PANE, " ");
        ItemStack hidden = createFrameItem(Material.GRAY_STAINED_GLASS_PANE, "&8ᴄᴏɴᴛʀᴀʙᴀɴᴅ...");

        Map<Integer, ItemStack> revealMap = new HashMap<>();

        if (!plugin.isBmActive()) {
            if (waited >= cooldownMillis) {
                restockBM();
                openBlackMarket(player);
                return;
            } else {
                long remaining = cooldownMillis - waited;
                ItemStack locked = createFrameItem(Material.CLOCK, "<##FF5555>&lʟᴏᴄᴋᴇᴅ <##AAAAAA>[ʙʟᴀᴄᴋ ᴍᴀʀᴋᴇᴛ]");
                ItemMeta meta = locked.getItemMeta();
                meta.setLore(Arrays.asList(
                        plugin.colorize("<##AAAAAA>The blackmarket does not have"),
                        plugin.colorize("<##AAAAAA>anything to offer currently."),
                        " ",
                        plugin.colorize("<##FFFFFF>Check in <##FFFF55>" + formatMillis(remaining))
                ));
                locked.setItemMeta(meta);
                revealMap.put(13, locked);
            }
        } else {
            long remainingActive = restockMillis - waited;
            if (remainingActive <= 0) {
                plugin.setBmActive(false);
                plugin.getBmItems().clear();
                Bukkit.broadcastMessage(" ");
                Bukkit.broadcastMessage(plugin.colorize("  &8[&4&lʙʟᴀᴄᴋ ᴍᴀʀᴋᴇᴛ&8] » &7The smuggler has left the area..."));
                Bukkit.broadcastMessage(" ");
                Bukkit.getOnlinePlayers().forEach(p -> {
                    if (p.getOpenInventory().getTitle().equals(title)) p.closeInventory();
                    p.playSound(p.getLocation(), Sound.ENTITY_WITCH_CELEBRATE, 0.5f, 0.8f);
                });
                return;
            }

            ItemStack clockItem = createFrameItem(Material.CLOCK, "<##FFFF55>&lᴛɪᴍᴇ ʀᴇᴍᴀɪɴɪɴɢ");
            ItemMeta cm = clockItem.getItemMeta();
            cm.setLore(Arrays.asList(plugin.colorize("&7This market will vanish in:"), plugin.colorize("&f" + formatMillis(remainingActive))));
            clockItem.setItemMeta(cm);
            gui.setItem(4, clockItem);

            int slotIdx = 10;
            for (int i = 0; i < plugin.getBmItems().size(); i++) {
                ItemStack baseItem = plugin.getBmItems().get(i).clone();
                int stock = plugin.getBmStock().get(i);

                if (stock > 0) {
                    ItemMeta meta = baseItem.getItemMeta();
                    List<String> lore = meta.hasLore() ? meta.getLore() : new ArrayList<>();
                    lore.add(plugin.colorize("&8Stock: &e" + stock));
                    meta.setLore(lore);
                    baseItem.setItemMeta(meta);
                    revealMap.put(slotIdx, baseItem);
                } else {
                    revealMap.put(slotIdx, createFrameItem(Material.BARRIER, "&c&lᴏᴜᴛ ᴏꜰ ꜱᴛᴏᴄᴋ"));
                }
                slotIdx++;
                if (slotIdx == 14) slotIdx = 19;
            }
        }

        player.openInventory(gui);
        player.playSound(player.getLocation(), Sound.BLOCK_ENDER_CHEST_OPEN, 0.65f, 0.9f);

        int[] backgroundSlots = {0,1,2,3,5,6,7,8,9,17,18,26,27,28,29,30,31,32,33,34,35};
        for (int slot : backgroundSlots) gui.setItem(slot, dark);
        revealMap.keySet().forEach(slot -> gui.setItem(slot, hidden));

        new BukkitRunnable() {
            int step = 0;
            @Override
            public void run() {
                if (!validateSession(player, title, sessionID)) { cancel(); return; }

                ItemStack flash = createFrameItem(Material.WHITE_STAINED_GLASS_PANE, " ");
                ItemStack light = createFrameItem(Material.LIGHT_GRAY_STAINED_GLASS_PANE, " ");

                switch (step) {
                    case 0 -> { updateSlots(gui, flash, 0, 9, 18, 27); player.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_HIT, 0.45f, 0.8f); }
                    case 1 -> { updateSlots(gui, light, 0, 9, 18, 27); updateSlots(gui, flash, 1, 28); player.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_HIT, 0.45f, 0.9f); }
                    case 2 -> { updateSlots(gui, light, 1, 28); updateSlots(gui, flash, 2, 29); player.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_HIT, 0.45f, 1.0f); }
                    case 3 -> { updateSlots(gui, light, 2, 29); updateSlots(gui, flash, 3, 30); player.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_HIT, 0.45f, 1.08f); }
                    case 4 -> { updateSlots(gui, light, 3, 30); updateSlots(gui, flash, 31); player.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_HIT, 0.45f, 1.16f); }
                    case 5 -> { updateSlots(gui, light, 31); updateSlots(gui, flash, 5, 32); player.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_HIT, 0.45f, 1.24f); }
                    case 6 -> { updateSlots(gui, light, 5, 32); updateSlots(gui, flash, 6, 33); player.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_HIT, 0.45f, 1.32f); }
                    case 7 -> { updateSlots(gui, light, 6, 33); updateSlots(gui, flash, 7, 34); player.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_HIT, 0.45f, 1.4f); }
                    case 8 -> { updateSlots(gui, light, 7, 34); updateSlots(gui, flash, 8, 17, 26, 35); player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.55f); }
                    case 9 -> { updateSlots(gui, light, 8, 17, 26, 35); animateRevealItems(player, gui, revealMap, title, sessionID); cancel(); }
                }
                step++;
            }
        }.runTaskTimer(plugin, 1L, 2L);
    }

    private void animateRevealItems(Player player, Inventory gui, Map<Integer, ItemStack> items, String title, UUID sessionID) {
        new BukkitRunnable() {
            final List<Integer> slots = new ArrayList<>(items.keySet());
            int index = 0;

            @Override
            public void run() {
                if (!validateSession(player, title, sessionID) || index >= slots.size()) { cancel(); startBorderFlashing(player, gui, title, sessionID); return; }
                int currentSlot = slots.get(index);
                gui.setItem(currentSlot, createFrameItem(Material.WHITE_STAINED_GLASS_PANE, " "));
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.35f, 1.0f + (index * 0.1f));

                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    if (validateSession(player, title, sessionID)) {
                        gui.setItem(currentSlot, items.get(currentSlot));
                        player.playSound(player.getLocation(), Sound.ENTITY_ITEM_FRAME_ADD_ITEM, 0.5f, 1.0f + (index * 0.1f));
                    }
                }, 2L);
                index++;
            }
        }.runTaskTimer(plugin, 0L, 4L);
    }

    private void startBorderFlashing(Player player, Inventory gui, String title, UUID sessionID) {
        player.playSound(player.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 0.35f, 1.8f);
        List<ItemStack> borders = Arrays.asList(
                createFrameItem(Material.BLACK_STAINED_GLASS_PANE, " "),
                createFrameItem(Material.GRAY_STAINED_GLASS_PANE, " "),
                createFrameItem(Material.LIGHT_GRAY_STAINED_GLASS_PANE, " "),
                createFrameItem(Material.WHITE_STAINED_GLASS_PANE, " ")
        );
        int[] borderSlots = {0,1,2,3,5,6,7,8,9,17,18,26,27,28,29,30,31,32,33,34,35};

        new BukkitRunnable() {
            int cycle = 0;
            @Override
            public void run() {
                if (!validateSession(player, title, sessionID)) { cancel(); return; }
                ItemStack currentTone = borders.get(cycle % borders.size());
                for (int slot : borderSlots) {
                    gui.setItem(slot, currentTone);
                }
                cycle++;
            }
        }.runTaskTimer(plugin, 0L, 6L);
    }

    public void restockBM() {
        plugin.setBmActive(true);
        plugin.setNextRestockTime(System.currentTimeMillis());
        plugin.getBmItems().clear();
        plugin.getBmStock().clear();

        while (plugin.getBmItems().isEmpty()) {
            if (random.nextDouble() <= 0.45) {
                ItemStack sword = new ItemStack(Material.NETHERITE_SWORD);
                sword.addUnsafeEnchantment(Enchantment.SHARPNESS, 5);
                sword.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
                sword.addUnsafeEnchantment(Enchantment.MENDING, 1);
                ItemMeta m = sword.getItemMeta();
                m.setDisplayName(plugin.colorize("<##FF0000>&lꜱʜᴀᴅᴏᴡ ʙʟᴀᴅᴇ"));
                m.addItemFlags(ItemFlag.HIDE_ENCHANTS);
                m.setLore(Arrays.asList(plugin.colorize("<##A0A0A0>[ʙʟᴀᴄᴋ ᴍᴀʀᴋᴇᴛ]"), "", plugin.colorize("&fꜱʜᴀʀᴘɴᴇꜱꜱ ᴠ"), plugin.colorize("&fᴜɴʙʀᴇᴀᴋɪɴɢ ɪɪɪ"), plugin.colorize("&fᴍᴇɴᴅɪɴɢ"), "", plugin.colorize("&8Status: <##CCAA0D>ᴇᴘɪᴄ"), "", plugin.colorize("&fʀɪɢʜᴛ-ᴄʟɪᴄᴋ: &7ʙʟᴀꜱᴛꜱ ᴇɴᴇᴍɪᴇꜱ ᴀᴡᴀʏ"), "", plugin.colorize("&6ᴘʀɪᴄᴇ: 42 ᴊᴜɴɢʟᴇ ᴛᴏᴋᴇɴꜱ [ɪɪ]")));
                sword.setItemMeta(m);
                plugin.getBmItems().add(sword);
                plugin.getBmStock().add(random.nextInt(2) + 1);
            }
            if (random.nextDouble() <= 0.65) {
                ItemStack totem = new ItemStack(Material.TOTEM_OF_UNDYING);
                ItemMeta m = totem.getItemMeta();
                m.getPersistentDataContainer().set(plugin.lifeThreadKey, org.bukkit.persistence.PersistentDataType.BYTE, (byte) 1);
                m.setDisplayName(plugin.colorize("<##00FF00>&lʟɪꜰᴇ ᴛʜʀᴇᴀᴅ"));
                m.setLore(Arrays.asList(plugin.colorize("<##A0A0A0>[ʙʟᴀᴄᴋ ᴍᴀʀᴋᴇᴛ]"), "", plugin.colorize("&fᴠɪᴛᴀʟɪᴛʏ ɪɪ"), "", plugin.colorize("&8Status: <##55FF55>ʀᴀʀᴇ"), "", plugin.colorize("&fɪɴᴄʀᴇᴀꜱᴇꜱ ᴍᴀx ʜᴇᴀʟᴛʜ ʙʏ +2 ʜᴇᴀʀᴛꜱ"), "", plugin.colorize("&6ᴘʀɪᴄᴇ: 22 ᴊᴜɴɢʟᴇ ᴛᴏᴋᴇɴꜱ [ɪɪ]")));
                totem.setItemMeta(m);
                plugin.getBmItems().add(totem);
                plugin.getBmStock().add(random.nextInt(3) + 1);
            }
            if (random.nextDouble() <= 0.45) {
                ItemStack melon = new ItemStack(Material.DIAMOND_SWORD);
                melon.addUnsafeEnchantment(Enchantment.SHARPNESS, 5);
                melon.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
                melon.addUnsafeEnchantment(Enchantment.MENDING, 1);
                ItemMeta m = melon.getItemMeta();
                m.setDisplayName(plugin.colorize("&a&lᴍᴇʟᴏɴ ꜱᴡᴏʀᴅ"));
                m.addItemFlags(ItemFlag.HIDE_ENCHANTS);
                m.setLore(Arrays.asList(plugin.colorize("&7Sharpness V"), plugin.colorize("&7Unbreaking III"), plugin.colorize("&7Mending"), "", plugin.colorize("&e&l⚡ ꜱᴛʀɪᴋᴇ &8(15%)"), "", plugin.colorize("&8Status: <##CCAA0D>ᴇᴘɪᴄ"), "", plugin.colorize("&6ᴘʀɪᴄᴇ: 24 ᴊᴜɴɢʟᴇ ᴛᴏᴋᴇɴꜱ [ɪɪ]")));
                melon.setItemMeta(m);
                plugin.getBmItems().add(melon);
                plugin.getBmStock().add(random.nextInt(3) + 1);
            }
            if (random.nextDouble() <= 0.20) {
                ItemStack dash = new ItemStack(Material.DIAMOND_SWORD);
                dash.addUnsafeEnchantment(Enchantment.SHARPNESS, 5);
                dash.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
                dash.addUnsafeEnchantment(Enchantment.MENDING, 1);
                ItemMeta m = dash.getItemMeta();
                m.setDisplayName(plugin.colorize("&f&lᴅᴀꜱʜ ꜱᴡᴏʀᴅ"));
                m.addItemFlags(ItemFlag.HIDE_ENCHANTS);
                m.setLore(Arrays.asList(plugin.colorize("<##A0A0A0>[ʙʟᴀᴄᴋ ᴍᴀʀᴋᴇᴛ]"), "", plugin.colorize("&fꜱʜᴀʀᴘɴᴇꜱꜱ ᴠ"), plugin.colorize("&fᴜɴʙʀᴇᴀᴋɪɴɢ ɪɪɪ"), plugin.colorize("&fᴍᴇɴᴅɪɴɢ"), "", plugin.colorize("&8Status: <##FFAA00>ʟᴇɢᴇɴᴅᴀʀʏ"), "", plugin.colorize("&fʀɪɢʜᴛ-ᴄʟɪᴄᴋ: &7ᴅᴀꜱʜ ғᴏʀᴡᴀʀᴅ"), "", plugin.colorize("&6ᴘʀɪᴄᴇ: 54 ᴊᴜɴɢʟᴇ ᴛᴏᴋᴇɴꜱ [ɪɪ]")));
                dash.setItemMeta(m);
                plugin.getBmItems().add(dash);
                plugin.getBmStock().add(random.nextInt(3) + 1);
            }
        }
    }

    private boolean validateSession(Player p, String title, UUID id) {
        return p.isOnline() && p.getOpenInventory().getTitle().equals(title) && id.equals(plugin.getActiveSessions().get(p.getUniqueId()));
    }

    private void updateSlots(Inventory inv, ItemStack item, int... slots) {
        for (int s : slots) inv.setItem(s, item);
    }

    private ItemStack createFrameItem(Material mat, String name) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(plugin.colorize(name));
            item.setItemMeta(meta);
        }
        return item;
    }

    private String formatMillis(long ms) {
        long secs = ms / 1000;
        long mins = secs / 60;
        long hrs = mins / 60;
        if (hrs > 0) return hrs + "h " + (mins % 60) + "m";
        if (mins > 0) return mins + "m " + (secs % 60) + "s";
        return secs + "s";
    }
}