package com.yaminaaya.crowdfunding.util;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.Locale;

public final class LoginAttemptLimiter {
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long ATTEMPT_WINDOW_MILLIS = 15L * 60L * 1000L;
    private static final long LOCK_DURATION_MILLIS = 15L * 60L * 1000L;

    private static final ConcurrentMap<String, AttemptState> ATTEMPTS = new ConcurrentHashMap<>();

    private LoginAttemptLimiter() {
    }

    public static int getMaxFailedAttempts() {
        return MAX_FAILED_ATTEMPTS;
    }

    public static long getLockDurationMinutes() {
        return LOCK_DURATION_MILLIS / (60L * 1000L);
    }

    public static boolean isBlocked(String username, String clientIp) {
        AttemptState state = getState(normalizeKey(username, clientIp));
        if (state == null) {
            return false;
        }
        return state.isBlocked(System.currentTimeMillis());
    }

    public static long getRemainingBlockMillis(String username, String clientIp) {
        AttemptState state = getState(normalizeKey(username, clientIp));
        if (state == null) {
            return 0L;
        }
        return state.getRemainingBlockMillis(System.currentTimeMillis());
    }

    public static int recordFailure(String username, String clientIp) {
        long now = System.currentTimeMillis();
        String key = normalizeKey(username, clientIp);

        AttemptState updated = ATTEMPTS.compute(key, (k, current) -> {
            AttemptState state = current;
            if (state == null || state.isWindowExpired(now)) {
                state = new AttemptState();
            }
            state.registerFailure(now);
            return state;
        });

        return Math.max(0, MAX_FAILED_ATTEMPTS - updated.getFailedAttempts());
    }

    public static void reset(String username, String clientIp) {
        ATTEMPTS.remove(normalizeKey(username, clientIp));
    }

    private static AttemptState getState(String key) {
        long now = System.currentTimeMillis();
        return ATTEMPTS.compute(key, (k, current) -> {
            if (current == null) {
                return null;
            }
            if (current.isStale(now)) {
                return null;
            }
            return current;
        });
    }

    private static String normalizeKey(String username, String clientIp) {
        String normalizedUsername = username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
        String normalizedIp = clientIp == null ? "" : clientIp.trim();
        return normalizedUsername + "|" + normalizedIp;
    }

    private static final class AttemptState {
        private int failedAttempts;
        private long firstFailureAt;
        private long lockedUntil;

        private boolean isBlocked(long now) {
            return lockedUntil > now;
        }

        private long getRemainingBlockMillis(long now) {
            if (!isBlocked(now)) {
                return 0L;
            }
            return lockedUntil - now;
        }

        private int getFailedAttempts() {
            return failedAttempts;
        }

        private boolean isWindowExpired(long now) {
            if (failedAttempts == 0) {
                return false;
            }
            return (now - firstFailureAt) > ATTEMPT_WINDOW_MILLIS;
        }

        private boolean isStale(long now) {
            return !isBlocked(now) && isWindowExpired(now);
        }

        private void registerFailure(long now) {
            if (failedAttempts == 0) {
                firstFailureAt = now;
            }
            failedAttempts++;
            if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
                lockedUntil = now + LOCK_DURATION_MILLIS;
            }
        }
    }
}
