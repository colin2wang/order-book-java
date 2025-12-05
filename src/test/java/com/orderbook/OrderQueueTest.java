package com.orderbook;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class OrderQueueTest {

    @Test
    void testOrderQueueBasicOperations() {
        BigDecimal price = new BigDecimal("100");
        OrderQueue orderQueue = new OrderQueue(price);

        // Initially queue should be empty
        assertEquals(0, orderQueue.size());
        assertEquals(price, orderQueue.getPrice());
        assertEquals(BigDecimal.ZERO, orderQueue.getVolume());
        assertNull(orderQueue.getHead());

        // Create test orders
        Order order1 = new Order("order-1", Side.BUY, new BigDecimal("10"), price, Instant.now());
        Order order2 = new Order("order-2", Side.BUY, new BigDecimal("20"), price, Instant.now());

        // Add orders to queue
        assertTrue(orderQueue.append(order1));
        assertEquals(1, orderQueue.size());
        assertEquals(new BigDecimal("10"), orderQueue.getVolume());
        assertSame(order1, orderQueue.getHead());

        assertTrue(orderQueue.append(order2));
        assertEquals(2, orderQueue.size());
        assertEquals(new BigDecimal("30"), orderQueue.getVolume()); // 10 + 20
        assertSame(order1, orderQueue.getHead()); // First order should still be head

        // Remove order from queue
        Order removedOrder = orderQueue.remove();
        assertSame(order1, removedOrder);
        assertEquals(1, orderQueue.size());
        assertEquals(new BigDecimal("20"), orderQueue.getVolume());
        assertSame(order2, orderQueue.getHead()); // Second order should now be head

        // Remove last order
        removedOrder = orderQueue.remove();
        assertSame(order2, removedOrder);
        assertEquals(0, orderQueue.size());
        assertEquals(BigDecimal.ZERO, orderQueue.getVolume());
        assertNull(orderQueue.getHead());
    }

    @Test
    void testOrderQueueUpdate() {
        BigDecimal price = new BigDecimal("100");
        OrderQueue orderQueue = new OrderQueue(price);

        Order order1 = new Order("order-1", Side.BUY, new BigDecimal("10"), price, Instant.now());
        Order order2 = new Order("order-2", Side.BUY, new BigDecimal("20"), price, Instant.now());

        // Add orders
        assertTrue(orderQueue.append(order1));
        assertTrue(orderQueue.append(order2));

        // Create updated order
        Order updatedOrder = new Order("order-1", Side.BUY, new BigDecimal("15"), price, Instant.now());

        // Update the order
        assertTrue(orderQueue.update(order1, updatedOrder));
        assertEquals(2, orderQueue.size());
        assertEquals(new BigDecimal("35"), orderQueue.getVolume()); // 15 + 20

        // Verify the updated order is in the queue
        List<Order> orders = orderQueue.getAllOrders();
        assertTrue(orders.contains(updatedOrder));
        assertFalse(orders.contains(order1));
        assertTrue(orders.contains(order2));
    }

    @Test
    void testGetAllOrders() {
        BigDecimal price = new BigDecimal("100");
        OrderQueue orderQueue = new OrderQueue(price);

        Order order1 = new Order("order-1", Side.BUY, new BigDecimal("10"), price, Instant.now());
        Order order2 = new Order("order-2", Side.BUY, new BigDecimal("20"), price, Instant.now());
        Order order3 = new Order("order-3", Side.BUY, new BigDecimal("30"), price, Instant.now());

        // Add orders
        assertTrue(orderQueue.append(order1));
        assertTrue(orderQueue.append(order2));
        assertTrue(orderQueue.append(order3));

        // Get all orders
        List<Order> orders = orderQueue.getAllOrders();
        assertEquals(3, orders.size());
        assertTrue(orders.contains(order1));
        assertTrue(orders.contains(order2));
        assertTrue(orders.contains(order3));

        // Check order sequence (should be FIFO)
        assertSame(order1, orders.get(0));
        assertSame(order2, orders.get(1));
        assertSame(order3, orders.get(2));
    }

    @Test
    void testOrderQueueToString() {
        BigDecimal price = new BigDecimal("100.50");
        OrderQueue orderQueue = new OrderQueue(price);

        Order order = new Order("test-order", Side.SELL, new BigDecimal("25.75"), price, Instant.ofEpochSecond(1620000000));
        orderQueue.append(order);

        String queueString = orderQueue.toString();
        assertTrue(queueString.contains("queue length: 1"));
        assertTrue(queueString.contains("price: 100.50"));
        assertTrue(queueString.contains("volume: 25.75"));
        assertTrue(queueString.contains("id: test-order"));
    }
}