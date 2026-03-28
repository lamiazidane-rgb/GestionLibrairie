package view;

import java.awt.*;
import java.awt.event.*;
import javax.swing.table.*;
import service.AuthentificationService;
import service.GestionUtilisateurService;
import DAO.*;
import model.*;
import javax.swing.*;
import java.util.*;
import java.util.List;
import javax.swing.table.DefaultTableModel;

public class AdminDashboardFrame extends JFrame {
    private AuthentificationService authService;
    private ApplicationAccueil mainApp;
    private GestionUtilisateurService userService;
    private JPanel contentPanel;
    private JTable utilisateursTable;
    private DefaultTableModel utilisateursTableModel;

    // Palette de couleurs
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

    // DAOs
    private UtilisateurDAO utilisateurDAO;

    public AdminDashboardFrame(AuthentificationService authService, ApplicationAccueil mainApp) {
        this.authService = authService;
        this.mainApp = mainApp;
        this.userService = new GestionUtilisateurService(authService);
        this.utilisateurDAO = new UtilisateurDAO();

        initializeUI();
    }

    private void initializeUI() {
        System.setProperty("awt.useSystemAAFontSettings","on");
        System.setProperty("swing.aatext", "true");
        setTitle("Administration - Book Store");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 900);
        setLocationRelativeTo(null);
        getContentPane().setBackground(MAIN_BG);

        setLayout(new BorderLayout());
        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(NAVBAR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));
        headerPanel.setPreferredSize(new Dimension(getWidth(), 70));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftPanel.setBackground(NAVBAR);
        leftPanel.setOpaque(false);

        JLabel logoLabel = new JLabel("👑");
        logoLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        logoLabel.setForeground(Color.WHITE);

        JLabel titleLabel = new JLabel("Book Store Admin");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);

        leftPanel.add(logoLabel);
        leftPanel.add(Box.createRigidArea(new Dimension(10, 0)));
        leftPanel.add(titleLabel);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setBackground(NAVBAR);
        rightPanel.setOpaque(false);

        JLabel userLabel = new JLabel(authService.getUtilisateurConnecte().getNomComplet());
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userLabel.setForeground(new Color(255, 255, 255, 220));

        JButton logoutButton = createStyledButton("Déconnexion", PRIMARY_BTN);
        logoutButton.setForeground(Color.WHITE);

        logoutButton.addActionListener(e -> {
            authService.deconnecter();
            this.dispose();
            mainApp.showMainWindow();
        });

        rightPanel.add(userLabel);
        rightPanel.add(Box.createRigidArea(new Dimension(15, 0)));
        rightPanel.add(logoutButton);

        headerPanel.add(leftPanel, BorderLayout.WEST);
        headerPanel.add(rightPanel, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createMainPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(MAIN_BG);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel mainTitle = new JLabel("Gestion des Utilisateurs");
        mainTitle.setFont(new Font("Segoe UI", Font.BOLD, 32));
        mainTitle.setForeground(MAIN_TEXT);
        mainTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 25, 0));

        mainPanel.add(mainTitle, BorderLayout.NORTH);
        mainPanel.add(createContentPanel(), BorderLayout.CENTER);

        return mainPanel;
    }

    private JPanel createContentPanel() {
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(MAIN_BG);

        JPanel actionPanel = createActionPanel();
        contentPanel.add(actionPanel, BorderLayout.NORTH);

        JPanel tablePanel = createUtilisateursTablePanel();
        contentPanel.add(tablePanel, BorderLayout.CENTER);

        return contentPanel;
    }

    private JPanel createActionPanel() {
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        actionPanel.setBackground(MAIN_BG);
        actionPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 25, 0));

        JButton ajouterGerantBtn = createStyledButton("➕ Ajouter Gérant", PRIMARY_BTN);
        JButton ajouterVendeurBtn = createStyledButton("👨‍💼 Ajouter Vendeur", SECONDARY_BTN);
        JButton modifierBtn = createStyledButton("✏️ Modifier", ACCENT);
        JButton desactiverBtn = createStyledButton("🚫 Désactiver", DANGER_COLOR);
        JButton activerBtn = createStyledButton("✅ Activer", SUCCESS_COLOR);
        JButton reinitMdpBtn = createStyledButton("🔑 Réinitialiser MDP", WARNING_COLOR);
        JButton actualiserBtn = createStyledButton("🔄 Actualiser", new Color(101, 67, 33));

        ajouterGerantBtn.addActionListener(e -> showAjouterUtilisateurDialog(Role.GERANT));
        ajouterVendeurBtn.addActionListener(e -> showAjouterUtilisateurDialog(Role.VENDEUR));
        modifierBtn.addActionListener(e -> showModifierUtilisateurDialog());
        desactiverBtn.addActionListener(e -> toggleUtilisateurActivation(false));
        activerBtn.addActionListener(e -> toggleUtilisateurActivation(true));
        reinitMdpBtn.addActionListener(e -> showReinitialiserMdpDialog());
        actualiserBtn.addActionListener(e -> actualiserTableUtilisateurs());

        actionPanel.add(ajouterGerantBtn);
        actionPanel.add(ajouterVendeurBtn);
        actionPanel.add(modifierBtn);
        actionPanel.add(activerBtn);
        actionPanel.add(desactiverBtn);
        actionPanel.add(reinitMdpBtn);
        actionPanel.add(actualiserBtn);

        return actionPanel;
    }

    private JPanel createUtilisateursTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARDS);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setBackground(CARDS);
        tableHeader.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JLabel tableTitle = new JLabel("Liste des Utilisateurs");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        tableTitle.setForeground(MAIN_TEXT);

        JLabel countLabel = new JLabel();
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        countLabel.setForeground(new Color(107, 114, 128));

        tableHeader.add(tableTitle, BorderLayout.WEST);
        tableHeader.add(countLabel, BorderLayout.EAST);

        String[] columnNames = {"ID", "Nom", "Prénom", "Email", "Nom d'utilisateur", "Rôle", "Statut"};
        utilisateursTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                return column == 0 ? Integer.class : String.class;
            }
        };

        utilisateursTable = new JTable(utilisateursTableModel) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);

                String statut = getValueAt(row, 6).toString();
                boolean isActif = statut.equals("Actif");

                if (isRowSelected(row)) {
                    c.setBackground(new Color(160, 120, 80, 30));
                } else {
                    if (!isActif) {
                        c.setBackground(new Color(248, 249, 250));
                    } else {
                        c.setBackground(row % 2 == 0 ? CARDS : HOVER_COLOR);
                    }
                }

                if (column == 6) {
                    if (isActif) {
                        c.setForeground(SUCCESS_COLOR);
                    } else {
                        c.setForeground(DANGER_COLOR);
                    }
                    ((JLabel) c).setFont(new Font("Segoe UI", Font.BOLD, 12));
                } else {
                    if (!isActif) {
                        c.setForeground(new Color(156, 163, 175));
                    } else {
                        c.setForeground(MAIN_TEXT);
                    }
                }

                return c;
            }
        };

        utilisateursTable.setFillsViewportHeight(true);
        utilisateursTable.setRowHeight(48);
        utilisateursTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        utilisateursTable.setIntercellSpacing(new Dimension(0, 0));
        utilisateursTable.setShowGrid(false);
        utilisateursTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        utilisateursTable.setSelectionBackground(new Color(160, 120, 80, 50));
        utilisateursTable.setSelectionForeground(MAIN_TEXT);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < utilisateursTable.getColumnCount(); i++) {
            utilisateursTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        JTableHeader header = utilisateursTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(245, 235, 225));
        header.setForeground(MAIN_TEXT);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, BORDER_COLOR));
        header.setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(utilisateursTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        scrollPane.getViewport().setBackground(CARDS);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        panel.add(tableHeader, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        actualiserTableUtilisateurs();
        updateCountLabel(countLabel);

        return panel;
    }

    private void actualiserTableUtilisateurs() {
        utilisateursTableModel.setRowCount(0);
        List<Utilisateur> utilisateurs = utilisateurDAO.getAll();

        System.out.println("=== DEBUG: Nombre d'utilisateurs récupérés: " + utilisateurs.size() + " ===");

        for (Utilisateur utilisateur : utilisateurs) {
            System.out.println("DEBUG - Utilisateur: " + utilisateur.getNom() + " " + utilisateur.getPrenom() +
                    " - Actif: " + utilisateur.isActif() + " - ID: " + utilisateur.getIdUtilisateur());

            Object[] row = {
                    utilisateur.getIdUtilisateur(),
                    utilisateur.getNom(),
                    utilisateur.getPrenom(),
                    utilisateur.getEmail(),
                    utilisateur.getNomUtilisateur(),
                    utilisateur.getRole().toString(),
                    utilisateur.isActif() ? "Actif" : "Inactif"
            };
            utilisateursTableModel.addRow(row);
        }
    }

    private void updateCountLabel(JLabel countLabel) {
        int total = utilisateursTableModel.getRowCount();
        int actifs = 0;
        for (int i = 0; i < total; i++) {
            if (utilisateursTableModel.getValueAt(i, 6).equals("Actif")) {
                actifs++;
            }
        }
        countLabel.setText(String.format("%d utilisateurs (%d actifs, %d inactifs)", total, actifs, total - actifs));
    }

    private JButton createStyledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (getModel().isPressed()) {
                    g2.setColor(backgroundColor.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(backgroundColor.brighter());
                } else {
                    g2.setColor(backgroundColor);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

                super.paintComponent(g);
            }
        };

        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(backgroundColor.darker(), 1),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);

        return button;
    }

    private void showAjouterUtilisateurDialog(Role role) {
        JDialog dialog = new JDialog(this, "Ajouter un " + role.toString(), true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(500, 550);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(MAIN_BG);
        dialog.setResizable(false);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(CARDS);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                BorderFactory.createEmptyBorder(25, 30, 25, 30)
        ));

        JLabel titleLabel = new JLabel("Ajouter un " + role.toString());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(MAIN_TEXT);

        JLabel subtitleLabel = new JLabel("Remplissez les informations du nouvel utilisateur");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(107, 114, 128));

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(CARDS);
        titlePanel.add(titleLabel, BorderLayout.NORTH);
        titlePanel.add(subtitleLabel, BorderLayout.CENTER);

        headerPanel.add(titlePanel, BorderLayout.WEST);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(CARDS);
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(12, 12, 12, 12);

        JTextField nomField = createFormField();
        JTextField prenomField = createFormField();
        JTextField emailField = createFormField();
        JTextField nomUtilisateurField = createFormField();
        JPasswordField motDePasseField = createPasswordField();

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        formPanel.add(createFormLabel("Nom *"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        formPanel.add(nomField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(createFormLabel("Prénom *"), gbc);
        gbc.gridx = 1;
        formPanel.add(prenomField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(createFormLabel("Email *"), gbc);
        gbc.gridx = 1;
        formPanel.add(emailField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(createFormLabel("Nom d'utilisateur *"), gbc);
        gbc.gridx = 1;
        formPanel.add(nomUtilisateurField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(createFormLabel("Mot de passe *"), gbc);
        gbc.gridx = 1;
        formPanel.add(motDePasseField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        buttonPanel.setBackground(CARDS);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(25, 0, 0, 0));

        JButton annulerBtn = createStyledButton("Annuler", new Color(108, 117, 125));
        JButton validerBtn = createStyledButton("Créer l'utilisateur", PRIMARY_BTN);

        validerBtn.addActionListener(e -> {
            try {
                String nom = nomField.getText().trim();
                String prenom = prenomField.getText().trim();
                String email = emailField.getText().trim();
                String nomUtilisateur = nomUtilisateurField.getText().trim();
                String motDePasse = new String(motDePasseField.getPassword());

                if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty() ||
                        nomUtilisateur.isEmpty() || motDePasse.isEmpty()) {
                    showMessageDialog(dialog, "Champs manquants",
                            "Veuillez remplir tous les champs obligatoires (*)",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                boolean success = false;
                if (role == Role.GERANT) {
                    success = userService.ajouterGerant(nom, prenom, email, nomUtilisateur, motDePasse);
                } else {
                    success = userService.ajouterVendeur(nom, prenom, email, nomUtilisateur, motDePasse);
                }

                if (success) {
                    showMessageDialog(dialog, "Succès",
                            (role == Role.GERANT ? "Gérant" : "Vendeur") + " créé avec succès!",
                            JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    actualiserTableUtilisateurs();
                } else {
                    showMessageDialog(dialog, "Erreur",
                            "Erreur lors de la création de l'utilisateur",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                showMessageDialog(dialog, "Erreur",
                        "Erreur: " + ex.getMessage(),
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        annulerBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(annulerBtn);
        buttonPanel.add(validerBtn);

        dialog.add(headerPanel, BorderLayout.NORTH);
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);

        nomField.requestFocus();
    }

    private void toggleUtilisateurActivation(boolean activer) {
        int selectedRow = utilisateursTable.getSelectedRow();
        if (selectedRow >= 0) {
            int idUtilisateur = (int) utilisateursTableModel.getValueAt(selectedRow, 0);
            String nom = (String) utilisateursTableModel.getValueAt(selectedRow, 1);
            String prenom = (String) utilisateursTableModel.getValueAt(selectedRow, 2);
            String currentStatus = (String) utilisateursTableModel.getValueAt(selectedRow, 6);

            if ((activer && currentStatus.equals("Actif")) || (!activer && currentStatus.equals("Inactif"))) {
                showMessageDialog(this, "Information",
                        "L'utilisateur est déjà " + (activer ? "actif" : "inactif"),
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Êtes-vous sûr de vouloir " + (activer ? "activer" : "désactiver") +
                            " l'utilisateur : " + nom + " " + prenom + "?",
                    "Confirmation de " + (activer ? "activation" : "désactivation"),
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                boolean success = activer ?
                        userService.activerUtilisateur(idUtilisateur) :
                        userService.desactiverUtilisateur(idUtilisateur);

                if (success) {
                    showMessageDialog(this, "Succès",
                            "Utilisateur " + (activer ? "activé" : "désactivé") + " avec succès",
                            JOptionPane.INFORMATION_MESSAGE);
                    actualiserTableUtilisateurs();
                } else {
                    showMessageDialog(this, "Erreur",
                            "Erreur lors de " + (activer ? "l'activation" : "la désactivation") + " de l'utilisateur",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            showMessageDialog(this, "Aucune sélection",
                    "Veuillez sélectionner un utilisateur à " + (activer ? "activer" : "désactiver"),
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void showModifierUtilisateurDialog() {
        int selectedRow = utilisateursTable.getSelectedRow();
        if (selectedRow >= 0) {
            int idUtilisateur = (int) utilisateursTableModel.getValueAt(selectedRow, 0);
            String nom = (String) utilisateursTableModel.getValueAt(selectedRow, 1);
            String prenom = (String) utilisateursTableModel.getValueAt(selectedRow, 2);
            String email = (String) utilisateursTableModel.getValueAt(selectedRow, 3);
            String nomUtilisateur = (String) utilisateursTableModel.getValueAt(selectedRow, 4);
            String roleStr = (String) utilisateursTableModel.getValueAt(selectedRow, 5);

            JDialog dialog = new JDialog(this, "Modifier l'utilisateur", true);
            dialog.setLayout(new BorderLayout());
            dialog.setSize(500, 550);
            dialog.setLocationRelativeTo(this);
            dialog.getContentPane().setBackground(MAIN_BG);
            dialog.setResizable(false);

            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(CARDS);
            headerPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                    BorderFactory.createEmptyBorder(25, 30, 25, 30)
            ));

            JLabel titleLabel = new JLabel("Modifier l'utilisateur");
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
            titleLabel.setForeground(MAIN_TEXT);

            JLabel subtitleLabel = new JLabel(nom + " " + prenom);
            subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            subtitleLabel.setForeground(new Color(107, 114, 128));

            JPanel titlePanel = new JPanel(new BorderLayout());
            titlePanel.setBackground(CARDS);
            titlePanel.add(titleLabel, BorderLayout.NORTH);
            titlePanel.add(subtitleLabel, BorderLayout.CENTER);

            headerPanel.add(titlePanel, BorderLayout.WEST);

            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setBackground(CARDS);
            formPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(12, 12, 12, 12);

            JTextField nomField = createFormField();
            nomField.setText(nom);
            JTextField prenomField = createFormField();
            prenomField.setText(prenom);
            JTextField emailField = createFormField();
            emailField.setText(email);
            JTextField nomUtilisateurField = createFormField();
            nomUtilisateurField.setText(nomUtilisateur);
            JComboBox<String> roleComboBox = new JComboBox<>(new String[]{"GERANT", "VENDEUR"});
            roleComboBox.setSelectedItem(roleStr);
            styleComboBox(roleComboBox);

            gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
            formPanel.add(createFormLabel("Nom *"), gbc);
            gbc.gridx = 1; gbc.weightx = 0.7;
            formPanel.add(nomField, gbc);

            gbc.gridx = 0; gbc.gridy = 1;
            formPanel.add(createFormLabel("Prénom *"), gbc);
            gbc.gridx = 1;
            formPanel.add(prenomField, gbc);

            gbc.gridx = 0; gbc.gridy = 2;
            formPanel.add(createFormLabel("Email *"), gbc);
            gbc.gridx = 1;
            formPanel.add(emailField, gbc);

            gbc.gridx = 0; gbc.gridy = 3;
            formPanel.add(createFormLabel("Nom d'utilisateur *"), gbc);
            gbc.gridx = 1;
            formPanel.add(nomUtilisateurField, gbc);

            gbc.gridx = 0; gbc.gridy = 4;
            formPanel.add(createFormLabel("Rôle *"), gbc);
            gbc.gridx = 1;
            formPanel.add(roleComboBox, gbc);

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
            buttonPanel.setBackground(CARDS);
            buttonPanel.setBorder(BorderFactory.createEmptyBorder(25, 0, 0, 0));

            JButton annulerBtn = createStyledButton("Annuler", new Color(108, 117, 125));
            JButton validerBtn = createStyledButton("Enregistrer les modifications", PRIMARY_BTN);

            validerBtn.addActionListener(e -> {
                try {
                    String nouveauNom = nomField.getText().trim();
                    String nouveauPrenom = prenomField.getText().trim();
                    String nouveauEmail = emailField.getText().trim();
                    String nouveauNomUtilisateur = nomUtilisateurField.getText().trim();
                    Role nouveauRole = Role.valueOf((String) roleComboBox.getSelectedItem());

                    if (nouveauNom.isEmpty() || nouveauPrenom.isEmpty() || nouveauEmail.isEmpty() ||
                            nouveauNomUtilisateur.isEmpty()) {
                        showMessageDialog(dialog, "Champs manquants",
                                "Veuillez remplir tous les champs obligatoires (*)",
                                JOptionPane.WARNING_MESSAGE);
                        return;
                    }

                    boolean success = userService.modifierUtilisateur(
                            idUtilisateur, nouveauNom, nouveauPrenom, nouveauEmail,
                            nouveauNomUtilisateur, nouveauRole
                    );

                    if (success) {
                        showMessageDialog(dialog, "Succès",
                                "Utilisateur modifié avec succès!",
                                JOptionPane.INFORMATION_MESSAGE);
                        dialog.dispose();
                        actualiserTableUtilisateurs();
                    } else {
                        showMessageDialog(dialog, "Erreur",
                                "Erreur lors de la modification",
                                JOptionPane.ERROR_MESSAGE);
                    }

                } catch (Exception ex) {
                    showMessageDialog(dialog, "Erreur",
                            "Erreur: " + ex.getMessage(),
                            JOptionPane.ERROR_MESSAGE);
                }
            });

            annulerBtn.addActionListener(e -> dialog.dispose());

            buttonPanel.add(annulerBtn);
            buttonPanel.add(validerBtn);

            dialog.add(headerPanel, BorderLayout.NORTH);
            dialog.add(formPanel, BorderLayout.CENTER);
            dialog.add(buttonPanel, BorderLayout.SOUTH);
            dialog.setVisible(true);

        } else {
            showMessageDialog(this, "Aucune sélection",
                    "Veuillez sélectionner un utilisateur à modifier",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void showReinitialiserMdpDialog() {
        int selectedRow = utilisateursTable.getSelectedRow();
        if (selectedRow >= 0) {
            int idUtilisateur = (int) utilisateursTableModel.getValueAt(selectedRow, 0);
            String nom = (String) utilisateursTableModel.getValueAt(selectedRow, 1);
            String prenom = (String) utilisateursTableModel.getValueAt(selectedRow, 2);

            JDialog dialog = new JDialog(this, "Réinitialiser le mot de passe", true);
            dialog.setLayout(new BorderLayout());
            dialog.setSize(450, 300);
            dialog.setLocationRelativeTo(this);
            dialog.getContentPane().setBackground(MAIN_BG);

            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(CARDS);
            headerPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                    BorderFactory.createEmptyBorder(20, 25, 20, 25)
            ));

            JLabel titleLabel = new JLabel("Réinitialiser le mot de passe");
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
            titleLabel.setForeground(MAIN_TEXT);

            JLabel userLabel = new JLabel("Pour: " + nom + " " + prenom);
            userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            userLabel.setForeground(new Color(107, 114, 128));

            JPanel titlePanel = new JPanel(new BorderLayout());
            titlePanel.setBackground(CARDS);
            titlePanel.add(titleLabel, BorderLayout.NORTH);
            titlePanel.add(userLabel, BorderLayout.CENTER);

            headerPanel.add(titlePanel, BorderLayout.WEST);

            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setBackground(CARDS);
            formPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(8, 8, 8, 8);

            JPasswordField nouveauMdpField = createPasswordField();
            JPasswordField confirmerMdpField = createPasswordField();

            gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.4;
            formPanel.add(createFormLabel("Nouveau mot de passe *"), gbc);
            gbc.gridx = 1; gbc.weightx = 0.6;
            formPanel.add(nouveauMdpField, gbc);

            gbc.gridx = 0; gbc.gridy = 1;
            formPanel.add(createFormLabel("Confirmer le mot de passe *"), gbc);
            gbc.gridx = 1;
            formPanel.add(confirmerMdpField, gbc);

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
            buttonPanel.setBackground(CARDS);
            buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

            JButton annulerBtn = createStyledButton("Annuler", new Color(108, 117, 125));
            JButton validerBtn = createStyledButton("Réinitialiser", PRIMARY_BTN);

            validerBtn.addActionListener(e -> {
                String nouveauMdp = new String(nouveauMdpField.getPassword());
                String confirmerMdp = new String(confirmerMdpField.getPassword());

                if (nouveauMdp.isEmpty() || confirmerMdp.isEmpty()) {
                    showMessageDialog(dialog, "Champs manquants",
                            "Veuillez remplir tous les champs",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (!nouveauMdp.equals(confirmerMdp)) {
                    showMessageDialog(dialog, "Erreur",
                            "Les mots de passe ne correspondent pas",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (userService.reinitialiserMotDePasse(idUtilisateur, nouveauMdp.trim())) {
                    showMessageDialog(dialog, "Succès",
                            "Mot de passe réinitialisé avec succès",
                            JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                } else {
                    showMessageDialog(dialog, "Erreur",
                            "Erreur lors de la réinitialisation du mot de passe",
                            JOptionPane.ERROR_MESSAGE);
                }
            });

            annulerBtn.addActionListener(e -> dialog.dispose());

            buttonPanel.add(annulerBtn);
            buttonPanel.add(validerBtn);

            dialog.add(headerPanel, BorderLayout.NORTH);
            dialog.add(formPanel, BorderLayout.CENTER);
            dialog.add(buttonPanel, BorderLayout.SOUTH);
            dialog.setVisible(true);

        } else {
            showMessageDialog(this, "Aucune sélection",
                    "Veuillez sélectionner un utilisateur",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private JTextField createFormField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        field.setPreferredSize(new Dimension(250, 45));
        field.setBackground(Color.WHITE);
        return field;
    }

    private JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        field.setPreferredSize(new Dimension(250, 45));
        field.setBackground(Color.WHITE);
        return field;
    }

    private JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(MAIN_TEXT);
        return label;
    }

    private void styleComboBox(JComboBox<String> comboBox) {
        comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        comboBox.setBackground(Color.WHITE);
        comboBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        comboBox.setPreferredSize(new Dimension(250, 45));
    }

    private void showMessageDialog(Component parent, String title, String message, int messageType) {
        JOptionPane.showMessageDialog(parent, message, title, messageType);
    }
}