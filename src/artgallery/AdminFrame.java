package artgallery;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.Stack;

public class AdminFrame extends JFrame {

    private JTable artworkTable;
    private DefaultTableModel tableModel;
    private JButton addButton, deleteButton, undoButton, redoButton, menuButton;
    private Stack<Action> undoStack = new Stack<>();
    private Stack<Action> redoStack = new Stack<>();

    enum ActionType { ADD, DELETE, EDIT }

    class Action {
        ActionType type;
        ArtWorks oldValue;
        ArtWorks newValue;

        Action(ActionType type, ArtWorks oldValue, ArtWorks newValue) {
            this.type = type;
            this.oldValue = oldValue;
            this.newValue = newValue;
        }
    }

    public AdminFrame() {
        setTitle("Admin Panel");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);

        // --- Main panel with background image + overlay ---
        JPanel framePanel = new JPanel(new BorderLayout()) {
            private Image bgImage = new ImageIcon("src/images/LoginArt.png").getImage(); // <-- put your image path

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if(bgImage != null){
                    g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                }
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setColor(new Color(173, 216, 230, 100)); // overlay with transparency
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        framePanel.setBorder(BorderFactory.createLineBorder(new Color(120, 80, 40), 14));
        getContentPane().add(framePanel);

        // --- Top panel with buttons ---
        JPanel topPanel = new JPanel(null);
        topPanel.setPreferredSize(new Dimension(770, 130));
        topPanel.setOpaque(false);
        framePanel.add(topPanel, BorderLayout.NORTH);

        addButton = createHoverButton("✚ Add", new Color(120, 180, 230));
        addButton.setBounds(50, 23, 100, 30);
        topPanel.add(addButton);

        deleteButton = createHoverButton("🗑 Delete", new Color(120, 180, 230));
        deleteButton.setBounds(50, 75, 100, 30);
        topPanel.add(deleteButton);

        undoButton = createHoverButton("↶", new Color(120, 180, 230));
        undoButton.setBounds(170, 15, 45, 45);
        topPanel.add(undoButton);

        redoButton = createHoverButton("↷", new Color(120, 180, 230));
        redoButton.setBounds(170, 70, 45, 45);
        topPanel.add(redoButton);

        menuButton = createHoverButton("☰", new Color(120, 180, 230));
        menuButton.setBounds(795, 15, 50, 50);
        topPanel.add(menuButton);

        // --- Burger menu ---
        JPopupMenu burgerMenu = new JPopupMenu();
        burgerMenu.setBackground(new Color(120, 180, 230));

        JMenuItem refreshItem = new JMenuItem("Refresh");
        refreshItem.setBackground(new Color(120, 180, 230));
        refreshItem.setForeground(Color.WHITE);
        refreshItem.addActionListener(e -> loadArtworks());
        burgerMenu.add(refreshItem);

        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.setBackground(new Color(120, 180, 230));
        logoutItem.setForeground(Color.WHITE);
        logoutItem.addActionListener(e -> {
            new LoginFrame();
            dispose();
        });
        burgerMenu.add(logoutItem);

        menuButton.addActionListener(e -> burgerMenu.show(menuButton, 0, menuButton.getHeight()));
        framePanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                burgerMenu.setVisible(false);
            }
        });

        // --- Table ---
        tableModel = new DefaultTableModel(new String[]{"ID", "Title", "Artist", "Description", "Likes", "Dislikes"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        artworkTable = new JTable(tableModel);
        artworkTable.setAutoCreateRowSorter(true);
        artworkTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        artworkTable.setBackground(new Color(245, 240, 230, 200));
        artworkTable.setGridColor(new Color(220, 210, 200));
        artworkTable.getTableHeader().setBackground(new Color(230, 220, 200));
        artworkTable.getTableHeader().setFont(new Font("Segoe UI Symbol", Font.BOLD, 14));

        JScrollPane tableScroll = new JScrollPane(artworkTable);
        tableScroll.setViewportBorder(null);
        tableScroll.getViewport().setBackground(new Color(245, 240, 230, 200));

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        tablePanel.setOpaque(false);
        tablePanel.add(tableScroll, BorderLayout.CENTER);
        framePanel.add(tablePanel, BorderLayout.CENTER);

        // --- Button actions ---
        addButton.addActionListener(e -> openArtworkPopup(null));
        deleteButton.addActionListener(e -> handleDelete());
        undoButton.addActionListener(e -> undo());
        redoButton.addActionListener(e -> redo());

        // --- Double-click to edit ---
        artworkTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = artworkTable.getSelectedRow();
                    if (row != -1) {
                        int modelRow = artworkTable.convertRowIndexToModel(row);
                        ArtWorks selectedArt = ArtWorksDAO.getAllArtWorks().get(modelRow);
                        openArtworkPopup(selectedArt);
                    }
                }
            }
        });

        loadArtworks();
        setVisible(true);
    }

    // --- Create buttons with hover effect ---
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
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 20, 20);
                g2.dispose();
            }
        };
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI Symbol", Font.BOLD, 13));
        return btn;
    }

    // --- Add/Edit Artwork popup ---
    private void openArtworkPopup(ArtWorks existingArt) {
        JDialog popup = new JDialog(this, true);
        popup.setTitle(existingArt == null ? "Add Artwork" : "Edit Artwork");
        popup.setSize(450, 500);
        popup.setLocationRelativeTo(this);
        popup.setLayout(null);
        popup.getContentPane().setBackground(new Color(245, 240, 230));

        Font labelFont = new Font("Segoe UI Symbol", Font.BOLD, 14);
        Font fieldFont = new Font("Segoe UI Symbol", Font.PLAIN, 14);

        JLabel titleLabel = new JLabel("Title:");
        titleLabel.setBounds(20, 20, 80, 25); titleLabel.setFont(labelFont); popup.add(titleLabel);
        JTextField titleField = new JTextField(); titleField.setBounds(110, 20, 300, 25); titleField.setFont(fieldFont); popup.add(titleField);

        JLabel artistLabel = new JLabel("Artist:");
        artistLabel.setBounds(20, 60, 80, 25); artistLabel.setFont(labelFont); popup.add(artistLabel);
        JTextField artistField = new JTextField(); artistField.setBounds(110, 60, 300, 25); artistField.setFont(fieldFont); popup.add(artistField);

        JLabel descLabel = new JLabel("Description:");
        descLabel.setBounds(20, 100, 100, 25); descLabel.setFont(labelFont); popup.add(descLabel);
        JTextArea descArea = new JTextArea(); descArea.setLineWrap(true); descArea.setWrapStyleWord(true); descArea.setFont(fieldFont);
        JScrollPane descScroll = new JScrollPane(descArea); descScroll.setBounds(110, 100, 300, 100); popup.add(descScroll);

        JLabel imgLabel = new JLabel("No Image", SwingConstants.CENTER);
        imgLabel.setBounds(110, 210, 200, 200);
        imgLabel.setOpaque(true);
        imgLabel.setBackground(new Color(230, 230, 230));
        popup.add(imgLabel);

        final File[] selectedImage = {null};
        JButton chooseImgBtn = createHoverButton("Choose Image", new Color(204, 153, 102));
        chooseImgBtn.setBounds(320, 210, 90, 25); popup.add(chooseImgBtn);

        chooseImgBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Image files","jpg","png","jpeg","gif"));
            if(chooser.showOpenDialog(popup)==JFileChooser.APPROVE_OPTION){
                selectedImage[0] = chooser.getSelectedFile();
                imgLabel.setIcon(new ImageIcon(new ImageIcon(selectedImage[0].getAbsolutePath())
                        .getImage().getScaledInstance(200,200,Image.SCALE_SMOOTH)));
                imgLabel.setText("");
            }
        });

        if(existingArt != null){
            titleField.setText(existingArt.getTitle());
            artistField.setText(existingArt.getArtist());
            descArea.setText(existingArt.getDescription());
            if(existingArt.getImage() != null){
                imgLabel.setIcon(new ImageIcon(existingArt.getImage().getImage()
                        .getScaledInstance(200,200,Image.SCALE_SMOOTH)));
                imgLabel.setText("");
            }
        }

        JButton saveBtn = createHoverButton(existingArt==null?"Add":"Update", new Color(204,153,102));
        saveBtn.setBounds(320, 260, 90, 25); popup.add(saveBtn);

        saveBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            String artist = artistField.getText().trim();
            String desc = descArea.getText().trim();
            if(title.isEmpty() || artist.isEmpty()){
                JOptionPane.showMessageDialog(popup,"Title and Artist cannot be empty!","Error",JOptionPane.ERROR_MESSAGE);
                return;
            }
            try{
                if(existingArt==null){
                    ArtWorks newArt = new ArtWorks(0,title,artist,desc,0,0);
                    if(selectedImage[0]!=null){
                        File imgDir = new File("images"); if(!imgDir.exists()) imgDir.mkdir();
                        String path = "images/"+selectedImage[0].getName();
                        java.nio.file.Files.copy(selectedImage[0].toPath(), new File(path).toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                        newArt.setImagePath(path); newArt.setImage(new ImageIcon(path));
                    }
                    ArtWorksDAO.insertArtwork(newArt);
                    undoStack.push(new Action(ActionType.ADD,null,newArt));
                    redoStack.clear();
                }else{
                    ArtWorks oldArt = new ArtWorks(existingArt.getId(), existingArt.getTitle(), existingArt.getArtist(),
                            existingArt.getDescription(), existingArt.getLikes(), existingArt.getDislikes());
                    oldArt.setImage(existingArt.getImage()); oldArt.setImagePath(existingArt.getImagePath());

                    existingArt.setTitle(title); existingArt.setArtist(artist); existingArt.setDescription(desc);
                    if(selectedImage[0]!=null){
                        File imgDir = new File("images"); if(!imgDir.exists()) imgDir.mkdir();
                        String path = "images/"+selectedImage[0].getName();
                        java.nio.file.Files.copy(selectedImage[0].toPath(), new File(path).toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                        existingArt.setImagePath(path); existingArt.setImage(new ImageIcon(path));
                    }
                    ArtWorksDAO.updateArtwork(existingArt);
                    undoStack.push(new Action(ActionType.EDIT,oldArt,existingArt));
                    redoStack.clear();
                }
                loadArtworks(); popup.dispose();
            }catch(Exception ex){ ex.printStackTrace(); JOptionPane.showMessageDialog(popup,"Error saving artwork!","Error",JOptionPane.ERROR_MESSAGE);}
        });

        popup.setVisible(true);
    }

    private void handleDelete(){
        int row = artworkTable.getSelectedRow();
        if(row==-1){ JOptionPane.showMessageDialog(this,"Select a row to delete!","Error",JOptionPane.ERROR_MESSAGE); return; }
        int modelRow = artworkTable.convertRowIndexToModel(row);
        ArtWorks old = ArtWorksDAO.getAllArtWorks().get(modelRow);
        ArtWorksDAO.deleteArtwork(old.getId());
        undoStack.push(new Action(ActionType.DELETE,old,null));
        redoStack.clear();
        loadArtworks();
    }

    private void undo(){
        if(undoStack.isEmpty()) return;
        Action act=undoStack.pop();
        switch(act.type){
            case ADD -> ArtWorksDAO.deleteArtwork(act.newValue.getId());
            case DELETE -> ArtWorksDAO.insertArtwork(act.oldValue);
            case EDIT -> ArtWorksDAO.updateArtwork(act.oldValue);
        }
        redoStack.push(act);
        loadArtworks();
    }

    private void redo(){
        if(redoStack.isEmpty()) return;
        Action act=redoStack.pop();
        switch(act.type){
            case ADD -> ArtWorksDAO.insertArtwork(act.newValue);
            case DELETE -> ArtWorksDAO.deleteArtwork(act.oldValue.getId());
            case EDIT -> ArtWorksDAO.updateArtwork(act.newValue);
        }
        undoStack.push(act);
        loadArtworks();
    }

    private void loadArtworks(){
        tableModel.setRowCount(0);
        for(ArtWorks a: ArtWorksDAO.getAllArtWorks()){
            tableModel.addRow(new Object[]{ a.getId(), a.getTitle(), a.getArtist(), a.getDescription(), a.getLikes(), a.getDislikes() });
        }
    }

    public static void main(String[] args){
        SwingUtilities.invokeLater(AdminFrame::new);
    }
}
