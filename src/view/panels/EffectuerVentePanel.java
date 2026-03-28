package view.panels;

import DAO.FournisseurDAO;
import service.AuthentificationService;
import DAO.LivreDAO;
import DAO.VenteDAO;
import DAO.LigneVenteDAO;
import model.Livre;
import model.Vente;
import model.LigneVente;
import model.Utilisateur;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class EffectuerVentePanel extends JPanel {
    private AuthentificationService authService;
    private LivreDAO livreDAO;
    private VenteDAO venteDAO;
    private LigneVenteDAO ligneVenteDAO;
    private FournisseurDAO fournisseurDAO;

    private DefaultTableModel livresModel;
    private DefaultTableModel panierModel;
    private JTable livresTable;
    private JTable panierTable;

    // Palette de couleurs identique au dashboard
    private final Color MAIN_BG = new Color(250, 245, 240);
    private final Color PRIMARY_BTN = new Color(160, 120, 80);
    private final Color SECONDARY_BTN = new Color(210, 180, 140);
    private final Color MAIN_TEXT = new Color(60, 45, 30);
    private final Color CARDS = new Color(255, 250, 245);
    private final Color SUCCESS_COLOR = new Color(76, 153, 0);
    private final Color NAVBAR = new Color(139, 69, 19);

    public EffectuerVentePanel(AuthentificationService authService) {
        this.authService = authService;

        try {
            // CORRECTION : Initialiser dans le bon ordre
            this.fournisseurDAO = new FournisseurDAO();
            this.livreDAO = new LivreDAO(fournisseurDAO);


            LigneVenteDAO ligneVenteDAO = new LigneVenteDAO(null, livreDAO);


            this.venteDAO = new VenteDAO(ligneVenteDAO, livreDAO);


            ligneVenteDAO.setVenteDAO(venteDAO);



            List<Livre> testLivres = livreDAO.getAll();

        } catch (Exception e) {
            System.err.println("❌ ERREUR initialisation: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Erreur d'initialisation des données.\nVeuillez redémarrer l'application.",
                    "Erreur Critique",
                    JOptionPane.ERROR_MESSAGE);
        }

        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(MAIN_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("🛒 Effectuer une Vente");
        titleLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 24));
        titleLabel.setForeground(NAVBAR);
        add(titleLabel, BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                createLivresPanel(),
                createPanierPanel());
        splitPane.setDividerLocation(700);
        splitPane.setResizeWeight(0.6);
        add(splitPane, BorderLayout.CENTER);

        add(createButtonPanel(), BorderLayout.SOUTH);


        SwingUtilities.invokeLater(() -> {
            chargerLivres();
            mettreAJourResume();
        });
    }

    private JPanel createLivresPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(MAIN_BG);
        panel.setBorder(BorderFactory.createTitledBorder("📚 Livres Disponibles"));

        // Barre de recherche
        JPanel searchPanel = new JPanel(new BorderLayout());
        searchPanel.setBackground(MAIN_BG);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JTextField searchField = new JTextField();
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Rechercher un livre"),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        JButton searchButton = createModernButton("🔍 Rechercher", SECONDARY_BTN);
        searchButton.setPreferredSize(new Dimension(120, 35));

        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        // Table des livres
        String[] columns = {"Sélection", "Titre", "Auteur", "Prix (DA)", "Stock", "Quantité"};
        livresModel = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int column) {
                return column == 0 ? Boolean.class : String.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0 || column == 5;
            }
        };

        livresTable = new JTable(livresModel);
        livresTable.setRowHeight(35);
        livresTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        livresTable.getColumnModel().getColumn(1).setPreferredWidth(300); // Titre plus large
        livresTable.getColumnModel().getColumn(2).setPreferredWidth(150); // Auteur
        livresTable.getColumnModel().getColumn(3).setPreferredWidth(80);  // Prix
        livresTable.getColumnModel().getColumn(4).setPreferredWidth(80);  // Stock
        livresTable.getColumnModel().getColumn(5).setPreferredWidth(80);  // Quantité


        DefaultCellEditor quantiteEditor = new DefaultCellEditor(new JTextField()) {
            @Override
            public boolean stopCellEditing() {
                try {
                    String text = ((JTextField) getComponent()).getText().trim();
                    if (!text.isEmpty()) {
                        int quantite = Integer.parseInt(text);
                        if (quantite <= 0) {
                            JOptionPane.showMessageDialog(livresTable,
                                    "La quantité doit être supérieure à 0",
                                    "Erreur",
                                    JOptionPane.ERROR_MESSAGE);
                            return false;
                        }
                    }
                    return super.stopCellEditing();
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(livresTable,
                            "Veuillez saisir un nombre valide",
                            "Erreur",
                            JOptionPane.ERROR_MESSAGE);
                    return false;
                }
            }
        };

        livresTable.getColumnModel().getColumn(5).setCellEditor(quantiteEditor);


        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 1; i < livresTable.getColumnCount(); i++) {
            livresTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }


        DefaultTableCellRenderer booleanRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (c instanceof JLabel) {
                    ((JLabel) c).setHorizontalAlignment(JLabel.CENTER);
                }
                return c;
            }
        };
        livresTable.getColumnModel().getColumn(0).setCellRenderer(booleanRenderer);

        JScrollPane scrollPane = new JScrollPane(livresTable);
        scrollPane.setPreferredSize(new Dimension(700, 400));

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Listener pour la recherche
        searchButton.addActionListener(e -> {
            String searchText = searchField.getText().trim();
            if (searchText.isEmpty()) {
                chargerLivres();
            } else {
                rechercherLivres(searchText);
            }
        });


        searchField.addActionListener(e -> searchButton.doClick());

        return panel;
    }

    private void chargerLivres() {
        livresModel.setRowCount(0); // Vider la table

        if (livreDAO == null) {
            showError("LivreDAO n'est pas initialisé !");
            System.err.println("❌ ERREUR: LivreDAO est null dans chargerLivres()");
            return;
        }

        try {
            List<Livre> livres = livreDAO.getAll();


            int livresAvecStock = 0;
            for (Livre livre : livres) {

                // Afficher seulement les livres avec stock > 0
                if (livre.getQuantite() > 0) {
                    livresModel.addRow(new Object[]{
                            false,
                            livre.getTitre(),
                            livre.getAuteur(),
                            String.format("%.2f", livre.getPrixVente()),
                            livre.getQuantite() + " unités",
                            "1"
                    });
                    livresAvecStock++;
                }
            }


            if (livresAvecStock == 0) {
                showInfo("Aucun livre disponible en stock pour la vente");
            }

        } catch (Exception e) {
            showError("Erreur lors du chargement des livres: " + e.getMessage());
            e.printStackTrace();

            // DEBUG supplémentaire
            System.err.println("❌ Exception détaillée:");
            e.printStackTrace();
        }
    }

    private void rechercherLivres(String searchText) {
        livresModel.setRowCount(0);

        if (livreDAO == null) {
            showError("LivreDAO n'est pas initialisé !");
            return;
        }

        try {
            List<Livre> livres = livreDAO.getAll();
            int trouve = 0;

            for (Livre livre : livres) {
                boolean correspond = livre.getQuantite() > 0 &&
                        (livre.getTitre().toLowerCase().contains(searchText.toLowerCase()) ||
                                livre.getAuteur().toLowerCase().contains(searchText.toLowerCase()) ||
                                (livre.getISBN() != null && livre.getISBN().toLowerCase().contains(searchText.toLowerCase())));

                if (correspond) {
                    livresModel.addRow(new Object[]{
                            false,
                            livre.getTitre(),
                            livre.getAuteur(),
                            String.format("%.2f", livre.getPrixVente()),
                            livre.getQuantite() + " unités",
                            "1"
                    });
                    trouve++;
                }
            }

            if (trouve == 0) {
                showInfo("Aucun livre trouvé pour: \"" + searchText + "\"");
            } else {
                System.out.println("✅ " + trouve + " livre(s) trouvé(s) pour la recherche: " + searchText);
            }

        } catch (Exception e) {
            showError("Erreur lors de la recherche: " + e.getMessage());
        }
    }





    private JPanel createPanierPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(MAIN_BG);
        panel.setBorder(BorderFactory.createTitledBorder("🛒 Panier de Vente"));

        // Table du panier
        String[] columns = {"Livre", "Quantité", "Prix Unitaire (DA)", "Sous-total (DA)", "Action"};
        panierModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4; // Seulement la colonne Action
            }
        };

        panierTable = new JTable(panierModel);
        panierTable.setRowHeight(35);

        // Centrer le contenu
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < panierTable.getColumnCount() - 1; i++) {
            panierTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Renderer pour le bouton supprimer
        panierTable.getColumnModel().getColumn(4).setCellRenderer(new ButtonRenderer());
        panierTable.getColumnModel().getColumn(4).setCellEditor(new ButtonEditor(new JCheckBox()));

        JScrollPane scrollPane = new JScrollPane(panierTable);

        // Résumé du panier
        JPanel resumePanel = createResumePanel();

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(resumePanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createResumePanel() {
        JPanel resumePanel = new JPanel(new GridLayout(3, 2, 10, 5));
        resumePanel.setBackground(CARDS);
        resumePanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel nbArticlesLabel = new JLabel("Nombre d'articles:");
        JLabel nbArticlesValue = new JLabel("0");
        nbArticlesValue.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        nbArticlesValue.setForeground(PRIMARY_BTN);

        JLabel nbLivresLabel = new JLabel("Nombre de livres:");
        JLabel nbLivresValue = new JLabel("0");
        nbLivresValue.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        nbLivresValue.setForeground(PRIMARY_BTN);

        JLabel totalLabel = new JLabel("Total:");
        JLabel totalValue = new JLabel("0.00 DA");
        totalValue.setFont(new Font("Segoe UI Emoji", Font.BOLD, 16));
        totalValue.setForeground(NAVBAR);

        // Stocker les références pour mise à jour
        nbArticlesValue.setName("nbArticles");
        nbLivresValue.setName("nbLivres");
        totalValue.setName("total");

        resumePanel.add(nbArticlesLabel);
        resumePanel.add(nbArticlesValue);
        resumePanel.add(nbLivresLabel);
        resumePanel.add(nbLivresValue);
        resumePanel.add(totalLabel);
        resumePanel.add(totalValue);

        return resumePanel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.setBackground(MAIN_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        JButton ajouterPanierBtn = createModernButton("➕ Ajouter au Panier", PRIMARY_BTN);
        JButton finaliserVenteBtn = createModernButton("✅ Finaliser la Vente", SUCCESS_COLOR);
        JButton viderPanierBtn = createModernButton("🗑️ Vider le Panier", new Color(229, 57, 53));
        JButton actualiserBtn = createModernButton("🔄 Actualiser", SECONDARY_BTN);

        ajouterPanierBtn.addActionListener(e -> ajouterAuPanier());
        finaliserVenteBtn.addActionListener(e -> finaliserVente());
        viderPanierBtn.addActionListener(e -> viderPanier());
        actualiserBtn.addActionListener(e -> {
            chargerLivres();
            mettreAJourResume();
        });

        panel.add(ajouterPanierBtn);
        panel.add(finaliserVenteBtn);
        panel.add(viderPanierBtn);
        panel.add(actualiserBtn);

        return panel;
    }



    private void ajouterAuPanier() {
        boolean auMoinsUnAjoute = false;

        for (int i = 0; i < livresModel.getRowCount(); i++) {
            Boolean estSelectionne = (Boolean) livresModel.getValueAt(i, 0);
            if (estSelectionne != null && estSelectionne) {
                String titre = (String) livresModel.getValueAt(i, 1);
                Object quantiteObj = livresModel.getValueAt(i, 5);
                Object prixObj = livresModel.getValueAt(i, 3); // Peut contenir " DA"
                String stockStr = (String) livresModel.getValueAt(i, 4);

                // DEBUG: Afficher les valeurs pour comprendre le problème

                try {
                    // CORRECTION : Gérer correctement la quantité
                    int quantite;
                    if (quantiteObj == null) {
                        showError("Quantité non spécifiée pour: " + titre);
                        continue;
                    } else if (quantiteObj instanceof String) {
                        String quantiteStr = (String) quantiteObj;
                        quantiteStr = quantiteStr.trim();
                        if (quantiteStr.isEmpty()) {
                            showError("Quantité vide pour: " + titre);
                            continue;
                        }
                        try {
                            quantite = Integer.parseInt(quantiteStr);
                        } catch (NumberFormatException e) {
                            showError("Format de quantité invalide pour: " + titre + " - '" + quantiteStr + "' n'est pas un nombre valide");
                            continue;
                        }
                    } else if (quantiteObj instanceof Integer) {
                        quantite = (Integer) quantiteObj;
                    } else {
                        showError("Type de quantité non supporté pour: " + titre);
                        continue;
                    }

                    // CORRECTION CRITIQUE : Gérer correctement le prix (qui peut contenir " DA")
                    double prix;
                    if (prixObj == null) {
                        showError("Prix non spécifié pour: " + titre);
                        continue;
                    } else if (prixObj instanceof String) {
                        String prixStr = (String) prixObj;
                        // Nettoyer la chaîne du prix - supprimer " DA" et espaces
                        prixStr = prixStr.replace(" DA", "").replace("DA", "").trim();

                        // Remplacer la virgule par un point si nécessaire
                        prixStr = prixStr.replace(",", ".");

                        try {
                            prix = Double.parseDouble(prixStr);
                        } catch (NumberFormatException e) {
                            showError("Format de prix invalide pour: " + titre + " - '" + prixStr + "' n'est pas un nombre valide");
                            continue;
                        }
                    } else if (prixObj instanceof Double) {
                        prix = (Double) prixObj;
                    } else {
                        showError("Type de prix non supporté pour: " + titre);
                        continue;
                    }

                    // Parser le stock disponible
                    int stockDisponible;
                    try {
                        stockDisponible = Integer.parseInt(stockStr.replace(" unités", "").trim());
                    } catch (NumberFormatException e) {
                        showError("Format de stock invalide pour: " + titre + " - '" + stockStr + "'");
                        continue;
                    }

                    // Validations
                    if (quantite <= 0) {
                        showError("La quantité doit être supérieure à 0 pour: " + titre);
                        continue;
                    }

                    if (quantite > stockDisponible) {
                        showError("Stock insuffisant pour: " + titre +
                                "\nStock disponible: " + stockDisponible +
                                "\nQuantité demandée: " + quantite);
                        continue;
                    }

                    // Vérifier si le livre est déjà dans le panier
                    boolean dejaDansPanier = false;
                    for (int j = 0; j < panierModel.getRowCount(); j++) {
                        String titrePanier = (String) panierModel.getValueAt(j, 0);
                        if (titre.equals(titrePanier)) {
                            // Mettre à jour la quantité
                            String quantitePanierStr = (String) panierModel.getValueAt(j, 1);
                            int ancienneQuantite;
                            try {
                                ancienneQuantite = Integer.parseInt(quantitePanierStr.replace(" unités", "").trim());
                            } catch (NumberFormatException e) {
                                showError("Erreur lors de la lecture de la quantité existante pour: " + titre);
                                continue;
                            }

                            int nouvelleQuantite = ancienneQuantite + quantite;

                            if (nouvelleQuantite > stockDisponible) {
                                // Calcule la quantité maximale qu'on peut encore ajouter
                                int quantiteMaxAjoutable = stockDisponible - ancienneQuantite;

                                showError("Quantité totale dépasse le stock pour: " + titre +
                                        "\nStock disponible: " + stockDisponible +
                                        "\nDéjà dans panier: " + ancienneQuantite +
                                        "\nNouvelle quantité demandée: " + quantite +
                                        "\nQuantité maximale ajoutable: " + quantiteMaxAjoutable);
                                continue;
                            }

                            panierModel.setValueAt(nouvelleQuantite + " unités", j, 1);
                            double sousTotal = nouvelleQuantite * prix;
                            panierModel.setValueAt(String.format("%.2f DA", sousTotal), j, 3);
                            dejaDansPanier = true;
                            break;
                        }
                    }

                    if (!dejaDansPanier) {
                        double sousTotal = quantite * prix;
                        panierModel.addRow(new Object[]{
                                titre,
                                quantite + " unités",
                                String.format("%.2f DA", prix), // Afficher avec " DA"
                                String.format("%.2f DA", sousTotal), // Afficher avec " DA"
                                "❌ Supprimer"
                        });
                    }

                    // Décocher la case et réinitialiser la quantité
                    livresModel.setValueAt(false, i, 0);
                    livresModel.setValueAt("1", i, 5);
                    auMoinsUnAjoute = true;


                } catch (Exception ex) {
                    showError("Erreur inattendue pour: " + titre + " - " + ex.getMessage());
                    ex.printStackTrace();
                }
            }
        }

        if (auMoinsUnAjoute) {
            mettreAJourResume();
            showSuccess("Livre(s) ajouté(s) au panier avec succès !");
        } else {
            showInfo("Veuillez sélectionner au moins un livre à ajouter au panier.");
        }
    }





    private void viderPanier() {
        panierModel.setRowCount(0);
        mettreAJourResume();
    }

    private double calculerTotalPanier() {
        double total = 0.0;
        for (int i = 0; i < panierModel.getRowCount(); i++) {
            String sousTotalStr = (String) panierModel.getValueAt(i, 3);
            // CORRECTION : Nettoyer la chaîne du sous-total
            String sousTotalNettoye = sousTotalStr.replace(" DA", "").replace("DA", "").trim();
            sousTotalNettoye = sousTotalNettoye.replace(",", ".");
            total += Double.parseDouble(sousTotalNettoye);
        }
        return total;
    }

    private void mettreAJourResume() {
        int nbArticles = 0;
        int nbLivres = panierModel.getRowCount();

        for (int i = 0; i < panierModel.getRowCount(); i++) {
            String quantiteStr = (String) panierModel.getValueAt(i, 1);
            try {
                nbArticles += Integer.parseInt(quantiteStr.replace(" unités", "").trim());
            } catch (NumberFormatException e) {
                System.err.println("Erreur parsing quantité: " + quantiteStr);
            }
        }

        double total = calculerTotalPanier();


        updateResumePanel(nbArticles, nbLivres, total);
    }

    private void updateResumePanel(int nbArticles, int nbLivres, double total) {
        // Recherche récursive dans tout le panel
        updateResumeInContainer(this, nbArticles, nbLivres, total);
    }

    private void updateResumeInContainer(Container container, int nbArticles, int nbLivres, double total) {
        for (Component comp : container.getComponents()) {
            if (comp instanceof JPanel) {
                updateResumeInContainer((JPanel) comp, nbArticles, nbLivres, total);
            } else if (comp instanceof JLabel) {
                JLabel label = (JLabel) comp;
                String text = label.getText();

                // Identifier par le contenu initial
                if (text.equals("0")) {
                    // C'est soit nbArticles soit nbLivres
                    if (label.getForeground().equals(PRIMARY_BTN)) {
                        // Vérifier le contexte par la position ou le nom
                        if (label.getName() == null) {
                            label.setText(String.valueOf(nbArticles));
                        }
                    }
                } else if (text.equals("0.00 DA")) {
                    label.setText(String.format("%.2f DA", total));
                }
            }
        }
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
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Succès", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    // Classes pour le bouton supprimer dans le panier
    class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setBorderPainted(false);
            setFocusPainted(false);
        }

        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            setText(value != null ? value.toString() : "");
            setBackground(new Color(229, 57, 53));
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
            setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private String label;
        private boolean isPushed;
        private int currentRow;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            button.setBackground(new Color(229, 57, 53));
            button.setForeground(Color.WHITE);
            isPushed = true;
            currentRow = row;
            return button;
        }

        public Object getCellEditorValue() {
            if (isPushed) {
                // Supprimer la ligne du panier
                panierModel.removeRow(currentRow);
                mettreAJourResume();
            }
            isPushed = false;
            return label;
        }

        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }



















    private void finaliserVente() {
        if (panierModel.getRowCount() == 0) {
            showError("Le panier est vide !");
            return;
        }

        // Vérification AVANCÉE des stocks
        List<Object[]> verificationsStock = new ArrayList<>();
        boolean stocksOk = true;

        for (int i = 0; i < panierModel.getRowCount(); i++) {
            String titre = (String) panierModel.getValueAt(i, 0);
            String quantiteStr = (String) panierModel.getValueAt(i, 1);
            int quantitePanier = Integer.parseInt(quantiteStr.replace(" unités", "").trim());

            Livre livre = getLivreCompletParTitre(titre);
            if (livre == null) {
                showError("Livre non trouvé: " + titre);
                return;
            }

            // Vérification précise du stock
            if (livre.getQuantite() < quantitePanier) {
                showError(
                        "<html><b>Stock insuffisant !</b><br><br>" +
                                "Livre: <b>" + titre + "</b><br>" +
                                "Stock disponible: <font color='red'>" + livre.getQuantite() + "</font><br>" +
                                "Quantité demandée: " + quantitePanier + "<br>" +
                                "Il manque: " + (quantitePanier - livre.getQuantite()) + " exemplaires</html>"
                );
                stocksOk = false;
                break;
            }

            // Stocker pour vérification ultérieure
            verificationsStock.add(new Object[]{livre, quantitePanier});
        }

        if (!stocksOk) {
            return;
        }


        double total = calculerTotalPanier();
        int confirmation = JOptionPane.showConfirmDialog(this,
                "<html><b>Confirmer la vente ?</b><br><br>" +
                        "Nombre de livres différents: " + panierModel.getRowCount() + "<br>" +
                        "Nombre total d'articles: " + getNombreTotalArticles() + "<br>" +
                        "Montant total: <font color='green'><b>" + String.format("%.2f DA", total) + "</b></font><br><br>" +
                        "Cette action est irréversible.</html>",
                "Confirmation de vente",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            // Créer la vente
            Vente vente = new Vente();
            vente.setDateVente(new Date());
            vente.setTotal(total);

            Utilisateur vendeur = authService.getUtilisateurConnecte();
            if (vendeur != null) {
                vente.setVendeur(vendeur);
            }

            // Créer les lignes de vente
            List<LigneVente> lignesVente = new ArrayList<>();

            for (Object[] verification : verificationsStock) {
                Livre livre = (Livre) verification[0];
                int quantite = (Integer) verification[1];


                Optional<Livre> livreFraichementCharge = livreDAO.get(livre.getIdLivre());
                if (!livreFraichementCharge.isPresent()) {
                    showError("Livre n'existe plus: " + livre.getTitre());
                    return;
                }

                Livre livreCourant = livreFraichementCharge.get();


                if (livreCourant.getQuantite() < quantite) {
                    showError("Stock modifié entre-temps pour: " + livreCourant.getTitre() +
                            "\nStock actuel: " + livreCourant.getQuantite());
                    return;
                }

                LigneVente ligne = new LigneVente();
                ligne.setLivre(livreCourant);
                ligne.setQuantite(quantite);
                ligne.setPrixUnitaire(livreCourant.getPrixVente());
                ligne.setVente(vente);

                lignesVente.add(ligne);
            }

            vente.setLigneVentes(lignesVente);


            int idVente = venteDAO.saveVenteComplete(vente);

            if (idVente > 0) {
                showSuccess(
                        "<html><b>✅ Vente finalisée avec succès !</b><br><br>" +
                                "Numéro de vente: <b>#" + idVente + "</b><br>" +
                                "Montant total: " + String.format("%.2f DA", total) + "<br>" +
                                "Nombre d'articles: " + getNombreTotalArticles() + "<br>" +
                                "Date: " + new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()) + "</html>"
                );


                viderPanier();
                chargerLivres();

            } else {
                showError("❌ Échec de la finalisation de la vente.");
            }

        } catch (Exception e) {
            showError("Erreur lors de la finalisation: " + e.getMessage());
            e.printStackTrace();
        }
    }


    private int getNombreTotalArticles() {
        int total = 0;
        for (int i = 0; i < panierModel.getRowCount(); i++) {
            String quantiteStr = (String) panierModel.getValueAt(i, 1);
            total += Integer.parseInt(quantiteStr.replace(" unités", "").trim());
        }
        return total;
    }


    private Livre getLivreCompletParTitre(String titrePanier) {
        try {
            List<Livre> livres = livreDAO.getAll();


            String titrePanierNettoye = titrePanier.trim().toLowerCase();

            for (Livre livre : livres) {

                String titreLivreNettoye = livre.getTitre().trim().toLowerCase();


                if (titreLivreNettoye.equals(titrePanierNettoye)) {

                    Optional<Livre> livreComplet = livreDAO.get(livre.getIdLivre());
                    if (livreComplet.isPresent()) {

                        return livreComplet.get();
                    }
                }
            }


            System.err.println("❌ Livre non trouvé: '" + titrePanier + "'");
            System.err.println("Titres disponibles dans la base:");
            for (Livre livre : livres) {
                System.err.println("  - '" + livre.getTitre() + "' (ID: " + livre.getIdLivre() + ")");
            }

        } catch (Exception e) {
            System.err.println("❌ Erreur recherche livre: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
  }



