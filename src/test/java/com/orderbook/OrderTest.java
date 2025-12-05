package com.orderbook;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.Instant;

public class OrderTest {

    @Test
    void testOrderCreation() {
        String orderId = "order-1";
        Side side = Side.SELL;
        BigDecimal quantity = new BigDecimal("100");
        BigDecimal price = new BigDecimal("50");
        Instant timestamp = Instant.now();

        Order order = new Order(orderId, side, quantity, price, timestamp);

        assertEquals(orderId, order.getId());
        assertEquals(side, order.getSide());
        assertEquals(quantity, order.getQuantity());
        assertEquals(price, order.getPrice());
        assertEquals(timestamp, order.getTimestamp());
    }

    @Test
    void testOrderToString() {
        String orderId = "order-1";
        Side side = Side.BUY;
        BigDecimal quantity = new BigDecimal("10.5");
        BigDecimal price = new BigDecimal("25.75");
        Instant timestamp = Instant.ofEpochSecond(1620000000);

        Order order = new Order(orderId, side, quantity, price, timestamp);

        String expected = String.format("\n\"%s\":\n\tside: %s\n\tquantity: %s\n\tprice: %s\n\ttime: %s\n",
                orderId, side, quantity, price, timestamp);
        assertEquals(expected, order.toString());
    }

    @Test
    void testOrderEquality() {
        Instant timestamp = Instant.now();

        Order order1 = new Order("order-1", Side.BUY, new BigDecimal("10"), new BigDecimal("20"), timestamp);
        Order order2 = new Order("order-1", Side.BUY, new BigDecimal("10"), new BigDecimal("20"), timestamp);
        Order order3 = new Order("order-2", Side.BUY, new BigDecimal("10"), new BigDecimal("20"), timestamp);

        assertEquals(order1, order2);
        assertNotEquals(order1, order3);
        assertEquals(order1.hashCode(), order2.hashCode());
    }

    @Test
    void testNullArguments() {
        Instant timestamp = Instant.now();

        assertThrows(NullPointerException.class, () -> {
            new Order(null, Side.BUY, new BigDecimal("10"), new BigDecimal("20"), timestamp);
        });

        assertThrows(NullPointerException.class, () -> {
            new Order("order-1", null, new BigDecimal("10"), new BigDecimal("20"), timestamp);
        });

        assertThrows(NullPointerException.class, () -> {
            new Order("order-1", Side.BUY, null, new BigDecimal("20"), timestamp);
        });

        assertThrows(NullPointerException.class, () -> {
            new Order("order-1", Side.BUY, new BigDecimal("10"), null, timestamp);
        });

        assertThrows(NullPointerException.class, () -> {
            new Order("order-1", Side.BUY, new BigDecimal("10"), new BigDecimal("20"), null);
        });
    }
}