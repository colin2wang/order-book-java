package com.orderbook;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

/**
 * OrderBook implements standard matching algorithm
 */
public class OrderBook {
    private final Map<String, Order> orders; // orderId -> Order
    
    private final OrderSide asks; // Sell orders
    private final OrderSide bids; // Buy orders

    /**
     * Creates a new OrderBook object
     */
    public OrderBook() {
        this.orders = new HashMap<>();
        this.bids = new OrderSide(); // Buy orders
        this.asks = new OrderSide(); // Sell orders
    }

    /**
     * Gets the OrderSide for the specified side
     *
     * @param side the side (BUY or SELL)
     * @return the OrderSide for the specified side
     */
    public OrderSide getOrderSide(Side side) {
        return side == Side.BUY ? bids : asks;
    }

    /**
     * Processes a market order immediately getting definite quantity from the order book with market price
     *
     * @param side     the side of the order (BUY or SELL)
     * @param quantity the quantity to trade
     * @return a ProcessResult containing the results of processing the order
     * @throws OrderBookException if the quantity is invalid
     */
    public ProcessResult processMarketOrder(Side side, BigDecimal quantity) throws OrderBookException {
        if (quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new OrderBookException("Invalid quantity");
        }

        OrderSide sideToProcess;
        if (side == Side.BUY) {
            sideToProcess = asks; // When buying, we process against asks (sell orders)
        } else {
            sideToProcess = bids; // When selling, we process against bids (buy orders)
        }

        BigDecimal quantityLeft = quantity;
        List<Order> doneOrders = new ArrayList<>();
        Order partialOrder = null;
        BigDecimal partialQuantityProcessed = BigDecimal.ZERO;

        while (quantityLeft.compareTo(BigDecimal.ZERO) > 0 && sideToProcess.size() > 0) {
            OrderQueue bestPriceQueue = (side == Side.BUY) ? asks.getMinPriceQueue() : bids.getMaxPriceQueue();
            if (bestPriceQueue == null) {
                break;
            }

            // Process orders in the queue
            List<Order> ordersInQueue = bestPriceQueue.getAllOrders();
            Iterator<Order> iterator = ordersInQueue.iterator();
            
            while (iterator.hasNext() && quantityLeft.compareTo(BigDecimal.ZERO) > 0) {
                Order order = iterator.next();
                BigDecimal orderQuantity = order.getQuantity();
                
                if (quantityLeft.compareTo(orderQuantity) >= 0) {
                    // Fully consume this order
                    doneOrders.add(order);
                    quantityLeft = quantityLeft.subtract(orderQuantity);
                    orders.remove(order.getId());
                    iterator.remove();
                } else {
                    // Partially consume this order
                    BigDecimal newQuantity = orderQuantity.subtract(quantityLeft);
                    Order updatedOrder = new Order(
                        order.getId(),
                        order.getSide(),
                        newQuantity,
                        order.getPrice(),
                        order.getTimestamp()
                    );
                    
                    partialOrder = updatedOrder;
                    partialQuantityProcessed = quantityLeft;
                    quantityLeft = BigDecimal.ZERO;
                    
                    // Update the order in our records
                    orders.put(order.getId(), updatedOrder);
                }
            }
            
            // If we've consumed all orders in this queue, remove it
            if (ordersInQueue.isEmpty()) {
                if (side == Side.BUY) {
                    // Remove from asks
                    Order minAsk = asks.getMinPriceQueue().getHead();
                    if (minAsk != null) {
                        asks.remove(minAsk);
                    }
                } else {
                    // Remove from bids
                    Order maxBid = bids.getMaxPriceQueue().getHead();
                    if (maxBid != null) {
                        bids.remove(maxBid);
                    }
                }
            }
        }

        return new ProcessResult(doneOrders, partialOrder, partialQuantityProcessed, quantityLeft);
    }

    /**
     * Places a new limit order to the OrderBook
     *
     * @param side     the side of the order (BUY or SELL)
     * @param orderId  the unique order ID
     * @param quantity the quantity to trade
     * @param price    the limit price
     * @return a ProcessResult containing the results of processing the order
     * @throws OrderBookException if the order is invalid
     */
    public ProcessResult processLimitOrder(Side side, String orderId, BigDecimal quantity, BigDecimal price) throws OrderBookException {
        // Check if order already exists
        if (orders.containsKey(orderId)) {
            throw new OrderBookException("Order already exists");
        }

        // Validate quantity and price
        if (quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new OrderBookException("Invalid quantity");
        }

        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new OrderBookException("Invalid price");
        }

        BigDecimal quantityToTrade = quantity;
        List<Order> doneOrders = new ArrayList<>();
        Order partialOrder = null;
        BigDecimal partialQuantityProcessed = BigDecimal.ZERO;

        OrderSide sideToAdd;
        OrderSide sideToProcess;
        boolean isBuyOrder = side == Side.BUY;

        if (isBuyOrder) {
            sideToAdd = bids;
            sideToProcess = asks;
        } else {
            sideToAdd = asks;
            sideToProcess = bids;
        }

        // Try to match with existing orders
        while (quantityToTrade.compareTo(BigDecimal.ZERO) > 0 && sideToProcess.size() > 0) {
            OrderQueue bestPriceQueue = isBuyOrder ? asks.getMinPriceQueue() : bids.getMaxPriceQueue();
            if (bestPriceQueue == null) {
                break;
            }

            BigDecimal bestPrice = bestPriceQueue.getPrice();
            
            boolean canMatch = isBuyOrder ? 
                price.compareTo(bestPrice) >= 0 :  // Buy order can match if price >= ask price
                price.compareTo(bestPrice) <= 0;   // Sell order can match if price <= bid price

            if (!canMatch) {
                break;
            }

            // Process orders in the queue
            List<Order> ordersInQueue = bestPriceQueue.getAllOrders();
            Iterator<Order> iterator = ordersInQueue.iterator();
            
            while (iterator.hasNext() && quantityToTrade.compareTo(BigDecimal.ZERO) > 0) {
                Order existingOrder = iterator.next();
                BigDecimal existingQuantity = existingOrder.getQuantity();
                
                if (quantityToTrade.compareTo(existingQuantity) >= 0) {
                    // Fully consume the existing order
                    doneOrders.add(existingOrder);
                    quantityToTrade = quantityToTrade.subtract(existingQuantity);
                    orders.remove(existingOrder.getId());
                    iterator.remove();
                } else {
                    // Partially consume the existing order
                    BigDecimal newQuantity = existingQuantity.subtract(quantityToTrade);
                    Order updatedOrder = new Order(
                        existingOrder.getId(),
                        existingOrder.getSide(),
                        newQuantity,
                        existingOrder.getPrice(),
                        existingOrder.getTimestamp()
                    );
                    
                    partialOrder = updatedOrder;
                    partialQuantityProcessed = quantityToTrade;
                    quantityToTrade = BigDecimal.ZERO;
                    
                    // Update the order in our records
                    orders.put(existingOrder.getId(), updatedOrder);
                }
            }
            
            // If we've consumed all orders in this queue, remove it
            if (ordersInQueue.isEmpty()) {
                if (isBuyOrder) {
                    // Remove from asks
                    asks.remove(bestPriceQueue.getHead());
                } else {
                    // Remove from bids
                    bids.remove(bestPriceQueue.getHead());
                }
            }
        }

        // If there's still quantity left to trade, add the order to the book
        if (quantityToTrade.compareTo(BigDecimal.ZERO) > 0) {
            Order newOrder = new Order(orderId, side, quantityToTrade, price, Instant.now());
            if (!doneOrders.isEmpty()) {
                // Some orders were matched, so this order is partially filled
                partialQuantityProcessed = quantity.subtract(quantityToTrade);
                partialOrder = newOrder;
            }
            orders.put(orderId, newOrder);
            sideToAdd.append(newOrder);
        } else {
            // All quantity was matched, add the original order to done orders
            Order originalOrder = new Order(orderId, side, quantity, price, Instant.now());
            doneOrders.add(originalOrder);
        }

        return new ProcessResult(doneOrders, partialOrder, partialQuantityProcessed, BigDecimal.ZERO);
    }

    /**
     * Cancels an order with the given ID
     *
     * @param orderId the ID of the order to cancel
     * @return the cancelled order, or null if not found
     */
    public Order cancelOrder(String orderId) {
        Order order = orders.get(orderId);
        if (order != null) {
            orders.remove(orderId);
            // Remove from the appropriate side
            if (order.getSide() == Side.BUY) {
                bids.remove(order);
            } else {
                asks.remove(order);
            }
            return order;
        }
        return null;
    }

    /**
     * Gets an order by its ID
     *
     * @param orderId the ID of the order
     * @return the order, or null if not found
     */
    public Order getOrder(String orderId) {
        return orders.get(orderId);
    }

    /**
     * Gets the market depth
     *
     * @return the market depth
     */
    public MarketDepth getDepth() {
        return new MarketDepth(asks, bids);
    }

    @Override
    public String toString() {
        return "OrderBook{" +
                "asks=" + asks +
                ", bids=" + bids +
                '}';
    }

    /**
     * Result of processing an order
     */
    public static class ProcessResult {
        private final List<Order> doneOrders;
        private final Order partialOrder;
        private final BigDecimal partialQuantityProcessed;
        private final BigDecimal quantityLeft;

        public ProcessResult(List<Order> doneOrders, Order partialOrder, BigDecimal partialQuantityProcessed, BigDecimal quantityLeft) {
            this.doneOrders = doneOrders != null ? doneOrders : new ArrayList<>();
            this.partialOrder = partialOrder;
            this.partialQuantityProcessed = partialQuantityProcessed != null ? partialQuantityProcessed : BigDecimal.ZERO;
            this.quantityLeft = quantityLeft != null ? quantityLeft : BigDecimal.ZERO;
        }

        public List<Order> getDoneOrders() {
            return doneOrders;
        }

        public Order getPartialOrder() {
            return partialOrder;
        }

        public BigDecimal getPartialQuantityProcessed() {
            return partialQuantityProcessed;
        }

        public BigDecimal getQuantityLeft() {
            return quantityLeft;
        }
    }

    /**
     * Market depth information
     */
    public static class MarketDepth {
        private final OrderSide asks;
        private final OrderSide bids;

        public MarketDepth(OrderSide asks, OrderSide bids) {
            this.asks = asks;
            this.bids = bids;
        }

        public OrderSide getAsks() {
            return asks;
        }

        public OrderSide getBids() {
            return bids;
        }
    }
}