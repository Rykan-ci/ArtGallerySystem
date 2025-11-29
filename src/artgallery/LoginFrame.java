package artgallery;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton, registerButton;

    public LoginFrame() {
        setTitle("Art Gallery Login");
        setSize(500, 400);
        setMinimumSize(new Dimension(500, 400));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // === Background panel with image and overlay ===
        JPanel backgroundPanel = new JPanel() {
            private Image background = new ImageIcon("src/images/LoginArt.png").getImage();

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (background != null) {
                    g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(0, 0, 0, 100)); // semi-transparent overlay
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        backgroundPanel.setLayout(null); // absolute positioning
        add(backgroundPanel, BorderLayout.CENTER);

        // === Title ===
        JLabel titleLabel = new JLabel("The Art Gallery", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI Black", Font.BOLD, 36));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(50, 20, 400, 50);
        backgroundPanel.add(titleLabel);

        // === Username field ===
        JLabel userLabel = new JLabel("Username:");
        userLabel.setForeground(Color.WHITE);
        userLabel.setBounds(50, 100, 100, 20);
        backgroundPanel.add(userLabel);

        usernameField = new JTextField();
        usernameField.setBounds(50, 125, 400, 30);
        backgroundPanel.add(usernameField);

        // === Password field ===
        JLabel passLabel = new JLabel("Password:");
        passLabel.setForeground(Color.WHITE);
        passLabel.setBounds(50, 170, 100, 20);
        backgroundPanel.add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(50, 195, 400, 30);
        backgroundPanel.add(passwordField);

        // === Buttons ===
        loginButton = new JButton("Login");
        registerButton = new JButton("Create Account");
        styleButton(loginButton);
        styleButton(registerButton);

        loginButton.setBounds(50, 240, 180, 35);
        registerButton.setBounds(270, 240, 180, 35);
        backgroundPanel.add(loginButton);
        backgroundPanel.add(registerButton);

        // === About label ===
        JLabel aboutLabel = new JLabel("About", SwingConstants.CENTER);
        aboutLabel.setBounds(200, 310, 100, 25);
        aboutLabel.setForeground(Color.WHITE);
        aboutLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        aboutLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                aboutLabel.setText("<html><u>About</u></html>");
            }

            @Override
            public void mouseExited(MouseEvent e) {
                aboutLabel.setText("About");
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                openAboutDialog();
            }
        });
        backgroundPanel.add(aboutLabel);

        // === Enter key navigation ===
        usernameField.addActionListener(e -> passwordField.requestFocusInWindow());
        passwordField.addActionListener(e -> loginUser());

        // === Button actions ===
        loginButton.addActionListener(e -> loginUser());
        registerButton.addActionListener(e -> {
            dispose();
            new RegisterFrame();
        });

        setVisible(true);
    }

    private void styleButton(JButton btn) {
        btn.setBackground(new Color(60, 80, 130)); // your original brownish color
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setFocusPainted(false);

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                btn.setBackground(new Color(220, 160, 100)); // lighter on hover
            }

            public void mouseExited(MouseEvent evt) {
                btn.setBackground(new Color(60, 80, 130)); // original
            }
        });
    }

    private void loginUser() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Please fill in all fields!");
            return;
        }

        try {
            String role = UserDAO.getUserRole(username, password);
            if (role == null) {
                JOptionPane.showMessageDialog(this, "❌ Invalid username or password!");
                return;
            }

            JOptionPane.showMessageDialog(this, "✅ Login successful as " + role + "!");
            dispose();

            if (role.equalsIgnoreCase("admin")) new AdminFrame();
            else new VisitorFrame();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
        }
    }

    private void openAboutDialog() {
        JDialog aboutDialog = new JDialog(this, "About", true);
        aboutDialog.setSize(320, 250);
        aboutDialog.setLocationRelativeTo(this);

        // Same background panel with overlay
        JPanel bgPanel = new JPanel() {
            private Image background = new ImageIcon("src/images/LoginArt.png").getImage();

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (background != null) {
                    g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(0, 0, 0, 140));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        bgPanel.setLayout(new BorderLayout(10, 10));
        aboutDialog.add(bgPanel);

        // Info text
        JTextArea infoArea = new JTextArea(
                "Function: Act as an Online Museum\n" +
                "Purpose: Manage and view different kinds of artworks\n" +
                "Members: Your Names Here"
        );
        infoArea.setEditable(false);
        infoArea.setOpaque(false);
        infoArea.setForeground(Color.WHITE);
        infoArea.setFont(new Font("Segoe UI", Font.BOLD, 16));
        infoArea.setLineWrap(true);
        infoArea.setWrapStyleWord(true);
        infoArea.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        bgPanel.add(infoArea, BorderLayout.CENTER);

        // Close button
        JButton closeBtn = new JButton("Close");
        styleButton(closeBtn);
        closeBtn.addActionListener(e -> aboutDialog.dispose());

        JPanel btnPanel = new JPanel();
        btnPanel.setOpaque(false);
        btnPanel.add(closeBtn);
        bgPanel.add(btnPanel, BorderLayout.SOUTH);

        aboutDialog.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginFrame::new);
    }
}
