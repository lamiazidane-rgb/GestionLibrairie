package view.panels;

import DAO.*;
import model.*;
import service.GestionFournisseurService;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

public class CommandeFournisseurPanel extends JPanel {

    private final CommandeFournisseurDAO commandeDAO;
    private final LigneCommandeDAO ligneCommandeDAO;
    private final LivreDAO livreDAO;
    private final FournisseurDAO fournisseurDAO;
    private final GestionFournisseurService fournisseurService;

    private JTable commandesTable;
    private DefaultTableModel commandesTableModel;
    private JFrame parentFrame;


    private final Color MAIN_BG = new Color(250, 245, 240);
    private final Color NAVBAR = new Color(139, 69, 19);
    private final Color PRIMARY_BTN = new Color(160, 120, 80);
    private final Color SECONDARY_BTN = new Color(210, 180, 140);
    private final Color SUCCESS_COLOR = new Color(76, 153, 0);
    private final Color WARNING_COLOR = new Color(204, 102, 0);
    private final Color DANGER_COLOR = new Color(153, 0, 0);
    private final Color CARDS = new Color(255, 250, 245);
    private final Color MAIN_TEXT = new Color(60, 45, 30);


    public CommandeFournisseurPanel(CommandeFournisseurDAO commandeDAO,
                                    LigneCommandeDAO ligneCommandeDAO,
                                    LivreDAO livreDAO,
                                    FournisseurDAO fournisseurDAO,
                                    JFrame parentFrame) {
        this.commandeDAO = commandeDAO;
        this.ligneCommandeDAO = ligneCommandeDAO;
        this.livreDAO = livreDAO;
        this.fournisseurDAO = fournisseurDAO;
        this.parentFrame = parentFrame;
        this.fournisseurService = new GestionFournisseurService();

        initializeUI();
        chargerCommandes();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(MAIN_BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));


        JLabel titleLabel = new JLabel("📦 Gestion des Commandes Fournisseurs");
        titleLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 24));
        titleLabel.setForeground(NAVBAR);
        add(titleLabel, BorderLayout.NORTH);

        JPanel toolbar = createToolbar();
        add(toolbar, BorderLayout.NORTH);


        JPanel tablePanel = createCommandesTablePanel();
        add(tablePanel, BorderLayout.CENTER);
    }

    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.setBackground(MAIN_BG);
        toolbar.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JButton nouvelleCmdBtn = createModernButton("➕ Nouvelle Commande", PRIMARY_BTN);
        JButton actualiserBtn = createModernButton("🔄 Actualiser", SECONDARY_BTN);

        nouvelleCmdBtn.addActionListener(e -> showNouvelleCommandeDialog());
        actualiserBtn.addActionListener(e -> chargerCommandes());

        toolbar.add(nouvelleCmdBtn);
        toolbar.add(actualiserBtn);

        return toolbar;
    }

    private JPanel createCommandesTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(MAIN_BG);

        String[] columnNames = {"ID", "Fournisseur", "Date", "Statut", "Total (DA)", "Voir"};
        commandesTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5;
            }
        };

        commandesTable = new JTable(commandesTableModel);
        commandesTable.setFillsViewportHeight(true);
        commandesTable.setRowHeight(40);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < commandesTable.getColumnCount() - 1; i++) {
            commandesTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        commandesTable.getColumnModel().getColumn(5).setCellRenderer(new ButtonRenderer());
        commandesTable.getColumnModel().getColumn(5).setCellEditor(new CommandeButtonEditor(new JCheckBox()));

        JScrollPane scrollPane = new JScrollPane(commandesTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Liste des Commandes"));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }


    private void showNouvelleCommandeDialog() {

        if (verifierCommandeEnAttente()) {
            return;
        }

        JDialog dialog = new JDialog(parentFrame, "Nouvelle Commande", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(1200, 800);
        dialog.setLocationRelativeTo(parentFrame);

        JPanel selectionFournisseurPanel = createSelectionFournisseurPanel(dialog);
        dialog.add(selectionFournisseurPanel, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private JPanel createSelectionFournisseurPanel(JDialog parentDialog) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(MAIN_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("🏪 Sélection du Fournisseur");
        titleLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 24));
        titleLabel.setForeground(NAVBAR);
        panel.add(titleLabel, BorderLayout.NORTH);


        String[] columnNames = {"ID", "Nom", "Prénom", "Email", "Spécialité"};
        DefaultTableModel fournisseurModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable fournisseursTable = new JTable(fournisseurModel);
        fournisseursTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        fournisseursTable.setRowHeight(30);

        chargerFournisseursDansTable(fournisseurModel);

        JScrollPane scrollPane = new JScrollPane(fournisseursTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Liste des Fournisseurs"));

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton suivantBtn = createModernButton("Suivant ➡️", PRIMARY_BTN);
        JButton annulerBtn = createModernButton("Annuler", new Color(120, 120, 120));

        suivantBtn.addActionListener(e -> {
            int selectedRow = fournisseursTable.getSelectedRow();
            if (selectedRow >= 0) {
                int idFournisseur = (int) fournisseurModel.getValueAt(selectedRow, 0);
                Fournisseur fournisseur = fournisseurService.getFournisseurById(idFournisseur);
                if (fournisseur != null) {
                    parentDialog.dispose();
                    showSelectionLivresDialog(fournisseur);
                }
            } else {
                showErrorDialog("Veuillez sélectionner un fournisseur");
            }
        });

        annulerBtn.addActionListener(e -> parentDialog.dispose());

        buttonPanel.add(suivantBtn);
        buttonPanel.add(annulerBtn);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void showSelectionLivresDialog(Fournisseur fournisseur) {
        JDialog dialog = new JDialog(parentFrame, "Sélection des Livres - " + fournisseur.getNom(), true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(1300, 800);
        dialog.setLocationRelativeTo(parentFrame);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(MAIN_BG);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(CARDS);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel fournisseurLabel = new JLabel("Fournisseur: " + fournisseur.getNom() + " " + fournisseur.getPrenom());
        fournisseurLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 16));
        fournisseurLabel.setForeground(NAVBAR);

        JLabel specialiteLabel = new JLabel("Spécialité: " + fournisseur.getSpecialite().name());
        specialiteLabel.setForeground(MAIN_TEXT);

        headerPanel.add(fournisseurLabel, BorderLayout.NORTH);
        headerPanel.add(specialiteLabel, BorderLayout.SOUTH);

        JPanel livresPanel = new JPanel(new BorderLayout());
        livresPanel.setBackground(MAIN_BG);
        livresPanel.setBorder(BorderFactory.createTitledBorder("Livres Disponibles - Cochez et saisissez les quantités"));

        String[] columnNames = {"Sélection", "Titre", "Auteur", "ISBN", "Stock Actuel", "Prix Achat (DA)", "Quantité à Commander"};
        DefaultTableModel livresModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public Class<?> getColumnClass(int column) {
                return column == 0 ? Boolean.class : String.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0 || column == 6;
            }
        };

        JTable livresTable = new JTable(livresModel);
        livresTable.setRowHeight(35);
        livresTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        livresTable.getColumnModel().getColumn(6).setPreferredWidth(120);

        JLabel nbLivresLabel = new JLabel("Livres sélectionnés: 0");
        JLabel totalArticlesLabel = new JLabel("Total articles: 0");
        JLabel montantTotalLabel = new JLabel("Montant total: 0.00 DA");

        JTextField quantiteTextField = new JTextField();
        DefaultCellEditor quantiteEditor = new DefaultCellEditor(quantiteTextField) {
            @Override
            public boolean stopCellEditing() {
                try {
                    String text = ((JTextField) getComponent()).getText().trim();
                    if (text.isEmpty()) {
                        ((JTextField) getComponent()).setText("0");
                        return super.stopCellEditing();
                    }

                    String nettoye = text.replaceAll("[,\\.\\s]", "");
                    int quantite = Integer.parseInt(nettoye);

                    if (quantite < 0) {
                        JOptionPane.showMessageDialog(livresTable, "La quantité ne peut pas être négative");
                        return false;
                    }

                    ((JTextField) getComponent()).setText(String.valueOf(quantite));
                    return super.stopCellEditing();

                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(livresTable, "Veuillez saisir un nombre valide");
                    return false;
                }
            }
        };

        livresTable.getColumnModel().getColumn(6).setCellEditor(quantiteEditor);

        livresModel.addTableModelListener(e -> {
            calculerResumeCommande(livresModel, nbLivresLabel, totalArticlesLabel, montantTotalLabel);
        });

        chargerLivresFournisseur(fournisseur, livresModel);

        JScrollPane livresScroll = new JScrollPane(livresTable);
        livresPanel.add(livresScroll, BorderLayout.CENTER);

        JPanel resumePanel = new JPanel(new GridLayout(1, 3, 10, 10));
        resumePanel.setBackground(CARDS);
        resumePanel.setBorder(BorderFactory.createTitledBorder("Résumé de la Commande"));
        resumePanel.setPreferredSize(new Dimension(0, 80));

        nbLivresLabel.setForeground(MAIN_TEXT);
        totalArticlesLabel.setForeground(MAIN_TEXT);
        montantTotalLabel.setForeground(PRIMARY_BTN);
        montantTotalLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));

        resumePanel.add(nbLivresLabel);
        resumePanel.add(totalArticlesLabel);
        resumePanel.add(montantTotalLabel);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton precedentBtn = createModernButton(" Précédent", SECONDARY_BTN);
        JButton validerBtn = createModernButton(" Valider la Sélection", SUCCESS_COLOR);
        JButton annulerBtn = createModernButton(" Annuler", DANGER_COLOR);

        precedentBtn.addActionListener(e -> {
            dialog.dispose();
            showNouvelleCommandeDialog();
        });

        validerBtn.addActionListener(e -> {
            validerNouvelleCommandeAvecSelection(fournisseur, livresModel, dialog);
        });

        annulerBtn.addActionListener(e -> dialog.dispose());

        livresTable.addPropertyChangeListener("tableCellEditor", e -> {
            if (!livresTable.isEditing()) {
                calculerResumeCommande(livresModel, nbLivresLabel, totalArticlesLabel, montantTotalLabel);
            }
        });

        buttonPanel.add(precedentBtn);
        buttonPanel.add(validerBtn);
        buttonPanel.add(annulerBtn);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(livresPanel, BorderLayout.CENTER);
        mainPanel.add(resumePanel, BorderLayout.SOUTH);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    private void chargerLivresFournisseur(Fournisseur fournisseur, DefaultTableModel model) {
        model.setRowCount(0);

        try {
            List<Livre> tousLivres = livreDAO.getAll();
            Set<Integer> livresDejaAjoutes = new HashSet<>();

            for (Livre livre : tousLivres) {

                if (livresDejaAjoutes.contains(livre.getIdLivre())) {
                    continue;
                }

                boolean peutFournir = false;
                double prixAchat = 0.0;


                if (livre.getFournisseur() != null &&
                        livre.getFournisseur().getIdFournisseur() == fournisseur.getIdFournisseur()) {
                    peutFournir = true;
                    prixAchat = livre.getPrixAchat();
                }


                if (!peutFournir) {
                    peutFournir = verifierCompatibiliteCategories(fournisseur, livre);
                    if (peutFournir) {
                        prixAchat = livre.getPrixAchat();
                    }
                }

                if (peutFournir) {
                    String statutStock = livre.getQuantite() == 0 ? "ÉPUISÉ" : livre.getQuantite() + " unités";

                    model.addRow(new Object[]{
                            false,
                            livre.getTitre(),
                            livre.getAuteur(),
                            livre.getISBN(),
                            statutStock,
                            String.format("%.2f", prixAchat),
                            "0"
                    });


                    livresDejaAjoutes.add(livre.getIdLivre());
                }
            }

            if (model.getRowCount() == 0) {
                showInfoDialog("Aucun livre disponible pour ce fournisseur.");
            } else {

            }
        } catch (Exception e) {
            showErrorDialog("Erreur lors du chargement des livres: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void validerNouvelleCommandeAvecSelection(Fournisseur fournisseur, DefaultTableModel model, JDialog dialog) {
        try {
            List<String> erreurs = new ArrayList<>();
            boolean auMoinsUneLigneValide = false;
            int totalArticles = 0;
            Set<String> livresSelectionnes = new HashSet<>();


            for (int i = 0; i < model.getRowCount(); i++) {
                Boolean estSelectionne = (Boolean) model.getValueAt(i, 0);

                if (estSelectionne != null && estSelectionne) {
                    String titre = (String) model.getValueAt(i, 1);
                    String quantiteStr = (String) model.getValueAt(i, 6);


                    if (livresSelectionnes.contains(titre)) {
                        erreurs.add("❌ Livre dupliqué: " + titre);
                        continue;
                    }
                    livresSelectionnes.add(titre);


                    if (quantiteStr == null || quantiteStr.trim().isEmpty()) {
                        erreurs.add("❌ Quantité manquante pour: " + titre);
                        continue;
                    }


                    String quantiteNettoyee = quantiteStr.trim().replace(",", ".");

                    try {
                        double quantiteDouble = Double.parseDouble(quantiteNettoyee);
                        int quantite = (int) Math.round(quantiteDouble);

                        if (quantite > 0) {
                            auMoinsUneLigneValide = true;
                            totalArticles += quantite;
                        } else if (quantite == 0) {
                            erreurs.add("❌ La quantité doit être > 0 pour: " + titre);
                        } else {
                            erreurs.add("❌ Quantité négative pour: " + titre);
                        }
                    } catch (NumberFormatException e) {
                        erreurs.add("❌ Quantité invalide pour '" + titre + "' : '" + quantiteStr + "' n'est pas un nombre valide");
                    }
                }
            }


            if (!auMoinsUneLigneValide) {
                if (erreurs.isEmpty()) {
                    showErrorDialog("❌ Aucun livre sélectionné\n\nVeuillez :\n1. Cochez au moins un livre\n2. Saisissez une quantité > 0");
                } else {
                    showErrorDialog("❌ Correction nécessaire :\n\n" + String.join("\n", erreurs));
                }
                return;
            }

            if (!erreurs.isEmpty()) {
                showErrorDialog("❌ Correction nécessaire :\n\n" + String.join("\n", erreurs));
                return;
            }


            StringBuilder resume = new StringBuilder();
            resume.append("📋 RÉSUMÉ DE LA COMMANDE\n\n");
            resume.append("Fournisseur: ").append(fournisseur.getNom()).append(" ").append(fournisseur.getPrenom()).append("\n");
            resume.append("Livres sélectionnés: ").append(livresSelectionnes.size()).append("\n");
            resume.append("Total articles: ").append(totalArticles).append("\n\n");

            double montantTotal = calculerMontantTotalFromModel(model);
            resume.append("Montant total: ").append(String.format("%.2f DA", montantTotal)).append("\n\n");
            resume.append("Voulez-vous confirmer la création de cette commande ?");

            int confirmation = JOptionPane.showConfirmDialog(
                    dialog,
                    resume.toString(),
                    "✅ Confirmation de commande",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (confirmation == JOptionPane.YES_OPTION) {
                dialog.dispose();
                creerCommandeFinale(fournisseur, model);
            }

        } catch (Exception e) {
            showErrorDialog("Erreur technique lors de la validation: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean creerCommandeFinale(Fournisseur fournisseur, DefaultTableModel livresModel) {
        try {
            if (verifierCommandeEnAttente()) {
                return false;
            }
            boolean auMoinsUnLivre = false;
            for (int i = 0; i < livresModel.getRowCount(); i++) {
                Object selectObj = livresModel.getValueAt(i, 0);
                Boolean estSelectionne = (selectObj instanceof Boolean) ? (Boolean) selectObj : false;

                if (estSelectionne != null && estSelectionne) {
                    auMoinsUnLivre = true;
                    break;
                }
            }

            if (!auMoinsUnLivre) {
                showErrorDialog("Impossible de créer une commande vide.\nVeuillez sélectionner au moins un livre.");
                return false;
            }

            // Créer la commande
            CommandeFournisseur commande = new CommandeFournisseur(fournisseur);
            commande.setDateCommande(new Date());
            commande.setStatut(CommandeFournisseur.Statut.EN_ATTENTE);

            Set<String> livresDejaAjoutes = new HashSet<>();
            int lignesAjoutees = 0;

            for (int i = 0; i < livresModel.getRowCount(); i++) {
                Object selectObj = livresModel.getValueAt(i, 0);
                Boolean estSelectionne = (selectObj instanceof Boolean) ? (Boolean) selectObj : false;

                if (estSelectionne != null && estSelectionne) {
                    String titre = (String) livresModel.getValueAt(i, 1);
                    String quantiteStr = (String) livresModel.getValueAt(i, 6);
                    String prixStr = (String) livresModel.getValueAt(i, 5);


                    if (livresDejaAjoutes.contains(titre)) {
                        showErrorDialog("Erreur: Le livre '" + titre + "' est en double.");
                        return false;
                    }
                    livresDejaAjoutes.add(titre);
                    String quantiteNettoyee = (quantiteStr != null) ? quantiteStr.replace(",", ".").trim() : "0";
                    String prixNettoye = (prixStr != null) ? prixStr.replace(",", ".").trim() : "0";

                    try {
                        double quantiteDouble = Double.parseDouble(quantiteNettoyee);
                        int quantite = (int) Math.round(quantiteDouble);
                        double prixAchat = Double.parseDouble(prixNettoye);

                        if (quantite <= 0) {
                            showErrorDialog("Quantité invalide (doit être > 0) pour: " + titre);
                            return false;
                        }

                        // Trouver le livre par son titre
                        Livre livre = trouverLivreParTitre(titre);
                        if (livre == null) {
                            showErrorDialog("Livre non trouvé: " + titre);
                            return false;
                        }


                        LigneCommande ligne = new LigneCommande();
                        ligne.setLivre(livre);
                        ligne.setCommandeFournisseur(commande);
                        ligne.setQuantite(quantite);
                        ligne.setPrixAchat(prixAchat);

                        // Ajouter à la commande
                        commande.ajouterLigneCommande(ligne);
                        lignesAjoutees++;


                    } catch (NumberFormatException ex) {
                        showErrorDialog("Format invalide pour '" + titre + "': quantité=" + quantiteStr + ", prix=" + prixStr);
                        return false;
                    }
                }
            }



            int idCommande = commandeDAO.save(commande);

            if (idCommande > 0) {


                for (LigneCommande ligne : commande.getLigneCommandes()) {
                    ligneCommandeDAO.save(ligne);
                }

                showSuccessDialog("✅ Commande #" + idCommande + " créée avec succès !\n" +
                        "Statut: ⏳ En attente de validation\n" +
                        "Lignes: " + lignesAjoutees + "\n" +
                        "Total: " + String.format("%.2f DA", commande.getMontantTotal()));


                chargerCommandes();
                return true;

            } else {
                showErrorDialog("Échec de la sauvegarde de la commande");
                return false;
            }

        } catch (Exception e) {
            System.err.println("ERREUR: " + e.getMessage());
            e.printStackTrace();
            showErrorDialog("Erreur lors de la création: " + e.getMessage());
            return false;
        }
    }

    private void showDetailsCommande(int idCommande) {
        try {
            Optional<CommandeFournisseur> commandeOpt = commandeDAO.get(idCommande);
            if (commandeOpt.isPresent()) {
                CommandeFournisseur commande = commandeOpt.get();


                List<LigneCommande> lignes = getLignesCommandeSansDoublons(idCommande);

                JDialog detailsDialog = new JDialog(parentFrame, "Détails de la Commande #" + idCommande, true);
                detailsDialog.setLayout(new BorderLayout());
                detailsDialog.setSize(900, 700);
                detailsDialog.setLocationRelativeTo(parentFrame);

                JPanel mainPanel = new JPanel(new BorderLayout());
                mainPanel.setBackground(MAIN_BG);
                mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));


                JPanel headerPanel = new JPanel(new GridLayout(4, 2, 10, 5));
                headerPanel.setBackground(CARDS);
                headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

                headerPanel.add(createInfoLabel("Numéro de commande:"));
                headerPanel.add(createInfoValue(String.valueOf(commande.getIdCommande())));
                headerPanel.add(createInfoLabel("Fournisseur:"));
                headerPanel.add(createInfoValue(commande.getFournisseur().getNom() + " " + commande.getFournisseur().getPrenom()));
                headerPanel.add(createInfoLabel("Date de commande:"));
                headerPanel.add(createInfoValue(new SimpleDateFormat("dd/MM/yyyy").format(commande.getDateCommande())));
                headerPanel.add(createInfoLabel("Statut:"));
                headerPanel.add(createInfoValue(getStatutFormatted(commande.getStatut())));

                JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
                totalPanel.setBackground(CARDS);
                JLabel totalLabel = new JLabel("Total: " + String.format("%.2f DA", commande.getMontantTotal()));
                totalLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 16));
                totalLabel.setForeground(PRIMARY_BTN);
                totalPanel.add(totalLabel);

                JPanel infoGeneralPanel = new JPanel(new BorderLayout());
                infoGeneralPanel.setBackground(CARDS);
                infoGeneralPanel.add(headerPanel, BorderLayout.CENTER);
                infoGeneralPanel.add(totalPanel, BorderLayout.SOUTH);


                JPanel articlesPanel = new JPanel(new BorderLayout());
                articlesPanel.setBackground(MAIN_BG);
                articlesPanel.setBorder(BorderFactory.createTitledBorder("Lignes de commande (" + lignes.size() + " articles)"));

                String[] columnNames = {"Livre", "Quantité", "Prix Achat (DA)", "Sous-total (DA)"};
                DefaultTableModel detailsModel = new DefaultTableModel(columnNames, 0);
                JTable detailsTable = new JTable(detailsModel);
                detailsTable.setRowHeight(30);


                Set<Integer> livresDejaAjoutes = new HashSet<>();
                int totalArticles = 0;
                double montantTotal = 0.0;

                for (LigneCommande ligne : lignes) {
                    if (ligne.getLivre() != null) {
                        int livreId = ligne.getLivre().getIdLivre();


                        if (!livresDejaAjoutes.contains(livreId)) {
                            double sousTotal = ligne.getQuantite() * ligne.getPrixAchat();

                            detailsModel.addRow(new Object[]{
                                    ligne.getLivre().getTitre(),
                                    ligne.getQuantite() + " unités",
                                    String.format("%.2f", ligne.getPrixAchat()),
                                    String.format("%.2f", sousTotal)
                            });

                            livresDejaAjoutes.add(livreId);
                            totalArticles += ligne.getQuantite();
                            montantTotal += sousTotal;
                        }
                    }
                }


                detailsModel.addRow(new Object[]{
                        "<html><b>TOTAL</b></html>",
                        "<html><b>" + totalArticles + " unités</b></html>",
                        "",
                        "<html><b>" + String.format("%.2f DA", montantTotal) + "</b></html>"
                });

                JScrollPane detailsScroll = new JScrollPane(detailsTable);
                articlesPanel.add(detailsScroll, BorderLayout.CENTER);


                JPanel actionPanel = new JPanel(new FlowLayout());
                actionPanel.setBackground(MAIN_BG);
                actionPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

                CommandeFournisseur.Statut statut = commande.getStatut();


                if (statut == CommandeFournisseur.Statut.EN_ATTENTE) {
                    JButton validerBtn = createModernButton("✅ Valider la commande", SUCCESS_COLOR);
                    JButton annulerBtn = createModernButton("❌ Annuler la commande", WARNING_COLOR);

                    validerBtn.addActionListener(e -> {
                        if (validerCommande(idCommande)) {
                            detailsDialog.dispose();
                            chargerCommandes();
                        }
                    });

                    annulerBtn.addActionListener(e -> {
                        if (annulerCommande(idCommande)) {
                            detailsDialog.dispose();
                            chargerCommandes();
                        }
                    });

                    actionPanel.add(validerBtn);
                    actionPanel.add(annulerBtn);
                }

                else if (statut == CommandeFournisseur.Statut.EN_COURS) {
                    JButton recevoirBtn = createModernButton("📦 Marquer comme Réceptionnée", SUCCESS_COLOR);

                    recevoirBtn.addActionListener(e -> {
                        if (recevoirCommande(idCommande)) {
                            detailsDialog.dispose();
                            chargerCommandes();
                        }
                    });

                    actionPanel.add(recevoirBtn);
                }

                else if (statut == CommandeFournisseur.Statut.RECUE) {
                    JLabel infoLabel = new JLabel("✅ Commande terminée - Aucune action possible");
                    infoLabel.setForeground(SUCCESS_COLOR);
                    infoLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
                    actionPanel.add(infoLabel);
                }

                else if (statut == CommandeFournisseur.Statut.ANNULEE) {
                    JButton reactiverBtn = createModernButton("↪️ Remettre en attente", SECONDARY_BTN);
                    JButton supprimerBtn = createModernButton("🗑️ Supprimer définitivement", DANGER_COLOR);

                    reactiverBtn.addActionListener(e -> {
                        if (reactiverCommande(idCommande)) {
                            detailsDialog.dispose();
                            chargerCommandes();
                        }
                    });

                    supprimerBtn.addActionListener(e -> {
                        if (supprimerCommande(idCommande)) {
                            detailsDialog.dispose();
                            chargerCommandes();
                        }
                    });

                    actionPanel.add(reactiverBtn);
                    actionPanel.add(supprimerBtn);
                }

                JButton fermerBtn = createModernButton("Fermer", new Color(120, 120, 120));
                fermerBtn.addActionListener(e -> detailsDialog.dispose());
                actionPanel.add(fermerBtn);

                mainPanel.add(infoGeneralPanel, BorderLayout.NORTH);
                mainPanel.add(articlesPanel, BorderLayout.CENTER);
                mainPanel.add(actionPanel, BorderLayout.SOUTH);

                detailsDialog.add(mainPanel);
                detailsDialog.setVisible(true);
            }
        } catch (Exception e) {
            showErrorDialog("Erreur lors de l'affichage des détails: " + e.getMessage());
        }
    }
    private List<LigneCommande> getLignesCommandeSansDoublons(int idCommande) {
        try {
            List<LigneCommande> toutesLignes = ligneCommandeDAO.getLignesByCommande(idCommande);

            if (toutesLignes == null || toutesLignes.isEmpty()) {
                return new ArrayList<>();
            }

            Map<Integer, LigneCommande> lignesParLivre = new LinkedHashMap<>();

            for (LigneCommande ligne : toutesLignes) {
                if (ligne != null && ligne.getLivre() != null) {
                    int livreId = ligne.getLivre().getIdLivre();

                    if (lignesParLivre.containsKey(livreId)) {

                        LigneCommande ligneExistante = lignesParLivre.get(livreId);
                        int nouvelleQuantite = ligneExistante.getQuantite() + ligne.getQuantite();
                        ligneExistante.setQuantite(nouvelleQuantite);
                    } else {

                        lignesParLivre.put(livreId, ligne);
                    }
                }
            }

            return new ArrayList<>(lignesParLivre.values());
        } catch (Exception e) {
            System.err.println("Erreur dans getLignesCommandeSansDoublons: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    private boolean reactiverCommande(int idCommande) {
        try {
            Optional<CommandeFournisseur> commandeOpt = commandeDAO.get(idCommande);
            if (commandeOpt.isPresent()) {
                CommandeFournisseur commande = commandeOpt.get();

                if (commande.getStatut() != CommandeFournisseur.Statut.ANNULEE) {
                    showErrorDialog("Seules les commandes annulées peuvent être réactivées");
                    return false;
                }

                int confirmation = JOptionPane.showConfirmDialog(
                        parentFrame,
                        "Voulez-vous remettre cette commande en attente ?\n\n" +
                                "Commande #" + idCommande + "\n" +
                                "Fournisseur: " + commande.getFournisseur().getNom() + "\n" +
                                "La commande redeviendra 'En Attente'",
                        "Réactivation de commande",
                        JOptionPane.YES_NO_OPTION
                );

                if (confirmation == JOptionPane.YES_OPTION) {
                    commande.setStatut(CommandeFournisseur.Statut.EN_ATTENTE);
                    if (commandeDAO.update(commande)) {
                        showSuccessDialog("Commande #" + idCommande + " remise en attente");
                        chargerCommandes();
                        return true;
                    }
                }
            }
            return false;
        } catch (Exception e) {
            showErrorDialog("Erreur lors de la réactivation: " + e.getMessage());
            return false;
        }
    }
    private boolean validerCommande(int idCommande) {
        try {
            Optional<CommandeFournisseur> commandeOpt = commandeDAO.get(idCommande);
            if (commandeOpt.isPresent()) {
                CommandeFournisseur commande = commandeOpt.get();

                if (commande.getStatut() != CommandeFournisseur.Statut.EN_ATTENTE) {
                    showErrorDialog("Seules les commandes 'En Attente' peuvent être validées");
                    return false;
                }

                List<LigneCommande> lignes = ligneCommandeDAO.getByCommande(idCommande);
                if (lignes.isEmpty()) {
                    showErrorDialog("Impossible de valider une commande vide");
                    return false;
                }

                int confirmation = JOptionPane.showConfirmDialog(
                        parentFrame,
                        "Voulez-vous valider cette commande et la passer en statut 'En Cours' ?\n\n" +
                                "Cette action enverra la commande au fournisseur.",
                        "✅ Validation de commande",
                        JOptionPane.YES_NO_OPTION
                );

                if (confirmation == JOptionPane.YES_OPTION) {
                    commande.setStatut(CommandeFournisseur.Statut.EN_COURS);
                    if (commandeDAO.update(commande)) {
                        showSuccessDialog("Commande #" + idCommande + " validée avec succès !\nStatut: 🚚 En Cours");
                        chargerCommandes();
                        return true;
                    }
                }
            }
            return false;
        } catch (Exception e) {
            showErrorDialog("Erreur lors de la validation: " + e.getMessage());
            return false;
        }
    }

    private boolean recevoirCommande(int idCommande) {
        try {
            Optional<CommandeFournisseur> commandeOpt = commandeDAO.get(idCommande);
            if (commandeOpt.isPresent()) {
                CommandeFournisseur commande = commandeOpt.get();

                if (commande.getStatut() != CommandeFournisseur.Statut.EN_COURS) {
                    showErrorDialog("Seules les commandes 'En Cours' peuvent être réceptionnées. Statut actuel: " + commande.getStatut());
                    return false;
                }

                List<LigneCommande> lignes = ligneCommandeDAO.getByCommande(idCommande);

                // Vérifier d'abord que tous les livres ont leurs fournisseurs
                for (LigneCommande ligne : lignes) {
                    Livre livre = ligne.getLivre();
                    if (livre == null) {
                        showErrorDialog("Erreur: Livre non trouvé dans la ligne de commande");
                        return false;
                    }

                    // Recharger le livre avec ses informations complètes
                    Optional<Livre> livreCompletOpt = livreDAO.get(livre.getIdLivre());
                    if (livreCompletOpt.isEmpty()) {
                        showErrorDialog("Erreur: Impossible de charger le livre ID " + livre.getIdLivre());
                        return false;
                    }

                    Livre livreComplet = livreCompletOpt.get();


                    if (livreComplet.getFournisseur() == null) {
                        System.err.println("⚠️ ATTENTION: Livre " + livreComplet.getIdLivre() + " n'a pas de fournisseur!");

                        // Si la commande a un fournisseur, l'assigner au livre
                        if (commande.getFournisseur() != null) {
                            livreComplet.setFournisseur(commande.getFournisseur());

                        } else {
                            showErrorDialog("Erreur critique: Le livre " + livreComplet.getTitre() +
                                    " n'a pas de fournisseur et la commande non plus!");
                            return false;
                        }
                    }

                    ligne.setLivre(livreComplet);
                }

                StringBuilder resume = new StringBuilder();
                resume.append("📦 RÉCEPTION DE COMMANDE\n\n");
                resume.append("Commande #").append(idCommande).append("\n");
                resume.append("Fournisseur: ").append(commande.getFournisseur().getNom()).append("\n\n");
                resume.append("Articles à recevoir:\n");

                for (LigneCommande ligne : lignes) {
                    resume.append("• ").append(ligne.getLivre().getTitre())
                            .append(" : +").append(ligne.getQuantite()).append(" unités\n");
                }

                resume.append("\n✅ Le stock sera mis à jour automatiquement.");

                int confirmation = JOptionPane.showConfirmDialog(
                        parentFrame,
                        resume.toString(),
                        "📦 Confirmation de réception",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );

                if (confirmation == JOptionPane.YES_OPTION) {

                    for (LigneCommande ligne : lignes) {
                        Livre livre = ligne.getLivre();
                        int nouvelleQuantite = livre.getQuantite() + ligne.getQuantite();
                        livre.setQuantite(nouvelleQuantite);

                        // Mettre à jour l'état du stock
                        if (nouvelleQuantite > 0) {
                            livre.setEtatStock(Livre.EtatStock.EN_STOCK);
                        } else {
                            livre.setEtatStock(Livre.EtatStock.EPUISE);
                        }

                        // DEBUG : Vérifier le fournisseur avant la mise à jour

                        // Sauvegarder les modifications du livre
                        boolean updateSuccess = livreDAO.update(livre);
                        if (!updateSuccess) {
                            showErrorDialog("Erreur lors de la mise à jour du livre: " + livre.getTitre());
                            return false;
                        }
                    }

                    // Changer le statut de la commande vers RECUE
                    commande.setStatut(CommandeFournisseur.Statut.RECUE);
                    if (commandeDAO.update(commande)) {
                        showSuccessDialog("✅ Commande #" + idCommande + " réceptionnée !\n\n" +
                                "📚 Stock mis à jour avec succès");
                        chargerCommandes();
                        return true;
                    } else {
                        showErrorDialog("Erreur lors de la mise à jour du statut de la commande");
                        return false;
                    }
                }
            } else {
                showErrorDialog("Commande non trouvée");
            }
            return false;
        } catch (Exception e) {
            showErrorDialog("Erreur lors de la réception: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private boolean annulerCommande(int idCommande) {
        try {
            Optional<CommandeFournisseur> commandeOpt = commandeDAO.get(idCommande);
            if (commandeOpt.isPresent()) {
                CommandeFournisseur commande = commandeOpt.get();

                // SEULEMENT POSSIBLE SI EN ATTENTE
                if (commande.getStatut() != CommandeFournisseur.Statut.EN_ATTENTE) {
                    showErrorDialog("Impossible d'annuler cette commande.\n\n" +
                            "Seules les commandes 'En Attente' peuvent être annulées.\n" +
                            "Statut actuel: " + getStatutFormatted(commande.getStatut()));
                    return false;
                }

                int confirmation = JOptionPane.showConfirmDialog(
                        parentFrame,
                        "❌ ANNULATION DE COMMANDE\n\n" +
                                "Commande #" + idCommande + "\n" +
                                "Fournisseur: " + commande.getFournisseur().getNom() + "\n" +
                                "Statut: ⏳ En Attente\n\n" +
                                "Êtes-vous sûr de vouloir annuler cette commande ?",
                        "Confirmation d'annulation",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                );

                if (confirmation == JOptionPane.YES_OPTION) {
                    commande.setStatut(CommandeFournisseur.Statut.ANNULEE);
                    if (commandeDAO.update(commande)) {
                        showSuccessDialog("Commande #" + idCommande + " annulée avec succès");
                        chargerCommandes();
                        return true;
                    }
                }
            }
            return false;
        } catch (Exception e) {
            showErrorDialog("Erreur lors de l'annulation: " + e.getMessage());
            return false;
        }
    }

    private boolean supprimerCommande(int idCommande) {
        try {
            Optional<CommandeFournisseur> commandeOpt = commandeDAO.get(idCommande);
            if (commandeOpt.isPresent()) {
                CommandeFournisseur commande = commandeOpt.get();

                // SEULEMENT POSSIBLE SI ANNULEE
                if (commande.getStatut() != CommandeFournisseur.Statut.ANNULEE) {
                    showErrorDialog("Impossible de supprimer cette commande.\n\n" +
                            "Seules les commandes 'Annulée' peuvent être supprimées.\n" +
                            "Statut actuel: " + getStatutFormatted(commande.getStatut()) + "\n\n" +
                            "Pour supprimer, vous devez d'abord annuler la commande.");
                    return false;
                }

                int confirmation = JOptionPane.showConfirmDialog(
                        parentFrame,
                        "⚠️  SUPPRESSION DÉFINITIVE\n\n" +
                                "Êtes-vous sûr de vouloir supprimer définitivement cette commande ?\n" +
                                "Commande #" + idCommande + " - " + commande.getFournisseur().getNom() + "\n" +
                                "Statut: ❌ Annulée\n\n" +
                                "Cette action ne peut pas être annulée !",
                        "🗑️ Confirmation de suppression",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.ERROR_MESSAGE
                );

                if (confirmation == JOptionPane.YES_OPTION) {
                    // Supprimer d'abord les lignes de commande
                    List<LigneCommande> lignes = ligneCommandeDAO.getByCommande(idCommande);
                    for (LigneCommande ligne : lignes) {
                        ligneCommandeDAO.delete(ligne.getIdLigne());
                    }

                    // Puis supprimer la commande
                    if (commandeDAO.delete(commande)) {
                        showSuccessDialog("Commande #" + idCommande + " supprimée définitivement");
                        chargerCommandes();
                        return true;
                    }
                }
            }
            return false;
        } catch (Exception e) {
            showErrorDialog("Erreur lors de la suppression: " + e.getMessage());
            return false;
        }
    }

    // ===== MÉTHODES UTILITAIRES =====

    private void chargerCommandes() {
        try {
            commandesTableModel.setRowCount(0); // Vider le tableau

            List<CommandeFournisseur> commandes = commandeDAO.getAll();

            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

            for (CommandeFournisseur commande : commandes) {
                // Calculer le montant total si nécessaire
                double montantTotal = 0.0;
                if (commande.getLigneCommandes() != null) {
                    for (LigneCommande ligne : commande.getLigneCommandes()) {
                        montantTotal += ligne.getQuantite() * ligne.getPrixAchat();
                    }
                }

                commandesTableModel.addRow(new Object[]{
                        commande.getIdCommande(),
                        commande.getFournisseur().getNom() + " " + commande.getFournisseur().getPrenom(),
                        dateFormat.format(commande.getDateCommande()),
                        getStatutFormatted(commande.getStatut()),
                        String.format("%.2f", montantTotal),
                        "👁️ Voir"
                });
            }


        } catch (Exception e) {
            System.err.println("Erreur chargement commandes: " + e.getMessage());
            showErrorDialog("Erreur chargement: " + e.getMessage());
        }
    }

    private void chargerFournisseursDansTable(DefaultTableModel model) {
        model.setRowCount(0);
        List<Fournisseur> fournisseurs = fournisseurService.getAllFournisseurs();

        for (Fournisseur fournisseur : fournisseurs) {
            model.addRow(new Object[]{
                    fournisseur.getIdFournisseur(),
                    fournisseur.getNom(),
                    fournisseur.getPrenom(),
                    fournisseur.getEmail(),
                    fournisseur.getSpecialite().name()
            });
        }
    }

    private boolean verifierCommandeEnAttente() {
        try {
            List<CommandeFournisseur> commandesEnAttente = commandeDAO.getByStatut("EN_ATTENTE");
            if (!commandesEnAttente.isEmpty()) {
                CommandeFournisseur commande = commandesEnAttente.get(0);
                showErrorDialog("❌ Une commande est déjà en attente de validation.\n\n" +
                        "Commande #" + commande.getIdCommande() +
                        " - " + commande.getFournisseur().getNom() +
                        "\nDate: " + new SimpleDateFormat("dd/MM/yyyy").format(commande.getDateCommande()) +
                        "\nArticles: " + commande.getLigneCommandes().size() +
                        "\n\nVeuillez valider ou annuler cette commande avant d'en créer une nouvelle.");
                return true;
            }
            return false;
        } catch (Exception e) {
            showErrorDialog("Erreur lors de la vérification des commandes: " + e.getMessage());
            return true;
        }
    }

    private boolean verifierCompatibiliteCategories(Fournisseur fournisseur, Livre livre) {
        for (Livre.Categorie categorie : livre.getCategories()) {
            if (fournisseur.peutFournirCategorie(categorie)) {
                return true;
            }
        }
        return false;
    }

    private Livre trouverLivreParTitre(String titre) {
        List<Livre> tousLivres = livreDAO.getAll();
        for (Livre livre : tousLivres) {
            if (livre.getTitre().equals(titre)) {
                return livre;
            }
        }
        return null;
    }

    private void calculerResumeCommande(DefaultTableModel model, JLabel nbLivresLabel,
                                        JLabel totalArticlesLabel, JLabel montantTotalLabel) {

        int nbLivresSelectionnes = 0;
        int totalArticles = 0;
        double montantTotal = 0.0;

        for (int i = 0; i < model.getRowCount(); i++) {
            Object selectObj = model.getValueAt(i, 0);
            Boolean estSelectionne = (selectObj instanceof Boolean) ? (Boolean) selectObj : false;

            if (estSelectionne != null && estSelectionne) {
                nbLivresSelectionnes++;

                String quantiteStr = (String) model.getValueAt(i, 6);
                String prixStr = (String) model.getValueAt(i, 5);

                if (quantiteStr != null && prixStr != null) {
                    try {
                        // Nettoyer les chaînes
                        String quantiteNettoyee = quantiteStr.replace(",", ".").trim();
                        String prixNettoye = prixStr.replace(",", ".").trim();

                        // Si quantité vide, mettre 0
                        if (quantiteNettoyee.isEmpty()) {
                            quantiteNettoyee = "0";
                        }

                        double quantite = Double.parseDouble(quantiteNettoyee);
                        double prix = Double.parseDouble(prixNettoye);

                        if (quantite > 0) {
                            totalArticles += (int) Math.round(quantite);
                            montantTotal += quantite * prix;
                        }
                    } catch (NumberFormatException e) {
                        // Ignorer les lignes avec format invalide
                        System.err.println("Format invalide à la ligne " + i + ": q=" + quantiteStr + ", p=" + prixStr);
                    }
                }
            }
        }

        // Mettre à jour les labels
        nbLivresLabel.setText("Livres sélectionnés: " + nbLivresSelectionnes);
        totalArticlesLabel.setText("Total articles: " + totalArticles);
        montantTotalLabel.setText(String.format("Montant total: %.2f DA", montantTotal));
    }

    private double calculerMontantTotalFromModel(DefaultTableModel model) {
        double total = 0.0;
        for (int i = 0; i < model.getRowCount(); i++) {
            Boolean estSelectionne = (Boolean) model.getValueAt(i, 0);
            if (estSelectionne != null && estSelectionne) {
                try {
                    String quantiteStr = (String) model.getValueAt(i, 6);
                    String prixStr = (String) model.getValueAt(i, 5);

                    String quantiteNettoyee = quantiteStr.replace(",", ".");
                    String prixNettoye = prixStr.replace(",", ".");

                    double quantite = Double.parseDouble(quantiteNettoyee);
                    double prix = Double.parseDouble(prixNettoye);

                    if (quantite > 0) {
                        total += quantite * prix;
                    }
                } catch (NumberFormatException e) {

                }
            }
        }
        return total;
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

    private void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(parentFrame, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccessDialog(String message) {
        JOptionPane.showMessageDialog(parentFrame, message, "Succès", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showInfoDialog(String message) {
        JOptionPane.showMessageDialog(parentFrame, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    // ===== CLASSES INTERNES =====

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

    class CommandeButtonEditor extends DefaultCellEditor {
        private JButton button;
        private boolean isPushed;
        private JTable table;

        public CommandeButtonEditor(JCheckBox checkBox) {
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
            button.setText(value != null ? value.toString() : "");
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
                        Object idObj = table.getValueAt(row, 0);
                        if (idObj instanceof Integer) {
                            int idCommande = (Integer) idObj;

                            SwingUtilities.invokeLater(() -> {
                                try {
                                    showDetailsCommande(idCommande);
                                    chargerCommandes();
                                } catch (Exception e) {
                                    showErrorDialog("Erreur lors du traitement: " + e.getMessage());
                                }
                            });
                        }
                    } catch (Exception e) {
                        showErrorDialog("Erreur: " + e.getMessage());
                    }
                }
            }
            isPushed = false;
            return button.getText();
        }

        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }

        protected void fireEditingStopped() {
            super.fireEditingStopped();
        }
    }
}