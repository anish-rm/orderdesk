package com.orderdesk.order;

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

    public static OrderStatus fromCode(String code) {
        for (OrderStatus s : values()) {
            if (s.code.equals(code)) return s;
        }
        throw new IllegalArgumentException("unknown status code: '" + code + "'");
    }

    public boolean isTerminal() {
        return this == DELIVERED || this == CANCELLED;
    }

    public boolean canTransitionTo(OrderStatus next){
        return switch(this){
            //'switch' expression does not cover all possible input values
            case NEW -> next == PAID || next == CANCELLED;
            case PAID -> next == SHIPPED || next == CANCELLED;
            case SHIPPED -> next == DELIVERED;
            case DELIVERED, CANCELLED -> false;
        };
    }
}
