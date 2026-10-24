package com.orderdesk.catalog;

import java.util.Locale;

public final class Sku {
    private final String code;

    private Sku(String code) {
        this.code = code;
    }
    public static Sku of(String raw) {
        if (raw == null)             throw new IllegalArgumentException("sku is required");
        String code = raw.strip();
        if (code.isEmpty())          throw new IllegalArgumentException("sku must not be blank");
        if (code.contains(" "))      throw new IllegalArgumentException("sku must not contain spaces: '" + raw + "'");
        return new Sku(code.toUpperCase(Locale.ROOT));
    }
    public String code() {
        return this.code;
    }

    @Override
    public boolean equals(Object obj) {
        if(this == obj) return true;

        if(!(obj instanceof Sku other)) return false;
        return this.code.equals(other.code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }

    @Override
    public String toString() {
        return "Sku["+ this.code + "]";
    }
}
