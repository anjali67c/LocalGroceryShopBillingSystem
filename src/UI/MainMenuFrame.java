package UI;

import javax.swing.*;
import java.awt.*;
import Service.ProductManager;
import Service.BillingSystem;

public class MainMenuFrame extends JFrame {

    public MainMenuFrame() {
        setTitle("Local Grocery Shop - Main Menu");
        setSize(400, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(6, 1, 10, 10));

        JButton viewProductsBtn = new JButton("View Products");
        JButton addProductBtn = new JButton("Add Product");
        JButton purchaseProductBtn = new JButton("Purchase Product");
        JButton salesReportBtn = new JButton("View Sales Report");
        JButton exitBtn = new JButton("Exit");

        add(viewProductsBtn);
        add(addProductBtn);
        add(purchaseProductBtn);
        add(salesReportBtn);
        add(exitBtn);

        // Button Actions
        viewProductsBtn.addActionListener(e -> {
            ProductListFrame productListFrame = new ProductListFrame();
            productListFrame.setVisible(true);
        });

        addProductBtn.addActionListener(e -> {
            AddProductDialog addProductDialog = new AddProductDialog(this);
            addProductDialog.setVisible(true);
        });

        purchaseProductBtn.addActionListener(e -> {
            PurchaseProductDialog purchaseProductDialog = new PurchaseProductDialog(this);
            purchaseProductDialog.setVisible(true);
        });

        salesReportBtn.addActionListener(e -> {
            SalesReportFrame salesReportFrame = new SalesReportFrame();
            salesReportFrame.setVisible(true);
        });

        exitBtn.addActionListener(e -> {
            System.exit(0);
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainMenuFrame().setVisible(true);
        });
    }
}
