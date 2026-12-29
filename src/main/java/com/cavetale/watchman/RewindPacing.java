package com.cavetale.watchman;

/**
 * Distribute actions evenly over the duration of a rewind.
 *
 * Every action has a weight, which is its share of the total
 * duration. All weights are equal unless bursts are capped.
 */
final class RewindPacing {
    /** Roughly the fastest that a player places blocks by hand. */
    protected static final int BURST_CAP = 20;
    private static final long BURST_MILLIS = 1000L;
    private final double[] cumulativeWeights;
    private int count = 0;

    /**
     * Create the pacing.
     *
     * @param times the action times in milliseconds, in playback order
     * @param capBursts true if all actions within the same second
     *   shall share the weight of at most BURST_CAP actions
     */
    RewindPacing(final long[] times, final boolean capBursts) {
        cumulativeWeights = new double[times.length];
        double total = 0.0;
        int start = 0;
        while (start < times.length) {
            final long second = Math.floorDiv(times[start], BURST_MILLIS);
            int end = start + 1;
            while (end < times.length && Math.floorDiv(times[end], BURST_MILLIS) == second) {
                end += 1;
            }
            final int size = end - start;
            final double weight = capBursts && size > BURST_CAP
                ? (double) BURST_CAP / (double) size
                : 1.0;
            for (int i = start; i < end; i += 1) {
                cumulativeWeights[i] = total + weight * (double) (i - start + 1);
            }
            total = cumulativeWeights[end - 1];
            start = end;
        }
    }

    /**
     * Advance to the given progress.
     *
     * @param progress the progress, from 0 to 1, never decreasing
     * @return the total number of actions due so far
     */
    protected int advance(final double progress) {
        if (progress >= 1.0) {
            count = cumulativeWeights.length;
            return count;
        }
        if (cumulativeWeights.length == 0) return 0;
        final double target = progress * cumulativeWeights[cumulativeWeights.length - 1];
        while (count < cumulativeWeights.length && cumulativeWeights[count] <= target) {
            count += 1;
        }
        return count;
    }
}
