package woodlog;

import config.config;
import java.util.*;

public class SupplierManager {
    public static void menu(config conf) {
        int choice = -1;
        do {
            System.out.println("\n[SUPPLIER MENU]");
            System.out.println("1. Add Supplier");
            System.out.println("2. View Suppliers");
            System.out.println("3. Update Supplier");
            System.out.println("4. Delete Supplier");
            System.out.println("5. Back");
            choice = InputValidator.getPositiveInt("Choose: ");

            switch (choice) {
                case 1:
                    addSupplier(conf);
                    break;
                case 2:
                    viewSuppliers(conf);
                    break;
                case 3:
                    updateSupplier(conf);
                    break;
                case 4:
                    deleteSupplier(conf);
                    break;
                case 5:
                    System.out.println("Returning...");
                    break;
                default:
                    System.out.println("⚠ Invalid choice!");
            }
        } while (choice != 5);
    }

    private static void addSupplier(config conf) {
        String name = InputValidator.getString("Supplier Name: ");
        String contact = InputValidator.getString("Contact Person: ");
        String sql = "INSERT INTO Suppliers (supplier_name, contact_person) VALUES (?, ?)";
        conf.addRecord(sql, name, contact);
    }

    private static void viewSuppliers(config conf) {
        String qry = "SELECT * FROM Suppliers";
        String[] heads = {"ID","Supplier","Contact"};
        String[] cols = {"supplier_ID","supplier_name","contact_person"};
        conf.viewRecords(qry, heads, cols);
    }

    private static void updateSupplier(config conf) {
        int id = InputValidator.getPositiveInt("Enter Supplier ID: ");
        String name = InputValidator.getString("New Name: ");
        String contact = InputValidator.getString("New Contact: ");
        String qry = "UPDATE Suppliers SET supplier_name = ?, contact_person = ? WHERE supplier_ID = ?";
        conf.updateRecord(qry, name, contact, id);
    }

    private static void deleteSupplier(config conf) {
        int id = InputValidator.getPositiveInt("Enter Supplier ID to delete: ");
        if (InputValidator.confirm("Are you sure you want to delete this supplier?")) {
            String qry = "DELETE FROM Suppliers WHERE supplier_ID = ?";
            conf.deleteRecord(qry, id);
        }
    }
}
