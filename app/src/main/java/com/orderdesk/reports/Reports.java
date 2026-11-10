package com.orderdesk.reports;

import com.orderdesk.catalog.Sku;
import com.orderdesk.order.Order;
import com.orderdesk.order.OrderLine;

import java.util.*;
import java.util.stream.Collectors;

public final class Reports {
    private Reports() {}

    /** total quantity per SKU across all orders, keys in Sku order (a TreeMap). */
    public static Map<Sku, Long> quantityBySku(List<Order> orders) {
        return orders.stream()
                .flatMap(o -> o.lines().stream())
                .collect(
                        Collectors.groupingBy(
                                OrderLine::sku,
                                TreeMap::new,
                                Collectors.summingLong(OrderLine::quantity)
                                ));
    }

    /** sum of Order.totalCents() over all orders; 0 for an empty list. */
    public static long revenueCents(List<Order> orders) {
        return orders.stream().mapToLong(Order::totalCents).sum();
    }

    /** the order with the largest totalCents(); empty Optional for an empty list. */
    public static Optional<Order> largestOrder(List<Order> orders) {
        return orders.stream().max(Comparator.comparingLong(Order::totalCents));
    }

    /** the n SKU codes with the highest total quantity, highest first; ties broken by Sku ascending;
     fewer than n if there aren't n SKUs. Build on quantityBySku(orders). */
    public static List<String> topSkuCodes(List<Order> orders, int n) {
        return quantityBySku(orders).entrySet().stream()
                .sorted(Comparator.comparingLong(Map.Entry<Sku,Long>::getValue).reversed().thenComparing(Map.Entry.<Sku,Long>comparingByKey()))
                .limit(n)
                .map(Map.Entry<Sku,Long>::getKey)
                .map(Sku::code)
                .toList();
    }

    /** same result as quantityBySku, written as a for loop. */
//    as we are creating a new container and grouping them by sku i will prefer streams than below loop. so this is for testing purpose only
    public static Map<Sku, Long> quantityBySkuLoop(List<Order> orders) {
        Map<Sku, Long> res = new TreeMap<>();
        for(var order:orders){
            for(var line : order.lines()){
                res.merge(line.sku(), (long)line.quantity(), Long::sum);
            }
        }
        return res;
    }

    // JUSTIFICATION (2–3 lines, your words): for quantityBySku, which version would you keep in the codebase, and why —
    // use today's table: does the chain read as the definition of the result, or does the loop say it more plainly?
}