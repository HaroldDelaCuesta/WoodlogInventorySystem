package woodlog;

import config.config;
import java.util.*;

public class OrderManager {
    public static void menu(config conf) {
        int choice = -1;
        do {
            System.out.println("\n[ORDER MENU]");
            System.out.println("1. Create Order (Purchase/Sale)");
            System.out.println("2. View Orders");
            System.out.println("3. View Order Items");
            System.out.println("4. Back");
            choice = InputValidator.getPositiveInt("Choose: ");

            switch (choice) {
                case 1:
                    createOrder(conf);
                    break;
                case 2:
                    viewOrders(conf);
                    break;
                case 3:
                    viewOrderItems(conf);
                    break;
                case 4:
                    System.out.println("Returning...");
                    break;
                default:
                    System.out.println("⚠ Invalid choice!");
            }
        } while (choice != 4);
    }

    private static void createOrder(config conf) {
        System.out.println("\n--- Create New Order ---");
        String orderType;
        while (true) {
            orderType = InputValidator.getString("Order Type (Purchase/Sale): ");
            if (orderType.equalsIgnoreCase("Purchase") || orderType.equalsIgnoreCase("Sale")) break;
            System.out.println("⚠ Invalid type. Enter 'Purchase' or 'Sale'.");
        }

        int userID = InputValidator.getPositiveInt("Enter User ID: ");
        int supplierID = InputValidator.getPositiveInt("Enter Supplier ID (0 if none): ");
        int customerID = InputValidator.getPositiveInt("Enter Customer ID (0 if none): ");
        String date = InputValidator.getString("Enter Order Date (YYYY-MM-DD): ");

        String insertOrderSql = "INSERT INTO Orders(order_type, user_ID, supplier_ID, customer_ID, order_date) VALUES (?, ?, ?, ?, ?)";
        int orderID = conf.addRecordAndReturnId(insertOrderSql,
                orderType,
                (userID == 0 ? null : userID),
                (supplierID == 0 ? null : supplierID),
                (customerID == 0 ? null : customerID),
                date);

        if (orderID > 0) {
            System.out.println("Order created with ID: " + orderID);
            addOrderItems(conf, orderID, orderType, userID);
        } else {
            System.out.println("Failed to create order.");
        }
    }

    private static void addOrderItems(config conf, int orderID, String orderType, int userID) {
        boolean addMore = true;
        while (addMore) {
            System.out.println("\nAdd item for order ID: " + orderID);
            conf.viewRecords("SELECT * FROM Products", new String[]{"ID", "Name", "Wood"}, new String[]{"product_ID", "product_name", "wood_ID"});
            int productID = InputValidator.getPositiveInt("Enter Product ID: ");
            int qty = InputValidator.getPositiveInt("Enter Quantity: ");

            String sql = "INSERT INTO Order_Items (order_ID, product_ID, quantity_ordered) VALUES (?, ?, ?)";
            conf.addRecord(sql, orderID, productID, qty);

            // Update wood stock if product is linked to wood
            List<Map<String, Object>> prod = conf.fetchRecords("SELECT wood_ID FROM Products WHERE product_ID = ?", productID);
            if (!prod.isEmpty() && prod.get(0).get("wood_ID") != null) {
                Object obj = prod.get(0).get("wood_ID");
                int woodId = Integer.parseInt(obj.toString());
                int qtyChange = orderType.equalsIgnoreCase("Purchase") ? qty : -qty;
                String updWood = "UPDATE Woods SET quantity_in_stock = quantity_in_stock + ? WHERE wood_ID = ?";
                conf.updateRecord(updWood, qtyChange, woodId);
            }

            // Log stock movement at product level
            int qtyChangeForMovement = orderType.equalsIgnoreCase("Purchase") ? qty : -qty;
            String moveType = qtyChangeForMovement > 0 ? "In" : "Out";
            String insertMove = "INSERT INTO Stock_Movements(product_ID, quantity_change, movement_type, user_ID, timestamp) VALUES(?, ?, ?, ?, datetime('now'))";
            conf.addRecord(insertMove, productID, qtyChangeForMovement, moveType, (userID == 0 ? null : userID));

            addMore = InputValidator.confirm("Add another item?");
        }
        System.out.println("Order items added and movements logged.");
    }

    private static void viewOrders(config conf) {
        String qry = "SELECT * FROM Orders";
        String[] heads = {"OrderID", "Type", "UserID", "SupplierID", "CustomerID", "Date"};
        String[] cols = {"order_ID","order_type","user_ID","supplier_ID","customer_ID","order_date"};
        conf.viewRecords(qry, heads, cols);
    }

    private static void viewOrderItems(config conf) {
        String qry = "SELECT oi.order_ID, oi.product_ID, oi.quantity_ordered, p.product_name FROM Order_Items oi LEFT JOIN Products p ON oi.product_ID = p.product_ID";
        String[] heads = {"OrderID","ProductID","Qty","ProductName"};
        String[] cols = {"order_ID","product_ID","quantity_ordered","product_name"};
        conf.viewRecords(qry, heads, cols);
    }
}
