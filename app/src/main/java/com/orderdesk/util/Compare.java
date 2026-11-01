package com.orderdesk.util;

public final class Compare {
    private Compare() {};
    public static <T extends Comparable<T>> T max(T a, T b){
        return a.compareTo(b) >= 0 ? a : b;
    }
}
