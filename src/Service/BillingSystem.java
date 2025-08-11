package Service;

import database.DatabaseConnection;
import Model.Product;

import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class BillingSystem {

    private Connection conn;
    private ProductManager productManager;
    private Scanner scanner;

    public BillingSystem() {
        conn = DatabaseConnection.getConnection();
        productManager = new ProductManager();
        scanner = new Scanner(System.in);
    }

    // Purchase product method
    public void purchaseProduct() {
        try {
            productManager.displayProducts();

            System.out.print("Enter Product ID to purchase: ");
            int productId = Integer.parseInt(scanner.nextLine());

            Product product = productManager.getProductById(productId);
            if (product == null) {
                System.out.println("Product not found!");
                return;
            }

            System.out.print("Enter quantity to purchase: ");
            int qtyToBuy = Integer.parseInt(scanner.nextLine());

            if (qtyToBuy <= 0) {
                System.out.println("Quantity should be positive.");
                return;
            }

            if (qtyToBuy > product.getQuantity()) {
                System.out.println("Insufficient stock! Available: " + product.getQuantity());
                return;
            }

            double totalAmount = qtyToBuy * product.getPrice();

            // Confirm purchase
            System.out.printf("Total amount: ₹%.2f\n", totalAmount);
            System.out.print("Confirm purchase? (yes/no): ");
            String confirm = scanner.nextLine();

            if (!confirm.equalsIgnoreCase("yes")) {
                System.out.println("Purchase cancelled.");
                return;
            }

            // Update product quantity in DB
            int updatedQty = product.getQuantity() - qtyToBuy;
            boolean updated = productManager.updateProductQuantity(productId, updatedQty);

            if (!updated) {
                System.out.println("Failed to update product quantity.");
                return;
            }

            // Insert into sales table
            String sql = "INSERT INTO sales (product_id, quantity, total_amount) VALUES (?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, productId);
                pstmt.setInt(2, qtyToBuy);
                pstmt.setDouble(3, totalAmount);

                int rows = pstmt.executeUpdate();
                if (rows > 0) {
                    System.out.println("Purchase successful and recorded.");
                    generateReceipt(product, qtyToBuy, totalAmount);
                } else {
                    System.out.println("Failed to record sale.");
                }
            }

        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter numeric values.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // Generate receipt and save to file
    private void generateReceipt(Product product, int quantity, double totalAmount) {
        String receipt = createReceiptString(product, quantity, totalAmount);
        System.out.println("\n----- RECEIPT -----");
        System.out.println(receipt);

        // Save receipt to file
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
        String filename = "receipt_" + dtf.format(LocalDateTime.now()) + ".txt";

        try (FileWriter fw = new FileWriter(filename)) {
            fw.write(receipt);
            System.out.println("Receipt saved as " + filename);
        } catch (IOException e) {
            System.out.println("Error saving receipt: " + e.getMessage());
        }
    }

    // Prepare receipt string
    private String createReceiptString(Product product, int quantity, double totalAmount) {
        StringBuilder sb = new StringBuilder();
        sb.append("Product: ").append(product.getName()).append("\n");
        sb.append("Price per unit: ₹").append(String.format("%.2f", product.getPrice())).append("\n");
        sb.append("Quantity: ").append(quantity).append("\n");
        sb.append("Total Amount: ₹").append(String.format("%.2f", totalAmount)).append("\n");
        sb.append("Date: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n");
        sb.append("----------------------------\n");
        sb.append("Thank you for shopping with us!");
        return sb.toString();
    }
    
 
    public boolean purchaseProduct(int productId, int qtyToBuy) {
        Product product = productManager.getProductById(productId);
        if (product == null) return false;

        if (qtyToBuy <= 0 || qtyToBuy > product.getQuantity()) return false;

        double totalAmount = qtyToBuy * product.getPrice();

        boolean updated = productManager.updateProductQuantity(productId, product.getQuantity() - qtyToBuy);
        if (!updated) return false;

        String sql = "INSERT INTO sales (product_id, quantity, total_amount) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, productId);
            pstmt.setInt(2, qtyToBuy);
            pstmt.setDouble(3, totalAmount);
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

}
