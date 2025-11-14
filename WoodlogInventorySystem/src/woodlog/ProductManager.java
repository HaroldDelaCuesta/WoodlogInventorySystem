package woodlog;

import config.config;
import java.util.*;

public class ProductManager {
    public static void menu(config conf) {
        int choice = -1;
        do {
            System.out.println("\n[PRODUCT MENU]");
            System.out.println("1. Add Product");
            System.out.println("2. View Products");
            System.out.println("3. Update Product");
            System.out.println("4. Delete Product");
            System.out.println("5. Back");
            choice = InputValidator.getPositiveInt("Choose: ");

            switch (choice) {
                case 1:
                    addProduct(conf);
                    break;
                case 2:
                    viewProducts(conf);
                    break;
                case 3:
                    updateProduct(conf);
                    break;
                case 4:
                    deleteProduct(conf);
                    break;
                case 5:
                    System.out.println("Returning...");
                    break;
                default:
                    System.out.println("⚠ Invalid choice!");
            }
        } while (choice != 5);
    }

    private static void addProduct(config conf) {
        String name = InputValidator.getString("Product Name: ");
        System.out.println("Available Woods:");
        conf.viewRecords("SELECT * FROM Woods", new String[]{"ID","Type","Length","Width","Thickness","Qty"},
                new String[]{"wood_ID","wood_type","length","width","thickness","quantity_in_stock"});
        int wid = InputValidator.getPositiveInt("Enter Wood ID (or 0 for none): ");
        String sql = "INSERT INTO Products (product_name, wood_ID) VALUES (?, ?)";
        if (wid == 0) {
            conf.addRecord(sql, name, (Object) null);
        } else {
            conf.addRecord(sql, name, wid);
        }
    }

    private static void viewProducts(config conf) {
        String qry = "SELECT p.product_ID, p.product_name, p.wood_ID, w.wood_type FROM Products p LEFT JOIN Woods w ON p.wood_ID = w.wood_ID";
        String[] heads = {"ID", "Product", "Wood_ID", "Wood Type"};
        String[] cols = {"product_ID","product_name","wood_ID","wood_type"};
        conf.viewRecords(qry, heads, cols);
    }

    private static void updateProduct(config conf) {
        int id = InputValidator.getPositiveInt("Enter Product ID: ");
        String name = InputValidator.getString("New Product Name: ");
        int wid = InputValidator.getPositiveInt("New Wood ID (0 for none): ");
        String qry = "UPDATE Products SET product_name = ?, wood_ID = ? WHERE product_ID = ?";
        if (wid == 0) {
            conf.updateRecord(qry, name, (Object) null, id);
        } else {
            conf.updateRecord(qry, name, wid, id);
        }
    }

    private static void deleteProduct(config conf) {
        int id = InputValidator.getPositiveInt("Enter Product ID to delete: ");
        if (InputValidator.confirm("Are you sure you want to delete this product?")) {
            String qry = "DELETE FROM Products WHERE product_ID = ?";
            conf.deleteRecord(qry, id);
        }
    }
}
