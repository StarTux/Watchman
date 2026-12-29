package com.cavetale.watchman;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public final class RewindPacingTest {
    @Test
    public void testEvenPacing() {
        // Used to take 3900 ticks instead of 2000
        final RewindPacing pacing = new RewindPacing(handBuilt(3900), false);
        int last = 0;
        for (int tick = 1; tick <= 2000; tick += 1) {
            final int count = pacing.advance((double) tick / 2000.0);
            assertTrue(count - last >= 1 && count - last <= 2);
            if (tick < 2000) assertTrue(count < 3900);
            last = count;
        }
        assertEquals(3900, last);
    }

    @Test
    public void testFewerActionsThanTicks() {
        final RewindPacing pacing = new RewindPacing(handBuilt(10), false);
        assertEquals(0, pacing.advance(0.05));
        assertEquals(5, pacing.advance(0.5));
        assertEquals(10, pacing.advance(1.0));
    }

    @Test
    public void testBursts() {
        // 100 by hand, 10,000 at once, 100 by hand
        final long[] times = new long[10_200];
        for (int i = 0; i < times.length; i += 1) {
            if (i < 100) {
                times[i] = i * 1000L;
            } else if (i < 10_100) {
                times[i] = 100_000L;
            } else {
                times[i] = (i - 9_000) * 1000L;
            }
        }
        // Total weight 220
        final RewindPacing capped = new RewindPacing(times, true);
        assertEquals(99, capped.advance(99.5 / 220.0));
        assertEquals(10_100, capped.advance(120.5 / 220.0));
        assertEquals(10_200, capped.advance(1.0));
        final RewindPacing uncapped = new RewindPacing(times, false);
        assertEquals(5100, uncapped.advance(0.5));
    }

    @Test
    public void testEmpty() {
        final RewindPacing pacing = new RewindPacing(new long[0], true);
        assertEquals(0, pacing.advance(0.5));
        assertEquals(0, pacing.advance(1.0));
    }

    private static long[] handBuilt(final int size) {
        final long[] times = new long[size];
        for (int i = 0; i < size; i += 1) {
            times[i] = i * 1000L;
        }
        return times;
    }
}
