package com.facetracking.util;

import java.util.function.LongSupplier;

/**
 * Measures frames per second, averaged over short half-second windows so the
 * number is readable instead of flickering every frame.
 */
public final class FpsCounter {

    private static final long WINDOW_NANOS = 500_000_000L;

    private final LongSupplier clock;

    private boolean started;
    private long windowStart;
    private int framesInWindow;
    private double fps;

    public FpsCounter() {
        this(System::nanoTime);
    }

    /** The clock is injectable so tests do not depend on real time. */
    public FpsCounter(LongSupplier nanoClock) {
        this.clock = nanoClock;
    }

    /** Call once per processed frame; returns the latest FPS estimate. */
    public double tick() {

        long now = clock.getAsLong();

        if (!started) {
            started = true;
            windowStart = now;
            return fps;
        }

        framesInWindow++;

        long elapsed = now - windowStart;

        if (elapsed >= WINDOW_NANOS) {
            fps = framesInWindow * 1_000_000_000.0 / elapsed;
            framesInWindow = 0;
            windowStart = now;
        }

        return fps;
    }

    public void reset() {
        started = false;
        framesInWindow = 0;
        fps = 0;
    }
}
