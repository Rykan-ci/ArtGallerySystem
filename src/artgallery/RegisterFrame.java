package artgallery;

import javax.swing.*;
import java.awt.*;

public class RegisterFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton registerButton;

    public RegisterFrame() {
        setTitle("Create Account");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(30, 50, 100, 25);
        add(userLabel);

        usernameField = new JTextField();
        usernameField.setBounds(130, 50, 200, 25);
        add(usernameField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(30, 100, 100, 25);
        add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(130, 100, 200, 25);
        add(passwordField);

        registerButton = new JButton("Register");
        registerButton.setBounds(130, 150, 150, 30);
        registerButton.setBackground(new Color(190, 140, 90));
        registerButton.setForeground(Color.WHITE);
        registerButton.setFont(new Font("Arial", Font.BOLD, 13));
        registerButton.setFocusPainted(false);
        add(registerButton);

        registerButton.addActionListener(e -> registerUser());

        setVisible(true);
    }

    private void registerUser() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Fill in all fields!");
            return;
        }

        try {
            boolean success = UserDAO.registerUser(username, password, "Visitor");
            if (success) {
                JOptionPane.showMessageDialog(this, "✅ Account created successfully!");
                dispose();
                new LoginFrame();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Username already exists!");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
        }
    }
}
