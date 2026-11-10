package com.orderdesk.pricing;

public final class PercentOff implements Discount{
    private final int percent;
    public PercentOff(int percent){
        if(percent < 1 || percent > 100) throw new IllegalArgumentException("Percent must be between 1 to 100. Provided:" + percent);
        this.percent = percent;
    }

//    discound round down in the sellers favour
    @Override
    public long apply(long unitPriceCents) {
        return unitPriceCents - (unitPriceCents * percent / 100);
    }

    @Override
    public String name() {
        return this.percent + "% off";
    }
}
