package com.orderdesk.pricing;

public final class Combo implements Discount, Stackable{

    private final Discount first;
    private final Discount second;
    public Combo(Discount first, Discount second){
        if(first == null) throw new IllegalArgumentException("First Discount cannot be null");
        if(second == null) throw new IllegalArgumentException("Second Discount cannot be null");
        this.first = first;
        this.second = second;
    }
    @Override
    public long apply(long unitPriceCents) {
        long result = first.apply(unitPriceCents);
        result = second.apply(result);
        return result;
    }

    @Override
    public String name() {
        return first.name() +" then " + second.name();
    }

    @Override
    public int parts() {
        return 2;
    }

    @Override
    public String describe() {
        return Discount.super.describe() +" "+Stackable.super.describe();
    }
}
