package view;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import util.DBConnection;

public class SalesView extends JFrame {
    private JTextField txtProductId;
    private JTextField txtQuantity;
    private JButton btnSell;
    private JTextArea taSales;

    // Constructor
    public SalesView() {
        setTitle("Pet Paradise  - Sales Module");
        setSize(500, 420);
        setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));

        txtProductId = new JTextField(8);
        txtQuantity = new JTextField(8);
        btnSell = new JButton("Sell Product");

        taSales = new JTextArea(15, 40);
        taSales.setEditable(false);

        add(new JLabel("Product ID:"));
        add(txtProductId);
        add(new JLabel("Quantity:"));
        add(txtQuantity);
        add(btnSell);
        add(new JScrollPane(taSales));

        btnSell.addActionListener(e -> sellProduct());
        viewAllSales();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    // Sell Product Method
    private void sellProduct() {
        try {
            if (txtProductId.getText().trim().isEmpty() ||
                    txtQuantity.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Product ID and Quantity cannot be empty",
                        "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            int productId;
            int quantity;

            try {
                productId = Integer.parseInt(txtProductId.getText().trim());
                quantity = Integer.parseInt(txtQuantity.getText().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Please enter valid numeric values",
                        "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (quantity <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Quantity must be greater than zero",
                        "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            Connection conn = DBConnection.getConnection();

            String checkSql = "SELECT stock, price, name FROM products WHERE id = ?";
            PreparedStatement pstCheck = conn.prepareStatement(checkSql);
            pstCheck.setInt(1, productId);
            ResultSet rs = pstCheck.executeQuery();

            if (!rs.next()) {
                JOptionPane.showMessageDialog(this,
                        "Product not found",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            int stock = rs.getInt("stock");
            double price = rs.getDouble("price");
            String productName = rs.getString("name");

            if (quantity > stock) {
                JOptionPane.showMessageDialog(this,
                        "Insufficient stock. Available: " + stock,
                        "Stock Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            double total = price * quantity;

            String insertSale = "INSERT INTO sales (product_id, quantity, total, product_name) VALUES (?, ?, ?, ?)";
            PreparedStatement pstSale = conn.prepareStatement(insertSale);
            pstSale.setInt(1, productId);
            pstSale.setInt(2, quantity);
            pstSale.setDouble(3, total);
            pstSale.setString(4, productName);
            pstSale.executeUpdate();

            String updateStock = "UPDATE products SET stock = ? WHERE id = ?";
            PreparedStatement pstUpdate = conn.prepareStatement(updateStock);
            pstUpdate.setInt(1, stock - quantity);
            pstUpdate.setInt(2, productId);
            pstUpdate.executeUpdate();

            if ((stock - quantity) <= 5) {
                String alertMessage = "Low Stock Alert!\nProduct: " + productName +
                        "\nCurrent Stock: " + (stock - quantity) +
                        "\nPlease restock soon!";
                JOptionPane.showMessageDialog(this, alertMessage,
                        "Restock Alert",
                        JOptionPane.WARNING_MESSAGE);
            }

            JOptionPane.showMessageDialog(this,
                    "Sale recorded successfully!\nProduct: " + productName +
                            "\nQuantity: " + quantity +
                            "\nTotal: Rs." + String.format("%.2f", total));

            txtProductId.setText("");
            txtQuantity.setText("");
            viewAllSales();

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Database error occurred",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // Display Sales History
    private void viewAllSales() {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            ResultSet rs = stmt.executeQuery(
                    "SELECT id, product_id, product_name, quantity, total, sale_date FROM sales ORDER BY sale_date DESC");

            taSales.setText("ID | Product ID | Product Name | Qty | Total | Date\n");
            taSales.append("-----------------------------------------------------------\n");

            while (rs.next()) {
                taSales.append(
                        rs.getInt("id") + " | " +
                                rs.getInt("product_id") + " | " +
                                rs.getString("product_name") + " | " +
                                rs.getInt("quantity") + " | Rs." +
                                String.format("%.2f", rs.getDouble("total")) + " | " +
                                rs.getTimestamp("sale_date") + "\n");
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}