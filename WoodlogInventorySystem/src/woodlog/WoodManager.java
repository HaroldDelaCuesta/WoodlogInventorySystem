package woodlog;

import config.config;
import java.util.*;

public class WoodManager {
    public static void menu(config conf) {
        int choice = -1;
        do {
            System.out.println("\n[WOOD MENU]");
            System.out.println("1. Add Wood");
            System.out.println("2. View Woods");
            System.out.println("3. Update Wood");
            System.out.println("4. Delete Wood");
            System.out.println("5. Back");
            choice = InputValidator.getPositiveInt("Choose: ");

            switch (choice) {
                case 1:
                    addWood(conf);
                    break;
                case 2:
                    viewWood(conf);
                    break;
                case 3:
                    updateWood(conf);
                    break;
                case 4:
                    deleteWood(conf);
                    break;
                case 5:
                    System.out.println("Returning...");
                    break;
                default:
                    System.out.println("⚠ Invalid choice!");
            }
        } while (choice != 5);
    }

    private static void addWood(config conf) {
        String type = InputValidator.getString("Wood Type: ");
        double len = InputValidator.getPositiveDouble("Length: ");
        double wid = InputValidator.getPositiveDouble("Width: ");
        double thick = InputValidator.getPositiveDouble("Thickness: ");
        int qty = InputValidator.getPositiveInt("Quantity: ");

        String sql = "INSERT INTO Woods (wood_type, length, width, thickness, quantity_in_stock) VALUES (?, ?, ?, ?, ?)";
        conf.addRecord(sql, type, len, wid, thick, qty);
    }

    private static void viewWood(config conf) {
        String qry = "SELECT * FROM Woods";
        String[] heads = {"ID", "Type", "Length", "Width", "Thickness", "Qty"};
        String[] cols = {"wood_ID", "wood_type", "length", "width", "thickness", "quantity_in_stock"};
        conf.viewRecords(qry, heads, cols);
    }

    private static void updateWood(config conf) {
        int id = InputValidator.getPositiveInt("Enter Wood ID to update: ");
        String type = InputValidator.getString("New Type: ");
        int qty = InputValidator.getPositiveInt("New Quantity: ");
        String qry = "UPDATE Woods SET wood_type = ?, quantity_in_stock = ? WHERE wood_ID = ?";
        conf.updateRecord(qry, type, qty, id);
    }

    private static void deleteWood(config conf) {
        int id = InputValidator.getPositiveInt("Enter Wood ID to delete: ");
        if (InputValidator.confirm("Are you sure you want to delete this wood?")) {
            String qry = "DELETE FROM Woods WHERE wood_ID = ?";
            conf.deleteRecord(qry, id);
        } else {
            System.out.println("Deletion cancelled.");
        }
    }
}
