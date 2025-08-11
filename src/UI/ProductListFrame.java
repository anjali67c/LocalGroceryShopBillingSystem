package UI;

import Model.Product;
import Service.ProductManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProductListFrame extends JFrame {

    private JTable productTable;
    private ProductManager productManager;

    public ProductListFrame() {
        productManager = new ProductManager();

        setTitle("Product List");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Table columns
        String[] columns = {"Product ID", "Name", "Price", "Quantity"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        productTable = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(productTable);

        add(scrollPane, BorderLayout.CENTER);

        loadProducts(model);
    }

    private void loadProducts(DefaultTableModel model) {
        List<Product> products = productManager.getAllProducts();
        model.setRowCount(0); // clear previous rows

        for (Product p : products) {
            Object[] row = {p.getProductId(), p.getName(), p.getPrice(), p.getQuantity()};
            model.addRow(row);
        }
    }
}
