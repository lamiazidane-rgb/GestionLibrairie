package view.panels;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Rectangle2D;
import java.util.List;
import service.GestionFournisseurService;
import model.Fournisseur;
import DAO.FournisseurDAO;

public class GestionFournisseursPanel extends JPanel {


    private final Color MAIN_BG = new Color(250, 245, 240);
    private final Color NAVBAR = new Color(139, 69, 19);
    private final Color PRIMARY_BTN = new Color(160, 120, 80);
    private final Color SECONDARY_BTN = new Color(210, 180, 140);
    private final Color MAIN_TEXT = new Color(60, 45, 30);
    private final Color CARDS = new Color(255, 250, 245);
    private final Color ACCENT = new Color(101, 67, 33);
    private final Color SUCCESS_COLOR = new Color(76, 153, 0);
    private final Color WARNING_COLOR = new Color(204, 102, 0);
    private final Color DANGER_COLOR = new Color(153, 0, 0);
    private final Color BORDER_COLOR = new Color(220, 195, 170);
    private final Color HOVER_COLOR = new Color(245, 235, 225);

    private JTable fournisseursTable;
    private DefaultTableModel fournisseursTableModel;
    private GestionFournisseurService fournisseurService;
    private FournisseurDAO fournisseurDAO;

    public GestionFournisseursPanel() {
        this.fournisseurDAO = new FournisseurDAO();
        this.fournisseurService = new GestionFournisseurService();
        initializeUI();
        SwingUtilities.invokeLater(() -> {
            actualiserTableFournisseurs();
        });
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(MAIN_BG);
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        String titre = "🏪 Gestion des Fournisseurs";
        JLabel mainTitle = new JLabel(titre);
        mainTitle.setFont(getEmojiFont().deriveFont(Font.BOLD, 32));
        mainTitle.setForeground(MAIN_TEXT);
        mainTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 25, 0));
        add(mainTitle, BorderLayout.NORTH);

        add(createContentPanel(), BorderLayout.CENTER);
    }

    private JPanel createContentPanel() {
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(MAIN_BG);

        // Panel nord avec actions
        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.setBackground(MAIN_BG);

        JPanel actionPanel = createActionPanel();
        northPanel.add(actionPanel, BorderLayout.CENTER);

        contentPanel.add(northPanel, BorderLayout.NORTH);

        // Tableau en CENTER pour prendre tout l'espace restant
        JPanel tablePanel = createFournisseursTablePanel();
        contentPanel.add(tablePanel, BorderLayout.CENTER);

        return contentPanel;
    }

    private JPanel createActionPanel() {
        JPanel actionPanel = new JPanel(new GridBagLayout());
        actionPanel.setBackground(MAIN_BG);
        actionPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));

        // HAUTEUR FIXE IMPORTANTE
        actionPanel.setPreferredSize(new Dimension(Integer.MAX_VALUE, 70));
        actionPanel.setMinimumSize(new Dimension(100, 70));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 10, 0, 10);
        gbc.gridy = 0;

        JButton ajouterBtn = createStyledButton("➕ Ajouter Fournisseur", PRIMARY_BTN);
        JButton modifierBtn = createStyledButton("✏️ Modifier", ACCENT);
        JButton supprimerBtn = createStyledButton("🗑️ Supprimer", DANGER_COLOR);
        JButton actualiserBtn = createStyledButton("🔄 Actualiser", SECONDARY_BTN);

        ajouterBtn.addActionListener(e -> showAjouterFournisseurDialog());
        modifierBtn.addActionListener(e -> showModifierFournisseurDialog());
        supprimerBtn.addActionListener(e -> showSupprimerFournisseurDialog());
        actualiserBtn.addActionListener(e -> actualiserTableFournisseurs());


        gbc.gridx = 0;
        gbc.weightx = 1.0;
        actionPanel.add(Box.createHorizontalGlue(), gbc);

        // Bouton 1
        gbc.gridx = 1;
        gbc.weightx = 0.0;
        actionPanel.add(ajouterBtn, gbc);

        // Bouton 2
        gbc.gridx = 2;
        actionPanel.add(modifierBtn, gbc);

        // Bouton 3
        gbc.gridx = 3;
        actionPanel.add(supprimerBtn, gbc);

        // Bouton 4
        gbc.gridx = 4;
        actionPanel.add(actualiserBtn, gbc);

        // Espace à droite
        gbc.gridx = 5;
        gbc.weightx = 1.0;
        actionPanel.add(Box.createHorizontalGlue(), gbc);

        return actionPanel;
    }

    private JPanel createFournisseursTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARDS);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        // HAUTEUR MINIMALE pour le tableau
        panel.setMinimumSize(new Dimension(800, 400));

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setBackground(CARDS);
        tableHeader.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JLabel tableTitle = new JLabel(" Liste des Fournisseurs");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        tableTitle.setForeground(MAIN_TEXT);

        JLabel countLabel = new JLabel();
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        countLabel.setForeground(new Color(107, 114, 128));

        tableHeader.add(tableTitle, BorderLayout.WEST);
        tableHeader.add(countLabel, BorderLayout.EAST);

        // Colonnes complètes pour afficher toutes les informations
        String[] columnNames = {
                "ID", "Nom", "Prénom", "Email", "Téléphone", "Adresse", "Spécialité"
        };

        fournisseursTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        fournisseursTable = new JTable(fournisseursTableModel) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);

                if (isRowSelected(row)) {
                    c.setBackground(new Color(160, 120, 80, 30));
                } else {
                    c.setBackground(row % 2 == 0 ? CARDS : HOVER_COLOR);
                }

                c.setForeground(MAIN_TEXT);
                return c;
            }
        };

        // Cacher la colonne ID
        fournisseursTable.getColumnModel().getColumn(0).setMinWidth(0);
        fournisseursTable.getColumnModel().getColumn(0).setMaxWidth(0);
        fournisseursTable.getColumnModel().getColumn(0).setWidth(0);

        fournisseursTable.setFillsViewportHeight(true);
        fournisseursTable.setRowHeight(40);
        fournisseursTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        fournisseursTable.setIntercellSpacing(new Dimension(0, 0));
        fournisseursTable.setShowGrid(false);
        fournisseursTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        fournisseursTable.setSelectionBackground(new Color(160, 120, 80, 50));
        fournisseursTable.setSelectionForeground(MAIN_TEXT);

        // Centrer le contenu
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < fournisseursTable.getColumnCount(); i++) {
            fournisseursTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Largeur des colonnes
        fournisseursTable.getColumnModel().getColumn(1).setPreferredWidth(120); // Nom
        fournisseursTable.getColumnModel().getColumn(2).setPreferredWidth(120); // Prénom
        fournisseursTable.getColumnModel().getColumn(3).setPreferredWidth(180); // Email
        fournisseursTable.getColumnModel().getColumn(4).setPreferredWidth(100); // Téléphone
        fournisseursTable.getColumnModel().getColumn(5).setPreferredWidth(200); // Adresse
        fournisseursTable.getColumnModel().getColumn(6).setPreferredWidth(100); // Spécialité

        JTableHeader header = fournisseursTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(new Color(245, 235, 225));
        header.setForeground(MAIN_TEXT);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, BORDER_COLOR));
        header.setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(fournisseursTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        scrollPane.getViewport().setBackground(CARDS);

        // Ajouter cette ligne pour limiter l'agrandissement
        scrollPane.setPreferredSize(new Dimension(900, 450));

        panel.add(tableHeader, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        updateCountLabel(countLabel);
        panel.putClientProperty("countLabel", countLabel);

        return panel;
    }

    private void actualiserTableFournisseurs() {
        fournisseursTableModel.setRowCount(0);

        try {
            List<Fournisseur> fournisseurs = fournisseurService.getAllFournisseurs();

            for (Fournisseur fournisseur : fournisseurs) {
                Object[] row = {
                        fournisseur.getIdFournisseur(),
                        fournisseur.getNom(),
                        fournisseur.getPrenom(),
                        fournisseur.getEmail(),
                        fournisseur.getTelephone(),
                        fournisseur.getAdresse(),
                        fournisseur.getSpecialite().name()
                };
                fournisseursTableModel.addRow(row);
            }

            // Mettre à jour le label de comptage
            updateCountLabel();

        } catch (Exception e) {
            System.err.println("Erreur lors du chargement des fournisseurs: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void updateCountLabel() {
        JLabel countLabel = findCountLabel(this);
        if (countLabel != null) {
            updateCountLabel(countLabel);
        }
    }

    private void updateCountLabel(JLabel countLabel) {
        if (countLabel == null) return;

        int total = fournisseursTableModel.getRowCount();
        countLabel.setText(String.format(" %d fournisseur(s)", total));
        countLabel.setForeground(new Color(107, 114, 128));
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    }

    private JLabel findCountLabel(Container container) {
        for (Component comp : container.getComponents()) {
            if (comp instanceof JLabel) {
                JLabel label = (JLabel) comp;
                if (label.getText().contains("fournisseur") || label.getText().isEmpty()) {
                    return label;
                }
            }
            if (comp instanceof Container) {
                JLabel found = findCountLabel((Container) comp);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    // ==================== MÉTHODES ORIGINALES (SANS CHANGEMENT) ====================

    private void showAjouterFournisseurDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Ajouter un Fournisseur", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(600, 500);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(MAIN_BG);

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        formPanel.setBackground(MAIN_BG);

        JTextField nomField = new JTextField();
        JTextField prenomField = new JTextField();
        JTextField adresseField = new JTextField();
        JTextField telephoneField = new JTextField();
        JTextField emailField = new JTextField();

        JComboBox<Fournisseur.Specialite> specialiteCombo = new JComboBox<>(Fournisseur.Specialite.values());
        specialiteCombo.setSelectedItem(Fournisseur.Specialite.AVENTURE);

        formPanel.add(new JLabel("Nom*:"));
        formPanel.add(nomField);
        formPanel.add(new JLabel("Prénom:"));
        formPanel.add(prenomField);
        formPanel.add(new JLabel("Adresse:"));
        formPanel.add(adresseField);
        formPanel.add(new JLabel("Téléphone*:"));
        formPanel.add(telephoneField);
        formPanel.add(new JLabel("Email*:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Spécialité*:"));
        formPanel.add(specialiteCombo);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton validerBtn = createStyledButton("Valider", PRIMARY_BTN);
        JButton annulerBtn = createStyledButton("Annuler", new Color(120, 120, 120));

        validerBtn.addActionListener(e -> {
            try {
                if (nomField.getText().trim().isEmpty() ||
                        telephoneField.getText().trim().isEmpty() ||
                        emailField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Veuillez remplir les champs obligatoires (*)");
                    return;
                }

                Fournisseur nouveauFournisseur = new Fournisseur();
                nouveauFournisseur.setNom(nomField.getText().trim());
                nouveauFournisseur.setPrenom(prenomField.getText().trim());
                nouveauFournisseur.setAdresse(adresseField.getText().trim());
                nouveauFournisseur.setTelephone(telephoneField.getText().trim());
                nouveauFournisseur.setEmail(emailField.getText().trim());
                nouveauFournisseur.setSpecialite((Fournisseur.Specialite) specialiteCombo.getSelectedItem());

                if (fournisseurService.ajouterFournisseur(nouveauFournisseur)) {
                    JOptionPane.showMessageDialog(dialog, "Fournisseur ajouté avec succès!");
                    dialog.dispose();
                    actualiserTableFournisseurs();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Erreur lors de l'ajout du fournisseur");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Erreur: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        annulerBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(validerBtn);
        buttonPanel.add(annulerBtn);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showModifierFournisseurDialog() {
        int selectedRow = fournisseursTable.getSelectedRow();
        if (selectedRow >= 0) {
            int idFournisseur = (int) fournisseursTableModel.getValueAt(selectedRow, 0);
            Fournisseur fournisseur = fournisseurService.getFournisseurById(idFournisseur);
            if (fournisseur != null) {
                modifierFournisseurDialog(fournisseur);
            } else {
                JOptionPane.showMessageDialog(this, "Fournisseur non trouvé");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un fournisseur à modifier");
        }
    }

    private void modifierFournisseurDialog(Fournisseur fournisseur) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Modifier le Fournisseur", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(600, 500);
        dialog.setLocationRelativeTo(this);

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        formPanel.setBackground(MAIN_BG);

        JTextField nomField = new JTextField(fournisseur.getNom());
        JTextField prenomField = new JTextField(fournisseur.getPrenom());
        JTextField adresseField = new JTextField(fournisseur.getAdresse());
        JTextField telephoneField = new JTextField(fournisseur.getTelephone());
        JTextField emailField = new JTextField(fournisseur.getEmail());

        JComboBox<Fournisseur.Specialite> specialiteCombo = new JComboBox<>(Fournisseur.Specialite.values());
        specialiteCombo.setSelectedItem(fournisseur.getSpecialite());

        formPanel.add(new JLabel("Nom*:"));
        formPanel.add(nomField);
        formPanel.add(new JLabel("Prénom:"));
        formPanel.add(prenomField);
        formPanel.add(new JLabel("Adresse:"));
        formPanel.add(adresseField);
        formPanel.add(new JLabel("Téléphone*:"));
        formPanel.add(telephoneField);
        formPanel.add(new JLabel("Email*:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Spécialité*:"));
        formPanel.add(specialiteCombo);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton validerBtn = createStyledButton("Valider", PRIMARY_BTN);
        JButton annulerBtn = createStyledButton("Annuler", new Color(120, 120, 120));

        validerBtn.addActionListener(e -> {
            try {
                if (nomField.getText().trim().isEmpty() ||
                        telephoneField.getText().trim().isEmpty() ||
                        emailField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Veuillez remplir les champs obligatoires (*)");
                    return;
                }

                fournisseur.setNom(nomField.getText().trim());
                fournisseur.setPrenom(prenomField.getText().trim());
                fournisseur.setAdresse(adresseField.getText().trim());
                fournisseur.setTelephone(telephoneField.getText().trim());
                fournisseur.setEmail(emailField.getText().trim());
                fournisseur.setSpecialite((Fournisseur.Specialite) specialiteCombo.getSelectedItem());

                if (fournisseurService.modifierFournisseur(fournisseur)) {
                    JOptionPane.showMessageDialog(dialog, "Fournisseur modifié avec succès!");
                    dialog.dispose();
                    actualiserTableFournisseurs();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Erreur lors de la modification du fournisseur");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Erreur: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        annulerBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(validerBtn);
        buttonPanel.add(annulerBtn);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showSupprimerFournisseurDialog() {
        int selectedRow = fournisseursTable.getSelectedRow();
        if (selectedRow >= 0) {
            int idFournisseur = (int) fournisseursTableModel.getValueAt(selectedRow, 0);
            String nom = (String) fournisseursTableModel.getValueAt(selectedRow, 1);
            String prenom = (String) fournisseursTableModel.getValueAt(selectedRow, 2);

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Êtes-vous sûr de vouloir supprimer le fournisseur : " + nom + " " + prenom + "?",
                    "Confirmation de suppression",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                if (fournisseurService.supprimerFournisseur(idFournisseur)) {
                    JOptionPane.showMessageDialog(this, "Fournisseur supprimé avec succès");
                    actualiserTableFournisseurs();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Erreur lors de la suppression. Le fournisseur a peut-être des commandes associées.");
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un fournisseur à supprimer");
        }
    }

    private JButton createStyledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);


                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);


                g2.setColor(getForeground());
                FontMetrics fm = g2.getFontMetrics();
                Rectangle2D r = fm.getStringBounds(getText(), g2);
                int x = (getWidth() - (int) r.getWidth()) / 2;
                int y = (getHeight() - (int) r.getHeight()) / 2 + fm.getAscent();
                g2.drawString(getText(), x, y);

                g2.dispose();
            }

            @Override
            public void setContentAreaFilled(boolean b) {
                super.setContentAreaFilled(false);
            }

            @Override
            public Dimension getPreferredSize() {
                Dimension size = super.getPreferredSize();
                return new Dimension(Math.max(size.width, 160), Math.max(size.height, 45));
            }

            @Override
            public Dimension getMinimumSize() {
                return getPreferredSize();
            }
        };

        button.setFont(getEmojiFont().deriveFont(Font.BOLD, 12));
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(backgroundColor.darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(backgroundColor);
            }
        });

        return button;
    }

    private Font getEmojiFont() {
        return new Font("Segoe UI Emoji", Font.PLAIN, 12);
    }
}