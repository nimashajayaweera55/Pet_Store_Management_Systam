package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

// Inheritance
public class DashboardView extends JFrame {
    // Encapsulation
    JButton btnProduct, btnUser, btnSales, btnLogout;
    String role;

    // Constructor/Initializer
    public DashboardView(String role) {
        this.role = role;
        // Setter
        // Abstraction
        setTitle("Pet Paradise  - Dashboard (" + role + ")");
        setSize(400, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new FlowLayout());

        btnProduct = new JButton("Product Management");
        btnUser = new JButton("User Management");
        btnSales = new JButton("Sales");
        btnLogout = new JButton("Logout");
        // Component Renderer
        add(btnProduct);
        if (role.equals("Store Manager"))
            add(btnUser); // String Comparison Utility
        add(btnSales);
        add(btnLogout);
        // Event Handler Registration
        // Polymorphism
        btnProduct.addActionListener(e -> new ProductView());
        btnUser.addActionListener(e -> new UserView());
        btnSales.addActionListener(e -> new SalesView());
        btnLogout.addActionListener(e -> {
            new LoginView();
            this.dispose();
        });

        setLocationRelativeTo(null);
        setVisible(true);
    }
}