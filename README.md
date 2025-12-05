# Order Book Implementation in Java

A high-performance order book implementation in Java that simulates financial market order matching. This project provides a robust framework for creating, managing, and processing buy and sell orders with full support for limit orders, market orders, and order cancellation.

## Features

- **Limit Orders**: Place buy or sell orders at specific prices
- **Market Orders**: Execute orders immediately at the best available prices
- **Order Matching**: Efficiently matches compatible orders based on price-time priority
- **Order Cancellation**: Supports canceling existing orders
- **Market Depth**: Retrieve current market depth (top bids and asks)
- **Partial Fills**: Handles partial order execution
- **Comprehensive Testing**: Includes JUnit 5 tests covering all major functionalities
- **Logging**: Uses Log4j 2 for detailed transaction logging

## Getting Started

### Prerequisites

- Java 11 or higher
- Maven 3.6.0 or higher

### Installation

1. Clone the repository:
   ```bash
   git clone <repository-url>
   cd order-book-java
   ```

2. Build the project:
   ```bash
   mvn clean install
   ```

## Usage

### Basic Example

```java
// Create a new order book
OrderBook orderBook = new OrderBook();

// Place limit orders
orderBook.processLimitOrder(Side.BUY, "buy-1", new BigDecimal("1"), new BigDecimal("100.50"));
orderBook.processLimitOrder(Side.SELL, "sell-1", new BigDecimal("1"), new BigDecimal("101.00"));

// Place a market order
OrderBook.ProcessResult result = orderBook.processMarketOrder(Side.BUY, new BigDecimal("1"));

// Get market depth
List<OrderBook.PriceLevel> bids = orderBook.getMarketDepth(Side.BUY, 10);
List<OrderBook.PriceLevel> asks = orderBook.getMarketDepth(Side.SELL, 10);

// Cancel an order
Order cancelledOrder = orderBook.cancelOrder("order-id");
```

### Running the Example App

The project includes an ExampleApp class that demonstrates the basic functionality:

```bash
java -cp target/classes com.orderbook.ExampleApp
```

Or using Maven:

```bash
mvn exec:java -Dexec.mainClass="com.orderbook.ExampleApp"
```

## Running Tests

To run the comprehensive test suite:

```bash
mvn test
```

## Project Structure

```
src/
├── main/
│   ├── java/com/orderbook/
│   │   ├── OrderBook.java       # Main order book implementation
│   │   ├── ExampleApp.java      # Example usage application
│   │   └── OrderBookException.java  # Custom exception class
│   └── resources/
│       └── log4j2.xml           # Log4j configuration
└── test/
    └── java/com/orderbook/
        └── OrderBookTest.java   # JUnit 5 tests
```

## Key Components

### OrderBook
The main class that manages all orders and handles order matching logic.

### Side
Enum representing order direction (BUY or SELL).

### ProcessResult
Class containing the results of order processing, including:
- Done orders (fully executed)
- Partial orders (partially executed)
- Quantity processed and remaining

### PriceLevel
Represents a price level in the market depth, containing price and total quantity.

## Order Matching Algorithm

The order book implements a price-time priority matching algorithm:
1. **Price Priority**: Higher bids and lower asks are matched first
2. **Time Priority**: For orders at the same price, older orders are matched first

## Logging

The project uses Log4j 2 for logging all order book activities. Logs include:
- Order placement events
- Order matching details
- Market depth snapshots
- Error conditions

## Technologies Used

- **Java**: Core programming language
- **Maven**: Build and dependency management
- **JUnit 5**: Unit testing framework
- **Log4j 2**: Logging framework
- **Apache Commons Math**: Mathematical operations
- **Google Guava**: Utility libraries
- **Jackson**: JSON processing

## License

[MIT License](LICENSE)

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## Acknowledgments

- Inspired by real-world financial market order books
- Built with best practices in software engineering and performance optimization