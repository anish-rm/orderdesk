package com.orderdesk.io;

import com.orderdesk.order.Order;

import java.io.IOException;
import java.util.*;

final class FakeOrderSink implements OrderSink {
    final List<List<Order>> writes = new ArrayList<>();
    IOException failWith = null;

    @Override
    public void write(List<Order> orders) throws IOException {
        if (failWith != null) throw failWith;
        writes.add(List.copyOf(orders));
    }
}