package com.orderdesk.order;

public record Cancelled(String reason) implements OrderEvent {
}
