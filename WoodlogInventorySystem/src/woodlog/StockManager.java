package woodlog;

import config.config;
import java.util.*;

public class StockManager {
    public static void menu(config conf) {
        int choice = -1;
        do {
            System.out.println("\n[STOCK MENU]");
            System.out.println("1. View Stock Movements");
            System.out.println("2. Add Movement");
            System.out.println("3. Delete Movement");
            System.out.println("4. Back");
            choice = InputValidator.getPositiveInt("Choose: ");

            switch (choice) {
                case 1:
                    viewMovements(conf);
                    break;
                case 2:
                    addMovement(conf);
                    break;
                case 3:
                    deleteMovement(conf);
                    break;
                case 4:
                    System.out.println("Returning...");
                    break;
                default:
                    System.out.println("⚠ Invalid choice!");
            }
        } while (choice != 4);
    }

    private static void viewMovements(config conf) {
        String qry = "SELECT sm.movement_ID, sm.product_ID, sm.quantity_change, sm.movement_type, sm.user_ID, sm.timestamp, p.product_name FROM Stock_Movements sm LEFT JOIN Product p ON sm.product_ID = p.product_ID";
        String[] heads = {"MoveID","ProdID","QtyChange","Type","UserID","Timestamp","ProductName"};
        String[] cols = {"movement_ID","product_ID","quantity_change","movement_type","user_ID","timestamp","product_name"};
        conf.viewRecords(qry, heads, cols);
    }

    private static void addMovement(config conf) {
        System.out.println("\n--- Record New Movement ---");
        conf.viewRecords("SELECT * FROM Products", new String[]{"ID", "Product", "Wood"}, new String[]{"product_ID", "product_name", "wood_ID"});
        int pid = InputValidator.getPositiveInt("Enter Product ID: ");
        int qty = InputValidator.getPositiveInt("Enter Quantity Change (absolute value): ");
        String moveType;
        while (true) {
            moveType = InputValidator.getString("Movement Type (In/Out): ");
            if (moveType.equalsIgnoreCase("In") || moveType.equalsIgnoreCase("Out")) break;
            System.out.println("⚠ Invalid type. Enter 'In' or 'Out'.");
        }
        int uid = InputValidator.getPositiveInt("Enter User ID: ");
        // apply to wood if product linked
        List<Map<String, Object>> prod = conf.fetchRecords("SELECT wood_ID FROM Products WHERE product_ID = ?", pid);
        if (!prod.isEmpty() && prod.get(0).get("wood_ID") != null) {
            int woodId = Integer.parseInt(prod.get(0).get("wood_ID").toString());
            int delta = moveType.equalsIgnoreCase("In") ? qty : -qty;
            String updWood = "UPDATE Woods SET quantity_in_stock = quantity_in_stock + ? WHERE wood_ID = ?";
            conf.updateRecord(updWood, delta, woodId);
        }
        String sql = "INSERT INTO Stock_Movements (product_ID, quantity_change, movement_type, user_ID, timestamp) VALUES (?, ?, ?, ?, datetime('now'))";
        int qtyChange = moveType.equalsIgnoreCase("In") ? qty : -qty;
        conf.addRecord(sql, pid, qtyChange, moveType, (uid == 0 ? null : uid));
        System.out.println("Stock movement recorded.");
    }

    private static void deleteMovement(config conf) {
        int id = InputValidator.getPositiveInt("Enter Movement ID to delete: ");
        if (InputValidator.confirm("Are you sure you want to delete this movement?")) {
            String qry = "DELETE FROM Stock_Movements WHERE movement_ID = ?";
            conf.deleteRecord(qry, id);
        }
    }
}
