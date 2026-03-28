package view;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.Optional;
import java.awt.*;
import javax.swing.table.*;
import service.AuthentificationService;
import service.GestionFournisseurService;
import service.GestionUtilisateurService;
import view.panels.*;

import DAO.*;
import model.*;

import service.GestionCommandeService;
import javax.swing.*;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import javax.swing.table.DefaultTableModel;

public class UnifiedDashboardFrame extends JFrame {
    private DefaultTableModel commandesTableModel;
    private AuthentificationService authService;
    private ApplicationAccueil mainApp;
    private GestionUtilisateurService userService;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private GestionFournisseurService fournisseurService = new GestionFournisseurService();
    private JTable fournisseursTable;
    private DefaultTableModel fournisseursTableModel;
    private LigneCommandeDAO ligneCommandeDAO;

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

    // DAOs
    private LivreDAO livreDAO;
    private VenteDAO venteDAO;

    private FournisseurDAO fournisseurDAO;
    private CommandeFournisseurDAO commandeFournisseurDAO;
    private GestionCommandeService commandeService;


    // Variables pour déterminer le type d'utilisateur
    private boolean isGerant;
    private String userRole;

    public UnifiedDashboardFrame(AuthentificationService authService, ApplicationAccueil mainApp) {
        this.authService = authService;
        this.mainApp = mainApp;
        this.userService = new GestionUtilisateurService(authService);

        // Déterminer le type d'utilisateur
        this.userRole = authService.getUtilisateurConnecte().getRole().name();
        this.isGerant = "GERANT".equalsIgnoreCase(userRole);


        this.fournisseurDAO = new FournisseurDAO();

        initializeDAOs();

        this.ligneCommandeDAO = new LigneCommandeDAO();
        this.ligneCommandeDAO.setLivreDAO(livreDAO);

        initializeUI();


        if (venteDAO != null) {
            initialiserTableauVentes();
        } else {
            System.err.println("❌ VenteDAO n'est pas initialisé, impossible de charger les ventes");
        }
    }


    private void initialiserTableauVentes() {
        try {


            // Chargement des ventes
            if (ventesTableModel != null) {
                actualiserTableVentes();
            }

        } catch (Exception e) {
            System.err.println("❌ Erreur initialisation tableau: " + e.getMessage());
        }
    }
    private List<Vente> getAllSales() {
        try {
            List<Vente> ventes = venteDAO.getAll();


            for (Vente vente : ventes) {

                String titreLivre = "Inconnu";
                int quantiteTotale = 0;


                if (vente.getLigneVentes() != null && !vente.getLigneVentes().isEmpty()) {
                    for (LigneVente ligne : vente.getLigneVentes()) {
                        quantiteTotale += ligne.getQuantite();
                    }

                    titreLivre = vente.getLigneVentes().get(0).getLivre().getTitre();
                }


            }

            return ventes;
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la récupération des ventes: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    private void actualiserTableVentes() {
        if (ventesTableModel == null) {
            System.err.println("❌ ERREUR: ventesTableModel est null");
            return;
        }

        try {
            ventesTableModel.setRowCount(0); // Vider le tableau
            List<Vente> ventes = getAllSales();

            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");


            for (Vente vente : ventes) {
                String livrePrincipal = "Aucun livre";
                int quantiteTotale = 0;

                if (vente.getLigneVentes() != null && !vente.getLigneVentes().isEmpty()) {
                    // Calculer la quantité totale
                    for (LigneVente ligne : vente.getLigneVentes()) {
                        quantiteTotale += ligne.getQuantite();
                    }

                    // Prendre le titre du premier livre comme livre principal
                    livrePrincipal = vente.getLigneVentes().get(0).getLivre().getTitre();

                    // Si plusieurs livres, indiquer le nombre
                    if (vente.getLigneVentes().size() > 1) {
                        livrePrincipal += " (+" + (vente.getLigneVentes().size() - 1) + " autre(s))";
                    }
                }

                ventesTableModel.addRow(new Object[]{
                        vente.getIdVente(),
                        dateFormat.format(vente.getDateVente()),
                        livrePrincipal,
                        quantiteTotale + " unités",
                        String.format("%.2f DA", vente.getTotal()),
                        "👁️ Détails"
                });
            }


        } catch (Exception e) {
            System.err.println("❌ Erreur lors de l'actualisation du tableau: " + e.getMessage());
            e.printStackTrace();
            showErrorDialog("Erreur lors du chargement des ventes: " + e.getMessage());
        }
    }

    private DefaultTableModel ventesTableModel; // Ajoutez cette variable de classe
    private void initializeUI() {
        System.setProperty("awt.useSystemAAFontSettings","on");
        System.setProperty("swing.aatext", "true");
        setTitle("Tableau de Bord - " + (isGerant ? "Gérant" : "Vendeur"));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 900);
        setLocationRelativeTo(null);
        getContentPane().setBackground(MAIN_BG);

        setLayout(new BorderLayout());
        add(createHeaderPanel(), BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, createSidebarPanel(), createContentPanel());
        splitPane.setDividerLocation(280);
        splitPane.setEnabled(false);
        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(NAVBAR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 40));

        String roleText = isGerant ? "Gérant" : "Vendeur";
        JLabel welcomeLabel = new JLabel("📖 Book Store - " + roleText + " - " + authService.getUtilisateurConnecte().getNomComplet());
        welcomeLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 20));
        welcomeLabel.setForeground(Color.WHITE);
        headerPanel.add(welcomeLabel, BorderLayout.WEST);

        JLabel dateLabel = new JLabel(new SimpleDateFormat("EEEE dd MMMM yyyy - HH:mm").format(new Date()));
        dateLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        dateLabel.setForeground(new Color(255, 255, 255, 200));
        headerPanel.add(dateLabel, BorderLayout.CENTER);

        JButton logoutButton = createModernButton("🚪 Déconnexion", PRIMARY_BTN);
        logoutButton.addActionListener(e -> {
            authService.deconnecter();
            this.dispose();
            mainApp.showMainWindow();
        });
        headerPanel.add(logoutButton, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createSidebarPanel() {
        JPanel sidebarPanel = new JPanel();
        sidebarPanel.setBackground(new Color(245, 240, 235));
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBorder(BorderFactory.createEmptyBorder(30, 20, 15, 15));

        JLabel logoLabel = new JLabel("📚 BOOK STORE");
        logoLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 15));
        logoLabel.setForeground(NAVBAR);
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));
        sidebarPanel.add(logoLabel);

        // Menu différent selon le rôle
        List<String> menuItems = getMenuItemsForRole();

        for (String item : menuItems) {
            JButton menuButton = createMenuButton(item);
            sidebarPanel.add(menuButton);
            sidebarPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        }

        return sidebarPanel;
    }

    private List<String> getMenuItemsForRole() {
        List<String> menuItems = new ArrayList<>();

        if (isGerant) {
            // Menu Gérant
            menuItems.add("📊 Tableau de Bord");
            menuItems.add("📚 Gestion Livres");
            menuItems.add("🏪 Gestion Fournisseurs");
            menuItems.add("📦 Commandes Fournisseurs");
            menuItems.add("🔍 Consulter Ventes");
        } else {

            menuItems.add("📊 Tableau de Bord");
            menuItems.add("🔍 Consultation Livres");
            menuItems.add("📦 Consulter Stock");
            menuItems.add("🛒 Effectuer Vente");

        }

        return menuItems;
    }
    private JPanel createCommandesFournisseursPanel() {

        FournisseurDAO fournisseurDAO = new FournisseurDAO();
        LivreDAO livreDAO = new LivreDAO(fournisseurDAO);


        LigneCommandeDAO ligneCmdDAO = new LigneCommandeDAO();


        ligneCmdDAO.setLivreDAO(livreDAO);
        // Créer CommandeFournisseurDAO
        CommandeFournisseurDAO cmdDAO = new CommandeFournisseurDAO();
        cmdDAO.setLigneCommandeDAO(ligneCmdDAO);
        ligneCmdDAO.setCommandeFournisseurDAO(cmdDAO);

        return new CommandeFournisseurPanel(
                cmdDAO,
                ligneCmdDAO,
                livreDAO,
                fournisseurDAO,
                this
        );
    }
    private JPanel createContentPanel() {
        contentPanel = new JPanel();
        cardLayout = new CardLayout();
        contentPanel.setLayout(cardLayout);
        contentPanel.setBackground(MAIN_BG);

        if (isGerant) {
            // Panels Gérant
            contentPanel.add(createDashboardPanel(), "DASHBOARD");
            contentPanel.add(new GestionLivresPanel(true), "LIVRES"); // ← true pour gérant
            contentPanel.add(new GestionFournisseursPanel(), "FOURNISSEURS");
            contentPanel.add(createCommandesFournisseursPanel(), "COMMANDES");
            contentPanel.add(createGestionVentesPanel(), "VENTES");
        } else {
            // Panels Vendeur
            contentPanel.add(createDashboardPanel(), "DASHBOARD");
            contentPanel.add(new GestionLivresPanel(false), "LIVRES"); // ← false pour vendeur
            contentPanel.add(new ConsultationStockPanel(), "STOCK");
            contentPanel.add(new EffectuerVentePanel(authService), "VENTE");

        }

        return contentPanel;
    }
    private JPanel createVentesStatsPanel() {
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 15));
        statsPanel.setBackground(MAIN_BG);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        try {
            // Récupération des données statistiques
            double revenuTotal = venteDAO.getChiffreAffairesTotal();
            int totalVentes = venteDAO.getNombreVentesTotal();
            String livrePlusVendu = getLivrePlusVendu();

            // Calculer la quantité totale vendue
            int quantiteTotaleVendue = 0;
            List<Vente> toutesVentes = venteDAO.getAll();
            for (Vente vente : toutesVentes) {
                if (vente.getLigneVentes() != null) {
                    for (LigneVente ligne : vente.getLigneVentes()) {
                        quantiteTotaleVendue += ligne.getQuantite();
                    }
                }
            }

            String[] statsTitles = {"💰 Revenu total", "🧾 Total des ventes", "📚 Livre le plus vendu", "📦 Quantité totale vendue"};
            String[] statsValues = {
                    String.format("%.2f DA", revenuTotal),
                    String.valueOf(totalVentes),
                    livrePlusVendu.length() > 30 ? livrePlusVendu.substring(0, 30) + "..." : livrePlusVendu,
                    String.valueOf(quantiteTotaleVendue) + " unités"
            };

            for (int i = 0; i < statsTitles.length; i++) {
                statsPanel.add(createStatCard(statsTitles[i], statsValues[i]));
            }

        } catch (Exception e) {
            System.err.println("Erreur dans createVentesStatsPanel: " + e.getMessage());
            // Cartes par défaut en cas d'erreur
            String[] statsTitles = {"💰 Revenu total", "🧾 Total des ventes", "📚 Livre le plus vendu", "📦 Quantité totale vendue"};
            String[] statsValues = {"0.00 DA", "0", "Données indisponibles", "0 unités"};

            for (int i = 0; i < statsTitles.length; i++) {
                statsPanel.add(createStatCard(statsTitles[i], statsValues[i]));
            }
        }

        return statsPanel;
    }
    private JPanel createStatCard(String title, String value) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARDS);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel valueLabel = new JLabel(value, SwingConstants.CENTER);
        valueLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 28));
        valueLabel.setForeground(PRIMARY_BTN);
        card.add(valueLabel, BorderLayout.CENTER);

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        titleLabel.setForeground(MAIN_TEXT);
        card.add(titleLabel, BorderLayout.SOUTH);

        return card;
    }
    private void initializeDAOs() {
        try {

            this.fournisseurDAO = new FournisseurDAO();
            this.livreDAO = new LivreDAO(fournisseurDAO);


            this.ligneCommandeDAO = new LigneCommandeDAO();
            this.ligneCommandeDAO.setLivreDAO(livreDAO);


            this.commandeFournisseurDAO = new CommandeFournisseurDAO();
            this.commandeFournisseurDAO.setLigneCommandeDAO(ligneCommandeDAO);


            this.ligneCommandeDAO.setCommandeFournisseurDAO(commandeFournisseurDAO);


            LigneVenteDAO ligneVenteDAO = new LigneVenteDAO(null, livreDAO);


            this.venteDAO = new VenteDAO(ligneVenteDAO, livreDAO);

            ligneVenteDAO.setVenteDAO(this.venteDAO);


        } catch (Exception e) {
            System.err.println("❌ Erreur lors de l'initialisation des DAOs: " + e.getMessage());
            e.printStackTrace();
        }
    }
    private String getLivrePlusVendu() {
        try {
            Map<String, Integer> ventesParLivre = new HashMap<>();
            List<Vente> toutesVentes = venteDAO.getAll();

            // Parcourir toutes les ventes et leurs lignes
            for (Vente vente : toutesVentes) {
                if (vente.getLigneVentes() != null) {
                    for (LigneVente ligne : vente.getLigneVentes()) {
                        String titreLivre = ligne.getLivre().getTitre();
                        int quantite = ligne.getQuantite();
                        ventesParLivre.put(titreLivre, ventesParLivre.getOrDefault(titreLivre, 0) + quantite);
                    }
                }
            }

            if (ventesParLivre.isEmpty()) {
                return "Aucune vente";
            }

            // Trouver le livre avec la plus grande quantité vendue
            Map.Entry<String, Integer> livrePlusVendu = ventesParLivre.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .orElse(null);

            if (livrePlusVendu != null && livrePlusVendu.getValue() > 0) {
                return livrePlusVendu.getKey() + " (" + livrePlusVendu.getValue() + " unités)";
            } else {
                return "Aucune vente significative";
            }
        } catch (Exception e) {
            System.err.println("Erreur dans getLivrePlusVendu: " + e.getMessage());
            e.printStackTrace();
            return "Erreur de calcul";
        }
    }

    private JPanel createVentesMainPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(MAIN_BG);

        // Panel des filtres
        mainPanel.add(createFiltresPanel(), BorderLayout.NORTH);

        // Tableau des ventes
        mainPanel.add(createVentesTablePanel(), BorderLayout.CENTER);

        return mainPanel;
    }
    private JPanel createVentesTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(MAIN_BG);


        String[] columnNames = {"N° Vente", "Date", "Livre Principal", "Quantité totale", "Total Vente", "Action"};
        ventesTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5;
            }
        };

        JTable ventesTable = new JTable(ventesTableModel);
        ventesTable.setFillsViewportHeight(true);
        ventesTable.setRowHeight(40);


        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < ventesTable.getColumnCount() - 1; i++) {
            ventesTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Renderer pour la colonne Action
        ventesTable.getColumnModel().getColumn(5).setCellRenderer(new UnifiedDashboardFrame.ButtonRenderer());
        ventesTable.getColumnModel().getColumn(5).setCellEditor(new UnifiedDashboardFrame.VenteButtonEditor(new JCheckBox()));

        // Charger les données
        actualiserTableVentes();

        JScrollPane scrollPane = new JScrollPane(ventesTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Liste des Ventes"));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }
    class VenteButtonEditor extends DefaultCellEditor {
        private JButton button;
        private String label;
        private boolean isPushed;
        private JTable table;

        public VenteButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.setBorderPainted(false);
            button.setFocusPainted(false);
            button.addActionListener(e -> {
                if (isPushed) {
                    fireEditingStopped();
                }
            });
        }

        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            this.table = table;
            this.label = (value == null) ? "" : value.toString();
            button.setText(label);
            button.setBackground(SECONDARY_BTN);
            button.setForeground(Color.WHITE);
            button.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
            button.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
            isPushed = true;
            return button;
        }

        public Object getCellEditorValue() {
            if (isPushed && table != null) {
                int row = table.getSelectedRow();
                if (row >= 0 && row < table.getRowCount()) {
                    try {
                        int idVente = (int) table.getValueAt(row, 0);

                        SwingUtilities.invokeLater(() -> {
                            try {
                                showDetailsVente(idVente);
                            } catch (Exception e) {
                                showErrorDialog("Erreur lors de l'affichage des détails: " + e.getMessage());
                            }
                        });
                    } catch (Exception e) {
                        showErrorDialog("Erreur: " + e.getMessage());
                    }
                }
            }
            isPushed = false;
            return label;
        }

        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }

        protected void fireEditingStopped() {
            super.fireEditingStopped();
        }
    }
    private Vente getSaleById(int idVente) {
        Optional<Vente> venteOpt = venteDAO.get(idVente);
        return venteOpt.orElse(null);
    }
    private void showDetailsVente(int idVente) {
        try {
            Optional<Vente> venteOpt = venteDAO.get(idVente);

            if (venteOpt.isPresent()) {
                Vente vente = venteOpt.get();
                JDialog detailsDialog = new JDialog(this, "Détails de la Vente #" + idVente, true);
                detailsDialog.setLayout(new BorderLayout());
                detailsDialog.setSize(700, 600); // Taille augmentée
                detailsDialog.setLocationRelativeTo(this);

                JPanel mainPanel = new JPanel(new BorderLayout());
                mainPanel.setBackground(MAIN_BG);
                mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

                JLabel titleLabel = new JLabel("📋 Détails de la Vente #" + idVente);
                titleLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 20));
                titleLabel.setForeground(NAVBAR);
                mainPanel.add(titleLabel, BorderLayout.NORTH);

                // Panel d'informations principales
                JPanel infoPanel = new JPanel(new GridLayout(0, 2, 10, 10));
                infoPanel.setBackground(CARDS);
                infoPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

                SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy à HH:mm");

                infoPanel.add(createInfoLabel("Numéro de vente:"));
                infoPanel.add(createInfoValue(String.valueOf(vente.getIdVente())));

                infoPanel.add(createInfoLabel("Date:"));
                infoPanel.add(createInfoValue(dateFormat.format(vente.getDateVente())));

                // Afficher le vendeur si disponible
                if (vente.getVendeur() != null) {
                    infoPanel.add(createInfoLabel("Vendeur:"));
                    infoPanel.add(createInfoValue(vente.getVendeur().getNomComplet()));
                }

                // Calculer le nombre total d'articles
                int totalArticles = 0;
                if (vente.getLigneVentes() != null) {
                    totalArticles = vente.getLigneVentes().stream().mapToInt(LigneVente::getQuantite).sum();
                }
                infoPanel.add(createInfoLabel("Nombre d'articles:"));
                infoPanel.add(createInfoValue(totalArticles + " unités"));

                infoPanel.add(createInfoLabel("Montant total:"));
                infoPanel.add(createInfoValue(String.format("%.2f DA", vente.getTotal())));

                mainPanel.add(infoPanel, BorderLayout.NORTH);

                // Tableau des lignes de vente - AMÉLIORÉ
                if (vente.getLigneVentes() != null && !vente.getLigneVentes().isEmpty()) {
                    JPanel lignesPanel = new JPanel(new BorderLayout());
                    lignesPanel.setBackground(MAIN_BG);
                    lignesPanel.setBorder(BorderFactory.createTitledBorder(
                            "Détail des articles (" + vente.getLigneVentes().size() + " article(s))"
                    ));

                    // Colonnes améliorées
                    String[] columnNames = {"Livre", "Auteur", "Quantité", "Prix Unitaire", "Sous-total"};
                    DefaultTableModel lignesModel = new DefaultTableModel(columnNames, 0);
                    JTable lignesTable = new JTable(lignesModel);
                    lignesTable.setRowHeight(30);

                    // Centrer le contenu
                    DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
                    centerRenderer.setHorizontalAlignment(JLabel.CENTER);
                    for (int i = 0; i < lignesTable.getColumnCount(); i++) {
                        lignesTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
                    }

                    // Largeur des colonnes
                    lignesTable.getColumnModel().getColumn(0).setPreferredWidth(200); // Livre
                    lignesTable.getColumnModel().getColumn(1).setPreferredWidth(150); // Auteur
                    lignesTable.getColumnModel().getColumn(2).setPreferredWidth(80);  // Quantité
                    lignesTable.getColumnModel().getColumn(3).setPreferredWidth(100); // Prix
                    lignesTable.getColumnModel().getColumn(4).setPreferredWidth(120); // Sous-total

                    // Remplir le tableau avec toutes les lignes de vente
                    for (LigneVente ligne : vente.getLigneVentes()) {
                        double sousTotal = ligne.getQuantite() * ligne.getPrixUnitaire();

                        lignesModel.addRow(new Object[]{
                                ligne.getLivre().getTitre(),
                                ligne.getLivre().getAuteur(),
                                ligne.getQuantite() + " unités",
                                String.format("%.2f DA", ligne.getPrixUnitaire()),
                                String.format("%.2f DA", sousTotal)
                        });
                    }

                    // Ajouter une ligne de total
                    lignesModel.addRow(new Object[]{
                            "<html><b>TOTAL</b></html>",
                            "",
                            "<html><b>" + totalArticles + " unités</b></html>",
                            "",
                            "<html><b>" + String.format("%.2f DA", vente.getTotal()) + "</b></html>"
                    });

                    JScrollPane scrollPane = new JScrollPane(lignesTable);
                    scrollPane.setPreferredSize(new Dimension(0, 250)); // Hauteur augmentée
                    lignesPanel.add(scrollPane, BorderLayout.CENTER);
                    mainPanel.add(lignesPanel, BorderLayout.CENTER);
                } else {
                    // Message si pas de lignes de vente
                    JLabel noDataLabel = new JLabel("Aucun détail disponible pour cette vente", SwingConstants.CENTER);
                    noDataLabel.setFont(new Font("Segoe UI Emoji", Font.ITALIC, 14));
                    noDataLabel.setForeground(MAIN_TEXT);
                    mainPanel.add(noDataLabel, BorderLayout.CENTER);
                }

                // Bouton fermer
                JPanel buttonPanel = new JPanel(new FlowLayout());
                JButton fermerBtn = createModernButton("Fermer", new Color(120, 120, 120));
                fermerBtn.addActionListener(e -> detailsDialog.dispose());
                buttonPanel.add(fermerBtn);

                mainPanel.add(buttonPanel, BorderLayout.SOUTH);
                detailsDialog.add(mainPanel);
                detailsDialog.setVisible(true);
            } else {
                showErrorDialog("Vente non trouvée");
            }
        } catch (Exception e) {
            showErrorDialog("Erreur lors de l'affichage des détails: " + e.getMessage());
            e.printStackTrace();
        }
    }
    private JPanel createFiltresPanel() {
        JPanel filtresPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtresPanel.setBackground(MAIN_BG);
        filtresPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));




        // Boutons

        JButton resetBtn = createModernButton("🔄 Réinitialiser", SECONDARY_BTN);


        resetBtn.addActionListener(e -> {
            actualiserTableVentes();
        });

        filtresPanel.add(resetBtn);

        return filtresPanel;
    }

    private void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }





    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setBorderPainted(false);
            setFocusPainted(false);
        }

        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            setText(value != null ? value.toString() : "");
            setBackground(SECONDARY_BTN);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
            setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
            return this;
        }
    }















    private JPanel createGestionFournisseursPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(MAIN_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("🏪 Gestion des Fournisseurs");
        titleLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 24));
        titleLabel.setForeground(NAVBAR);
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.setBackground(MAIN_BG);
        toolbar.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JButton ajouterBtn = createModernButton("➕ Ajouter Fournisseur", PRIMARY_BTN);
        JButton modifierBtn = createModernButton("✏️ Modifier Fournisseur", SECONDARY_BTN);
        JButton supprimerBtn = createModernButton("🗑️ Supprimer Fournisseur", new Color(229, 57, 53));

        JButton actualiserBtn = createModernButton("🔄 Actualiser", new Color(156, 39, 176));

        ajouterBtn.addActionListener(e -> showAjouterFournisseurDialog());
        modifierBtn.addActionListener(e -> showModifierFournisseurDialog());
        supprimerBtn.addActionListener(e -> showSupprimerFournisseurDialog());

        actualiserBtn.addActionListener(e -> actualiserTableFournisseurs());

        toolbar.add(ajouterBtn);
        toolbar.add(modifierBtn);
        toolbar.add(supprimerBtn);

        toolbar.add(actualiserBtn);

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(createFournisseursTablePanel(), BorderLayout.CENTER);

        return panel;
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
        JDialog dialog = new JDialog(this, "Modifier le Fournisseur", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(600, 500); // Taille réduite car plus de gestion de catégories multiples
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
        JButton validerBtn = createModernButton("Valider", PRIMARY_BTN);
        JButton annulerBtn = createModernButton("Annuler", new Color(120, 120, 120));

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
    private void actualiserTableFournisseurs() {
        fournisseursTableModel.setRowCount(0);
        List<Fournisseur> fournisseurs = fournisseurService.getAllFournisseurs();

        for (Fournisseur fournisseur : fournisseurs) {

            String specialiteStr = fournisseur.getSpecialite().name();

            Object[] row = {
                    fournisseur.getIdFournisseur(),
                    fournisseur.getNom(),
                    fournisseur.getPrenom(),
                    fournisseur.getEmail(),
                    fournisseur.getTelephone(),
                    fournisseur.getAdresse(),
                    specialiteStr
            };
            fournisseursTableModel.addRow(row);
        }
    }








    private JLabel createInfoLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        label.setForeground(MAIN_TEXT);
        return label;
    }

    private JLabel createInfoValue(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        label.setForeground(MAIN_TEXT);
        return label;
    }

    private String getStatutFormatted(CommandeFournisseur.Statut statut) {
        switch (statut) {
            case EN_ATTENTE: return "⏳ En Attente";
            case EN_COURS: return "🚚 En Cours";
            case RECUE: return "✅ Réceptionnée";
            case ANNULEE: return "❌ Annulée";
            default: return statut.toString();
        }
    }

    private JPanel createGestionVentesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(MAIN_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("🔍 Consulter Ventes");
        titleLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 24));
        titleLabel.setForeground(NAVBAR);
        panel.add(titleLabel, BorderLayout.NORTH);

        // Cartes de statistiques en haut
        panel.add(createVentesStatsPanel(), BorderLayout.NORTH);

        // Panel principal avec filtres et tableau
        panel.add(createVentesMainPanel(), BorderLayout.CENTER);

        return panel;
    }
    private JPanel createFournisseursTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(MAIN_BG);


        String[] columnNames = {"ID", "Nom", "Prénom", "Email", "Téléphone", "Adresse", "Spécialité"}; // Changé "Catégories" en "Spécialité"
        fournisseursTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };



        fournisseursTable = new JTable(fournisseursTableModel);
        fournisseursTable.setFillsViewportHeight(true);
        fournisseursTable.setRowHeight(30);
        fournisseursTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(fournisseursTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Liste des Fournisseurs"));
        panel.add(scrollPane, BorderLayout.CENTER);

        actualiserTableFournisseurs();
        return panel;
    }
    private void showAjouterFournisseurDialog() {
        JDialog dialog = new JDialog(this, "Ajouter un Fournisseur", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(600, 500); // Taille réduite
        dialog.setLocationRelativeTo(this);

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
        JButton validerBtn = createModernButton("Valider", PRIMARY_BTN);
        JButton annulerBtn = createModernButton("Annuler", new Color(120, 120, 120));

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
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(MAIN_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("📊 Tableau de Bord Principal");
        titleLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 24));
        titleLabel.setForeground(NAVBAR);
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 15, 15));
        statsPanel.setBackground(MAIN_BG);

        if (isGerant) {
            // Cartes pour GÉRANT
            // 1. Livres en stock faible (quantité ≤ 5 mais > 0)
            int livresFaibleStock = 0;
            // 2. Livres épuisés (quantité = 0)
            int livresEpuises = 0;

            try {
                List<Livre> livres = livreDAO.getAll();
                for (Livre livre : livres) {
                    int quantite = livre.getQuantite();
                    if (quantite == 0) {
                        livresEpuises++;
                    } else if (quantite > 0 && quantite <= 5) {
                        livresFaibleStock++;
                    }
                }
            } catch (Exception e) {
                livresFaibleStock = 0;
                livresEpuises = 0;
            }

            // 3. Commandes en attente
            int commandesEnAttente = 0;
            try {
                List<CommandeFournisseur> commandesAttente = commandeFournisseurDAO.getByStatut("EN_ATTENTE");
                commandesEnAttente = commandesAttente != null ? commandesAttente.size() : 0;
            } catch (Exception e) {
                commandesEnAttente = 0;
            }

            // 4. Commandes en cours
            int commandesEnCours = 0;
            try {
                List<CommandeFournisseur> commandesCours = commandeFournisseurDAO.getByStatut("EN_COURS");
                commandesEnCours = commandesCours != null ? commandesCours.size() : 0;
            } catch (Exception e) {
                commandesEnCours = 0;
            }

            // 5. Total des ventes
            int totalVentes = 0;
            try {
                totalVentes = venteDAO.getNombreVentesTotal();
            } catch (Exception e) {
                totalVentes = 0;
            }

            // 6. Chiffre d'affaires
            double chiffreAffaires = 0.0;
            try {
                chiffreAffaires = venteDAO.getChiffreAffairesTotal();
            } catch (Exception e) {
                chiffreAffaires = 0.0;
            }

            statsPanel.add(createStatCard("⚠️ Livres stock faible", String.valueOf(livresFaibleStock)));
            statsPanel.add(createStatCard("❌ Livres épuisés", String.valueOf(livresEpuises)));
            statsPanel.add(createStatCard("⏳ Commandes en attente", String.valueOf(commandesEnAttente)));
            statsPanel.add(createStatCard("🚚 Commandes en cours", String.valueOf(commandesEnCours)));
            statsPanel.add(createStatCard("🧾 Nombre de ventes", String.valueOf(totalVentes)));
            statsPanel.add(createStatCard("💰 Chiffre d'affaires", String.format("%.2f DA", chiffreAffaires)));

        } else {
            // Cartes pour VENDEUR

            // 1. Nombre total de ventes pour TOUS les vendeurs
            int totalVentes = 0;
            try {
                totalVentes = venteDAO.getNombreVentesTotal();
            } catch (Exception e) {
                totalVentes = 0;
            }

            // 2. Livres disponibles (quantité > 0)
            int livresDisponibles = 0;
            try {
                List<Livre> livres = livreDAO.getAll();
                livresDisponibles = (int) livres.stream()
                        .filter(l -> l.getQuantite() > 0)
                        .count();
            } catch (Exception e) {
                livresDisponibles = 0;
            }


            int livresFaibleStock = 0;
            try {
                List<Livre> livres = livreDAO.getAll();
                livresFaibleStock = (int) livres.stream()
                        .filter(l -> l.getQuantite() <= 5 && l.getQuantite() > 0)
                        .count();
            } catch (Exception e) {
                livresFaibleStock = 0;
            }


            String livrePlusVendu = "Aucune vente";
            try {
                livrePlusVendu = getLivrePlusVendu();
                // Tronquer si trop long
                if (livrePlusVendu.length() > 20) {
                    livrePlusVendu = livrePlusVendu.substring(0, 20) + "...";
                }
            } catch (Exception e) {
                livrePlusVendu = "Données indisponibles";
            }

            statsPanel.add(createStatCard("🧾 Total ventes", String.valueOf(totalVentes)));
            statsPanel.add(createStatCard("📚 Livres disponibles", String.valueOf(livresDisponibles)));
            statsPanel.add(createStatCard("⚠️ Livres stock faible", String.valueOf(livresFaibleStock)));


            statsPanel.add(createStatCard("📈 Livre plus vendu", livrePlusVendu));
        }

        panel.add(statsPanel, BorderLayout.CENTER);
        return panel;
    }

    // Ajoutez cette méthode utilitaire pour vérifier si deux dates sont le même jour
    private boolean isSameDay(Date date1, Date date2) {
        if (date1 == null || date2 == null) {
            return false;
        }
        Calendar cal1 = Calendar.getInstance();
        Calendar cal2 = Calendar.getInstance();
        cal1.setTime(date1);
        cal2.setTime(date2);
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.MONTH) == cal2.get(Calendar.MONTH) &&
                cal1.get(Calendar.DAY_OF_MONTH) == cal2.get(Calendar.DAY_OF_MONTH);
    }






    private int getLivresDisponibles() {
        try {
            List<Livre> livres = livreDAO.getAll();
            return (int) livres.stream()
                    .filter(l -> l.getQuantite() > 0)
                    .count();
        } catch (Exception e) {
            return 0;
        }
    }





    private int calculerLivresFaibleStock() {
        try {
            List<Livre> livres = livreDAO.getAll();
            return (int) livres.stream()
                    .filter(l -> l.getQuantite() <= 5 && l.getQuantite() > 0)
                    .count();
        } catch (Exception e) {
            return 0;
        }
    }








    private void handleMenuSelection(String menuText) {
        if (isGerant) {
            handleGerantMenuSelection(menuText);
        } else {
            handleVendeurMenuSelection(menuText);
        }
    }

    private void handleGerantMenuSelection(String menuText) {
        switch (menuText) {
            case "📊 Tableau de Bord":
                cardLayout.show(contentPanel, "DASHBOARD");
                break;
            case "📚 Gestion Livres":
                cardLayout.show(contentPanel, "LIVRES");
                break;
            case "🏪 Gestion Fournisseurs":
                cardLayout.show(contentPanel, "FOURNISSEURS");
                break;
            case "📦 Commandes Fournisseurs":
                cardLayout.show(contentPanel, "COMMANDES");
                break;
            case "🔍 Consulter Ventes":
                cardLayout.show(contentPanel, "VENTES");
                SwingUtilities.invokeLater(() -> {
                    actualiserTableVentes();
                });
                break;
        }
    }

    private void handleVendeurMenuSelection(String menuText) {
        switch (menuText) {
            case "📊 Tableau de Bord":
                cardLayout.show(contentPanel, "DASHBOARD");
                break;
            case "🔍 Consultation Livres": // Même nom que dans le menu
                cardLayout.show(contentPanel, "LIVRES");
                break;
            case "📦 Consulter Stock":
                cardLayout.show(contentPanel, "STOCK");
                break;
            case "🛒 Effectuer Vente":
                cardLayout.show(contentPanel, "VENTE");
                break;

        }
    }



    private JButton createMenuButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (getModel().isRollover() || getModel().isSelected()) {
                    g2d.setColor(SECONDARY_BTN);
                } else {
                    g2d.setColor(CARDS);
                }
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

                g2d.setColor(new Color(210, 180, 140, 100));
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 15, 15);

                super.paintComponent(g);
            }
        };

        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        button.setForeground(MAIN_TEXT);
        button.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setMaximumSize(new Dimension(250, 55));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> handleMenuSelection(text));

        return button;
    }

    private JButton createModernButton(String text, Color color) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (getModel().isPressed()) {
                    g2d.setColor(color.darker());
                } else if (getModel().isRollover()) {
                    g2d.setColor(color.brighter());
                } else {
                    g2d.setColor(color);
                }
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                super.paintComponent(g);
            }
        };

        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        button.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }
}