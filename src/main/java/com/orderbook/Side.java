package com.orderbook;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Side of the order
 */
public enum Side {
    SELL,
    BUY;

    @JsonValue
    @Override
    public String toString() {
        return this == BUY ? "buy" : "sell";
    }
}