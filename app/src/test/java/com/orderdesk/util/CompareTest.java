package com.orderdesk.util;

import com.orderdesk.order.OrderStatus;
import org.junit.jupiter.api.Test;

import static com.orderdesk.util.Compare.max;
import static org.junit.jupiter.api.Assertions.*;

public class CompareTest {
    @Test
    void stringCompare(){
        assertEquals("apple", max("Zed","apple"));
    }

    @Test
    void enumCompare(){
        assertEquals(OrderStatus.SHIPPED, max(OrderStatus.SHIPPED, OrderStatus.NEW));
    }

    @Test
    void longCompare(){
        assertEquals(10L, max(10L, 9L));
    }
}
