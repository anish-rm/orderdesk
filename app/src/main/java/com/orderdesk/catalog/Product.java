package com.orderdesk.catalog;

public final class Product {
    private final Sku sku;
    private final String name;
    private final long unitPriceCents;

    public Product(Sku sku, String name, long unitPriceCents) {
        if (sku == null)          throw new IllegalArgumentException("sku is required");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name must not be blank");
        if (unitPriceCents <= 0)  throw new IllegalArgumentException("unitPriceCents must be positive: " + unitPriceCents);
        this.sku = sku;
        this.name = name;
        this.unitPriceCents = unitPriceCents;
    }
    public Product(String skuCode, String name, long unitPriceCents) {
        this(Sku.of(skuCode), name, unitPriceCents);
    }
    public Sku sku() {
        return this.sku;
    }
    public String name() {
        return this.name;
    }
    public long unitPriceCents() {
        return this.unitPriceCents;
    }
}