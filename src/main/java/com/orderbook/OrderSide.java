package com.orderbook;

import java.math.BigDecimal;
import java.util.*;

/**
 * OrderSide implements facade to operations with order queue
 */
public class OrderSide {
    // Using TreeMap to maintain price levels in sorted order
    private final TreeMap<BigDecimal, OrderQueue> priceLevels;
    private final Map<String, OrderQueue> ordersByPrice;
    
    private BigDecimal volume;
    private int numOrders;
    private int depth;

    /**
     * Creates a new OrderSide manager
     */
    public OrderSide() {
        // TreeMap sorts in ascending order by default
        this.priceLevels = new TreeMap<>();
        this.ordersByPrice = new HashMap<>();
        this.volume = BigDecimal.ZERO;
        this.numOrders = 0;
        this.depth = 0;
    }

    /**
     * Returns the number of orders
     *
     * @return the number of orders
     */
    public int size() {
        return numOrders;
    }

    /**
     * Returns the depth of market (number of price levels)
     *
     * @return the depth of market
     */
    public int getDepth() {
        return depth;
    }

    /**
     * Returns the total volume of orders
     *
     * @return the total volume of orders
     */
    public BigDecimal getVolume() {
        return volume;
    }

    /**
     * Appends an order to the appropriate price level
     *
     * @param order the order to append
     * @return true if the order was appended successfully
     */
    public boolean append(Order order) {
        BigDecimal price = order.getPrice();
        String priceKey = price.toString();

        OrderQueue priceQueue = ordersByPrice.get(priceKey);
        if (priceQueue == null) {
            priceQueue = new OrderQueue(order.getPrice());
            ordersByPrice.put(priceKey, priceQueue);
            priceLevels.put(price, priceQueue);
            depth++;
        }
        
        numOrders++;
        volume = volume.add(order.getQuantity());
        return priceQueue.append(order);
    }

    /**
     * Removes an order from its price level
     *
     * @param order the order to remove
     * @return true if the order was removed successfully
     */
    public boolean remove(Order order) {
        BigDecimal price = order.getPrice();
        String priceKey = price.toString();

        OrderQueue priceQueue = ordersByPrice.get(priceKey);
        if (priceQueue != null) {
            // Try to remove the order from the queue
            List<Order> ordersInQueue = priceQueue.getAllOrders();
            boolean orderFound = ordersInQueue.remove(order);
            
            if (orderFound) {
                priceQueue = new OrderQueue(price); // Recreate the queue without the order
                for (Order remainingOrder : ordersInQueue) {
                    priceQueue.append(remainingOrder);
                }
                
                // Update the mappings
                if (priceQueue.size() > 0) {
                    ordersByPrice.put(priceKey, priceQueue);
                    priceLevels.put(price, priceQueue);
                } else {
                    ordersByPrice.remove(priceKey);
                    priceLevels.remove(price);
                    depth--;
                }
                
                numOrders--;
                volume = volume.subtract(order.getQuantity());
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the order queue with the maximum price
     *
     * @return the order queue with the maximum price, or null if empty
     */
    public OrderQueue getMaxPriceQueue() {
        if (depth > 0) {
            return priceLevels.lastEntry().getValue();
        }
        return null;
    }

    /**
     * Returns the order queue with the minimum price
     *
     * @return the order queue with the minimum price, or null if empty
     */
    public OrderQueue getMinPriceQueue() {
        if (depth > 0) {
            return priceLevels.firstEntry().getValue();
        }
        return null;
    }

    /**
     * Returns the nearest OrderQueue with price less than the given price
     *
     * @param price the reference price
     * @return the nearest OrderQueue with price less than the given price, or null if none exists
     */
    public OrderQueue lessThan(BigDecimal price) {
        Map.Entry<BigDecimal, OrderQueue> lowerEntry = priceLevels.lowerEntry(price);
        return lowerEntry != null ? lowerEntry.getValue() : null;
    }

    /**
     * Returns the nearest OrderQueue with price greater than the given price
     *
     * @param price the reference price
     * @return the nearest OrderQueue with price greater than the given price, or null if none exists
     */
    public OrderQueue greaterThan(BigDecimal price) {
        Map.Entry<BigDecimal, OrderQueue> higherEntry = priceLevels.higherEntry(price);
        return higherEntry != null ? higherEntry.getValue() : null;
    }

    /**
     * Returns all orders
     *
     * @return a collection of all orders
     */
    public Collection<Order> getAllOrders() {
        List<Order> allOrders = new ArrayList<>();
        for (OrderQueue queue : priceLevels.values()) {
            allOrders.addAll(queue.getAllOrders());
        }
        return allOrders;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        OrderQueue level = getMaxPriceQueue();
        while (level != null) {
            sb.append(String.format("\n%s -> %s", level.getPrice(), level.getVolume()));
            BigDecimal currentPrice = level.getPrice();
            level = lessThan(currentPrice);
        }
        return sb.toString();
    }
}