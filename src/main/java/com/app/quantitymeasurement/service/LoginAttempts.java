package com.app.quantitymeasurement.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

// Stops password guessing: after 5 wrong tries, an address has to wait 15 minutes.
@Component
public class LoginAttempts {

    static final int MAX_FAILURES = 5;
    static final Duration WAIT = Duration.ofMinutes(15);
    private static final int CLEAN_UP_AT = 10_000;

    private record Failures(int count, Instant last) {
    }

    private final Map<String, Failures> failures = new ConcurrentHashMap<>();
    private final Clock clock;

    public LoginAttempts() {
        this(Clock.systemUTC());
    }

    LoginAttempts(Clock clock) {
        this.clock = clock;
    }

    public void failed(String email) {
        if (failures.size() >= CLEAN_UP_AT) {
            failures.values().removeIf(this::isOver);
        }
        failures.compute(AccountService.normalize(email), (key, old) -> {
            if (old == null || isOver(old)) {
                return new Failures(1, clock.instant());
            }
            // tries made while waiting do not make the wait longer
            return old.count() >= MAX_FAILURES ? old : new Failures(old.count() + 1, clock.instant());
        });
    }

    public void succeeded(String email) {
        failures.remove(AccountService.normalize(email));
    }

    public boolean isBlocked(String email) {
        Failures found = failures.get(AccountService.normalize(email));
        return found != null && found.count() >= MAX_FAILURES && !isOver(found);
    }

    private boolean isOver(Failures found) {
        return found.last().plus(WAIT).isBefore(clock.instant());
    }
}
