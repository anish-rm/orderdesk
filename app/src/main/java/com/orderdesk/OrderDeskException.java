package com.orderdesk;

public class OrderDeskException extends RuntimeException{
    public OrderDeskException(String message) { super(message); }
    public OrderDeskException(String message, Throwable cause) {super(message,cause);}
}
