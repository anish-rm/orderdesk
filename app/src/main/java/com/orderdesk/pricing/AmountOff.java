package com.orderdesk.pricing;

public class AmountOff extends Discount{
    private final long cents;
    public AmountOff(long cents){
        if(cents <= 0) throw new IllegalArgumentException("Amount should be greater than 0");
        this.cents = cents;
    }

    @Override
    public long apply(long unitPriceCents) {
        return Math.max(0, unitPriceCents - cents);
    }

    @Override
    protected String name() {
        return this.cents + " cents off";
    }
}
