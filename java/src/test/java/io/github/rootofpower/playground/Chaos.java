package io.github.rootofpower.playground;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Seeded, reproducible flakiness (same idea as python/src/playground/chaos.py).
 *
 * <p>The roll depends on the GitHub run ID, the run attempt, the test ID and how many times
 * the test has run in this JVM, so Surefire's in-job re-run rolls again and can pass.
 * Each test passes its own rate. Outside GitHub Actions the rate is 0; FLAKE_RATE, if set,
 * overrides every test's rate.
 */
final class Chaos {
    private static final Map<String, AtomicInteger> CALLS = new ConcurrentHashMap<>();

    private Chaos() {}

    static boolean shouldFlake(String testId, double rate) {
        int call = CALLS.computeIfAbsent(testId, k -> new AtomicInteger()).incrementAndGet();
        String seed = env("GITHUB_RUN_ID", "local") + ":" + env("GITHUB_RUN_ATTEMPT", "1")
                + ":" + testId + ":" + call;
        return roll(seed) < effectiveRate(rate);
    }

    /**
     * Uniform value in [0, 1) derived from the seed text.
     *
     * <p>Not {@code new Random(seed.hashCode())}: seeds that differ only in the last
     * character have hash codes that differ by one, and java.util.Random's first output
     * for adjacent seeds is almost identical. A retry then repeated the first roll 99.9%
     * of the time. Hashing the text (MD5 via a name-based UUID) and using
     * SplittableRandom, whose seed mixing has good avalanche, makes retries independent.
     */
    private static double roll(String seed) {
        long bits = UUID.nameUUIDFromBytes(seed.getBytes(StandardCharsets.UTF_8))
                .getMostSignificantBits();
        return new SplittableRandom(bits).nextDouble();
    }

    private static double effectiveRate(double rate) {
        String override = System.getenv("FLAKE_RATE");
        if (override != null && !override.isBlank()) {
            return Double.parseDouble(override);
        }
        return "true".equals(System.getenv("GITHUB_ACTIONS")) ? rate : 0.0;
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}
