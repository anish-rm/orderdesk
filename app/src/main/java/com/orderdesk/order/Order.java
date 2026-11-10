package com.orderdesk.order;

import com.orderdesk.pricing.Discount;
import com.orderdesk.repo.Identifiable;

import java.util.List;

public record Order(String id, List<OrderLine> lines, OrderStatus status) implements Identifiable<String> {
    public Order {
        if (id == null || id.isBlank())  throw new IllegalArgumentException("id must not be blank");
        if (lines == null) throw new IllegalArgumentException("lines are required");
        if (status == null) throw new IllegalArgumentException("status is required");
        lines = List.copyOf(lines);
        if (lines.isEmpty()) throw new IllegalArgumentException("order needs at least one line");
    }
    public Order(String id, List<OrderLine> lines) {
        this(id, lines, OrderStatus.NEW);
    }
    public Order apply(OrderEvent event) {
        return new Order(id, lines, OrderTransitions.apply(status, event));                  // returns a NEW order; the old one is unchanged
    }

    public long totalCents() {
        return totalCents(Discount.none());
    }

    public long totalCents(Discount d) {
        long sum = 0;
        for(var x:lines){
            sum += x.lineTotalCents(d);
        }
        return sum;
    }
}