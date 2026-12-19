package io.github.rootofpower.playground;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class InventoryTest {

    @Test
    void addingStockAccumulates() {
        Inventory inventory = new Inventory();
        inventory.add("sku-1", 3);
        inventory.add("sku-1", 2);
        assertEquals(5, inventory.available("sku-1"));
    }

    @Test
    void rejectsNonPositiveQuantity() {
        assertThrows(IllegalArgumentException.class, () -> new Inventory().add("sku-1", 0));
    }

    /** Nested classes produce nested suites in the Surefire report. */
    @Nested
    class Reservations {

        @Test
        void reserveWithinStockSucceeds() {
            Inventory inventory = new Inventory();
            inventory.add("sku-1", 5);
            assertTrue(inventory.reserve("sku-1", 2));
            assertEquals(3, inventory.available("sku-1"));
        }

        @Test
        void reserveBeyondStockFailsWithoutSideEffects() {
            Inventory inventory = new Inventory();
            inventory.add("sku-1", 1);
            assertFalse(inventory.reserve("sku-1", 2));
            assertEquals(1, inventory.available("sku-1"));
        }
    }
}
