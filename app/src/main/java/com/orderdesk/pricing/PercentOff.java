package com.orderdesk.pricing;

public class PercentOff extends Discount{
    private final int percent;
    public PercentOff(int percent){
        if(percent < 1 || percent > 100) throw new IllegalArgumentException("Percent must be between 1 to 100. Provided:" + percent);
        this.percent = percent;
        super();
    }

    @Override
    public long apply(long unitPriceCents) {
        return unitPriceCents - (unitPriceCents * percent / 100);
    }

    @Override
    protected String name() {
        return this.percent + "% off";
    }
}
