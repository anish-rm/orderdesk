package com.orderdesk.catalog;

import java.util.Locale;

public record Sku(String code) implements Comparable<Sku> {

    public Sku{
        if (code == null)             throw new IllegalArgumentException("sku is required");
        code = code.strip();
        if (code.isEmpty())          throw new IllegalArgumentException("sku must not be blank");
        if (code.contains(" "))      throw new IllegalArgumentException("sku must not contain spaces: '" + code + "'");
        code = code.toUpperCase(Locale.ROOT);
    }
    public static Sku of(String raw) {
        return new Sku(raw);
    }

    @Override
    public int compareTo(Sku o) {
        return code.compareTo(o.code);
    }
}
