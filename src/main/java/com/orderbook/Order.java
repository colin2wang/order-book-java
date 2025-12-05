package com.orderbook;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Order stores information about a request
 */
public class Order {
    private final Side side;
    private final String id;
    private final Instant timestamp;
    private final BigDecimal quantity;
    private final BigDecimal price;

    /**
     * Creates a new Order object
     *
     * @param orderId   the unique identifier for the order
     * @param side      the side of the order (Buy or Sell)
     * @param quantity  the quantity of the order
     * @param price     the price of the order
     * @param timestamp the timestamp of the order
     */
    public Order(String orderId, Side side, BigDecimal quantity, BigDecimal price, Instant timestamp) {
        this.id = Objects.requireNonNull(orderId, "Order ID cannot be null");
        this.side = Objects.requireNonNull(side, "Side cannot be null");
        this.quantity = Objects.requireNonNull(quantity, "Quantity cannot be null");
        this.price = Objects.requireNonNull(price, "Price cannot be null");
        this.timestamp = Objects.requireNonNull(timestamp, "Timestamp cannot be null");
    }

    /**
     * Returns the order ID
     *
     * @return the order ID
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the side of the order
     *
     * @return the side of the order
     */
    public Side getSide() {
        return side;
    }

    /**
     * Returns the quantity of the order
     *
     * @return the quantity of the order
     */
    public BigDecimal getQuantity() {
        return quantity;
    }

    /**
     * Returns the price of the order
     *
     * @return the price of the order
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * Returns the timestamp of the order
     *
     * @return the timestamp of the order
     */
    public Instant getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return String.format("\n\"%s\":\n\tside: %s\n\tquantity: %s\n\tprice: %s\n\ttime: %s\n",
                getId(), getSide(), getQuantity(), getPrice(), getTimestamp());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Order order = (Order) o;
        return Objects.equals(id, order.id) &&
                side == order.side &&
                Objects.equals(quantity, order.quantity) &&
                Objects.equals(price, order.price) &&
                Objects.equals(timestamp, order.timestamp);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, side, quantity, price, timestamp);
    }
}