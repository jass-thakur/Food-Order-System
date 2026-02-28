import java.sql.*;
import java.util.Scanner;
import java.util.InputMismatchException;

public class FoodOrderSystem {
    private static final String DB_URL = "jdbc:sqlite:food_order.db";
    private Connection conn;
    private Scanner scanner;
    
    public FoodOrderSystem() {
        scanner = new Scanner(System.in);
        connectDatabase();
        initializeDatabase();
    }
    
    private void connectDatabase() {
        try {
            conn = DriverManager.getConnection(DB_URL);
            System.out.println("[SUCCESS] Database connected!");
        } catch (SQLException e) {
            System.out.println("[ERROR] Connection failed: " + e.getMessage());
        }
    }
    
    private void initializeDatabase() {
        try {
            Statement stmt = conn.createStatement();
            
            stmt.execute("CREATE TABLE IF NOT EXISTS menu_items (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "item_name TEXT NOT NULL, " +
                        "category TEXT NOT NULL, " +
                        "price REAL NOT NULL, " +
                        "description TEXT)");
            
            stmt.execute("CREATE TABLE IF NOT EXISTS orders (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "customer_name TEXT NOT NULL, " +
                        "phone TEXT, " +
                        "item_id INTEGER NOT NULL, " +
                        "quantity INTEGER NOT NULL, " +
                        "total_price REAL NOT NULL, " +
                        "status TEXT DEFAULT 'Pending', " +
                        "order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                        "FOREIGN KEY (item_id) REFERENCES menu_items(id))");
            
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM menu_items");
            if (rs.next() && rs.getInt("count") == 0) {
                stmt.execute("INSERT INTO menu_items (item_name, category, price, description) VALUES " +
                            "('Classic Burger', 'Main Course', 8.99, 'Juicy beef patty with fresh veggies'), " +
                            "('Margherita Pizza', 'Main Course', 12.99, 'Fresh mozzarella and basil'), " +
                            "('Pepperoni Pizza', 'Main Course', 14.99, 'Loaded with pepperoni'), " +
                            "('Creamy Pasta', 'Main Course', 10.99, 'Alfredo sauce with herbs'), " +
                            "('Caesar Salad', 'Appetizer', 6.99, 'Crispy romaine with caesar dressing'), " +
                            "('Chicken Wings', 'Appetizer', 9.99, 'Spicy buffalo wings'), " +
                            "('French Fries', 'Side', 3.99, 'Crispy golden fries'), " +
                            "('Onion Rings', 'Side', 4.99, 'Crunchy battered rings'), " +
                            "('Coca Cola', 'Beverage', 1.99, 'Chilled soft drink'), " +
                            "('Fresh Juice', 'Beverage', 3.99, 'Orange or apple'), " +
                            "('Chocolate Cake', 'Dessert', 5.99, 'Rich chocolate layers'), " +
                            "('Ice Cream', 'Dessert', 4.99, 'Vanilla, chocolate, or strawberry')");
                System.out.println("[SUCCESS] Menu loaded with delicious items!");
            }
        } catch (SQLException e) {
            System.out.println("[ERROR] Setup failed: " + e.getMessage());
        }
    }
    
    public void start() {
        printWelcome();
        while (true) {
            printMenu();
            System.out.print("Choose option: ");
            int choice = getIntInput();
            
            switch (choice) {
                case 1: viewMenuByCategory(); break;
                case 2: placeOrder(); break;
                case 3: viewMyOrders(); break;
                case 4: updateOrderStatus(); break;
                case 5: viewOrderStats(); break;
                case 6: searchMenu(); break;
                case 7: 
                    closeConnection();
                    printGoodbye();
                    return;
                default: System.out.println("[ERROR] Invalid option! Try again.");
            }
        }
    }
    
    private void printWelcome() {
        System.out.println("\n========================================");
        System.out.println("     FOOD ORDER SYSTEM");
        System.out.println("  Delicious Food at Your Fingertips");
        System.out.println("========================================\n");
    }
    
    private void printMenu() {
        System.out.println("\n---------------------------------");
        System.out.println("  MAIN MENU");
        System.out.println("---------------------------------");
        System.out.println("  1. View Menu");
        System.out.println("  2. Place Order");
        System.out.println("  3. My Orders");
        System.out.println("  4. Update Order Status");
        System.out.println("  5. Order Statistics");
        System.out.println("  6. Search Menu");
        System.out.println("  7. Exit");
        System.out.println("---------------------------------");
    }

    private void viewMenuByCategory() {
        try {
            Statement stmt = conn.createStatement();
            ResultSet categories = stmt.executeQuery("SELECT DISTINCT category FROM menu_items ORDER BY category");
            
            System.out.println("\n====================================================================");
            System.out.println("                          MENU");
            System.out.println("====================================================================");
            
            while (categories.next()) {
                String category = categories.getString("category");
                System.out.println("\n--- " + category.toUpperCase() + " ---");
                
                PreparedStatement pstmt = conn.prepareStatement(
                    "SELECT * FROM menu_items WHERE category = ? ORDER BY price");
                pstmt.setString(1, category);
                ResultSet items = pstmt.executeQuery();
                
                while (items.next()) {
                    System.out.printf("  [%d] %-20s $%-6.2f\n", 
                        items.getInt("id"),
                        items.getString("item_name"),
                        items.getDouble("price"));
                    System.out.printf("      %s\n", items.getString("description"));
                }
            }
            System.out.println("\n====================================================================");
        } catch (SQLException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }
    
    private void placeOrder() {
        try {
            System.out.println("\n>>> NEW ORDER <<<");
            System.out.println("---------------------------------");
            
            System.out.print("Your name: ");
            String customerName = scanner.nextLine().trim();
            
            if (customerName.isEmpty()) {
                System.out.println("[ERROR] Name cannot be empty!");
                return;
            }
            
            System.out.print("Phone number: ");
            String phone = scanner.nextLine().trim();
            
            System.out.print("Item ID: ");
            int itemId = getIntInput();
            
            // Check if item exists and get details
            PreparedStatement checkStmt = conn.prepareStatement(
                "SELECT item_name, price FROM menu_items WHERE id = ?");
            checkStmt.setInt(1, itemId);
            ResultSet rs = checkStmt.executeQuery();
            
            if (!rs.next()) {
                System.out.println("[ERROR] Item not found!");
                return;
            }
            
            String itemName = rs.getString("item_name");
            double price = rs.getDouble("price");
            
            System.out.print("Quantity: ");
            int quantity = getIntInput();
            
            if (quantity <= 0) {
                System.out.println("[ERROR] Invalid quantity!");
                return;
            }
            
            double totalPrice = price * quantity;
            
            String sql = "INSERT INTO orders (customer_name, phone, item_id, quantity, total_price) " +
                        "VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, customerName);
            pstmt.setString(2, phone);
            pstmt.setInt(3, itemId);
            pstmt.setInt(4, quantity);
            pstmt.setDouble(5, totalPrice);
            
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("\n[SUCCESS] Order placed successfully!");
                System.out.println("---------------------------------");
                System.out.printf("Item: %s\n", itemName);
                System.out.printf("Quantity: %d\n", quantity);
                System.out.printf("Total: $%.2f\n", totalPrice);
                System.out.println("Status: Pending");
                System.out.println("---------------------------------");
            }
        } catch (SQLException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }
    
    private void viewMyOrders() {
        System.out.print("\nEnter your name: ");
        String name = scanner.nextLine().trim();
        
        try {
            String sql = "SELECT o.id, o.customer_name, o.phone, m.item_name, o.quantity, " +
                        "o.total_price, o.status, o.order_date " +
                        "FROM orders o JOIN menu_items m ON o.item_id = m.id " +
                        "WHERE o.customer_name LIKE ? ORDER BY o.order_date DESC";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + name + "%");
            ResultSet rs = pstmt.executeQuery();
            
            System.out.println("\n====================================================================");
            System.out.println("                       YOUR ORDERS");
            System.out.println("====================================================================");
            
            boolean hasOrders = false;
            while (rs.next()) {
                hasOrders = true;
                String status = rs.getString("status");
                
                System.out.println("\n--- Order #" + rs.getInt("id") + " ---");
                System.out.printf("  Customer: %s | Phone: %s\n", 
                    rs.getString("customer_name"), 
                    rs.getString("phone"));
                System.out.printf("  Item: %s (x%d)\n", 
                    rs.getString("item_name"), 
                    rs.getInt("quantity"));
                System.out.printf("  Total: $%.2f\n", rs.getDouble("total_price"));
                System.out.printf("  Status: %s\n", status);
                System.out.printf("  Date: %s\n", rs.getString("order_date"));
                System.out.println("--------------------------------------------------------------------");
            }
            
            if (!hasOrders) {
                System.out.println("\nNo orders found for '" + name + "'");
            }
        } catch (SQLException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    private void updateOrderStatus() {
        System.out.print("\nEnter Order ID: ");
        int orderId = getIntInput();
        
        try {
            PreparedStatement checkStmt = conn.prepareStatement(
                "SELECT customer_name, status FROM orders WHERE id = ?");
            checkStmt.setInt(1, orderId);
            ResultSet rs = checkStmt.executeQuery();
            
            if (!rs.next()) {
                System.out.println("[ERROR] Order not found!");
                return;
            }
            
            System.out.println("\nCurrent Status: " + rs.getString("status"));
            System.out.println("\nSelect new status:");
            System.out.println("1. Pending");
            System.out.println("2. Preparing");
            System.out.println("3. Ready");
            System.out.println("4. Delivered");
            System.out.println("5. Cancelled");
            
            System.out.print("Choice: ");
            int choice = getIntInput();
            String newStatus = "";
            
            switch (choice) {
                case 1: newStatus = "Pending"; break;
                case 2: newStatus = "Preparing"; break;
                case 3: newStatus = "Ready"; break;
                case 4: newStatus = "Delivered"; break;
                case 5: newStatus = "Cancelled"; break;
                default:
                    System.out.println("[ERROR] Invalid choice!");
                    return;
            }
            
            PreparedStatement updateStmt = conn.prepareStatement(
                "UPDATE orders SET status = ? WHERE id = ?");
            updateStmt.setString(1, newStatus);
            updateStmt.setInt(2, orderId);
            
            int rows = updateStmt.executeUpdate();
            if (rows > 0) {
                System.out.println("[SUCCESS] Order #" + orderId + " updated to: " + newStatus);
            }
        } catch (SQLException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }
    
    private void viewOrderStats() {
        try {
            Statement stmt = conn.createStatement();
            
            System.out.println("\n====================================================================");
            System.out.println("                    ORDER STATISTICS");
            System.out.println("====================================================================");
            
            // Total orders and revenue
            ResultSet rs1 = stmt.executeQuery(
                "SELECT COUNT(*) as total_orders, SUM(total_price) as total_revenue FROM orders");
            if (rs1.next()) {
                System.out.println("\nOverall Stats:");
                System.out.printf("   Total Orders: %d\n", rs1.getInt("total_orders"));
                System.out.printf("   Total Revenue: $%.2f\n", rs1.getDouble("total_revenue"));
            }
            
            // Orders by status
            System.out.println("\nOrders by Status:");
            ResultSet rs2 = stmt.executeQuery(
                "SELECT status, COUNT(*) as count FROM orders GROUP BY status");
            while (rs2.next()) {
                System.out.printf("   %s: %d\n", 
                    rs2.getString("status"), 
                    rs2.getInt("count"));
            }
            
            // Top selling items
            System.out.println("\nTop 5 Popular Items:");
            ResultSet rs3 = stmt.executeQuery(
                "SELECT m.item_name, COUNT(*) as order_count, SUM(o.quantity) as total_qty " +
                "FROM orders o JOIN menu_items m ON o.item_id = m.id " +
                "GROUP BY m.item_name ORDER BY order_count DESC LIMIT 5");
            int rank = 1;
            while (rs3.next()) {
                System.out.printf("   %d. %s - %d orders (%d items)\n",
                    rank++,
                    rs3.getString("item_name"),
                    rs3.getInt("order_count"),
                    rs3.getInt("total_qty"));
            }
            
            System.out.println("\n====================================================================");
        } catch (SQLException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }
    
    private void searchMenu() {
        System.out.print("\nSearch for: ");
        String keyword = scanner.nextLine().trim();
        
        try {
            String sql = "SELECT * FROM menu_items WHERE item_name LIKE ? OR description LIKE ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + keyword + "%");
            pstmt.setString(2, "%" + keyword + "%");
            ResultSet rs = pstmt.executeQuery();
            
            System.out.println("\nSearch Results:");
            System.out.println("-----------------------------------------------------------------");
            
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("\n[%d] %s - $%.2f (%s)\n",
                    rs.getInt("id"),
                    rs.getString("item_name"),
                    rs.getDouble("price"),
                    rs.getString("category"));
                System.out.printf("    %s\n", rs.getString("description"));
            }
            
            if (!found) {
                System.out.println("[ERROR] No items found matching '" + keyword + "'");
            }
            System.out.println("-----------------------------------------------------------------");
        } catch (SQLException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }
    
    private int getIntInput() {
        while (true) {
            try {
                String input = scanner.nextLine().trim();
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.print("[ERROR] Please enter a valid number: ");
            }
        }
    }
    
    private void closeConnection() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {
            System.out.println("❌ Error closing connection: " + e.getMessage());
        }
    }
    
    private void printGoodbye() {
        System.out.println("\n========================================");
        System.out.println("  Thank you for using our service!");
        System.out.println("  Come back soon!");
        System.out.println("========================================\n");
    }
    
    public static void main(String[] args) {
        FoodOrderSystem system = new FoodOrderSystem();
        system.start();
    }
}
