package com.orderdesk.order;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class OrderEventTest {
    @Test
    void legalTransitionsFollowTheTable() {
        assertEquals(OrderStatus.PAID, OrderTransitions.apply(OrderStatus.NEW,     new Paid(1999)));              // 1
        assertEquals(OrderStatus.CANCELLED, OrderTransitions.apply(OrderStatus.NEW,     new Cancelled("changed mind"))); // 2
        assertEquals(OrderStatus.SHIPPED, OrderTransitions.apply(OrderStatus.PAID,    new Shipped("UPS", "1Z999")));  // 3
        assertEquals(OrderStatus.CANCELLED, OrderTransitions.apply(OrderStatus.PAID,    new Cancelled("fraud")));       // 4
        assertEquals(OrderStatus.DELIVERED, OrderTransitions.apply(OrderStatus.SHIPPED, new Delivered()));              // 5
    }

    @Test
    void illegalTransitionsThrow() {
        assertThrows(IllegalStateException.class, () -> OrderTransitions.apply(OrderStatus.DELIVERED, new Cancelled("late")));  // 6  exception class
        assertThrows(IllegalStateException.class, () -> OrderTransitions.apply(OrderStatus.NEW, new Delivered()));              // 7  exception class
        assertThrows(NullPointerException.class, () -> OrderTransitions.apply(OrderStatus.NEW, null));                         // 8  exception class — pattern switch, no case null (D16 M2 Step 5)
    }

    @Test
    void eventsAreRecords() {
        assertEquals("Shipped[carrier=UPS, trackingId=1Z999]", new Shipped("UPS", "1Z999").toString());                                   // 9  exact string (D15 record toString)
        assertEquals(true, new Delivered().equals(new Delivered()));
    }

    @Test
    void statusAgreesWithTheTable() {
        assertEquals(true, OrderStatus.NEW.canTransitionTo(OrderStatus.CANCELLED));
        assertEquals(false, OrderStatus.DELIVERED.canTransitionTo(OrderStatus.CANCELLED));
        assertEquals(true, OrderStatus.PAID.canTransitionTo(OrderStatus.SHIPPED));
    }
}
