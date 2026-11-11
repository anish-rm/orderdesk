package com.orderdesk.io;

import com.orderdesk.catalog.Sku;
import com.orderdesk.order.Order;
import com.orderdesk.order.OrderLine;
import com.orderdesk.order.OrderStatus;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

public class OrderTextFile {
    public static void write(List<Order> orders, File file) throws IOException{
        try(BufferedWriter bw = new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8))){
            for(var order: orders){
                bw.write(order.id() + "|" +order.status().code() + "|");
                String olcombined = order.lines().stream()
                        .map(line -> line.sku().code() + "," + line.quantity() +"," + line.unitPriceCents())
                        .collect(Collectors.joining(";"));
                bw.write(olcombined);
                bw.newLine();
            }
        }
    }
    public static List<Order> read(File file) throws IOException{
        List<Order> orders = new ArrayList<>();
        try(BufferedReader br = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))){
            String orderlog;
            while((orderlog = br.readLine()) != null){
                String[] ordersplit = orderlog.split("\\|");
                String[] linesSplit = ordersplit[2].split(";");
                List<OrderLine> ols = new ArrayList<>();
                for(String l : linesSplit){
                    String[] linesplit = l.split(",");
                    OrderLine ol = new OrderLine(Sku.of(linesplit[0]), Integer.parseInt(linesplit[1]), Long.parseLong(linesplit[2]));
                    ols.add(ol);
                }
                Order order = new Order(ordersplit[0], ols, OrderStatus.fromCode(ordersplit[1]));
                orders.add(order);
            }
        }
        return orders;
    }
}
