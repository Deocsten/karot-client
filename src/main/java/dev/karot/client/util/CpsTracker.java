package dev.karot.client.util;

import java.util.ArrayDeque;
import java.util.Deque;

/** Counts mouse clicks in the last second. */
public final class CpsTracker {
    private static final Deque<Long> LEFT = new ArrayDeque<Long>();
    private static final Deque<Long> RIGHT = new ArrayDeque<Long>();

    private CpsTracker() {}

    public static void click(int button) {
        long now = System.currentTimeMillis();
        if (button == 0) LEFT.addLast(now);
        else if (button == 1) RIGHT.addLast(now);
    }

    public static int left() { return count(LEFT); }

    public static int right() { return count(RIGHT); }

    private static int count(Deque<Long> q) {
        long cutoff = System.currentTimeMillis() - 1000L;
        while (!q.isEmpty() && q.peekFirst() < cutoff) q.pollFirst();
        return q.size();
    }
}
