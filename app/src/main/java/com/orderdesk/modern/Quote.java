package com.orderdesk.modern;

import java.util.List;
import java.util.Objects;

public record Quote(String customer, List<String> skus, Tier tier) {
    public Quote{
        customer = Objects.requireNonNull(customer);
        tier = Objects.requireNonNull(tier);
        skus = Objects.requireNonNull(skus);
        skus = List.copyOf(skus);
        if(skus.isEmpty()) throw new IllegalArgumentException("List cannot be empty");
    }

    public int discountPercent(){
        return switch (tier) {
            case BASIC -> 0;
            case PRO -> 10;
            case ENTERPRISE -> 20;
        };
    }

    public String describe(Object extra){
        return switch (extra) {
            case Integer n -> formatForDescribe("qty "+n);
            case String s -> formatForDescribe("note "+s);
            default -> formatForDescribe("none");
        };
    }
    private String formatForDescribe(String note){
            return "Quote for " + customer + "\n" + "tier " + tier.name() + "\n" + note + "\n";
    }
}
