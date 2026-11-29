package com.framaFriend.backend.ratelimit;

import java.time.Clock;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.framaFriend.backend.exception.TooManyRequestsException;

import lombok.RequiredArgsConstructor;

// A simple fixed-window counter kept in memory. One instance only: use Redis when the app is scaled out.
@Component
@RequiredArgsConstructor
public class RateLimiter {

    private record Entry(long windowEnd, int count) {
    }

    private final Clock clock;
    private final ConcurrentHashMap<String, Entry> entries = new ConcurrentHashMap<>();

    // Throws when this key has already used up its attempts in the current window
    public void assertAllowed(String key, int maxAttempts, Duration window) {
        Entry entry = entries.get(key);
        long now = clock.millis();

        if (entry != null && now < entry.windowEnd() && entry.count() >= maxAttempts) {
            long seconds = Math.max(1, (entry.windowEnd() - now + 999) / 1000);
            String wait = seconds < 60 ? seconds + " second(s)" : ((seconds + 59) / 60) + " minute(s)";
            throw new TooManyRequestsException("Too many attempts. Please try again in " + wait, seconds);
        }
    }

    // Counts one attempt. The first attempt of a window starts a new window.
    public void hit(String key, Duration window) {
        long now = clock.millis();
        entries.compute(key, (k, entry) -> (entry == null || now >= entry.windowEnd())
                ? new Entry(now + window.toMillis(), 1)
                : new Entry(entry.windowEnd(), entry.count() + 1));
    }

    public void reset(String key) {
        entries.remove(key);
    }

    // Keeps the map from growing forever with keys nobody uses any more
    @Scheduled(fixedDelay = 300_000)
    public void removeExpired() {
        long now = clock.millis();
        entries.entrySet().removeIf(e -> now >= e.getValue().windowEnd());
    }
}
