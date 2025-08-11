package UI;

import Model.Product;
import Service.BillingSystem;
import Service.ProductManager;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class PurchaseProductDialog extends JDialog {

    private JComboBox<ProductComboItem> productComboBox;
    private JTextField quantityField;
    private ProductManager productManager;
    private BillingSystem billingSystem;

    public PurchaseProductDialog(JFrame parent) {
        super(parent, "Purchase Product", true);

        productManager = new ProductManager();
        billingSystem = new BillingSystem();

        setSize(400, 200);
        setLocationRelativeTo(parent);
        setLayout(new GridLayout(3, 2, 10, 10));

        add(new JLabel("Select Product:"));
        productComboBox = new JComboBox<>();
        add(productComboBox);

        add(new JLabel("Quantity:"));
        quantityField = new JTextField();
        add(quantityField);

        JButton purchaseBtn = new JButton("Purchase");
        JButton cancelBtn = new JButton("Cancel");

        add(purchaseBtn);
        add(cancelBtn);

        purchaseBtn.addActionListener(e -> purchaseProduct());
        cancelBtn.addActionListener(e -> dispose());

        loadProducts();
    }

    private void loadProducts() {
        List<Product> products = productManager.getAllProducts();
        for (Product p : products) {
            productComboBox.addItem(new ProductComboItem(p.getProductId(), p.getName(), p.getQuantity()));
        }
    }

    private void purchaseProduct() {
        ProductComboItem selected = (ProductComboItem) productComboBox.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "No product selected.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String qtyText = quantityField.getText().trim();
        if (qtyText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter quantity.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int qty = Integer.parseInt(qtyText);
            if (qty <= 0) {
                JOptionPane.showMessageDialog(this, "Quantity must be positive.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (qty > selected.getAvailableQuantity()) {
                JOptionPane.showMessageDialog(this, "Insufficient stock. Available: " + selected.getAvailableQuantity(), "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Perform purchase
            boolean success = billingSystem.purchaseProduct(selected.getProductId(), qty);
            if (success) {
                JOptionPane.showMessageDialog(this, "Purchase successful!");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Purchase failed.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid quantity.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Helper class to show product name but store ID & quantity
    private static class ProductComboItem {
        private int productId;
        private String name;
        private int availableQuantity;

        public ProductComboItem(int productId, String name, int availableQuantity) {
            this.productId = productId;
            this.name = name;
            this.availableQuantity = availableQuantity;
        }

        public int getProductId() {
            return productId;
        }

        public int getAvailableQuantity() {
            return availableQuantity;
        }

        @Override
        public String toString() {
            return name + " (Available: " + availableQuantity + ")";
        }
    }
}
