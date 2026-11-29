package com.orderdesk.io;

import com.orderdesk.catalog.Sku;
import com.orderdesk.order.Order;
import com.orderdesk.order.OrderLine;
import com.orderdesk.order.OrderStatus;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class OrderTextFile {
    private OrderTextFile() {}
    public static void write(List<Order> orders, File file) throws IOException{
        write(orders, file.toPath());
    }
    public static List<Order> read(File file) throws IOException{
        return read(file.toPath());
    }

    public static void write(List<Order> orders, Path file) throws IOException{
        try (BufferedWriter bw = Files.newBufferedWriter(file, StandardCharsets.UTF_8)){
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

    public static List<Order> read(Path file) throws IOException{
        try (Stream<String> lines = Files.lines(file, StandardCharsets.UTF_8)) {
            return lines.map(OrderTextFile::parseLine).toList();
        }
    }

    private static Order parseLine(String orderlog) {
        String[] ordersplit = orderlog.split("\\|");
        String[] linesSplit = ordersplit[2].split(";");
        List<OrderLine> ols = new ArrayList<>();
        for(String l : linesSplit){
            String[] linesplit = l.split(",");
            OrderLine ol = new OrderLine(Sku.of(linesplit[0]), Integer.parseInt(linesplit[1]), Long.parseLong(linesplit[2]));
            ols.add(ol);
        }
        return new Order(ordersplit[0], ols, OrderStatus.fromCode(ordersplit[1]));
    }
}
