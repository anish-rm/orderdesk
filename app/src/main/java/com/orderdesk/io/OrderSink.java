package com.orderdesk.io;

import com.orderdesk.order.Order;

import java.io.IOException;
import java.util.*;

public interface OrderSink { void write(List<Order> orders) throws IOException; }