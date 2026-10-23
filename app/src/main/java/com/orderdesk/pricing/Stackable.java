package com.orderdesk.pricing;

public interface Stackable {
    int parts();                                                  // how many discounts are stacked
    default String describe() { return parts() + "-part stack"; }
}