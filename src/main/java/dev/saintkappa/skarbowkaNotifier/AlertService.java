package dev.saintkappa.skarbowkaNotifier;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.title.Title;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.entity.Raider;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

/** Turns one detected patrol into one coordinated jumpscare for every nearby player. */
final class AlertService {

    private static final String NOTIFY_PERMISSION = "skarbowka.notify";

    private final SkarbowkaNotifier plugin;
    private final AlertThrottle throttle = new AlertThrottle();
    private final Set<BossBar> activeBars = ConcurrentHashMap.newKeySet();

    AlertService(SkarbowkaNotifier plugin) {
        this.plugin = plugin;
    }

    void onPatrol(Location location) {
        Settings settings = plugin.settings();
        if (!throttle.shouldAlert(location.getWorld().getUID(), location.getX(), location.getZ(),
                System.currentTimeMillis(), settings.suppressSeconds * 1000L, settings.suppressRadius)) {
            return;
        }
        Location fixed = location.clone();
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> alert(fixed, settings), 1L);
    }

    void test(Location location) {
        alert(location.clone(), plugin.settings());
    }

    private void alert(Location location, Settings settings) {
        if (!settings.enabled) {
            return;
        }
        double radiusSquared = (double) settings.notifyRadius * settings.notifyRadius;
        Collection<Player> players = location.getNearbyPlayers(settings.notifyRadius,
                player -> (!settings.requireNotifyPermission || player.hasPermission(NOTIFY_PERMISSION))
                        && player.getLocation().distanceSquared(location) <= radiusSquared);
        if (players.isEmpty()) {
            if (settings.debug) {
                plugin.getLogger().info("[debug] Patrol with no players in range: " + coords(location));
            }
            return;
        }

        World world = location.getWorld();
        String coords = coords(location);
        String worldName = world.getName();
        int members = location.getNearbyEntitiesByType(Raider.class, 16).size();
        if (settings.debug) {
            plugin.getLogger().info("[debug] Patrol " + coords + " (" + worldName + "), players=" + players.size()
                    + ", members=" + members);
        }

        if (settings.lightning) {
            world.strikeLightningEffect(location);
        }
        particles(location, settings);

        BossBar bar = settings.bossbarSeconds > 0
                ? BossBar.bossBar(settings.format(settings.bossbar, coords, worldName, 0, members),
                        BossBar.MAX_PROGRESS, BossBar.Color.RED, BossBar.Overlay.NOTCHED_10)
                : null;
        if (bar != null) {
            activeBars.add(bar);
        }

        Title.Times times = Title.Times.times(Duration.ofMillis(250), Duration.ofSeconds(3), Duration.ofSeconds(1));
        for (Player player : players) {
            int distance = (int) Math.round(Math.sqrt(player.getLocation().distanceSquared(location)));
            player.playSound(location, settings.sound, settings.soundCategory, settings.soundVolume, settings.soundPitch);
            player.showTitle(Title.title(
                    settings.format(settings.title, coords, worldName, distance, members),
                    settings.format(settings.subtitle, coords, worldName, distance, members),
                    times));
            if (!settings.actionbar.isEmpty()) {
                player.sendActionBar(settings.format(settings.actionbar, coords, worldName, distance, members));
            }
            if (!settings.chat.isEmpty()) {
                Component message = settings.format(settings.chat, coords, worldName, distance, members)
                        .clickEvent(ClickEvent.copyToClipboard(coords))
                        .hoverEvent(HoverEvent.showText(Component.text("Click to copy the coordinates")));
                player.sendMessage(message);
            }
            if (settings.darknessSeconds > 0) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS,
                        settings.darknessSeconds * 20, 0, false, false, false));
            }
            if (bar != null) {
                player.showBossBar(bar);
            }
        }

        if (settings.elderGuardian || settings.stingerSound != null) {
            List<Player> targets = List.copyOf(players);
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                for (Player player : targets) {
                    if (!player.isOnline()) {
                        continue;
                    }
                    if (settings.elderGuardian) {
                        player.showElderGuardian(false);
                    }
                    if (settings.stingerSound != null) {
                        player.playSound(location, settings.stingerSound, settings.soundCategory,
                                settings.stingerVolume, settings.stingerPitch);
                    }
                }
            }, settings.stingerDelayTicks);
        }

        if (bar != null) {
            List<Player> targets = List.copyOf(players);
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                for (Player player : targets) {
                    player.hideBossBar(bar);
                }
                activeBars.remove(bar);
            }, settings.bossbarSeconds * 20L);
        }
    }

    private void particles(Location location, Settings settings) {
        Particle particle = settings.particle;
        if (particle == null || settings.particleCount == 0) {
            return;
        }
        try {
            if (particle.getDataType() == Color.class) {
                location.getWorld().spawnParticle(particle, location, settings.particleCount,
                        0.6, 0.6, 0.6, 0.0, Color.WHITE, true);
            } else if (particle.getDataType() == Void.class) {
                location.getWorld().spawnParticle(particle, location, settings.particleCount, 0.6, 0.6, 0.6);
            } else {
                plugin.getLogger().warning("particle=" + particle.getKey() + " requires data, skipped.");
            }
        } catch (IllegalArgumentException exception) {
            plugin.getLogger().warning("Failed to spawn particle=" + particle.getKey()
                    + ": " + exception.getMessage());
        }
    }

    private static String coords(Location location) {
        return location.getBlockX() + " " + location.getBlockY() + " " + location.getBlockZ();
    }

    void close() {
        for (BossBar bar : activeBars) {
            for (Player player : plugin.getServer().getOnlinePlayers()) {
                player.hideBossBar(bar);
            }
        }
        activeBars.clear();
    }
}
