package com.orderbook;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class OrderBookTest {
    private OrderBook orderBook;

    @BeforeEach
    void setUp() {
        orderBook = new OrderBook();
    }

    @Test
    void testLimitOrderPlacement() {
        BigDecimal quantity = new BigDecimal("2");
        
        // Add buy orders
        for (int i = 50; i < 100; i += 10) {
            int finalI = i;
            assertDoesNotThrow(() -> {
                OrderBook.ProcessResult result = orderBook.processLimitOrder(
                    Side.BUY, 
                    "buy-" + finalI,
                    quantity, 
                    new BigDecimal(finalI)
                );
                assertTrue(result.getDoneOrders().isEmpty());
                assertNull(result.getPartialOrder());
                assertEquals(BigDecimal.ZERO, result.getPartialQuantityProcessed());
            });
        }

        // Add sell orders
        for (int i = 100; i < 150; i += 10) {
            int finalI = i;
            assertDoesNotThrow(() -> {
                OrderBook.ProcessResult result = orderBook.processLimitOrder(
                    Side.SELL, 
                    "sell-" + finalI,
                    quantity, 
                    new BigDecimal(finalI)
                );
                assertTrue(result.getDoneOrders().isEmpty());
                assertNull(result.getPartialOrder());
                assertEquals(BigDecimal.ZERO, result.getPartialQuantityProcessed());
            });
        }

        // Verify orders can be retrieved
        assertNull(orderBook.getOrder("fake"));
        assertNotNull(orderBook.getOrder("sell-100"));
    }

    @Test
    void testLimitOrderProcessing() throws OrderBookException {
        addDepth("", new BigDecimal("2"));

        // Process a buy order that matches with a sell order
        OrderBook.ProcessResult result = orderBook.processLimitOrder(
            Side.BUY, 
            "order-b100", 
            new BigDecimal("1"), 
            new BigDecimal("100")
        );

        List<Order> done = result.getDoneOrders();
        Order partial = result.getPartialOrder();
        BigDecimal partialQty = result.getPartialQuantityProcessed();

        assertFalse(done.isEmpty());
        assertEquals("order-b100", done.get(0).getId());
        assertNotNull(partial);
        assertEquals("sell-100", partial.getId());
        assertEquals(new BigDecimal("1"), partialQty);

        // Process another order that matches multiple orders
        result = orderBook.processLimitOrder(
            Side.BUY, 
            "order-b150", 
            new BigDecimal("10"), 
            new BigDecimal("150")
        );

        done = result.getDoneOrders();
        partial = result.getPartialOrder();
        partialQty = result.getPartialQuantityProcessed();

        assertEquals(5, done.size());
        assertNotNull(partial);
        assertEquals("order-b150", partial.getId());
        assertEquals(new BigDecimal("9"), partialQty);

        // Test error conditions
        assertThrows(OrderBookException.class, () -> {
            orderBook.processLimitOrder(Side.SELL, "buy-70", new BigDecimal("11"), new BigDecimal("40"));
        });

        assertThrows(OrderBookException.class, () -> {
            orderBook.processLimitOrder(Side.SELL, "fake-70", new BigDecimal("0"), new BigDecimal("40"));
        });

        assertThrows(OrderBookException.class, () -> {
            orderBook.processLimitOrder(Side.SELL, "fake-70", new BigDecimal("10"), new BigDecimal("0"));
        });

        // Cancel an order that doesn't exist (should return null)
        assertNull(orderBook.cancelOrder("order-b100"));

        // Process a sell order that matches multiple buy orders
        result = orderBook.processLimitOrder(
            Side.SELL, 
            "order-s40", 
            new BigDecimal("11"), 
            new BigDecimal("40")
        );

        done = result.getDoneOrders();
        partial = result.getPartialOrder();
        partialQty = result.getPartialQuantityProcessed();

        assertEquals(7, done.size());
        assertNull(partial);
        assertEquals(BigDecimal.ZERO, partialQty);
    }

    @Test
    void testMarketOrderProcessing() throws OrderBookException {
        addDepth("", new BigDecimal("2"));

        // Process a market buy order
        OrderBook.ProcessResult result = orderBook.processMarketOrder(Side.BUY, new BigDecimal("3"));

        List<Order> done = result.getDoneOrders();
        Order partial = result.getPartialOrder();
        BigDecimal partialQty = result.getPartialQuantityProcessed();
        BigDecimal left = result.getQuantityLeft();

        assertEquals(BigDecimal.ZERO, left);
        assertEquals(new BigDecimal("1"), partialQty);
        assertNotNull(partial);

        // Test error condition
        assertThrows(OrderBookException.class, () -> {
            orderBook.processMarketOrder(Side.BUY, new BigDecimal("0"));
        });

        // Process a market sell order
        result = orderBook.processMarketOrder(Side.SELL, new BigDecimal("12"));

        done = result.getDoneOrders();
        partial = result.getPartialOrder();
        partialQty = result.getPartialQuantityProcessed();
        left = result.getQuantityLeft();

        assertNull(partial);
        assertEquals(BigDecimal.ZERO, partialQty);
        assertEquals(5, done.size());
        assertEquals(new BigDecimal("2"), left);
    }

    private void addDepth(String prefix, BigDecimal quantity) {
        try {
            // Add buy orders
            for (int i = 50; i < 100; i += 10) {
                orderBook.processLimitOrder(Side.BUY, prefix + "buy-" + i, quantity, new BigDecimal(i));
            }

            // Add sell orders
            for (int i = 100; i < 150; i += 10) {
                orderBook.processLimitOrder(Side.SELL, prefix + "sell-" + i, quantity, new BigDecimal(i));
            }
        } catch (OrderBookException e) {
            fail("Failed to add depth: " + e.getMessage());
        }
    }
}