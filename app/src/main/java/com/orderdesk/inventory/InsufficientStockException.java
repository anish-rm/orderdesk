package com.orderdesk.inventory;

import com.orderdesk.OrderDeskException;
import com.orderdesk.catalog.Sku;

import java.util.Objects;

public class InsufficientStockException extends OrderDeskException {
    private final Sku sku;
    private final int requested;
    private final int available;
    public InsufficientStockException(Sku sku, int requested, int available) {
        if (sku == null) throw new IllegalArgumentException("sku is required");
        if(available < 0 || requested < 0) throw new IllegalArgumentException("Requested and available cannot be negative");
        super("sku " + sku + ": requested " + requested + ", available " + available);
        this.sku = sku;
        this.requested = requested;
        this.available = available;
    }
    public Sku sku() { return sku; }
    public int requested() { return requested; }
    public int available() { return available; }
}
