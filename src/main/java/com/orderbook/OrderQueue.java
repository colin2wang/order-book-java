package com.orderbook;

import java.math.BigDecimal;
import java.util.LinkedList;
import java.util.Queue;
import java.util.List;
import java.util.ArrayList;
import java.util.Objects;

/**
 * OrderQueue stores and manages a chain of orders at the same price level
 */
public class OrderQueue {
    private BigDecimal volume;
    private final BigDecimal price;
    private final Queue<Order> orders;

    /**
     * Creates and initializes an OrderQueue object
     *
     * @param price the price level of the queue
     */
    public OrderQueue(BigDecimal price) {
        this.price = Objects.requireNonNull(price, "Price cannot be null");
        this.volume = BigDecimal.ZERO;
        this.orders = new LinkedList<>();
    }

    /**
     * Returns the number of orders in the queue
     *
     * @return the number of orders in the queue
     */
    public int size() {
        return orders.size();
    }

    /**
     * Returns the price level of the queue
     *
     * @return the price level of the queue
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * Returns the total volume of orders in the queue
     *
     * @return the total volume of orders in the queue
     */
    public BigDecimal getVolume() {
        return volume;
    }

    /**
     * Returns the first order in the queue (head)
     *
     * @return the first order in the queue
     */
    public Order getHead() {
        return orders.peek();
    }

    /**
     * Adds an order to the end of the queue
     *
     * @param order the order to add
     * @return true if the order was added successfully
     */
    public boolean append(Order order) {
        if (order == null) {
            return false;
        }
        volume = volume.add(order.getQuantity());
        return orders.offer(order);
    }

    /**
     * Removes and returns the first order in the queue
     *
     * @return the first order in the queue, or null if the queue is empty
     */
    public Order remove() {
        Order order = orders.poll();
        if (order != null) {
            volume = volume.subtract(order.getQuantity());
        }
        return order;
    }

    /**
     * Updates an order in the queue
     *
     * @param oldOrder the old order to replace
     * @param newOrder the new order
     * @return true if the order was updated successfully
     */
    public boolean update(Order oldOrder, Order newOrder) {
        if (oldOrder == null || newOrder == null) {
            return false;
        }
        volume = volume.subtract(oldOrder.getQuantity());
        volume = volume.add(newOrder.getQuantity());
        orders.remove(oldOrder);
        return orders.offer(newOrder);
    }

    /**
     * Returns all orders in the queue
     *
     * @return a list of all orders in the queue
     */
    public List<Order> getAllOrders() {
        return new ArrayList<>(orders);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("\nqueue length: %d, price: %s, volume: %s, orders:", size(), getPrice(), getVolume()));
        for (Order order : orders) {
            String str = String.format("\n\tid: %s, volume: %s, time: %s", order.getId(), order.getQuantity(), order.getPrice());
            sb.append(str);
        }
        return sb.toString();
    }
}