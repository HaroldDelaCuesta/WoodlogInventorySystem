package woodlog;

import java.util.*;
import config.config;

public class WoodlogApp {

    private static final Scanner sc = new Scanner(System.in);
    private static config conf = new config();
    private static Map<String, Object> currentUser = null;

    public static void main(String[] args) {
        System.out.println("===================================");
        System.out.println("     🌲 WOODLOG INVENTORY SYSTEM");
        System.out.println("===================================");

        while (true) {
            System.out.println("\n[MAIN MENU]");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Choose: ");

            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1":
                    login();
                    break;
                case "2":
                    register();
                    break;
                case "3":
                    System.out.println("👋 Exiting system...");
                    System.exit(0);
                    break;
                default:
                    System.out.println("⚠ Invalid choice. Try again.");
            }
        }
    }

    // ===============================================
    // LOGIN SECTION
    // ===============================================
    private static void login() {
        System.out.println("\n[LOGIN]");
        String email = InputValidator.getString("Email: ");
        String pass = InputValidator.getString("Password: ");
        String hashedPass = config.hashPassword(pass);

        String sql = "SELECT * FROM Users WHERE username = ? AND user_type IS NOT NULL AND user_type != '' AND u_pass = ?";
        List<Map<String, Object>> result = conf.fetchRecords(sql, email, hashedPass);

        if (!result.isEmpty()) {
            currentUser = result.get(0);
            String status = (String) currentUser.get("u_status");
            if (status != null && status.equalsIgnoreCase("Inactive")) {
                System.out.println("⚠ Account is inactive. Contact admin.");
                currentUser = null;
                return;
            }

            System.out.println("✅ Login successful! Welcome, " + currentUser.get("username"));
            String userType = (String) currentUser.get("user_type");

            if (userType != null && userType.equalsIgnoreCase("admin")) {
                adminMenu();
            } else {
                userMenu();
            }

        } else {
            System.out.println("❌ Invalid username or password.");
        }
    }

    // ===============================================
    // REGISTRATION SECTION
    // ===============================================
    private static void register() {
        System.out.println("\n[REGISTER NEW USER]");
        String email = InputValidator.getString("Enter username (email): ");
        String checkSQL = "SELECT * FROM Users WHERE username = ?";
        List<Map<String, Object>> existing = conf.fetchRecords(checkSQL, email);

        if (!existing.isEmpty()) {
            System.out.println("⚠ Username already exists. Choose another.");
            return;
        }

        String pass = InputValidator.getString("Enter password: ");
        String hashedPass = config.hashPassword(pass);
        String type = InputValidator.getString("Enter user type (Admin/Staff): ");
        String status = "Active";

        String sql = "INSERT INTO Users (username, u_pass, user_type, u_status) VALUES (?, ?, ?, ?)";
        conf.addRecord(sql, email, hashedPass, type, status);
        System.out.println("✅ Registration successful!");
    }

    // ===============================================
    // ADMIN MENU
    // ===============================================
    private static void adminMenu() {
        int choice;
        do {
            System.out.println("\n[ADMIN DASHBOARD]");
            System.out.println("1. Manage Woods");
            System.out.println("2. Manage Products");
            System.out.println("3. Manage Suppliers");
            System.out.println("4. Manage Customers");
            System.out.println("5. Manage Locations");
            System.out.println("6. Manage Orders");
            System.out.println("7. Manage Stock Movements");
            System.out.println("8. Logout");

            choice = InputValidator.getPositiveInt("Choose: ");

            switch (choice) {
                case 1:
                    WoodManager.menu(conf);
                    break;
                case 2:
                    ProductManager.menu(conf);
                    break;
                case 3:
                    SupplierManager.menu(conf);
                    break;
                case 4:
                    CustomerManager.menu(conf);
                    break;
                case 5:
                    LocationManager.menu(conf);
                    break;
                case 6:
                    OrderManager.menu(conf);
                    break;
                case 7:
                    StockManager.menu(conf);
                    break;
                case 8:
                    System.out.println("Logging out...");
                    currentUser = null;
                    break;
                default:
                    System.out.println("⚠ Invalid choice!");
            }
        } while (choice != 8);
    }

    // ===============================================
    // STAFF MENU
    // ===============================================
    private static void userMenu() {
        int choice;
        do {
            System.out.println("\n[STAFF DASHBOARD]");
            System.out.println("1. View Woods");
            System.out.println("2. View Products");
            System.out.println("3. Create Order");
            System.out.println("4. Log Stock Movement");
            System.out.println("5. Logout");

            choice = InputValidator.getPositiveInt("Choose: ");

            switch (choice) {
                case 1:
                    WoodManager.menu(conf);
                    break;
                case 2:
                    ProductManager.menu(conf);
                    break;
                case 3:
                    OrderManager.menu(conf);
                    break;
                case 4:
                    StockManager.menu(conf);
                    break;
                case 5:
                    System.out.println("Logging out...");
                    currentUser = null;
                    break;
                default:
                    System.out.println("⚠ Invalid choice!");
            }
        } while (choice != 5);
    }
}
