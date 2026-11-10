package com.orderdesk.order;

public record Paid(long cents) implements OrderEvent {
}
