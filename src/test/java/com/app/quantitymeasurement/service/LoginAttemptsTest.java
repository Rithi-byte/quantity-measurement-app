package com.app.quantitymeasurement.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class LoginAttemptsTest {

    private static final String EMAIL = "asha@example.com";

    // a clock that the tests move forward by hand
    private static class TestClock extends Clock {
        private Instant now = Instant.parse("2026-01-01T10:00:00Z");

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }

    private final TestClock clock = new TestClock();
    private final LoginAttempts attempts = new LoginAttempts(clock);

    private void fail(int times) {
        for (int i = 0; i < times; i++) {
            attempts.failed(EMAIL);
        }
    }

    @Test
    void testBlockedAfterFiveFailures() {
        fail(4);
        assertFalse(attempts.isBlocked(EMAIL));
        fail(1);
        assertTrue(attempts.isBlocked(EMAIL));
        assertTrue(attempts.isBlocked(" ASHA@example.com"));
        assertFalse(attempts.isBlocked("ravi@example.com"));
    }

    @Test
    void testWaitEnds_AndIsNotMadeLonger() {
        fail(5);
        clock.now = clock.now.plus(Duration.ofMinutes(14));
        fail(3);
        assertTrue(attempts.isBlocked(EMAIL));
        clock.now = clock.now.plus(Duration.ofMinutes(2));
        assertFalse(attempts.isBlocked(EMAIL));
    }

    @Test
    void testSuccessStartsAgain() {
        fail(4);
        attempts.succeeded(EMAIL);
        fail(4);
        assertFalse(attempts.isBlocked(EMAIL));
    }
}
