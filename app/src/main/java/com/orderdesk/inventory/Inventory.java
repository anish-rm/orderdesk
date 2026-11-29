package com.orderdesk.inventory;

import com.orderdesk.catalog.Sku;

import java.util.concurrent.ConcurrentHashMap;

public final class Inventory {
    private final ConcurrentHashMap<Sku, Integer> stock = new ConcurrentHashMap<>();
    public void add(Sku sku, int quantity){
        if(sku == null) throw new IllegalArgumentException("sku is required");
        if(quantity <= 0 ) throw new IllegalArgumentException("quantity must be positive: " + quantity);
        stock.merge(sku, quantity, Integer::sum);
    }

    public int available(Sku sku){
        if(sku == null) throw new IllegalArgumentException("sku is required");
        return stock.getOrDefault(sku,0);
    }

    public void reserve(Sku sku, int quantity){
        if(sku == null) throw new IllegalArgumentException("sku is required");
        if(quantity <= 0 ) throw new IllegalArgumentException("quantity must be positive: " + quantity);
        stock.compute(sku, (_, current) -> {
            if(current == null) throw new InsufficientStockException(sku, quantity, 0);
            if(quantity > current) throw new InsufficientStockException(sku, quantity, current);
            return current - quantity;
        });
    }

    public int skuCount(){
        return stock.size();
    }
}
