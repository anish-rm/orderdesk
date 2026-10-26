package com.orderdesk.catalog;

import org.junit.jupiter.api.Test;

import javax.naming.OperationNotSupportedException;

import static org.junit.jupiter.api.Assertions.*;

public class RecordLimitsTest {
    @Test
    void recordsAreOnlyShallowlyImmutable() {
        record Cart(java.util.List<String> items) { }
        record SafeCart(java.util.List<String> items) {
            SafeCart { items = java.util.List.copyOf(items); }
        }

        java.util.List<String> list = new java.util.ArrayList<>();
        list.add("A");
        Cart c = new Cart(list);
        SafeCart s = new SafeCart(list);
        list.add("B");

        assertEquals(2, c.items().size());                    // 1
        assertEquals(1, s.items().size());                    // 2
        assertEquals("Cart[items=[A, B]]", c.toString());                      // 3  exact
        assertEquals(true, c.items() == list);                   // 4
        assertEquals(false, s.items() == list);                   // 5
        assertThrows(UnsupportedOperationException.class, () -> s.items().add("C"));            // 6  (what List.copyOf's result throws on mutation — name the class)
    }
}
