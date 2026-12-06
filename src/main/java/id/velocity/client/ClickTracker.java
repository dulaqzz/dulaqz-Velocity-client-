package id.velocity.client;

import java.util.ArrayDeque;
import java.util.Deque;

/** One-second click counters. Button 0 is left, button 1 is right. */
public final class ClickTracker {
    private static final Deque<Long> LEFT = new ArrayDeque<>();
    private static final Deque<Long> RIGHT = new ArrayDeque<>();

    private ClickTracker() {}

    public static synchronized void click(int button) {
        long now = System.currentTimeMillis();
        Deque<Long> target = button == 0 ? LEFT : RIGHT;
        target.addLast(now);
        trim(target, now);
    }

    public static synchronized int cps(int button) {
        long now = System.currentTimeMillis();
        Deque<Long> target = button == 0 ? LEFT : RIGHT;
        trim(target, now);
        return target.size();
    }

    private static void trim(Deque<Long> values, long now) {
        while (!values.isEmpty() && now - values.peekFirst() > 1000L) values.removeFirst();
    }
}
