package woodlog;

import config.config;
import java.util.*;

public class CustomerManager {
    public static void menu(config conf) {
        int choice = -1;
        do {
            System.out.println("\n[CUSTOMER MENU]");
            System.out.println("1. Add Customer");
            System.out.println("2. View Customers");
            System.out.println("3. Update Customer");
            System.out.println("4. Delete Customer");
            System.out.println("5. Back");
            choice = InputValidator.getPositiveInt("Choose: ");

            switch (choice) {
                case 1:
                    addCustomer(conf);
                    break;
                case 2:
                    viewCustomers(conf);
                    break;
                case 3:
                    updateCustomer(conf);
                    break;
                case 4:
                    deleteCustomer(conf);
                    break;
                case 5:
                    System.out.println("Returning...");
                    break;
                default:
                    System.out.println("⚠ Invalid choice!");
            }
        } while (choice != 5);
    }

    private static void addCustomer(config conf) {
        String name = InputValidator.getString("Customer Name: ");
        String contact = InputValidator.getString("Contact Person: ");
        String sql = "INSERT INTO Customers (customer_name, contact_person) VALUES (?, ?)";
        conf.addRecord(sql, name, contact);
    }

    private static void viewCustomers(config conf) {
        String qry = "SELECT * FROM Customers";
        String[] heads = {"ID","Customer","Contact"};
        String[] cols = {"customer_ID","customer_name","contact_person"};
        conf.viewRecords(qry, heads, cols);
    }

    private static void updateCustomer(config conf) {
        int id = InputValidator.getPositiveInt("Enter Customer ID: ");
        String name = InputValidator.getString("New Name: ");
        String contact = InputValidator.getString("New Contact: ");
        String qry = "UPDATE Customers SET customer_name = ?, contact_person = ? WHERE customer_ID = ?";
        conf.updateRecord(qry, name, contact, id);
    }

    private static void deleteCustomer(config conf) {
        int id = InputValidator.getPositiveInt("Enter Customer ID to delete: ");
        if (InputValidator.confirm("Are you sure you want to delete this customer?")) {
            String qry = "DELETE FROM Customers WHERE customer_ID = ?";
            conf.deleteRecord(qry, id);
        }
    }
}
