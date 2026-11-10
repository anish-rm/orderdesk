package com.orderdesk.order;

public final class OrderTransitions {
    private OrderTransitions(){};
    public static OrderStatus apply(OrderStatus current, OrderEvent event) {
        return switch (event) {
            case Paid p      -> to(current, event, OrderStatus.NEW,     OrderStatus.PAID);
            case Shipped s   -> to(current, event, OrderStatus.PAID,    OrderStatus.SHIPPED);
            case Delivered d -> to(current, event, OrderStatus.SHIPPED, OrderStatus.DELIVERED);
            case Cancelled c -> current == OrderStatus.NEW || current == OrderStatus.PAID
                    ? OrderStatus.CANCELLED
                    : illegal(current, event);
        };
    }

    private static OrderStatus to(OrderStatus current, OrderEvent event, OrderStatus required, OrderStatus next) {
        return current == required ? next : illegal(current, event);
    }

    private static OrderStatus illegal(OrderStatus current, OrderEvent event) {
        throw new IllegalStateException("cannot apply " + event + " to an order in status " + current);
    }
}   
