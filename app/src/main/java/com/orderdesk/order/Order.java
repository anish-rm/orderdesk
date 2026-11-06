package com.orderdesk.order;

import java.util.List;

public record Order(String id, List<OrderLine> lines) {
    public Order {
        if (id == null || id.isBlank())  throw new IllegalArgumentException("id must not be blank");
        lines = List.copyOf(lines);
        if(lines.isEmpty()) throw new IllegalArgumentException("order needs at least one line");
    }
    public long totalCents() {
        long sum = 0;
        for(var x:lines){
            sum += x.lineTotalCents();
        }
        return sum;
    }
}