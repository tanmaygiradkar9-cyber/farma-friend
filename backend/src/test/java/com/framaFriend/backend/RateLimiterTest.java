package com.framaFriend.backend;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import com.framaFriend.backend.exception.TooManyRequestsException;
import com.framaFriend.backend.ratelimit.RateLimiter;

class RateLimiterTest {

    // A clock we can move forward by hand
    private static class TestClock extends Clock {
        private Instant now = Instant.parse("2026-01-01T00:00:00Z");

        void advance(Duration duration) {
            now = now.plus(duration);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }

    private static final Duration WINDOW = Duration.ofMinutes(1);

    @Test
    void blocksOnceTheLimitIsReached() {
        RateLimiter limiter = new RateLimiter(new TestClock());

        for (int i = 0; i < 3; i++) {
            assertDoesNotThrow(() -> limiter.assertAllowed("k", 3, WINDOW));
            limiter.hit("k", WINDOW);
        }

        TooManyRequestsException ex = assertThrows(TooManyRequestsException.class,
                () -> limiter.assertAllowed("k", 3, WINDOW));
        assertEquals(60, ex.getRetryAfterSeconds());
    }

    @Test
    void allowsAgainAfterTheWindowEnds() {
        TestClock clock = new TestClock();
        RateLimiter limiter = new RateLimiter(clock);
        for (int i = 0; i < 3; i++) {
            limiter.hit("k", WINDOW);
        }

        clock.advance(Duration.ofSeconds(61));

        assertDoesNotThrow(() -> limiter.assertAllowed("k", 3, WINDOW));
    }

    @Test
    void keysAreIndependent() {
        RateLimiter limiter = new RateLimiter(new TestClock());
        for (int i = 0; i < 3; i++) {
            limiter.hit("a", WINDOW);
        }

        assertDoesNotThrow(() -> limiter.assertAllowed("b", 3, WINDOW));
    }

    @Test
    void resetClearsTheCount() {
        RateLimiter limiter = new RateLimiter(new TestClock());
        for (int i = 0; i < 3; i++) {
            limiter.hit("k", WINDOW);
        }

        limiter.reset("k");

        assertDoesNotThrow(() -> limiter.assertAllowed("k", 3, WINDOW));
    }
}
