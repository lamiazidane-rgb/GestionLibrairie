package view.panels;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Rectangle2D;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.*;
import DAO.*;
import model.*;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import service.GestionLivreService;

public class GestionLivresPanel extends JPanel {
    private JTable livresTable;
    private DefaultTableModel livresTableModel;
    private GestionLivreService livreService;
    private LivreDAO livreDAO;
    private FournisseurDAO fournisseurDAO;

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
    private boolean isGerant;
   private boolean countLabel;
    public GestionLivresPanel(boolean isGerant) {
        this.isGerant = isGerant;
        this.fournisseurDAO = new FournisseurDAO();

        this.livreDAO = new LivreDAO(fournisseurDAO);
        this.livreService = new GestionLivreService();

        initializeUI();
        SwingUtilities.invokeLater(() -> {
            actualiserTableLivres();
        });
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(MAIN_BG);
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        String titre = isGerant ? "📚 Gestion des Livres" : "🔍 Consultation des Livres";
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

        // Panel nord avec recherche + actions
        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.setBackground(MAIN_BG);

        JPanel searchPanel = createSearchPanel();
        JPanel actionPanel = createActionPanel();

        northPanel.add(searchPanel, BorderLayout.NORTH);
        northPanel.add(actionPanel, BorderLayout.CENTER);

        contentPanel.add(northPanel, BorderLayout.NORTH);

        // Tableau en CENTER pour prendre tout l'espace restant
        JPanel tablePanel = createLivresTablePanel();
        contentPanel.add(tablePanel, BorderLayout.CENTER);

        return contentPanel;
    }

    private JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setBackground(MAIN_BG);
        searchPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                BorderFactory.createEmptyBorder(10, 0, 20, 0)
        ));

        JLabel searchLabel = new JLabel("  Recherche par titre:");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        searchLabel.setForeground(MAIN_TEXT);

        JTextField searchField = new JTextField(25);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        searchField.setToolTipText("Rechercher par titre uniquement");

        JButton searchButton = createStyledButton("Rechercher", PRIMARY_BTN);
        JButton resetButton = createStyledButton("Réinitialiser", SECONDARY_BTN);

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(resetButton);

        // Action pour le bouton Rechercher
        searchButton.addActionListener(e -> {
            String searchTerm = searchField.getText().trim();
            effectuerRecherche(searchTerm);
        });

        // CORRECTION : Action pour le bouton Réinitialiser
        resetButton.addActionListener(e -> {
            searchField.setText(""); // Vider le champ de recherche
            actualiserTableLivres(); // Recharger toutes les données
        });

        // Action pour la touche Entrée dans le champ de recherche
        searchField.addActionListener(e -> {
            String searchTerm = searchField.getText().trim();
            effectuerRecherche(searchTerm);
        });

        return searchPanel;
    }

    private void effectuerRecherche(String terme) {
        if (terme.isEmpty()) {
            // Si le terme est vide, afficher tous les livres
            actualiserTableLivres();
            return;
        }

        try {
            List<Livre> resultats = livreDAO.getByTitre(terme);
            afficherResultatsRecherche(resultats, terme);
        } catch (Exception ex) {
            showErrorDialog(this, "Erreur lors de la recherche: " + ex.getMessage());
            ex.printStackTrace();
        }
    }


    private void afficherResultatsRecherche(List<Livre> resultats, String terme) {
        livresTableModel.setRowCount(0);
        DecimalFormat df = new DecimalFormat("#,##0.00");

        if (resultats.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Aucun livre trouvé pour \"" + terme + "\"",
                    "Aucun résultat",
                    JOptionPane.INFORMATION_MESSAGE);
            // Même si aucun résultat, on met à jour le label

            return;
        }

        for (Livre livre : resultats) {
            Object[] row = {
                    livre.getIdLivre(),
                    livre.getTitre(),
                    df.format(livre.getPrixVente()) + " DA",
                    getEtatStockText(livre.getEtatStock()),
                    livre.getAuteur(),
                    livre.getISBN(),
                    getCategoriesText(livre.getCategories()),
                    livre.getFournisseur() != null ? livre.getFournisseur().getNomComplet() : "Aucun",
                    livre.getLangue().getNomAffichage()
            };
            livresTableModel.addRow(row);
        }

        // Mettre à jour le label de comptage

    }








    private String getEtatStockText(Livre.EtatStock etatStock) {
        switch (etatStock) {
            case EN_STOCK: return "En stock";
            case EN_COMMANDE: return "En commande";
            case EPUISE: return "Épuisé";
            default: return "Inconnu";
        }
    }

    private String getCategoriesText(Set<Livre.Categorie> categories) {
        if (categories == null || categories.isEmpty()) {
            return "Aucune";
        }
        StringBuilder sb = new StringBuilder();
        for (Livre.Categorie categorie : categories) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(categorie.getNomAffichage()); // CORRECTION : getNomAffichage
        }
        return sb.toString();
    }


    private void updateCountLabelWithSearch(int nombreResultats, String terme, String typeRecherche) {
        JLabel countLabel = findCountLabel(this);
        if (countLabel != null) {
            if (nombreResultats == 0) {
                countLabel.setText("Aucun résultat pour \"" + terme + "\"");
            } else {
                countLabel.setText(String.format("%d résultat(s) pour \"%s\" dans %s",
                        nombreResultats, terme, typeRecherche.toLowerCase()));
            }
            countLabel.setForeground(ACCENT);
            countLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        }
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

        if (isGerant) {
            JButton ajouterBtn = createStyledButton("➕ Ajouter Livre", PRIMARY_BTN);
            JButton modifierBtn = createStyledButton("✏️ Modifier", ACCENT);
            JButton supprimerBtn = createStyledButton("🗑️ Supprimer", DANGER_COLOR);


            ajouterBtn.addActionListener(e -> showAjouterLivreDialog());
            modifierBtn.addActionListener(e -> showModifierLivreDialog());
            supprimerBtn.addActionListener(e -> showSupprimerLivreDialog());


            // Espace à gauche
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



            // Espace à droite
            gbc.gridx = 5;
            gbc.weightx = 1.0;
            actionPanel.add(Box.createHorizontalGlue(), gbc);
        }

        return actionPanel;
    }

    private JPanel createLivresTablePanel() {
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

        JLabel tableTitle = new JLabel(" Liste des Livres");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        tableTitle.setForeground(MAIN_TEXT);

        JLabel countLabel = new JLabel();
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        countLabel.setForeground(new Color(107, 114, 128));

        tableHeader.add(tableTitle, BorderLayout.WEST);
        tableHeader.add(countLabel, BorderLayout.EAST);


        String[] columnNames = {
                "ID", "Titre", "Prix Vente", "État Stock", "Auteur",
                "ISBN", "Catégories", "Fournisseur", "Langue"
        };

        livresTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        livresTable = new JTable(livresTableModel) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);

                if (isRowSelected(row)) {
                    c.setBackground(new Color(160, 120, 80, 30));
                } else {
                    c.setBackground(row % 2 == 0 ? CARDS : HOVER_COLOR);
                }

                // Coloration pour l'état du stock
                if (column == 3) {
                    String etatStock = getValueAt(row, column).toString();
                    if (etatStock.equals("Épuisé")) {
                        c.setForeground(DANGER_COLOR);
                    } else if (etatStock.equals("En commande")) {
                        c.setForeground(WARNING_COLOR);
                    } else {
                        c.setForeground(SUCCESS_COLOR);
                    }
                    ((JLabel) c).setFont(new Font("Segoe UI", Font.BOLD, 12));
                } else {
                    c.setForeground(MAIN_TEXT);
                }

                return c;
            }
        };

        // Cacher la colonne ID
        livresTable.getColumnModel().getColumn(0).setMinWidth(0);
        livresTable.getColumnModel().getColumn(0).setMaxWidth(0);
        livresTable.getColumnModel().getColumn(0).setWidth(0);

        livresTable.setFillsViewportHeight(true);
        livresTable.setRowHeight(40);
        livresTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        livresTable.setIntercellSpacing(new Dimension(0, 0));
        livresTable.setShowGrid(false);
        livresTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        livresTable.setSelectionBackground(new Color(160, 120, 80, 50));
        livresTable.setSelectionForeground(MAIN_TEXT);

        // Centrer le contenu
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < livresTable.getColumnCount(); i++) {
            livresTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Largeur des colonnes
        livresTable.getColumnModel().getColumn(1).setPreferredWidth(250); // Titre
        livresTable.getColumnModel().getColumn(2).setPreferredWidth(100); // Prix
        livresTable.getColumnModel().getColumn(3).setPreferredWidth(100); // État stock
        livresTable.getColumnModel().getColumn(4).setPreferredWidth(150); // Auteur
        livresTable.getColumnModel().getColumn(5).setPreferredWidth(120); // ISBN
        livresTable.getColumnModel().getColumn(6).setPreferredWidth(150); // Catégories
        livresTable.getColumnModel().getColumn(7).setPreferredWidth(150); // Fournisseur
        livresTable.getColumnModel().getColumn(8).setPreferredWidth(100); // Langue

        JTableHeader header = livresTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(new Color(245, 235, 225));
        header.setForeground(MAIN_TEXT);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, BORDER_COLOR));
        header.setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(livresTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        scrollPane.getViewport().setBackground(CARDS);

        // Ajouter cette ligne pour limiter l'agrandissement
        scrollPane.setPreferredSize(new Dimension(900, 450));
        livresTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int selectedRow = livresTable.getSelectedRow();
                    if (selectedRow >= 0) {
                        int idLivre = (int) livresTableModel.getValueAt(selectedRow, 0);
                        Optional<Livre> livreOpt = livreDAO.get(idLivre);
                        if (livreOpt.isPresent()) {
                            showDetailsLivreDialog(livreOpt.get());
                        }
                    }
                }
            }
        });

        panel.add(tableHeader, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);


        updateCountLabel(countLabel);
        panel.putClientProperty("countLabel", countLabel);

        return panel;
    }

    private void actualiserTableLivres() {
        livresTableModel.setRowCount(0);

        try {
            List<Livre> livres = livreService.getAllLivres();
            DecimalFormat df = new DecimalFormat("#,##0.00");

            for (Livre livre : livres) {
                Object[] row = {
                        livre.getIdLivre(),
                        livre.getTitre(),
                        df.format(livre.getPrixVente()) + " DA",
                        getEtatStockText(livre.getEtatStock()),
                        livre.getAuteur(),
                        livre.getISBN(),
                        getCategoriesText(livre.getCategories()),
                        livre.getFournisseur() != null ? livre.getFournisseur().getNomComplet() : "Aucun",
                        livre.getLangue().getNomAffichage()
                };
                livresTableModel.addRow(row);
            }

            // Mettre à jour le label de comptage
            updateCountLabel();

        } catch (Exception e) {
            System.err.println("Erreur lors du chargement des livres: " + e.getMessage());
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

        int total = livresTableModel.getRowCount();
        int enStock = 0;
        int enCommande = 0;
        int epuise = 0;

        // Compter les livres par état de stock
        for (int i = 0; i < total; i++) {
            String etatStock = livresTableModel.getValueAt(i, 3).toString(); // Colonne "État Stock"
            if (etatStock.equals("En stock")) {
                enStock++;
            } else if (etatStock.equals("En commande")) {
                enCommande++;
            } else {
                epuise++;
            }
        }

        countLabel.setText(String.format(" %d livres (%d en stock, %d en commande, %d épuisés)",
                total, enStock, enCommande, epuise));
        countLabel.setForeground(new Color(107, 114, 128));
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    }

    private void showDetailsLivreDialog(Livre livre) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), " Détails du Livre", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(MAIN_BG);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_BTN);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("Détails du Livre");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);

        headerPanel.add(titleLabel, BorderLayout.WEST);

        JPanel contentPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        contentPanel.setBackground(CARDS);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        DecimalFormat df = new DecimalFormat("#,##0.00");
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

        // Informations à afficher
        addInfoRow(contentPanel, "Titre:", livre.getTitre());
        addInfoRow(contentPanel, "Auteur:", livre.getAuteur());
        addInfoRow(contentPanel, "ISBN:", livre.getISBN());
        addInfoRow(contentPanel, "Éditeur:", livre.getEditeur() != null ? livre.getEditeur() : "Non spécifié");
        addInfoRow(contentPanel, "Catégories:", getCategoriesText(livre.getCategories()));
        addInfoRow(contentPanel, "Prix d'achat:", df.format(livre.getPrixAchat()) + " DA");
        addInfoRow(contentPanel, "Prix de vente:", df.format(livre.getPrixVente()) + " DA");
        addInfoRow(contentPanel, "Quantité:", String.valueOf(livre.getQuantite()));
        addInfoRow(contentPanel, "État stock:", getEtatStockText(livre.getEtatStock()));
        addInfoRow(contentPanel, "Langue:", livre.getLangue().getNomAffichage());
        addInfoRow(contentPanel, "Fournisseur:", livre.getFournisseur() != null ? livre.getFournisseur().getNomComplet() : "Aucun");
        addInfoRow(contentPanel, "Date publication:", livre.getDatePublication() != null ? dateFormat.format(livre.getDatePublication()) : "Non spécifiée");

        if (livre.getDescription() != null && !livre.getDescription().isEmpty()) {
            addInfoRow(contentPanel, "Description:", livre.getDescription());
        }

        JButton fermerBtn = createStyledButton("Fermer", PRIMARY_BTN);
        fermerBtn.addActionListener(e -> dialog.dispose());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(CARDS);
        buttonPanel.add(fermerBtn);

        dialog.add(headerPanel, BorderLayout.NORTH);
        dialog.add(new JScrollPane(contentPanel), BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void addInfoRow(JPanel panel, String label, String value) {
        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("Segoe UI", Font.BOLD, 12));
        labelComp.setForeground(MAIN_TEXT);
        panel.add(labelComp);

        JLabel valueComp = new JLabel(value);
        valueComp.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        valueComp.setForeground(ACCENT);
        panel.add(valueComp);
    }

    private void showAjouterLivreDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Ajouter un Livre", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(600, 700);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(MAIN_BG);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(CARDS);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        JLabel titleLabel = new JLabel("Ajouter un Nouveau Livre");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(MAIN_TEXT);

        headerPanel.add(titleLabel, BorderLayout.WEST);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(CARDS);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Champs du formulaire
        JTextField titreField = createFormField();
        JTextField auteurField = createFormField();
        JTextField isbnField = createFormField();
        JTextField editeurField = createFormField();
        JTextField prixAchatField = createFormField();
        JTextField prixVenteField = createFormField();
        JSpinner quantiteSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 1000, 1));
        styleSpinner(quantiteSpinner);

        // Date de publication
        JSpinner datePublicationSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(datePublicationSpinner, "dd/MM/yyyy");
        datePublicationSpinner.setEditor(dateEditor);
        styleSpinner(datePublicationSpinner);
        datePublicationSpinner.setValue(new Date());

        // Langue
        JComboBox<Livre.Langue> langueCombo = new JComboBox<>(Livre.Langue.values());
        styleComboBox(langueCombo);
        setupLangueComboRenderer(langueCombo);

        // Catégories (multiple selection)
        JList<Livre.Categorie> categoriesList = new JList<>(Livre.Categorie.values());
        categoriesList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        categoriesList.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JScrollPane categoriesScroll = new JScrollPane(categoriesList);

        // Fournisseur
        JComboBox<Fournisseur> fournisseurCombo = new JComboBox<>();
        List<Fournisseur> fournisseurs = fournisseurDAO.getAll();
        for (Fournisseur fournisseur : fournisseurs) {
            fournisseurCombo.addItem(fournisseur);
        }
        styleComboBox(fournisseurCombo);
        setupFournisseurComboRenderer(fournisseurCombo);


        JTextArea descriptionArea = new JTextArea(3, 20);
        descriptionArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descriptionArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        // Layout
        int row = 0;
        addFormRow(formPanel, gbc, "Titre *", titreField, row++);
        addFormRow(formPanel, gbc, "Auteur *", auteurField, row++);
        addFormRow(formPanel, gbc, "ISBN *", isbnField, row++);
        addFormRow(formPanel, gbc, "Éditeur *", editeurField, row++);
        addFormRow(formPanel, gbc, "Prix d'achat *", prixAchatField, row++);
        addFormRow(formPanel, gbc, "Prix de vente *", prixVenteField, row++);
        addFormRow(formPanel, gbc, "Quantité *", quantiteSpinner, row++);
        addFormRow(formPanel, gbc, "Date publication", datePublicationSpinner, row++);
        addFormRow(formPanel, gbc, "Langue", langueCombo, row++);

        // Catégories
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(createFormLabel("Catégories"), gbc);
        gbc.gridx = 1;
        formPanel.add(categoriesScroll, gbc);
        row++;

        // Fournisseur
        addFormRow(formPanel, gbc, "Fournisseur *", fournisseurCombo, row++);

        // Description
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(createFormLabel("Description"), gbc);
        gbc.gridx = 1;
        formPanel.add(new JScrollPane(descriptionArea), gbc);

        // Boutons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(CARDS);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        JButton annulerBtn = createStyledButton("Annuler", new Color(108, 117, 125));
        JButton validerBtn = createStyledButton("Créer le Livre", PRIMARY_BTN);

        validerBtn.addActionListener(e -> {
            try {
                // Validation
                if (titreField.getText().trim().isEmpty() ||
                        auteurField.getText().trim().isEmpty() ||
                        isbnField.getText().trim().isEmpty() ||
                        editeurField.getText().trim().isEmpty() ||
                        prixAchatField.getText().trim().isEmpty() ||
                        prixVenteField.getText().trim().isEmpty() ||
                        fournisseurCombo.getSelectedItem() == null) {

                    JOptionPane.showMessageDialog(dialog,
                            "Veuillez remplir tous les champs obligatoires (*)",
                            "Champs manquants",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // Création du livre avec le Builder
                Livre nouveauLivre = Livre.builder()
                        .titre(titreField.getText().trim())
                        .auteur(auteurField.getText().trim())
                        .ISBN(isbnField.getText().trim())
                        .editeur(editeurField.getText().trim())
                        .prixAchat(Double.parseDouble(prixAchatField.getText().trim()))
                        .prixVente(Double.parseDouble(prixVenteField.getText().trim()))
                        .quantite((Integer) quantiteSpinner.getValue())
                        .fournisseur((Fournisseur) fournisseurCombo.getSelectedItem())
                        .langue((Livre.Langue) langueCombo.getSelectedItem())
                        .build();

                // Catégories
                Set<Livre.Categorie> categoriesSelectionnees = new HashSet<>(categoriesList.getSelectedValuesList());
                nouveauLivre.setCategories(categoriesSelectionnees);

                // Date de publication
                nouveauLivre.setDatePublication((Date) datePublicationSpinner.getValue());

                // Description
                nouveauLivre.setDescription(descriptionArea.getText().trim());

                if (livreService.ajouterLivre(nouveauLivre)) {
                    JOptionPane.showMessageDialog(dialog,
                            "Livre ajouté avec succès!",
                            "Succès",
                            JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();

                } else {
                    JOptionPane.showMessageDialog(dialog,
                            "Erreur lors de l'ajout du livre",
                            "Erreur",
                            JOptionPane.ERROR_MESSAGE);
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Les prix doivent être des nombres valides",
                        "Format invalide",
                        JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Erreur: " + ex.getMessage(),
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });

        annulerBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(annulerBtn);
        buttonPanel.add(validerBtn);

        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        dialog.add(headerPanel, BorderLayout.NORTH);
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showModifierLivreDialog() {
        int selectedRow = livresTable.getSelectedRow();
        if (selectedRow >= 0) {
            int idLivre = (int) livresTableModel.getValueAt(selectedRow, 0);
            Optional<Livre> livreOpt = livreDAO.get(idLivre);
            if (livreOpt.isPresent()) {
                modifierLivreDialog(livreOpt.get());
            } else {
                JOptionPane.showMessageDialog(this, "Livre non trouvé", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner un livre à modifier",
                    "Sélection requise",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void modifierLivreDialog(Livre livre) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Modifier le Livre", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(600, 700);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(MAIN_BG);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(CARDS);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        JLabel titleLabel = new JLabel("Modifier le Livre: " + livre.getTitre());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(MAIN_TEXT);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(CARDS);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Champs pré-remplis avec les données du livre
        JTextField titreField = createFormField();
        titreField.setText(livre.getTitre());

        JTextField auteurField = createFormField();
        auteurField.setText(livre.getAuteur());

        JTextField isbnField = createFormField();
        isbnField.setText(livre.getISBN());

        JTextField editeurField = createFormField();
        editeurField.setText(livre.getEditeur() != null ? livre.getEditeur() : "");

        JTextField prixAchatField = createFormField();
        prixAchatField.setText(String.valueOf(livre.getPrixAchat()));

        JTextField prixVenteField = createFormField();
        prixVenteField.setText(String.valueOf(livre.getPrixVente()));

        JSpinner quantiteSpinner = new JSpinner(new SpinnerNumberModel(livre.getQuantite(), 0, 1000, 1));
        styleSpinner(quantiteSpinner);

        // Date de publication
        JSpinner datePublicationSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(datePublicationSpinner, "dd/MM/yyyy");
        datePublicationSpinner.setEditor(dateEditor);
        styleSpinner(datePublicationSpinner);
        if (livre.getDatePublication() != null) {
            datePublicationSpinner.setValue(livre.getDatePublication());
        }

        // Langue
        JComboBox<Livre.Langue> langueCombo = new JComboBox<>(Livre.Langue.values());
        styleComboBox(langueCombo);
        setupLangueComboRenderer(langueCombo);
        langueCombo.setSelectedItem(livre.getLangue());

        // Catégories
        JList<Livre.Categorie> categoriesList = new JList<>(Livre.Categorie.values());
        categoriesList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        categoriesList.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        // Sélectionner les catégories actuelles
        if (livre.getCategories() != null) {
            List<Livre.Categorie> selectedCategories = new ArrayList<>(livre.getCategories());
            int[] indices = new int[selectedCategories.size()];
            for (int i = 0; i < selectedCategories.size(); i++) {
                indices[i] = selectedCategories.get(i).ordinal();
            }
            categoriesList.setSelectedIndices(indices);
        }
        JScrollPane categoriesScroll = new JScrollPane(categoriesList);

        // Fournisseur
        JComboBox<Fournisseur> fournisseurCombo = new JComboBox<>();
        List<Fournisseur> fournisseurs = fournisseurDAO.getAll();
        for (Fournisseur fournisseur : fournisseurs) {
            fournisseurCombo.addItem(fournisseur);
        }
        styleComboBox(fournisseurCombo);
        setupFournisseurComboRenderer(fournisseurCombo);
        if (livre.getFournisseur() != null) {
            fournisseurCombo.setSelectedItem(livre.getFournisseur());
        }

        // Description
        JTextArea descriptionArea = new JTextArea(3, 20);
        descriptionArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descriptionArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setText(livre.getDescription() != null ? livre.getDescription() : "");

        // Layout
        int row = 0;
        addFormRow(formPanel, gbc, "Titre *", titreField, row++);
        addFormRow(formPanel, gbc, "Auteur *", auteurField, row++);
        addFormRow(formPanel, gbc, "ISBN *", isbnField, row++);
        addFormRow(formPanel, gbc, "Éditeur *", editeurField, row++);
        addFormRow(formPanel, gbc, "Prix d'achat *", prixAchatField, row++);
        addFormRow(formPanel, gbc, "Prix de vente *", prixVenteField, row++);
        addFormRow(formPanel, gbc, "Quantité *", quantiteSpinner, row++);
        addFormRow(formPanel, gbc, "Date publication", datePublicationSpinner, row++);
        addFormRow(formPanel, gbc, "Langue", langueCombo, row++);

        // Catégories
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(createFormLabel("Catégories"), gbc);
        gbc.gridx = 1;
        formPanel.add(categoriesScroll, gbc);
        row++;

        // Fournisseur
        addFormRow(formPanel, gbc, "Fournisseur *", fournisseurCombo, row++);

        // Description
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(createFormLabel("Description"), gbc);
        gbc.gridx = 1;
        formPanel.add(new JScrollPane(descriptionArea), gbc);

        // Boutons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(CARDS);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        JButton annulerBtn = createStyledButton("Annuler", new Color(108, 117, 125));
        JButton validerBtn = createStyledButton("Modifier le Livre", PRIMARY_BTN);

        validerBtn.addActionListener(e -> {
            try {
                // Validation
                if (titreField.getText().trim().isEmpty() ||
                        auteurField.getText().trim().isEmpty() ||
                        isbnField.getText().trim().isEmpty() ||
                        editeurField.getText().trim().isEmpty() ||
                        prixAchatField.getText().trim().isEmpty() ||
                        prixVenteField.getText().trim().isEmpty() ||
                        fournisseurCombo.getSelectedItem() == null) {

                    JOptionPane.showMessageDialog(dialog,
                            "Veuillez remplir tous les champs obligatoires (*)",
                            "Champs manquants",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // Mise à jour du livre
                livre.setTitre(titreField.getText().trim());
                livre.setAuteur(auteurField.getText().trim());
                livre.setISBN(isbnField.getText().trim());
                livre.setEditeur(editeurField.getText().trim());
                livre.setPrixAchat(Double.parseDouble(prixAchatField.getText().trim()));
                livre.setPrixVente(Double.parseDouble(prixVenteField.getText().trim()));
                livre.setQuantite((Integer) quantiteSpinner.getValue());
                livre.setFournisseur((Fournisseur) fournisseurCombo.getSelectedItem());
                livre.setLangue((Livre.Langue) langueCombo.getSelectedItem());

                // Catégories
                Set<Livre.Categorie> categoriesSelectionnees = new HashSet<>(categoriesList.getSelectedValuesList());
                livre.setCategories(categoriesSelectionnees);

                // Date de publication
                livre.setDatePublication((Date) datePublicationSpinner.getValue());

                // Description
                livre.setDescription(descriptionArea.getText().trim());

                if (livreService.modifierLivre(livre)) {
                    JOptionPane.showMessageDialog(dialog,
                            "Livre modifié avec succès!",
                            "Succès",
                            JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();

                } else {
                    JOptionPane.showMessageDialog(dialog,
                            "Erreur lors de la modification du livre",
                            "Erreur",
                            JOptionPane.ERROR_MESSAGE);
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Les prix doivent être des nombres valides",
                        "Format invalide",
                        JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Erreur: " + ex.getMessage(),
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });

        annulerBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(annulerBtn);
        buttonPanel.add(validerBtn);

        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        dialog.add(headerPanel, BorderLayout.NORTH);
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showSupprimerLivreDialog() {
        int selectedRow = livresTable.getSelectedRow();
        if (selectedRow >= 0) {
            int idLivre = (int) livresTableModel.getValueAt(selectedRow, 0);
            String titre = (String) livresTableModel.getValueAt(selectedRow, 1);

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Êtes-vous sûr de vouloir supprimer le livre : " + titre + "?",
                    "Confirmation de suppression",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                if (livreService.supprimerLivre(idLivre)) {
                    JOptionPane.showMessageDialog(this,
                            "Livre supprimé avec succès!",
                            "Succès",
                            JOptionPane.INFORMATION_MESSAGE);

                } else {
                    JOptionPane.showMessageDialog(this,
                            "Erreur lors de la suppression du livre",
                            "Erreur",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner un livre à supprimer",
                    "Sélection requise",
                    JOptionPane.WARNING_MESSAGE);
        }
    }



    private void gestionStockDialog(Livre livre) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Gestion du Stock", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(MAIN_BG);

        JPanel contentPanel = new JPanel(new GridLayout(0, 1, 10, 10));
        contentPanel.setBackground(CARDS);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titreLabel = new JLabel("Livre: " + livre.getTitre());
        titreLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titreLabel.setForeground(MAIN_TEXT);

        JLabel stockLabel = new JLabel("Stock actuel: " + livre.getQuantite() + " unités");
        stockLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel operationLabel = new JLabel("Opération:");
        JComboBox<String> operationCombo = new JComboBox<>(new String[]{"Ajouter du stock", "Retirer du stock"});

        JLabel quantiteLabel = new JLabel("Quantité:");
        JSpinner quantiteSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));

        contentPanel.add(titreLabel);
        contentPanel.add(stockLabel);
        contentPanel.add(operationLabel);
        contentPanel.add(operationCombo);
        contentPanel.add(quantiteLabel);
        contentPanel.add(quantiteSpinner);

        JButton validerBtn = createStyledButton("Appliquer", PRIMARY_BTN);
        validerBtn.addActionListener(e -> {
            try {
                String operation = (String) operationCombo.getSelectedItem();
                int quantite = (Integer) quantiteSpinner.getValue();
                int nouveauStock = operation.equals("Ajouter du stock") ?
                        livre.getQuantite() + quantite : livre.getQuantite() - quantite;

                if (nouveauStock < 0) {
                    JOptionPane.showMessageDialog(dialog,
                            "Stock insuffisant",
                            "Erreur",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                livre.setQuantite(nouveauStock);
                if (livreService.modifierLivre(livre)) {
                    JOptionPane.showMessageDialog(dialog,
                            "Stock mis à jour! Nouveau stock: " + nouveauStock,
                            "Succès",
                            JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();

                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Erreur: " + ex.getMessage(),
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(CARDS);
        buttonPanel.add(validerBtn);

        dialog.add(contentPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }



    // Méthodes utilitaires pour le style
    private void addFormRow(JPanel panel, GridBagConstraints gbc, String label, JComponent field, int row) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.3;
        panel.add(createFormLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        panel.add(field, gbc);
    }

    private JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(MAIN_TEXT);
        return label;
    }

    private JTextField createFormField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        return field;
    }

    private void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        comboBox.setBackground(Color.WHITE);
        comboBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
    }

    private void styleSpinner(JSpinner spinner) {
        spinner.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        spinner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
    }

    private JButton createStyledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Dessiner le fond arrondi
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

                // Dessiner le texte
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

            // AJOUTER CETTE MÉTHODE POUR GARDER LA TAILLE
            @Override
            public Dimension getPreferredSize() {
                Dimension size = super.getPreferredSize();
                return new Dimension(Math.max(size.width, 140), Math.max(size.height, 45));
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
        button.setContentAreaFilled(false); // IMPORTANT : désactiver le remplissage par défaut
        button.setOpaque(false); // IMPORTANT : rendre non opaque

        // Ajouter un effet de survol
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

    private JLabel findCountLabel(Container container) {
        for (Component comp : container.getComponents()) {
            if (comp instanceof JLabel) {
                JLabel label = (JLabel) comp;
                if (label.getText().contains("livres") || label.getText().isEmpty()) {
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

    private void setupFournisseurComboRenderer(JComboBox<Fournisseur> combo) {
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Fournisseur) {
                    Fournisseur fournisseur = (Fournisseur) value;
                    label.setText(fournisseur.getNomComplet());
                }
                return label;
            }
        });
    }

    private void setupLangueComboRenderer(JComboBox<Livre.Langue> combo) {
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Livre.Langue) {
                    Livre.Langue langue = (Livre.Langue) value;
                    label.setText(langue.getNomAffichage());
                }
                return label;
            }
        });
    }

    private void showErrorDialog(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}