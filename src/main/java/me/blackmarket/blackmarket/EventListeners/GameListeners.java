package me.blackmarket.blackmarket.EventListeners;

import me.blackmarket.blackmarket.Blackmarket;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.Random;
import java.util.concurrent.TimeUnit;

public class GameListeners implements Listener {

    private final Blackmarket plugin;
    private final Random random = new Random();

    public GameListeners(Blackmarket plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        ItemStack offhand = player.getInventory().getItemInOffHand();

        boolean holdingLifeThread = offhand.getType() == Material.TOTEM_OF_UNDYING &&
                offhand.getItemMeta() != null &&
                offhand.getItemMeta().getPersistentDataContainer().has(plugin.lifeThreadKey);

        if (!holdingLifeThread) {
            AttributeInstance maxHealthAttr = player.getAttribute(Attribute.MAX_HEALTH);
            if (maxHealthAttr != null) {
                maxHealthAttr.setBaseValue(10.0);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (event.isCancelled()) return;

        if (!(event.getDamager() instanceof Player attacker)) return;
        if (!(event.getEntity() instanceof LivingEntity victim)) return;

        ItemStack weapon = attacker.getInventory().getItemInMainHand();
        if (weapon.getType() == Material.AIR || !weapon.hasItemMeta()) return;

        String displayName = plugin.colorize(weapon.getItemMeta().getDisplayName());
        if (displayName.contains("ᴍᴇʟᴏɴ ꜱᴡᴏʀᴅ")) {
            if (random.nextDouble() <= 0.15) {
                victim.getWorld().strikeLightningEffect(victim.getLocation());
                victim.damage(1.5, attacker);

                attacker.sendActionBar(plugin.colorize("&e&l⚡ &f" + victim.getName() + " &7ꜱʜᴏᴄᴋᴇᴅ!"));
                attacker.playSound(attacker.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 0.5f, 2.0f);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteract(PlayerInteractEvent event) {
        if (event.isCancelled()) return;

        Player player = event.getPlayer();
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType() == Material.AIR || !item.hasItemMeta()) return;

        String name = plugin.colorize(item.getItemMeta().getDisplayName());

        if (name.contains("ꜱʜᴀᴅᴏᴡ ʙʟᴀᴅᴇ")) {
            event.setCancelled(true);

            long now = System.currentTimeMillis();
            if (plugin.getShadowCooldowns().containsKey(player.getUniqueId())) {
                long expire = plugin.getShadowCooldowns().get(player.getUniqueId());
                if (now < expire) {
                    player.sendActionBar(plugin.colorize("&c&l⌛ &7ʀᴇᴄʜᴀʀɢɪɴɢ: &c" + formatTimeLeft(expire - now)));
                    return;
                }
            }

            plugin.getShadowCooldowns().put(player.getUniqueId(), now + TimeUnit.SECONDS.toMillis(20));

            for (Entity entity : player.getNearbyEntities(3, 3, 3)) {
                if (entity.equals(player)) continue;
                Vector direction = entity.getLocation().toVector().subtract(player.getLocation().toVector());
                if (direction.lengthSquared() > 0) {
                    direction.normalize();
                } else {
                    direction = new Vector(0, 1, 0);
                }
                direction.multiply(2.4);
                entity.setVelocity(direction);
            }

            player.playSound(player.getLocation(), Sound.ENTITY_WARDEN_SONIC_BOOM, 1.0f, 1.0f);
            player.getWorld().spawnParticle(Particle.LARGE_SMOKE, player.getLocation(), 20, 0.2, 0.2, 0.2, 0.1);
            player.getWorld().spawnParticle(Particle.EXPLOSION, player.getLocation(), 1);
            player.sendActionBar(plugin.colorize("&8&lʙʟᴀꜱᴛᴇᴅ ᴇɴᴇᴍɪᴇꜱ!"));
        }

        else if (name.contains("ᴅᴀꜱʜ ꜱᴡᴏʀᴅ")) {
            event.setCancelled(true);

            long now = System.currentTimeMillis();
            if (plugin.getDashCooldowns().containsKey(player.getUniqueId())) {
                long expire = plugin.getDashCooldowns().get(player.getUniqueId());
                if (now < expire) {
                    player.sendActionBar(plugin.colorize("&f&l⚡ &7ʀᴇᴄʜᴀʀɢɪɴɢ: &f" + formatTimeLeft(expire - now)));
                    return;
                }
            }

            plugin.getDashCooldowns().put(player.getUniqueId(), now + TimeUnit.SECONDS.toMillis(20));

            Vector lookDirection = player.getLocation().getDirection().normalize().multiply(2.5);
            player.setVelocity(lookDirection);

            player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.5f);
            player.sendActionBar(plugin.colorize("&f&l☁ &f&lᴅᴀꜱʜᴇᴅ!"));
        }
    }

    private String formatTimeLeft(long millis) {
        long seconds = millis / 1000;
        if (seconds <= 0) return "0s";
        long mins = seconds / 60;
        long hours = mins / 60;

        if (hours > 0) return hours + "h" + (mins % 60) + "m" + (seconds % 60) + "s";
        if (mins > 0) return mins + "m" + (seconds % 60) + "s";
        return seconds + "s";
    }
}