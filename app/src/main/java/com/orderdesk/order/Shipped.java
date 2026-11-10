package com.orderdesk.order;

public record Shipped(String carrier, String trackingId) implements OrderEvent {
}
