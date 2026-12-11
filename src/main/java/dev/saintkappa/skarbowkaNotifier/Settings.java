package dev.saintkappa.skarbowkaNotifier;

import java.util.Locale;
import java.util.logging.Logger;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.configuration.file.FileConfiguration;

/** Validated, read-only view of config.yml. Rebuilt on /skarbowka reload. */
final class Settings {

    private static final int CONFIG_VERSION = 1;
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    final int notifyRadius;
    final int suppressRadius;
    final long suppressSeconds;
    final long bossbarSeconds;
    final long stingerDelayTicks;
    final int darknessSeconds;
    final int glowSeconds;
    final int particleCount;
    final boolean enabled;
    final boolean requireNotifyPermission;
    final boolean elderGuardian;
    final boolean lightning;
    final boolean debug;
    final float soundVolume;
    final float soundPitch;
    final float stingerVolume;
    final float stingerPitch;
    final Sound sound;
    final Sound stingerSound;
    final SoundCategory soundCategory;
    final Particle particle;
    final String title;
    final String subtitle;
    final String actionbar;
    final String chat;
    final String bossbar;

    Settings(FileConfiguration config, Logger logger) {
        int version = config.getInt("config-version", 0);
        if (version != CONFIG_VERSION) {
            logger.warning("config.yml has config-version=" + version + ", expected " + CONFIG_VERSION
                    + ". Check the default config for new options.");
        }

        this.notifyRadius = number(config, logger, "notify-radius", 96, 1, 512);
        this.suppressRadius = number(config, logger, "suppress-radius", 64, 1, 512);
        this.suppressSeconds = number(config, logger, "suppress-seconds", 20, 1, 600);
        this.bossbarSeconds = number(config, logger, "bossbar-seconds", 10, 0, 120);
        this.stingerDelayTicks = number(config, logger, "stinger-delay-ticks", 10, 0, 200);
        this.darknessSeconds = number(config, logger, "darkness-seconds", 3, 0, 60);
        this.glowSeconds = number(config, logger, "glow-seconds", 120, 0, 3600);
        this.particleCount = number(config, logger, "particle-count", 30, 0, 500);
        this.enabled = config.getBoolean("enabled", true);
        this.requireNotifyPermission = config.getBoolean("require-notify-permission", true);
        this.elderGuardian = config.getBoolean("elder-guardian", true);
        this.lightning = config.getBoolean("lightning", true);
        this.debug = config.getBoolean("debug", false);

        this.soundVolume = decimal(config, logger, "sound-volume", 10.0f, 0.0f, 20.0f);
        this.soundPitch = decimal(config, logger, "sound-pitch", 0.6f, 0.1f, 2.0f);
        this.stingerVolume = decimal(config, logger, "stinger-volume", 8.0f, 0.0f, 20.0f);
        this.stingerPitch = decimal(config, logger, "stinger-pitch", 0.8f, 0.1f, 2.0f);

        this.sound = sound(config.getString("sound", "event.raid.horn"), logger, "sound", Sound.EVENT_RAID_HORN);
        this.stingerSound = sound(config.getString("stinger-sound", "block.sculk_shrieker.shriek"), logger,
                "stinger-sound", null);
        this.soundCategory = soundCategory(config.getString("sound-category", "HOSTILE"), logger);
        this.particle = particle(config.getString("particle", "ominous_spawning"), logger);

        this.title = config.getString("title", "<bold><gradient:#ff2020:#600000>SKARBÓWKA</gradient></bold>");
        this.subtitle = config.getString("subtitle", "<gray>Not them again...</gray>");
        this.actionbar = config.getString("actionbar", "<dark_red>⚠ SKARBÓWKA DETECTED ⚠</dark_red>");
        this.chat = config.getString("chat", "<dark_red>[Skarbówka]</dark_red> <gold>Patrol at </gold>"
                + "<yellow><underlined>{coords}</underlined></yellow><gold> — the captain is waiting.</gold>");
        this.bossbar = config.getString("bossbar", "<bold><dark_red>SKARBÓWKA · {coords}</dark_red></bold>");
    }

    /** MiniMessage with Skarbówka placeholders. Bad markup falls back to plain text. */
    Component format(String raw, String coords, String world, int distance, int count) {
        if (raw == null || raw.isEmpty()) {
            return Component.empty();
        }
        String resolved = raw.replace("{coords}", coords)
                .replace("{world}", world)
                .replace("{distance}", Integer.toString(distance))
                .replace("{count}", Integer.toString(count));
        try {
            return MINI_MESSAGE.deserialize(resolved);
        } catch (RuntimeException exception) {
            return Component.text(resolved);
        }
    }

    private static int number(FileConfiguration config, Logger logger, String key, int fallback, int min, int max) {
        int value = config.getInt(key, fallback);
        int clamped = Math.max(min, Math.min(max, value));
        if (value != clamped) {
            logger.warning(key + "=" + value + " out of range " + min + ".." + max + ", using " + clamped);
        }
        return clamped;
    }

    private static float decimal(FileConfiguration config, Logger logger, String key, float fallback, float min, float max) {
        float value = (float) config.getDouble(key, fallback);
        float clamped = Math.max(min, Math.min(max, value));
        if (value != clamped) {
            logger.warning(key + "=" + value + " out of range " + min + ".." + max + ", using " + clamped);
        }
        return clamped;
    }

    private static Sound sound(String raw, Logger logger, String key, Sound fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        NamespacedKey namespacedKey = NamespacedKey.fromString(raw.toLowerCase(Locale.ROOT));
        Sound sound = namespacedKey == null ? null : Registry.SOUNDS.get(namespacedKey);
        if (sound == null) {
            logger.warning("Unknown sound " + key + "=" + raw + ", using the default.");
            return fallback;
        }
        return sound;
    }

    private static SoundCategory soundCategory(String raw, Logger logger) {
        try {
            return SoundCategory.valueOf(raw.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            logger.warning("Unknown sound-category=" + raw + ", using HOSTILE.");
            return SoundCategory.HOSTILE;
        }
    }

    private static Particle particle(String raw, Logger logger) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        NamespacedKey namespacedKey = NamespacedKey.fromString(raw.toLowerCase(Locale.ROOT));
        Particle particle = namespacedKey == null ? null : Registry.PARTICLE_TYPE.get(namespacedKey);
        if (particle == null) {
            try {
                particle = Particle.valueOf(raw.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ignored) {
                particle = null;
            }
        }
        if (particle == null) {
            logger.warning("Unknown particle=" + raw + ", using ominous_spawning.");
            return Particle.OMINOUS_SPAWNING;
        }
        return particle;
    }
}
