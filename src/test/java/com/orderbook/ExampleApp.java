package com.orderbook;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.math.BigDecimal;

/**
 * Example application demonstrating how to use the OrderBook
 */
public class ExampleApp {
    private static final Logger logger = LogManager.getLogger(ExampleApp.class);
    
    public static void main(String[] args) {
        try {
            // Create a new order book
            OrderBook orderBook = new OrderBook();
            logger.info("Created new order book: {}", orderBook);

            // Place some limit orders
            logger.info("\n--- Placing Limit Orders ---");
            
            // Place buy orders
            OrderBook.ProcessResult result1 = orderBook.processLimitOrder(
                Side.BUY, "buy-1", new BigDecimal("10"), new BigDecimal("90"));
            logger.info("Placed buy order: buy-1, quantity: 10, price: 90");
            
            OrderBook.ProcessResult result2 = orderBook.processLimitOrder(
                Side.BUY, "buy-2", new BigDecimal("5"), new BigDecimal("85"));
            logger.info("Placed buy order: buy-2, quantity: 5, price: 85");

            // Place sell orders
            OrderBook.ProcessResult result3 = orderBook.processLimitOrder(
                Side.SELL, "sell-1", new BigDecimal("8"), new BigDecimal("100"));
            logger.info("Placed sell order: sell-1, quantity: 8, price: 100");
            
            OrderBook.ProcessResult result4 = orderBook.processLimitOrder(
                Side.SELL, "sell-2", new BigDecimal("12"), new BigDecimal("105"));
            logger.info("Placed sell order: sell-2, quantity: 12, price: 105");

            // Display order book state
            logger.info("\n--- Order Book State ---");
            logger.info("Order book: {}", orderBook);
            logger.info("Market depth: {}", orderBook.getDepth());

            // Process a market buy order
            logger.info("\n--- Processing Market Buy Order ---");
            OrderBook.ProcessResult marketResult = orderBook.processMarketOrder(Side.BUY, new BigDecimal("7"));
            logger.info("Processed market buy order for 7 units");
            logger.info("Done orders: {}", marketResult.getDoneOrders().size());
            logger.info("Partial order: {}", (marketResult.getPartialOrder() != null ? marketResult.getPartialOrder().getId() : "none"));
            logger.info("Quantity left: {}", marketResult.getQuantityLeft());

            // Process a limit sell order that matches
            logger.info("\n--- Processing Limit Sell Order ---");
            OrderBook.ProcessResult limitResult = orderBook.processLimitOrder(
                Side.SELL, "sell-3", new BigDecimal("3"), new BigDecimal("88"));
            logger.info("Placed sell order: sell-3, quantity: 3, price: 88");
            logger.info("Done orders: {}", limitResult.getDoneOrders().size());
            logger.info("Partial order: {}", (limitResult.getPartialOrder() != null ? limitResult.getPartialOrder().getId() : "none"));

            // Display final order book state
            logger.info("\n--- Final Order Book State ---");
            logger.info("Order book: {}", orderBook);
            logger.info("Market depth: {}", orderBook.getDepth());

        } catch (OrderBookException e) {
            logger.error("Order book error: {}", e.getMessage());
        }
    }
}