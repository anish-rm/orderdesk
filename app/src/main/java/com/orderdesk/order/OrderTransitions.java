package com.orderdesk.order;

public class OrderTransitions {
    public static OrderStatus apply(OrderStatus current, OrderEvent event){
        return switch (event){
            case Paid(long cents) when current == OrderStatus.NEW -> OrderStatus.PAID;
            case Cancelled(String reason) when current == OrderStatus.NEW -> OrderStatus.CANCELLED;
            case Shipped(String carrier, String trackingId) when current == OrderStatus.PAID -> OrderStatus.SHIPPED;
            case Cancelled(String reason) when current == OrderStatus.PAID -> OrderStatus.CANCELLED;
            case Delivered() when current == OrderStatus.SHIPPED -> OrderStatus.DELIVERED;
            default -> throw new IllegalStateException(current.name() +" "+event.toString());
        };
    }
}
