package com.orderdesk.order;

import com.orderdesk.catalog.Sku;

public record OrderLine(Sku sku, int quantity, long unitPriceCents) {
    public OrderLine {
        if (sku == null)  throw new IllegalArgumentException("sku is required");
        if (quantity <= 0)  throw new IllegalArgumentException("quantity must be positive: " + quantity);
        if (unitPriceCents <= 0)  throw new IllegalArgumentException("unitPriceCents must be positive: " + unitPriceCents);
    }
    public long lineTotalCents() {
        return this.quantity * this.unitPriceCents;
    }
}