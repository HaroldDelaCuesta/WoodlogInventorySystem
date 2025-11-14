package woodlog;

import java.util.Scanner;

public class InputValidator {
    private static final Scanner sc = new Scanner(System.in);

    public static String getString(String prompt) {
        String input;
        while (true) {
            System.out.print(prompt);
            input = sc.nextLine().trim();
            if (!input.isEmpty()) return input;
            System.out.println("⚠ Input cannot be empty. Please try again.");
        }
    }

    public static int getPositiveInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(sc.nextLine().trim());
                if (value >= 0) return value;
                System.out.println("⚠ Please enter a non-negative number.");
            } catch (NumberFormatException e) {
                System.out.println("⚠ Invalid number. Try again.");
            }
        }
    }

    public static double getPositiveDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = Double.parseDouble(sc.nextLine().trim());
                if (value >= 0) return value;
                System.out.println("⚠ Please enter a non-negative value.");
            } catch (NumberFormatException e) {
                System.out.println("⚠ Invalid numeric value. Try again.");
            }
        }
    }

    public static boolean confirm(String prompt) {
        while (true) {
            System.out.print(prompt + " (yes/no): ");
            String answer = sc.nextLine().trim().toLowerCase();
            if (answer.equals("yes") || answer.equals("y")) return true;
            if (answer.equals("no") || answer.equals("n")) return false;
            System.out.println("⚠ Please answer yes or no.");
        }
    }
}
