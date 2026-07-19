package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import util.DBConnection;

// Inheritance
public class LoginView extends JFrame {
    // Constants
    JLabel lblTitle, lblUsername, lblPassword, lblStatus;
    JTextField txtUsername;
    JPasswordField txtPassword;
    JButton btnLogin;

    // Constructor
    public LoginView() {
        // Setter
        setTitle("Pet Paradise  - Login");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(5, 2, 5, 5));
        // Screen Position Centerer
        lblTitle = new JLabel("Pet Paradise  Login", SwingConstants.CENTER);
        // Text Style Setter
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblUsername = new JLabel("Username:");
        lblPassword = new JLabel("Password:");
        lblStatus = new JLabel("");
        txtUsername = new JTextField();
        txtPassword = new JPasswordField();
        btnLogin = new JButton("Login");
        // Component Placement
        add(lblTitle);
        add(new JLabel(""));
        add(lblUsername);
        add(txtUsername);
        add(lblPassword);
        add(txtPassword);
        add(new JLabel(""));
        add(btnLogin);
        add(lblStatus);

        btnLogin.addActionListener(new ActionListener() {
            // Polymorphism
            public void actionPerformed(ActionEvent e) {

                String username = txtUsername.getText();
                String password = new String(txtPassword.getPassword());
                login(username, password);
            }
        });

        setLocationRelativeTo(null);
        // Display Toggle
        setVisible(true);
    }

    // Encapsulation
    private void login(String username, String password) {
        // try method
        try {
            // Abstraction
            Connection conn = DBConnection.getConnection();
            String sql = "SELECT * FROM users WHERE username=? AND password=?";
            // Abstraction
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, username);
            pst.setString(2, password);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                String role = rs.getString("role");
                new DashboardView(role);
                this.dispose();
            } else {
                lblStatus.setText("Invalid username or password");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}