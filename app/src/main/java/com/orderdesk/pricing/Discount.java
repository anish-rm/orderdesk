package com.orderdesk.pricing;

public class Discount {
    public long apply(long unitPriceCents){
        return unitPriceCents;
    }
    protected String name(){
        return "none";
    }

    public final String describe(){
        return "Discount[" + name() + "]";
    }
}
