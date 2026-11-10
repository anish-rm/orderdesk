package com.orderdesk.pricing;

import static com.orderdesk.pricing.NoDiscount.INSTANCE;

public sealed interface Discount permits PercentOff,AmountOff, NoDiscount, Combo {
    long apply(long unitPriceCents);
    String name();

    default String describe(){
        return "Discount[" + name() + "]";
    }


    static Discount none(){
        return INSTANCE;
    }
}
