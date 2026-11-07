package com.orderdesk;                                                      // 1
import com.orderdesk.catalog.Product;                                       // 2

import java.util.Comparator;

public class Demo {                                                         // 3
    static String name(Product p) { return p.name(); }                      // 4
    static int len(Product p)     { return name(p).length(); }              // 5
    public static void main(String[] args) {                                // 6
        System.out.println(len(null));
        int[] n;
    }
}
