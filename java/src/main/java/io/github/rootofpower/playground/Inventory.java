package io.github.rootofpower.playground;

import java.util.HashMap;
import java.util.Map;

/** A tiny in-memory stock ledger. The interesting part is the tests, not the code. */
public final class Inventory {
    private final Map<String, Integer> stock = new HashMap<>();

    public void add(String sku, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        stock.merge(sku, quantity, Integer::sum);
    }

    public int available(String sku) {
        return stock.getOrDefault(sku, 0);
    }

    /** Reserves items; returns false (and changes nothing) if there is not enough stock. */
    public boolean reserve(String sku, int quantity) {
        int current = available(sku);
        if (quantity <= 0 || quantity > current) {
            return false;
        }
        stock.put(sku, current - quantity);
        return true;
    }
}
