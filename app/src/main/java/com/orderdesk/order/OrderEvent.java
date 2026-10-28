package com.orderdesk.order;

record Paid(long cents) implements OrderEvent {}

record Shipped(String carrier, String trackingId) implements OrderEvent {}

record Delivered() implements OrderEvent {}

record Cancelled(String reason) implements OrderEvent{}
public sealed interface OrderEvent permits Paid, Shipped, Delivered, Cancelled{

}

