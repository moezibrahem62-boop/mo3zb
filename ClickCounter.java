package com.mo3z;

import java.util.ArrayDeque;
import java.util.Deque;

/** Counts mouse clicks made during the last second. */
public final class ClickCounter {
    public static final ClickCounter LEFT = new ClickCounter();
    public static final ClickCounter RIGHT = new ClickCounter();

    private final Deque<Long> clicks = new ArrayDeque<>();

    public void click() {
        clicks.addLast(System.nanoTime());
        prune();
    }

    public int get() {
        prune();
        return clicks.size();
    }

    private void prune() {
        long limit = System.nanoTime() - 1_000_000_000L;
        while (!clicks.isEmpty() && clicks.peekFirst() < limit) {
            clicks.removeFirst();
        }
    }
}
