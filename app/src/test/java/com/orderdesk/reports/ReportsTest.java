package com.orderdesk.reports;

import com.orderdesk.catalog.Sku;
import com.orderdesk.order.Order;
import com.orderdesk.order.OrderLine;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ReportsTest {

    private static final List<Order> ORDERS = List.of(
            new Order("o-1", List.of(new OrderLine(Sku.of("a-1"), 2, 500),
                    new OrderLine(Sku.of("b-2"), 1, 1200))),
            new Order("o-2", List.of(new OrderLine(Sku.of("a-1"), 5, 500))),
            new Order("o-3", List.of(new OrderLine(Sku.of("c-3"), 3, 100),
                    new OrderLine(Sku.of("b-2"), 2, 1200))));

    @Test
    void quantityBySkuGroupsAcrossOrders() {
        Map<Sku, Long> qty = Reports.quantityBySku(ORDERS);

        assertEquals(3, qty.size());                                     // ??1
        assertEquals(7L, qty.get(Sku.of("A-1")));                         // ??2  (type matters: the map holds Long)
        assertEquals("TreeMap", qty.getClass().getSimpleName());               // ??3
        assertEquals("[Sku[code=A-1], Sku[code=B-2], Sku[code=C-3]]", qty.keySet().toString());                      // ??4  exact — key order
    }

    @Test
    void revenueAndLargestOrder() {
        assertEquals(7400, Reports.revenueCents(ORDERS));                   // ??5

        Optional<Order> largest = Reports.largestOrder(ORDERS);
        assertEquals("o-3", largest.orElseThrow().id());                   // ??6
    }

    @Test
    void topSkuCodesOrdersByQuantityThenSku() {
        assertEquals(List.of("A-1", "B-2"), Reports.topSkuCodes(ORDERS, 2));        // ??7  strings, e.g. List.of("X-1", "Y-2")
        assertEquals(List.of("A-1", "B-2", "C-3"), Reports.topSkuCodes(ORDERS, 5));        // ??8
    }

    @Test
    void emptyInputGivesEmptyResults() {
        List<Order> none = List.of();

        assertEquals(0, Reports.revenueCents(none));                     // ??9
        assertEquals(false, Reports.largestOrder(none).isPresent());         // ??10
        assertEquals(true, Reports.quantityBySku(none).isEmpty());          // ??11
    }

    @Test
    void loopAndStreamAgree() {
        assertEquals(true, Reports.quantityBySkuLoop(ORDERS).equals(Reports.quantityBySku(ORDERS)));   // ??12
    }
}