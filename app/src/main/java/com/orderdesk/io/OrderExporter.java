package com.orderdesk.io;

import com.orderdesk.order.Order;
import com.orderdesk.order.OrderStatus;
import com.orderdesk.repo.Repository;

import java.io.IOException;
import java.util.*;

public final class OrderExporter {
    private final Repository<Order, String> repo;
    private final OrderSink sink;
    public OrderExporter(Repository<Order, String> repo, OrderSink sink){
        this.repo = Objects.requireNonNull(repo, "Repo is required");
        this.sink = Objects.requireNonNull(sink, "Sink is required");
    }
    public int exportPaid() throws IOException {
        List<Order> paid = repo.findAll().stream()
                .filter( o -> o.status() == OrderStatus.PAID)
                .sorted(Comparator.comparing(Order::id)).toList();
        if(paid.isEmpty()) return 0;
        sink.write(paid);
        return paid.size();
    }
}
