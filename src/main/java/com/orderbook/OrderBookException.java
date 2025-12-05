package com.orderbook;

/**
 * Exception thrown by the OrderBook
 */
public class OrderBookException extends Exception {
    public OrderBookException(String message) {
        super(message);
    }
}