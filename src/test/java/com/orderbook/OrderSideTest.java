package com.orderbook;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;

public class OrderSideTest {

    @Test
    void testOrderSideBasicOperations() {
        OrderSide orderSide = new OrderSide();

        Order order1 = new Order(
            "order-1",
            Side.BUY,
            new BigDecimal("10"),
            new BigDecimal("10"),
            Instant.now()
        );

        Order order2 = new Order(
            "order-2",
            Side.BUY,
            new BigDecimal("10"),
            new BigDecimal("20"),
            Instant.now()
        );

        // Initially should be empty
        assertNull(orderSide.getMinPriceQueue());
        assertNull(orderSide.getMaxPriceQueue());

        // Add first order
        assertTrue(orderSide.append(order1));

        // Now min and max should be the same
        assertSame(orderSide.getMinPriceQueue(), orderSide.getMaxPriceQueue());

        // Add second order
        assertTrue(orderSide.append(order2));

        // Check depth and size
        assertEquals(2, orderSide.getDepth());
        assertEquals(2, orderSide.size());

        // Check min and max price queues
        assertEquals(new BigDecimal("10"), orderSide.getMinPriceQueue().getPrice());
        assertEquals(new BigDecimal("20"), orderSide.getMaxPriceQueue().getPrice());

        // Remove first order
        assertTrue(orderSide.remove(order1));

        // Now min and max should be the same again
        assertSame(orderSide.getMinPriceQueue(), orderSide.getMaxPriceQueue());
    }

    @Test
    void testPriceFinding() {
        OrderSide orderSide = new OrderSide();

        // Add orders at different price levels
        orderSide.append(new Order("five", Side.SELL, new BigDecimal("5"), new BigDecimal("130"), Instant.now()));
        orderSide.append(new Order("one", Side.SELL, new BigDecimal("5"), new BigDecimal("170"), Instant.now()));
        orderSide.append(new Order("eight", Side.SELL, new BigDecimal("5"), new BigDecimal("100"), Instant.now()));
        orderSide.append(new Order("two", Side.SELL, new BigDecimal("5"), new BigDecimal("160"), Instant.now()));
        orderSide.append(new Order("four", Side.SELL, new BigDecimal("5"), new BigDecimal("140"), Instant.now()));
        orderSide.append(new Order("six", Side.SELL, new BigDecimal("5"), new BigDecimal("120"), Instant.now()));
        orderSide.append(new Order("three", Side.SELL, new BigDecimal("5"), new BigDecimal("150"), Instant.now()));
        orderSide.append(new Order("seven", Side.SELL, new BigDecimal("5"), new BigDecimal("110"), Instant.now()));

        // Check total volume
        assertEquals(new BigDecimal("40"), orderSide.getVolume());

        // Test lessThan method
        assertEquals(new BigDecimal("100"), orderSide.lessThan(new BigDecimal("101")).getPrice());
        assertEquals(new BigDecimal("140"), orderSide.lessThan(new BigDecimal("150")).getPrice());
        assertNull(orderSide.lessThan(new BigDecimal("100")));

        // Test greaterThan method
        assertEquals(new BigDecimal("170"), orderSide.greaterThan(new BigDecimal("169")).getPrice());
        assertEquals(new BigDecimal("160"), orderSide.greaterThan(new BigDecimal("150")).getPrice());
        assertNull(orderSide.greaterThan(new BigDecimal("170")));
    }

    @Test
    void testGetAllOrders() {
        OrderSide orderSide = new OrderSide();

        Order order1 = new Order("one", Side.BUY, new BigDecimal("1.1"), new BigDecimal("110"), Instant.now());
        Order order2 = new Order("two", Side.BUY, new BigDecimal("2.2"), new BigDecimal("220"), Instant.now());
        Order order3 = new Order("three", Side.SELL, new BigDecimal("3.3"), new BigDecimal("330"), Instant.now());

        orderSide.append(order1);
        orderSide.append(order2);
        orderSide.append(order3);

        Collection<Order> allOrders = orderSide.getAllOrders();
        assertEquals(3, allOrders.size());
        assertTrue(allOrders.contains(order1));
        assertTrue(allOrders.contains(order2));
        assertTrue(allOrders.contains(order3));
    }
}