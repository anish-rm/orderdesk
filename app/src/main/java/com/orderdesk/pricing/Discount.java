package com.orderdesk.pricing;

public interface Discount {
    long apply(long unitPriceCents);
    String name();

    default String describe(){
        return "Discount[" + name() + "]";
    }

    static Discount none(){
        return new NoDiscount();
    }
}
