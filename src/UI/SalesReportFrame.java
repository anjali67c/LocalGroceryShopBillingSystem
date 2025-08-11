package UI;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class SalesReportFrame extends JFrame {

    private JTable salesTable;

    public SalesReportFrame() {
        setTitle("Sales Report");
        setSize(700, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        String[] columns = {"Sale ID", "Product Name", "Quantity", "Total Amount", "Sale Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        salesTable = new JTable(model);
        add(new JScrollPane(salesTable), BorderLayout.CENTER);

        loadSales(model);
    }

    private void loadSales(DefaultTableModel model) {
        String sql = "SELECT s.sale_id, p.name, s.quantity, s.total_amount, s.sale_date " +
                     "FROM sales s JOIN products p ON s.product_id = p.product_id ORDER BY s.sale_date DESC";

        model.setRowCount(0);

        try (Connection conn = database.DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int saleId = rs.getInt("sale_id");
                String productName = rs.getString("name");
                int quantity = rs.getInt("quantity");
                double totalAmount = rs.getDouble("total_amount");
                Timestamp saleDate = rs.getTimestamp("sale_date");

                Object[] row = {saleId, productName, quantity, totalAmount, saleDate.toString()};
                model.addRow(row);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading sales report: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
