package artgallery;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class VisitorFrame extends JFrame {
    private JTable artworkTable;
    private DefaultTableModel tableModel;
    private JButton refreshButton;
    private boolean isAdmin = false;

    public VisitorFrame() { this(false); }

    public VisitorFrame(boolean isAdmin) {
        this.isAdmin = isAdmin;
        initializeUI();
    }

    private void initializeUI() {
        setTitle(isAdmin ? "Visitor View (Admin)" : "Visitor Page");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel framePanel = new JPanel(new BorderLayout(20, 20));
        framePanel.setBorder(BorderFactory.createLineBorder(new Color(120, 80, 40), 14));
        framePanel.setBackground(new Color(245, 240, 230));
        getContentPane().add(framePanel);

        JLabel welcome = new JLabel("Available Artworks", SwingConstants.CENTER);
        welcome.setFont(new Font("Segoe UI Symbol", Font.BOLD, 18));
        welcome.setBorder(new EmptyBorder(10, 10, 10, 10));
        framePanel.add(welcome, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(new String[]{"ID", "Title", "Artist", "Description", "Likes", "Dislikes"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        artworkTable = new JTable(tableModel);
        artworkTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        artworkTable.setAutoCreateRowSorter(true);

        // Matching AdminFrame style
        artworkTable.setBackground(new Color(245, 240, 230));
        artworkTable.setGridColor(new Color(220, 210, 200));
        artworkTable.getTableHeader().setBackground(new Color(230, 220, 200));
        artworkTable.getTableHeader().setFont(new Font("Segoe UI Symbol", Font.BOLD, 14));

        JScrollPane tableScroll = new JScrollPane(artworkTable);
        tableScroll.setBorder(new EmptyBorder(10, 10, 10, 10));
        tableScroll.getViewport().setBackground(new Color(245, 240, 230));
        framePanel.add(tableScroll, BorderLayout.CENTER);

        // Bottom buttons panel
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnPanel.setOpaque(false);

        refreshButton = createHoverButton("Refresh", new Color(204, 153, 102));
        JButton logoutButton = createHoverButton("Logout", new Color(204, 153, 102));
        btnPanel.add(refreshButton);
        btnPanel.add(logoutButton);

        if (isAdmin) {
            JButton backButton = createHoverButton("Back to Admin", new Color(204, 153, 102));
            backButton.addActionListener(e -> {
                dispose();
                new AdminFrame();
            });
            btnPanel.add(backButton);
        }

        framePanel.add(btnPanel, BorderLayout.SOUTH);

        // Button actions
        refreshButton.addActionListener(e -> loadArtworks());
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        // Double click artwork to view details
        artworkTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int r = artworkTable.getSelectedRow();
                if (r != -1) {
                    int modelRow = artworkTable.convertRowIndexToModel(r);
                    ArtWorks art = ArtWorksDAO.getAllArtWorks().get(modelRow);

                    if (art.getImage() == null && art.getImagePath() != null) {
                        art.setImage(new ImageIcon(art.getImagePath()));
                    }

                    JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
                    mainPanel.setBackground(new Color(245, 240, 230));
                    mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
                    mainPanel.setPreferredSize(new Dimension(850, 520));

                    // Image panel with overlay
                    JPanel imagePanel = new JPanel(new BorderLayout()) {
                        @Override
                        protected void paintComponent(Graphics g) {
                            super.paintComponent(g);
                            Graphics2D g2 = (Graphics2D) g.create();
                            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                            g2.setColor(new Color(139, 69, 19));
                            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                            g2.setColor(new Color(173, 216, 230, 100)); // light blue overlay
                            g2.fillRoundRect(5, 5, getWidth() - 10, getHeight() - 10, 15, 15);
                            g2.dispose();
                        }
                    };
                    imagePanel.setPreferredSize(new Dimension(380, 450));
                    imagePanel.setOpaque(false);

                    JLabel imgLabel = new JLabel();
                    imgLabel.setHorizontalAlignment(SwingConstants.CENTER);
                    imgLabel.setVerticalAlignment(SwingConstants.CENTER);
                    imgLabel.setOpaque(true);
                    imgLabel.setBackground(new Color(230, 230, 230));
                    imgLabel.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 16));
                    imgLabel.setForeground(Color.DARK_GRAY);

                    if (art.getImage() != null) {
                        imgLabel.setIcon(new ImageIcon(
                                art.getImage().getImage().getScaledInstance(350, 400, Image.SCALE_SMOOTH)
                        ));
                    } else {
                        imgLabel.setText("No Image");
                    }

                    imagePanel.add(imgLabel, BorderLayout.CENTER);
                    mainPanel.add(imagePanel, BorderLayout.WEST);

                    // Info panel
                    JPanel infoPanel = new JPanel();
                    infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
                    infoPanel.setBackground(new Color(245, 240, 230));

                    JTextArea infoArea = new JTextArea(
                            "Title: " + art.getTitle() +
                                    "\nArtist: " + art.getArtist() +
                                    "\n\nDescription:\n" + art.getDescription()
                    );
                    infoArea.setLineWrap(true);
                    infoArea.setWrapStyleWord(true);
                    infoArea.setEditable(false);
                    infoArea.setBackground(new Color(245, 240, 230));
                    infoArea.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 14));
                    infoPanel.add(infoArea);

                    mainPanel.add(infoPanel, BorderLayout.CENTER);

                    // Like / Dislike panel
                    JPanel likePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
                    likePanel.setBackground(new Color(245, 240, 230));

                    JButton likeBtn = createHoverButton("👍 Like", new Color(204, 153, 102));
                    JButton dislikeBtn = createHoverButton("👎 Dislike", new Color(204, 153, 102));
                    likePanel.add(likeBtn);
                    likePanel.add(dislikeBtn);

                    likeBtn.addActionListener(ev -> {
                        ArtWorksDAO.likeArtwork(art.getId());
                        loadArtworks();
                    });
                    dislikeBtn.addActionListener(ev -> {
                        ArtWorksDAO.dislikeArtwork(art.getId());
                        loadArtworks();
                    });

                    mainPanel.add(likePanel, BorderLayout.SOUTH);

                    JOptionPane.showMessageDialog(VisitorFrame.this, mainPanel, "Artwork Details", JOptionPane.PLAIN_MESSAGE);
                }
            }
        });

        loadArtworks();
        setVisible(true);
    }

    // Hover button for consistency with AdminFrame
    private JButton createHoverButton(String text, Color baseColor) {
        JButton btn = new JButton(text) {
            private boolean hovering = false;

            {
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hovering = true; repaint(); }
                    public void mouseExited(MouseEvent e) { hovering = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hovering ? new Color(220, 160, 100) : baseColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                super.paintComponent(g2);
                g2.dispose();
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(baseColor.darker());
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.dispose();
            }
        };

        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI Symbol", Font.BOLD, 13));
        return btn;
    }

    private void loadArtworks() {
        tableModel.setRowCount(0);
        List<ArtWorks> list = ArtWorksDAO.getAllArtWorks();
        for (ArtWorks a : list) {
            if (a.getImage() == null && a.getImagePath() != null) {
                a.setImage(new ImageIcon(a.getImagePath()));
            }
            tableModel.addRow(new Object[]{
                    a.getId(),
                    a.getTitle(),
                    a.getArtist(),
                    a.getDescription(),
                    a.getLikes(),
                    a.getDislikes()
            });
        }
        tableModel.fireTableDataChanged();
    }
}
