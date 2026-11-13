package com.orderdesk.io;

import com.orderdesk.order.Order;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public final class FileOrderSink implements OrderSink{

    private final Path target;

    public FileOrderSink(Path target){
        this.target = Objects.requireNonNull(target, "target is required");;
    }
    @Override
    public void write(List<Order> orders) throws IOException {
        OrderTextFile.write(orders, target.toFile());
    }
}