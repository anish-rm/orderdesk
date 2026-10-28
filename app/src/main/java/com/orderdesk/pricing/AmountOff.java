package com.orderdesk.pricing;

public final class AmountOff implements Discount{
    private final long cents;
    public AmountOff(long cents){
        if(cents <= 0) throw new IllegalArgumentException("Amount should be greater than 0, but given : "+cents);
        this.cents = cents;
    }

    @Override
    public long apply(long unitPriceCents) {
        return Math.max(0, unitPriceCents - cents);
    }

    @Override
    public String name() {
        return this.cents + " cents off";
    }
}
