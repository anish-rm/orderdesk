package com.orderdesk.order;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderStatusTest {
    @Test
    void constantsAreSingletonsAndValuesIsACopy() {
        OrderStatus[] first  = OrderStatus.values();
        OrderStatus[] second = OrderStatus.values();

        assertEquals(OrderStatus.PAID, first[1]);
        assertEquals(false, first == second);                               // 1
        assertEquals(true, first[1] == second[1]);                         // 2
        assertEquals(true, OrderStatus.valueOf("PAID") == OrderStatus.PAID); // 3
        assertEquals(-2, OrderStatus.PAID.compareTo(OrderStatus.DELIVERED)); // 4  (an int)
        assertEquals(4, OrderStatus.CANCELLED.ordinal());               // 5
        assertEquals(false, OrderStatus.PAID.equals("PAID"));               // 6
        assertThrows(IllegalArgumentException.class, () -> OrderStatus.valueOf("paid"));             // 7  (exception class)
        assertThrows(NullPointerException.class, () -> OrderStatus.valueOf(null));               // 8
    }

    @Test
    void codesAreStableIdentifiers() {
        assertEquals("S", OrderStatus.SHIPPED.code());                     // 1
        assertEquals(OrderStatus.CANCELLED, OrderStatus.fromCode("X"));                       // 2  (a constant)
        assertEquals(true, OrderStatus.fromCode("X").isTerminal());          // 3
        assertEquals(true, OrderStatus.PAID.getClass() == OrderStatus.class); // 4  (OrderStatus has NO constant bodies)
        assertThrows(IllegalArgumentException.class, () -> OrderStatus.fromCode("S "));               // 5
    }

    @Test
    void enumCollectionsUseOrdinalOrder() {
        java.util.Map<OrderStatus, Integer> m = new java.util.EnumMap<>(OrderStatus.class);
        m.put(OrderStatus.CANCELLED, 1);
        m.put(OrderStatus.NEW, 2);
        m.put(OrderStatus.SHIPPED, 3);
        assertEquals("{NEW=2, SHIPPED=3, CANCELLED=1}", m.toString());                                           // 1  exact string

        java.util.Set<OrderStatus> s = java.util.EnumSet.range(OrderStatus.PAID, OrderStatus.DELIVERED);
        assertEquals(3, s.size());                                                  // 2
        assertEquals(false, s.contains(OrderStatus.NEW));                               // 3
        assertEquals("[NEW, CANCELLED]", java.util.EnumSet.complementOf((java.util.EnumSet<OrderStatus>) s).toString()); // 4

        assertThrows(NullPointerException.class, () -> m.put(null, 0));                                      // 5
    }

}

