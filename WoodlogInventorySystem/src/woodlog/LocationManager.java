package woodlog;

import config.config;
import java.util.*;

public class LocationManager {
    public static void menu(config conf) {
        int choice = -1;
        do {
            System.out.println("\n[LOCATION MENU]");
            System.out.println("1. Add Location");
            System.out.println("2. View Locations");
            System.out.println("3. Update Location");
            System.out.println("4. Delete Location");
            System.out.println("5. Back");
            choice = InputValidator.getPositiveInt("Choose: ");

            switch (choice) {
                case 1:
                    addLocation(conf);
                    break;
                case 2:
                    viewLocations(conf);
                    break;
                case 3:
                    updateLocation(conf);
                    break;
                case 4:
                    deleteLocation(conf);
                    break;
                case 5:
                    System.out.println("Returning...");
                    break;
                default:
                    System.out.println("⚠ Invalid choice!");
            }
        } while (choice != 5);
    }

    private static void addLocation(config conf) {
        String name = InputValidator.getString("Location Name: ");
        String sql = "INSERT INTO Locations (location_name) VALUES (?)";
        conf.addRecord(sql, name);
    }

    private static void viewLocations(config conf) {
        String qry = "SELECT * FROM Locations";
        String[] heads = {"ID", "Location"};
        String[] cols = {"location_ID", "location_name"};
        conf.viewRecords(qry, heads, cols);
    }

    private static void updateLocation(config conf) {
        int id = InputValidator.getPositiveInt("Enter Location ID: ");
        String name = InputValidator.getString("New Name: ");
        String qry = "UPDATE Locations SET location_name = ? WHERE location_ID = ?";
        conf.updateRecord(qry, name, id);
    }

    private static void deleteLocation(config conf) {
        int id = InputValidator.getPositiveInt("Enter Location ID to delete: ");
        if (InputValidator.confirm("Are you sure you want to delete this location?")) {
            String qry = "DELETE FROM Locations WHERE location_ID = ?";
            conf.deleteRecord(qry, id);
        }
    }
}
