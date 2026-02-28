# Food Order System

A complete Java console application for managing restaurant food orders with SQLite database integration.

## Description

This is a fully functional food ordering system built in Java that allows users to browse menus, place orders, track order status, and view sales statistics. The system uses SQLite for data persistence and features a clean console-based user interface. Perfect for learning database connectivity, CRUD operations, and building real-world Java applications.

## Features

1. **View Menu** - Browse 12 food items organized by categories:
   - Main Course (Burgers, Pizza, Pasta)
   - Appetizers (Salad, Wings)
   - Sides (Fries, Onion Rings)
   - Beverages (Soda, Juice)
   - Desserts (Cake, Ice Cream)

2. **Place Orders** - Create new orders with:
   - Customer name and phone number
   - Item selection by ID
   - Quantity specification
   - Automatic price calculation

3. **My Orders** - Track your orders by searching with customer name

4. **Update Order Status** - Manage order lifecycle:
   - Pending → Preparing → Ready → Delivered → Cancelled

5. **Order Statistics** - View business insights:
   - Total orders and revenue
   - Orders grouped by status
   - Top 5 most popular items

6. **Search Menu** - Find items by name or description keywords

## Technical Details

- **Language**: Java
- **Database**: SQLite (embedded, no installation required)
- **JDBC Driver**: sqlite-jdbc-3.47.1.0.jar
- **Architecture**: Single-file application with database connectivity
- **Features**: Prepared statements, SQL joins, aggregate functions

## Setup & Installation

### Prerequisites
- Java JDK 8 or higher
- SQLite JDBC driver (included: sqlite-jdbc.jar)

### Steps

1. **Compile the program**:
```bash
javac -cp ".;sqlite-jdbc.jar" FoodOrderSystem.java
```

2. **Run the application**:
```bash
java -cp ".;sqlite-jdbc.jar" FoodOrderSystem
```

3. **First Run**: Database and sample menu items are created automatically

## Usage Guide

### Main Menu Options
```
1. View Menu          - Browse all available food items
2. Place Order        - Create a new customer order
3. My Orders          - View orders by customer name
4. Update Order Status - Change order status (staff function)
5. Order Statistics   - View sales reports and analytics
6. Search Menu        - Find specific items
7. Exit              - Close the application
```

### Example Workflow

**Placing an Order:**
1. Select option 2 (Place Order)
2. Enter customer name: "John Doe"
3. Enter phone: "555-1234"
4. Enter item ID: 1 (Classic Burger)
5. Enter quantity: 2
6. Order confirmed with total price

**Tracking Orders:**
1. Select option 3 (My Orders)
2. Enter your name: "John"
3. View all orders matching your name

## Database Schema

### menu_items Table
- id (INTEGER PRIMARY KEY)
- item_name (TEXT)
- category (TEXT)
- price (REAL)
- description (TEXT)

### orders Table
- id (INTEGER PRIMARY KEY)
- customer_name (TEXT)
- phone (TEXT)
- item_id (INTEGER, FOREIGN KEY)
- quantity (INTEGER)
- total_price (REAL)
- status (TEXT, DEFAULT 'Pending')
- order_date (TIMESTAMP)

## Sample Data

The system comes pre-loaded with 12 menu items:
- Classic Burger ($8.99)
- Margherita Pizza ($12.99)
- Pepperoni Pizza ($14.99)
- Creamy Pasta ($10.99)
- Caesar Salad ($6.99)
- Chicken Wings ($9.99)
- French Fries ($3.99)
- Onion Rings ($4.99)
- Coca Cola ($1.99)
- Fresh Juice ($3.99)
- Chocolate Cake ($5.99)
- Ice Cream ($4.99)

## Project Structure

```
.
├── FoodOrderSystem.java    # Main application file
├── sqlite-jdbc.jar         # SQLite JDBC driver
├── food_order.db          # Database file (auto-generated)
└── README.md              # This file
```

## Key Learning Concepts

- JDBC database connectivity
- SQL queries (SELECT, INSERT, UPDATE)
- Prepared statements for SQL injection prevention
- Database transactions
- Foreign key relationships
- Aggregate functions (COUNT, SUM)
- JOIN operations
- Exception handling
- User input validation
- Console-based UI design

## Error Handling

The system includes robust error handling for:
- Invalid menu item IDs
- Invalid quantity inputs
- Database connection failures
- Empty customer names
- Non-existent orders

## Future Enhancements

Potential improvements:
- Add user authentication (customer/admin roles)
- Implement order cancellation
- Add payment processing
- Generate order receipts
- Multi-item orders in single transaction
- Order history with date filtering
- Inventory management

## Troubleshooting

**Issue**: Database connection failed
- **Solution**: Ensure sqlite-jdbc.jar is in the same directory

**Issue**: Class not found error
- **Solution**: Include the JDBC driver in classpath: `-cp ".;sqlite-jdbc.jar"`

**Issue**: Numbers not accepted
- **Solution**: Enter only numeric values when prompted for IDs and quantities

## License

Free to use for educational and personal projects.

## Author

Created as a Java learning project demonstrating database integration and CRUD operations.
