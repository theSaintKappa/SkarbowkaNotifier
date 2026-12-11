package dev.saintkappa.skarbowkaNotifier;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.entity.Raider;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

final class PatrolListener implements Listener {

    private final SkarbowkaNotifier plugin;

    PatrolListener(SkarbowkaNotifier plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    void onCreatureSpawn(CreatureSpawnEvent event) {
        if (!plugin.settings().enabled
                || event.getSpawnReason() != CreatureSpawnEvent.SpawnReason.PATROL
                || !(event.getEntity() instanceof Raider raider)) {
            return;
        }
        Settings settings = plugin.settings();
        if (settings.glowSeconds > 0) {
            raider.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING,
                    settings.glowSeconds * 20, 0, false, false, false));
        }
        plugin.alerts().onPatrol(raider.getLocation());
    }
}
