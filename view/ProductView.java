
package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import util.DBConnection;

public class ProductView extends JFrame {
    JTextField txtName, txtCategory, txtPrice, txtStock, txtSearch;
    JButton btnAdd, btnSearch, btnViewAll, btnUpdate, btnDelete;
    JTextArea taProducts;
    int selectedId = -1;

    public ProductView() {
        setTitle("Pet Paradise - Product Management");
        setSize(700, 400);
        setLayout(new FlowLayout());

        txtName = new JTextField(15);
        txtCategory = new JTextField(10);
        txtPrice = new JTextField(8);
        txtStock = new JTextField(6);
        txtSearch = new JTextField(10);

        btnAdd = new JButton("Add Product");
        btnSearch = new JButton("Search Product");
        btnViewAll = new JButton("View All Products");
        btnUpdate = new JButton("Update Product");
        btnDelete = new JButton("Delete Product");

        taProducts = new JTextArea(15, 60);
        taProducts.setEditable(false);

        add(new JLabel("Product Name:"));
        add(txtName);
        add(new JLabel("Category (Pet Food/Toys/Grooming/Accessories):"));
        add(txtCategory);
        add(new JLabel("Price (Rs.):"));
        add(txtPrice);
        add(new JLabel("Stock:"));
        add(txtStock);
        add(btnAdd);
        add(btnUpdate);
        add(btnDelete);

        add(new JLabel("Search by Name:"));
        add(txtSearch);
        add(btnSearch);
        add(btnViewAll);
        add(new JScrollPane(taProducts));

        btnAdd.addActionListener(e -> addProduct());
        btnSearch.addActionListener(e -> searchProduct());
        btnViewAll.addActionListener(e -> viewAllProducts());
        btnUpdate.addActionListener(e -> updateProduct());
        btnDelete.addActionListener(e -> deleteProduct());

        taProducts.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                try {
                    String line = taProducts.getText();
                    if (line != null && !line.isEmpty()) {
                        String[] lines = line.split("\n");
                        int lineNumber = taProducts.getLineOfOffset(taProducts.getCaretPosition());
                        if (lineNumber >= 0 && lineNumber < lines.length && lines[lineNumber].contains("|")) {
                            String selectedLine = lines[lineNumber];
                            String[] parts = selectedLine.split("\\|");
                            if (parts.length >= 5) {
                                selectedId = Integer.parseInt(parts[0].trim());
                                txtName.setText(parts[1].trim());
                                txtCategory.setText(parts[2].trim());
                                txtPrice.setText(parts[3].trim().replace("Rs.", ""));
                                txtStock.setText(parts[4].trim());
                            }
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void addProduct() {
        try {
            String category = txtCategory.getText();
            if (!isValidCategory(category)) {
                JOptionPane.showMessageDialog(this,
                        "Category must be: Pet Food, Toys, Grooming, or Accessories",
                        "Invalid Category",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            Connection conn = DBConnection.getConnection();
            String sql = "INSERT INTO products(name, category, price, stock) VALUES(?,?,?,?)";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, txtName.getText());
            pst.setString(2, category);
            pst.setDouble(3, Double.parseDouble(txtPrice.getText()));
            pst.setInt(4, Integer.parseInt(txtStock.getText()));
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Product Added!");
            viewAllProducts();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean isValidCategory(String category) {
        String[] validCategories = { "Pet Food", "Toys", "Grooming", "Accessories" };
        for (String valid : validCategories) {
            if (valid.equalsIgnoreCase(category)) {
                return true;
            }
        }
        return false;
    }

    private void searchProduct() {
        try {
            Connection conn = DBConnection.getConnection();
            String sql = "SELECT * FROM products WHERE name LIKE ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, "%" + txtSearch.getText() + "%");
            ResultSet rs = pst.executeQuery();
            taProducts.setText("ID | Name | Category | Price | Stock\n");
            taProducts.append("-------------------------------------------\n");
            while (rs.next()) {
                int stock = rs.getInt("stock");
                taProducts.append(rs.getInt("id") + " | " + rs.getString("name") + " | " +
                        rs.getString("category") + " | Rs." + rs.getDouble("price") + " | " +
                        stock);
                if (stock < 5)
                    taProducts.append("  <-- Low Stock!");
                taProducts.append("\n");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void viewAllProducts() {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM products");
            taProducts.setText("ID | Name | Category | Price | Stock\n");
            taProducts.append("-------------------------------------------\n");
            while (rs.next()) {
                int stock = rs.getInt("stock");
                taProducts.append(rs.getInt("id") + " | " + rs.getString("name") + " | " +
                        rs.getString("category") + " | Rs." + rs.getDouble("price") + " | " +
                        stock);
                if (stock < 5)
                    taProducts.append("  <-- Low Stock!");
                taProducts.append("\n");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateProduct() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product first");
            return;
        }
        try {
            String category = txtCategory.getText();
            if (!isValidCategory(category)) {
                JOptionPane.showMessageDialog(this,
                        "Category must be: Pet Food, Toys, Grooming, or Accessories",
                        "Invalid Category",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            Connection conn = DBConnection.getConnection();
            String sql = "UPDATE products SET name=?, category=?, price=?, stock=? WHERE id=?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, txtName.getText());
            pst.setString(2, category);
            pst.setDouble(3, Double.parseDouble(txtPrice.getText()));
            pst.setInt(4, Integer.parseInt(txtStock.getText()));
            pst.setInt(5, selectedId);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Product Updated!");
            viewAllProducts();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void deleteProduct() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product first");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this product?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION)
            return;

        try {
            Connection conn = DBConnection.getConnection();
            String sql = "DELETE FROM products WHERE id=?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, selectedId);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Product Deleted!");
            txtName.setText("");
            txtCategory.setText("");
            txtPrice.setText("");
            txtStock.setText("");
            selectedId = -1;
            viewAllProducts();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}