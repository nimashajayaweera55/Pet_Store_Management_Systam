package view;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import util.DBConnection;

public class UserView extends JFrame {
    JTextField txtUsername, txtPassword, txtRole;
    JButton btnAdd;
    JTextArea taUsers;

    // View Initializer/Constructor
    public UserView() {
        // Frame Configuration Methods
        setTitle("Pet Paradise  - User Management");
        setSize(500, 350);
        setLayout(new FlowLayout());

        txtUsername = new JTextField(10);
        txtPassword = new JTextField(10);
        txtRole = new JTextField(10);
        btnAdd = new JButton("Add User");
        taUsers = new JTextArea(10, 40);
        taUsers.setEditable(false);

        add(new JLabel("Username:"));
        add(txtUsername);
        add(new JLabel("Password:"));
        add(txtPassword);
        add(new JLabel("Role (PAssistant/Manager):"));
        add(txtRole);
        add(btnAdd);
        add(new JScrollPane(taUsers));

        btnAdd.addActionListener(e -> addUser());

        loadUsers();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    // User Creation Processor
    private void addUser() {
        try {
            String role = txtRole.getText();
            if (!role.equals("Assistant") && !role.equals(" Manager")) {
                JOptionPane.showMessageDialog(this,
                        "Role must be ' Assistant' or 'Manager'",
                        "Invalid Role",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            Connection conn = DBConnection.getConnection();
            String sql = "INSERT INTO users(username, password, role) VALUES (?,?,?)";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, txtUsername.getText());
            pst.setString(2, txtPassword.getText());
            pst.setString(3, role);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "User added!");
            loadUsers();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // User List Retriever
    private void loadUsers() {
        try {
            Connection conn = DBConnection.getConnection();
            String sql = "SELECT * FROM users";
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            taUsers.setText("ID - Username - Role\n");
            taUsers.append("------------------------\n");
            while (rs.next()) {
                taUsers.append(
                        rs.getInt("id") + " - " +
                                rs.getString("username") + " - " +
                                rs.getString("role") + "\n");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

}