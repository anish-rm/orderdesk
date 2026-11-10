package com.orderdesk.pricing;

final class NoDiscount implements Discount{
    static final NoDiscount INSTANCE = new NoDiscount();

    @Override
    public long apply(long unitPriceCents){
        return unitPriceCents;
    }

    @Override
    public String name(){
        return "none";
    }
}
