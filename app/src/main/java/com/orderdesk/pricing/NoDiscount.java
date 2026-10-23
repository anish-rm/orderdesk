package com.orderdesk.pricing;

final class NoDiscount implements Discount{
    @Override
    public long apply(long unitPriceCents){
        return unitPriceCents;
    }

    @Override
    public String name(){
        return "none";
    }
}
