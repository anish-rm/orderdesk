package com.orderdesk.inventory;

import com.orderdesk.catalog.Sku;
import org.junit.jupiter.api.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.LongAdder;

import static org.junit.jupiter.api.Assertions.*;

class InventoryTest {

    @Test
    void addAndReserveAreExactAndFailuresWriteNothing() {
        Inventory inv = new Inventory();
        Sku a1 = Sku.of("A-1");

        inv.add(a1, 10);
        assertEquals(10, inv.available(a1));                      // int

        inv.reserve(a1, 3);
        assertEquals(7, inv.available(a1));                      // int

        inv.reserve(a1, 7);
        assertEquals(0, inv.available(a1));                      // int
        assertEquals(1, inv.skuCount());                         // int — is the key still there at zero?

        InsufficientStockException e = assertThrows(InsufficientStockException.class, () -> inv.reserve(a1, 1));
        assertEquals(1, e.requested());                          // int
        assertEquals(0, e.available());                          // int

        Sku z9 = Sku.of("Z-9");
        assertThrows(InsufficientStockException.class, () -> inv.reserve(z9, 1));
        assertEquals(1, inv.skuCount());                         // int — did the failed reserve create "Z-9"?
        assertEquals(0, inv.available(z9));                      // int

        assertThrows(IllegalArgumentException.class, () -> inv.add(a1, 0));             // exception class
        assertThrows(IllegalArgumentException.class, () -> inv.reserve(null, 1));       // exception class
    }

    @Test
    void eightThreadsNeverOversell() {
        Inventory inv = new Inventory();
        Sku a1 = Sku.of("A-1");
        inv.add(a1, 1000);                                        // 1000 units; 8 threads × 200 attempts = 1600 attempts

        LongAdder sold = new LongAdder();
        LongAdder refused = new LongAdder();

        try (ExecutorService pool = Executors.newFixedThreadPool(8)) {
            for (int t = 0; t < 8; t++) {
                pool.submit(() -> {
                    for (int i = 0; i < 200; i++) {
                        try {
                            inv.reserve(a1, 1);
                            sold.increment();
                        } catch (InsufficientStockException e) {
                            refused.increment();
                        }
                    }
                });
            }
        }                                                         // close() = shutdown + wait for all 1600 attempts

        assertEquals(1000L, sold.sum());                             // long
        assertEquals(600L, refused.sum());                          // long
        assertEquals(0, inv.available(a1));                      // int
        assertEquals(1600L, sold.sum() + refused.sum());             // long
    }
}