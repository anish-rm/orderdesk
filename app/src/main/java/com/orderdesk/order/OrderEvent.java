package com.orderdesk.order;

public sealed interface OrderEvent permits Paid, Shipped, Delivered, Cancelled{

}

