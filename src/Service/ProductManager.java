package Service;

import database.DatabaseConnection;
import Model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;


public class ProductManager {

	private Connection conn;

    public ProductManager() {
        conn = DatabaseConnection.getConnection();
    }
    
     // 1. Add a new product
    public boolean addProduct(Product product) {
        String sql = "INSERT INTO products (name, price, quantity) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, product.getName());
            pstmt.setDouble(2, product.getPrice());
            pstmt.setInt(3, product.getQuantity());

            int rows = pstmt.executeUpdate();
            return rows > 0;
        } 
        catch (SQLException e) {
            System.out.println("Error adding product: " + e.getMessage());
            return false;
        }
    }
    
     // 2. View all products
    public List<Product> getAllProducts() {
        List<Product> productList = new ArrayList<>();
        String sql = "SELECT * FROM products";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Product p = new Product();
                p.setProductId(rs.getInt("product_id"));
                p.setName(rs.getString("name"));
                p.setPrice(rs.getDouble("price"));
                p.setQuantity(rs.getInt("quantity"));
                productList.add(p);
            }
        } 
        catch (SQLException e) {
            System.out.println("Error fetching products: " + e.getMessage());
        }
        return productList;
    }
    
     // 3. Update product quantity
    public boolean updateProductQuantity(int productId, int newQuantity) {
        String sql = "UPDATE products SET quantity = ? WHERE product_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, newQuantity);
            pstmt.setInt(2, productId);
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("Error updating product quantity: " + e.getMessage());
            return false;
        }
    }
    
    // 4. Delete product by ID
    public boolean deleteProduct(int productId) {
        String sql = "DELETE FROM products WHERE product_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, productId);
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting product: " + e.getMessage());
            return false;
        }
    }
    
    // Helper method to display products nicely
    public void displayProducts() {
        List<Product> products = getAllProducts();
        System.out.printf("%-5s %-20s %-10s %-5s\n", "ID", "Name", "Price", "Qty");
        System.out.println("------------------------------------------------");
        for (Product p : products) {
            System.out.println(p);
        }
    }
    
     //Method to get product by ID
    public Product getProductById(int productId) {
        String sql = "SELECT * FROM products WHERE product_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, productId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Product(
                    rs.getInt("product_id"),
                    rs.getString("name"),
                    rs.getDouble("price"),
                    rs.getInt("quantity")
                );
            }
        } catch (SQLException e) {
            System.out.println("Error fetching product by ID: " + e.getMessage());
        }
        return null;
    }
    
    
    //testing the operation
    
    public static void main(String[] args) {
        ProductManager pm = new ProductManager();
        
        // Add product example
        Product p = new Product(0, "Tea", 25.0, 50);
        if(pm.addProduct(p)) System.out.println("Product added successfully!");
        
        // Display all products
        pm.displayProducts();
    }

}
