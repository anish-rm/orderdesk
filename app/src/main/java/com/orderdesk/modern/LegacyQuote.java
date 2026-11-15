package com.orderdesk.modern;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class LegacyQuote {
    private final String customer;
    private final List<String> skus;
    private final String tier;   // "BASIC", "PRO" or "ENTERPRISE"

    public LegacyQuote(String customer, List<String> skus, String tier) {
        this.customer = customer;
        this.skus = Collections.unmodifiableList(new ArrayList<>(skus));
        this.tier = tier;
    }

    public String getCustomer() { return customer; }
    public List<String> getSkus() { return skus; }
    public String getTier() { return tier; }

    public int discountPercent() {
        int pct;
        switch (tier) {
            case "BASIC": pct = 0;  break;
            case "PRO":   pct = 10; break;
            default:      pct = 20;
        }
        return pct;
    }

    public String describe(Object extra) {
        String note;
        if (extra instanceof Integer) {
            Integer n = (Integer) extra;
            note = "qty " + n;
        } else if (extra instanceof String) {
            String s = (String) extra;
            note = "note " + s;
        } else {
            note = "none";
        }
        return "Quote for " + customer + "\n" + "tier " + tier + "\n" + note + "\n";
    }

    @Override public boolean equals(Object o) {
        if (!(o instanceof LegacyQuote)) return false;
        LegacyQuote q = (LegacyQuote) o;
        return customer.equals(q.customer) && skus.equals(q.skus) && tier.equals(q.tier);
    }
    @Override public int hashCode() { return Objects.hash(customer, skus, tier); }
    @Override public String toString() { return "LegacyQuote{" + customer + "," + skus + "," + tier + "}"; }
}