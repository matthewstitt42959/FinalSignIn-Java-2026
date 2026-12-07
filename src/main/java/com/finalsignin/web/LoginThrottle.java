package com.finalsignin.web;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.stereotype.Component;

/** Allows 10 sign-in attempts a minute per address, to slow down password guessing. */
@Component
public class LoginThrottle {

    private static final int LIMIT = 10;
    private static final long WINDOW_MS = 60_000;
    private final ConcurrentMap<String, Deque<Long>> hits = new ConcurrentHashMap<>();

    public boolean allow(String key) {
        long now = System.currentTimeMillis();
        Deque<Long> recent = hits.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (recent) {
            while (!recent.isEmpty() && now - recent.peekFirst() > WINDOW_MS) {
                recent.pollFirst();
            }
            if (recent.size() >= LIMIT) {
                return false;
            }
            recent.addLast(now);
            return true;
        }
    }
}
