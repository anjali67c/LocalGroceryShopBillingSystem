package UI;

import Model.Product;
import Service.ProductManager;

import javax.swing.*;
import java.awt.*;

public class AddProductDialog extends JDialog {

    private JTextField nameField, priceField, quantityField;
    private ProductManager productManager;

    public AddProductDialog(JFrame parent) {
        super(parent, "Add New Product", true);
        productManager = new ProductManager();

        setSize(350, 250);
        setLocationRelativeTo(parent);
        setLayout(new GridLayout(5, 2, 10, 10));

        add(new JLabel("Product Name:"));
        nameField = new JTextField();
        add(nameField);

        add(new JLabel("Price:"));
        priceField = new JTextField();
        add(priceField);

        add(new JLabel("Quantity:"));
        quantityField = new JTextField();
        add(quantityField);

        JButton addBtn = new JButton("Add");
        JButton cancelBtn = new JButton("Cancel");

        add(addBtn);
        add(cancelBtn);

        addBtn.addActionListener(e -> addProduct());
        cancelBtn.addActionListener(e -> dispose());
    }

    private void addProduct() {
        String name = nameField.getText().trim();
        String priceText = priceField.getText().trim();
        String quantityText = quantityField.getText().trim();

        if (name.isEmpty() || priceText.isEmpty() || quantityText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            double price = Double.parseDouble(priceText);
            int quantity = Integer.parseInt(quantityText);

            if (price < 0 || quantity < 0) {
                JOptionPane.showMessageDialog(this, "Price and quantity must be positive.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Product product = new Product(0, name, price, quantity);
            boolean success = productManager.addProduct(product);

            if (success) {
                JOptionPane.showMessageDialog(this, "Product added successfully!");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add product.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid number format.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
