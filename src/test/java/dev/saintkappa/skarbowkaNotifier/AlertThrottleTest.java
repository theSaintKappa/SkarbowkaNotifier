package dev.saintkappa.skarbowkaNotifier;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class AlertThrottleTest {

    private static final long WINDOW_MILLIS = 20_000L;
    private static final double RADIUS = 64.0;

    @Test
    void collapsesMembersOfOnePatrol() {
        AlertThrottle throttle = new AlertThrottle();
        UUID world = UUID.randomUUID();

        assertTrue(throttle.shouldAlert(world, 100, 100, 1_000L, WINDOW_MILLIS, RADIUS));
        assertFalse(throttle.shouldAlert(world, 104, 102, 1_050L, WINDOW_MILLIS, RADIUS));
        assertFalse(throttle.shouldAlert(world, 110, 110, 1_100L, WINDOW_MILLIS, RADIUS));
    }

    @Test
    void allowsDistantPatrol() {
        AlertThrottle throttle = new AlertThrottle();
        UUID world = UUID.randomUUID();

        assertTrue(throttle.shouldAlert(world, 0, 0, 1_000L, WINDOW_MILLIS, RADIUS));
        assertTrue(throttle.shouldAlert(world, 200, 0, 1_050L, WINDOW_MILLIS, RADIUS));
    }

    @Test
    void allowsPatrolAfterWindow() {
        AlertThrottle throttle = new AlertThrottle();
        UUID world = UUID.randomUUID();

        assertTrue(throttle.shouldAlert(world, 0, 0, 1_000L, WINDOW_MILLIS, RADIUS));
        assertFalse(throttle.shouldAlert(world, 0, 0, 20_999L, WINDOW_MILLIS, RADIUS));
        assertTrue(throttle.shouldAlert(world, 0, 0, 21_000L, WINDOW_MILLIS, RADIUS));
    }

    @Test
    void keepsWorldsSeparate() {
        AlertThrottle throttle = new AlertThrottle();
        UUID overworld = UUID.randomUUID();
        UUID nether = UUID.randomUUID();

        assertTrue(throttle.shouldAlert(overworld, 0, 0, 1_000L, WINDOW_MILLIS, RADIUS));
        assertTrue(throttle.shouldAlert(nether, 0, 0, 1_000L, WINDOW_MILLIS, RADIUS));
        assertFalse(throttle.shouldAlert(overworld, 0, 0, 1_000L, WINDOW_MILLIS, RADIUS));
    }
}
