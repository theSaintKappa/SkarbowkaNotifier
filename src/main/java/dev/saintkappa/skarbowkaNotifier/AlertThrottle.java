package dev.saintkappa.skarbowkaNotifier;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/** One patrol spawns several raiders in the same tick. Collapse those events into a single alert. */
final class AlertThrottle {

    private record Hit(long millis, double x, double z) {
    }

    private final ConcurrentHashMap<UUID, Hit> lastHits = new ConcurrentHashMap<>();

    boolean shouldAlert(UUID worldId, double x, double z, long nowMillis, long windowMillis, double radius) {
        double radiusSquared = radius * radius;
        AtomicBoolean allowed = new AtomicBoolean();
        lastHits.compute(worldId, (id, last) -> {
            if (last != null
                    && nowMillis - last.millis() < windowMillis
                    && distanceSquared(last.x(), last.z(), x, z) <= radiusSquared) {
                allowed.set(false);
                return last;
            }
            allowed.set(true);
            return new Hit(nowMillis, x, z);
        });
        return allowed.get();
    }

    private static double distanceSquared(double x1, double z1, double x2, double z2) {
        double dx = x1 - x2;
        double dz = z1 - z2;
        return dx * dx + dz * dz;
    }
}
