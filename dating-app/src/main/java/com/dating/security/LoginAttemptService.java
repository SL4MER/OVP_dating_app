package com.dating.security;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * In-memory brute-force protection for the login endpoint.
 * After {@value #MAX_FAILURES} failed attempts for the same key within {@link #WINDOW},
 * further attempts are rejected until the window has passed.
 * State is per application instance and is lost on restart.
 */
@Service
public class LoginAttemptService {

    private static final int MAX_FAILURES = 5;
    private static final Duration WINDOW = Duration.ofMinutes(15);
    private static final int EVICTION_THRESHOLD = 10_000;

    private record Attempts(int failures, Instant firstFailure) {
        boolean expired(Instant now) {
            return firstFailure.plus(WINDOW).isBefore(now);
        }
    }

    private final ConcurrentMap<String, Attempts> attempts = new ConcurrentHashMap<>();

    public boolean isBlocked(String key) {
        Attempts current = attempts.get(key);
        if (current == null) {
            return false;
        }
        if (current.expired(Instant.now())) {
            attempts.remove(key, current);
            return false;
        }
        return current.failures() >= MAX_FAILURES;
    }

    public void recordFailure(String key) {
        Instant now = Instant.now();
        if (attempts.size() > EVICTION_THRESHOLD) {
            attempts.values().removeIf(a -> a.expired(now));
        }
        attempts.merge(key, new Attempts(1, now), (old, fresh) ->
                old.expired(now) ? fresh : new Attempts(old.failures() + 1, old.firstFailure()));
    }

    public void recordSuccess(String key) {
        attempts.remove(key);
    }
}
