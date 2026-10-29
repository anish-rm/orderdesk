package com.orderdesk.inventory;

import com.orderdesk.OrderDeskException;
import com.orderdesk.catalog.Sku;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class InsufficientStockExceptionTest {
    @Test
    void carriesDataAndMessage() {
        InsufficientStockException e = new InsufficientStockException(Sku.of("A-1"), 5, 2);
        assertEquals("sku Sku[code=A-1]: requested 5, available 2", e.getMessage());                       // 1  exact — Sku is a record, so "" + sku uses the record toString format
        assertEquals(3, e.requested() - e.available());          // 2
        assertEquals(null, e.getCause());                           // 3
        assertEquals(true, e instanceof OrderDeskException);        // 4
        assertEquals(true, e instanceof RuntimeException);          // 5
        OrderDeskException wrapped = new OrderDeskException("outer", e);
        assertEquals("InsufficientStockException", wrapped.getCause().getClass().getSimpleName());   // 6  exact
    }
}
