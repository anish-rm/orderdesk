package com.orderdesk.catalog;

import com.orderdesk.repo.Identifiable;

public final class Product implements Identifiable<Sku> {
    private final Sku sku;
    private final String name;
    private final long unitPriceCents;

    public Product(Sku sku, String name, long unitPriceCents) {
        if (sku == null)          throw new IllegalArgumentException("sku is required");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name must not be blank");
        if (unitPriceCents <= 0)  throw new IllegalArgumentException("unitPriceCents must be positive: " + unitPriceCents);
        name = name.strip();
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

    @Override
    public boolean equals(Object obj) {
        if(obj == this) return true;
        if(!(obj instanceof Product other)) return false;
        return sku.equals(other.sku);
    }

    @Override
    public int hashCode() {
        return sku.hashCode();
    }

    @Override
    public String toString() {
        return "Product[sku="+ sku.toString() +", name="+ name + ", unitPriceCents="+ unitPriceCents + "]";
    }

    @Override public Sku id() { return sku; }
}

