import Service.BillingSystem;
import Service.ProductManager;

import java.sql.*;
import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {

    private static Scanner scanner = new Scanner(System.in);
    private static ProductManager productManager = new ProductManager();
    private static BillingSystem billingSystem = new BillingSystem();

    public static void main(String[] args) {
        while (true) {
            printMenu();
            int choice = getIntInput("Enter your choice: ");

            switch (choice) {
                case 1:
                    productManager.displayProducts();
                    break;

                case 2:
                    addProductFlow();
                    break;

                case 3:
                    billingSystem.purchaseProduct();
                    break;

                case 4:
                    updateQuantityFlow();
                    break;

                case 5:
                    deleteProductFlow();
                    break;

                case 6:
                    System.out.println("Thank you! Exiting program.");
                    scanner.close();
                    System.exit(0);
                    break;

                case 7:
                    viewSalesReport();
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n====== Local Grocery Shop Billing System ======");
        System.out.println("1. View Products");
        System.out.println("2. Add Product");
        System.out.println("3. Purchase Product");
        System.out.println("4. Update Product Quantity");
        System.out.println("5. Delete Product");
        System.out.println("6. Exit");
        System.out.println("7. View Sales Report");
    }

    private static int getIntInput(String prompt) {
        int input = -1;
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            try {
                input = Integer.parseInt(line);
                if (input < 0) {
                    System.out.println("Please enter a positive number.");
                } else {
                    return input;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a numeric value.");
            }
        }
    }

    private static double getDoubleInput(String prompt) {
        double input = -1;
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            try {
                input = Double.parseDouble(line);
                if (input < 0) {
                    System.out.println("Please enter a positive number.");
                } else {
                    return input;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a decimal number.");
            }
        }
    }

    private static void addProductFlow() {
        System.out.print("Enter product name: ");
        String name = scanner.nextLine();

        double price = getDoubleInput("Enter product price: ");
        int quantity = getIntInput("Enter product quantity: ");

        if (productManager.addProduct(new Model.Product(0, name, price, quantity))) {
            System.out.println("Product added successfully.");
        } else {
            System.out.println("Failed to add product.");
        }
    }

    private static void updateQuantityFlow() {
        productManager.displayProducts();
        int updateId = getIntInput("Enter Product ID to update quantity: ");
        int newQty = getIntInput("Enter new quantity: ");

        if (productManager.updateProductQuantity(updateId, newQty)) {
            System.out.println("Product quantity updated.");
        } else {
            System.out.println("Failed to update quantity.");
        }
    }

    private static void deleteProductFlow() {
        productManager.displayProducts();
        int deleteId = getIntInput("Enter Product ID to delete: ");

        if (productManager.deleteProduct(deleteId)) {
            System.out.println("Product deleted.");
        } else {
            System.out.println("Failed to delete product.");
        }
    }

    // New method to show sales report
    private static void viewSalesReport() {
        String sql = "SELECT s.sale_id, p.name, s.quantity, s.total_amount, s.sale_date " +
                "FROM sales s JOIN products p ON s.product_id = p.product_id ORDER BY s.sale_date DESC";

        try (Connection conn = database.DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.printf("%-8s %-20s %-10s %-15s %-20s\n",
                    "Sale ID", "Product Name", "Quantity", "Total Amount", "Sale Date");
            System.out.println("--------------------------------------------------------------------------------");

            boolean hasRecords = false;
            while (rs.next()) {
                hasRecords = true;
                int saleId = rs.getInt("sale_id");
                String productName = rs.getString("name");
                int quantity = rs.getInt("quantity");
                double totalAmount = rs.getDouble("total_amount");
                Timestamp saleDate = rs.getTimestamp("sale_date");

                System.out.printf("%-8d %-20s %-10d ₹%-14.2f %-20s\n",
                        saleId, productName, quantity, totalAmount, saleDate.toString());
            }

            if (!hasRecords) {
                System.out.println("No sales records found.");
            }

        } catch (SQLException e) {
            System.out.println("Error fetching sales report: " + e.getMessage());
        }
    }
}
