package com.orderdesk.order;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public enum OrderStatus {
    NEW("N"),
    PAID("P"),
    SHIPPED("S"),
    DELIVERED("D"),
    CANCELLED("X");

    private final String code;

    OrderStatus(String code){
        this.code = code;
    }

    public String code(){
        return this.code;
    }

    private static final Map<String, OrderStatus> BY_CODE=
            Arrays.stream(values()).collect(Collectors.toMap(OrderStatus::code, os -> os));

    public static OrderStatus fromCode(String code) {
        OrderStatus s = BY_CODE.get(code);
        if (s == null) throw new IllegalArgumentException("unknown status code: '" + code + "'");
        return s;
    }

    public boolean isTerminal() {
        return this == DELIVERED || this == CANCELLED;
    }

    public boolean canTransitionTo(OrderStatus next){
        return switch(this){
            case NEW -> next == PAID || next == CANCELLED;
            case PAID -> next == SHIPPED || next == CANCELLED;
            case SHIPPED -> next == DELIVERED;
            case DELIVERED, CANCELLED -> false;
        };
    }
}
