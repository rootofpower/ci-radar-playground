package io.github.rootofpower.playground;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.SocketTimeoutException;
import org.junit.jupiter.api.Test;

/** Deliberately flaky tests with different failure rates per execution (10%, 5%, 2%). */
class FlakyInventoryTest {

    @Test
    void reservationLatencyIsWithinBudget() {
        long latencyMs = Chaos.shouldFlake("java.reservation_latency", 0.10) ? 731 : 42;
        assertTrue(latencyMs < 500, "reservation took " + latencyMs + " ms, budget is 500 ms");
    }

    @Test
    void concurrentReservationsDoNotOversell() {
        int sold = Chaos.shouldFlake("java.oversell", 0.05) ? 11 : 10;
        assertEquals(10, sold, "two threads reserved the last item");
    }

    @Test
    void warehouseApiResponds() throws Exception {
        if (Chaos.shouldFlake("java.warehouse_api", 0.02)) {
            throw new SocketTimeoutException("Read timed out");
        }
    }
}
