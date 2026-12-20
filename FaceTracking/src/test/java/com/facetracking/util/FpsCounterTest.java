package com.facetracking.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class FpsCounterTest {

    /** A clock the test controls, so results do not depend on real time. */
    private static final class FakeClock {
        long nanos;
    }

    @Test
    void reportsZeroBeforeAnyMeasurement() {
        FpsCounter counter = new FpsCounter(() -> 0L);

        assertEquals(0.0, counter.tick());
    }

    @Test
    void measuresSteadyFrameRate() {
        FakeClock clock = new FakeClock();
        FpsCounter counter = new FpsCounter(() -> clock.nanos);

        double fps = 0;

        // One frame every 100 ms is 10 FPS.
        for (int i = 0; i < 20; i++) {
            fps = counter.tick();
            clock.nanos += 100_000_000L;
        }

        assertEquals(10.0, fps, 0.01);
    }

    @Test
    void followsAChangeInFrameRate() {
        FakeClock clock = new FakeClock();
        FpsCounter counter = new FpsCounter(() -> clock.nanos);

        for (int i = 0; i < 20; i++) {
            counter.tick();
            clock.nanos += 100_000_000L;
        }

        double fps = 0;

        // Now one frame every 50 ms is 20 FPS.
        for (int i = 0; i < 40; i++) {
            fps = counter.tick();
            clock.nanos += 50_000_000L;
        }

        assertEquals(20.0, fps, 0.01);
    }

    @Test
    void resetStartsOver() {
        FakeClock clock = new FakeClock();
        FpsCounter counter = new FpsCounter(() -> clock.nanos);

        for (int i = 0; i < 20; i++) {
            counter.tick();
            clock.nanos += 100_000_000L;
        }

        counter.reset();

        assertEquals(0.0, counter.tick());
    }
}
