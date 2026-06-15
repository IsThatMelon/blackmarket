package me.blackmarket.blackmarket;

import me.blackmarket.blackmarket.commands.AdminCommands;
import me.blackmarket.blackmarket.commands.BlackMarketCommand;
import me.blackmarket.blackmarket.EventListeners.GameListeners;
import me.blackmarket.blackmarket.EventListeners.InventoryListeners;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public final class Blackmarket extends JavaPlugin {

    private static Blackmarket instance;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    private boolean bmActive = false;
    private long nextRestockTime = 0;
    private final List<ItemStack> bmItems = new ArrayList<>();
    private final List<Integer> bmStock = new ArrayList<>();
    private final Map<UUID, UUID> activeSessions = new HashMap<>();
    private final Map<UUID, Long> shadowCooldowns = new HashMap<>();
    private final Map<UUID, Long> dashCooldowns = new HashMap<>();

    public NamespacedKey lifeThreadKey;

    @Override
    public void onEnable() {
        instance = this;
        lifeThreadKey = new NamespacedKey(this, "life_thread");

        Objects.requireNonNull(getCommand("blackmarket")).setExecutor(new BlackMarketCommand(this));
        Objects.requireNonNull(getCommand("bmfstart")).setExecutor(new AdminCommands(this));
        Objects.requireNonNull(getCommand("bmfstop")).setExecutor(new AdminCommands(this));

        getServer().getPluginManager().registerEvents(new GameListeners(this), this);
        getServer().getPluginManager().registerEvents(new InventoryListeners(this), this);

        Bukkit.getScheduler().runTaskTimer(this, this::runLifeThreadCheck, 0L, 40L);
    }

    @Override
    public void onDisable() {
    }

    private void runLifeThreadCheck() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            ItemStack offhand = player.getInventory().getItemInOffHand();
            AttributeInstance maxHealthAttr = player.getAttribute(Attribute.MAX_HEALTH);
            if (maxHealthAttr == null) continue;

            boolean holdingLifeThread = offhand.getType() == Material.TOTEM_OF_UNDYING &&
                    offhand.getItemMeta() != null &&
                    offhand.getItemMeta().getPersistentDataContainer().has(lifeThreadKey);

            if (holdingLifeThread) {
                if (maxHealthAttr.getBaseValue() == 10.0) {
                    maxHealthAttr.setBaseValue(12.0);
                }
            } else {
                if (maxHealthAttr.getBaseValue() == 12.0) {
                    maxHealthAttr.setBaseValue(10.0);
                }
            }
        }
    }

    public String colorize(String input) {
        if (input == null) return "";

        // 1. Manually map standard legacy codes to clean modern tag alternatives
        String modernInput = input
                .replace("&0", "<black>")
                .replace("&1", "<dark_blue>")
                .replace("&2", "<dark_green>")
                .replace("&3", "<dark_aqua>")
                .replace("&4", "<dark_red>")
                .replace("&5", "<dark_purple>")
                .replace("&6", "<gold>")
                .replace("&7", "<gray>")
                .replace("&8", "<dark_gray>")
                .replace("&9", "<blue>")
                .replace("&a", "<green>")
                .replace("&b", "<aqua>")
                .replace("&c", "<red>")
                .replace("&d", "<light_purple>")
                .replace("&e", "<yellow>")
                .replace("&f", "<white>")
                .replace("&l", "<bold>")
                .replace("&m", "<strikethrough>")
                .replace("&n", "<underline>")
                .replace("&o", "<italic>")
                .replace("&r", "<reset>");

        // 2. Automatically repair config double-hash typos like <##424242> into <#424242>
        modernInput = modernInput.replaceAll("<##([A-Fa-f0-9]{6})>", "<#$1>");

        // 3. Complete structural processing via the Adventure API
        return LegacyComponentSerializer.legacySection().serialize(miniMessage.deserialize(modernInput));
    }

    public static Blackmarket getInstance() { return instance; }
    public boolean isBmActive() { return bmActive; }
    public void setBmActive(boolean bmActive) { this.bmActive = bmActive; }
    public long getNextRestockTime() { return nextRestockTime; }
    public void setNextRestockTime(long nextRestockTime) { this.nextRestockTime = nextRestockTime; }
    public List<ItemStack> getBmItems() { return bmItems; }
    public List<Integer> getBmStock() { return bmStock; }
    public Map<UUID, UUID> getActiveSessions() { return activeSessions; }
    public Map<UUID, Long> getShadowCooldowns() { return shadowCooldowns; }
    public Map<UUID, Long> getDashCooldowns() { return dashCooldowns; }
}