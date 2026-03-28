package view.panels;

import DAO.FournisseurDAO;
import DAO.LivreDAO;
import model.Livre;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class ConsultationStockPanel extends JPanel {
    private LivreDAO livreDAO;
    private JTable stockTable;
    private DefaultTableModel tableModel;
    private FournisseurDAO fournisseurDAO;

    public ConsultationStockPanel() {
        // Initialiser FournisseurDAO avant de l'injecter dans LivreDAO
        this.fournisseurDAO = new FournisseurDAO();
        this.livreDAO = new LivreDAO(fournisseurDAO);
        initializeUI();
        loadStockData();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(250, 245, 240));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Panel d'en-tête
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(250, 245, 240));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // Titre avec icône
        JLabel titleLabel = new JLabel("📦 Consultation du Stock");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(139, 69, 19));

        // Bouton Actualiser - CORRIGÉ pour avoir la bonne couleur
        JButton actualiserBtn = createModernButton("🔄 Actualiser");
        actualiserBtn.addActionListener(e -> loadStockData());

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(actualiserBtn, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Table panel
        add(createTablePanel(), BorderLayout.CENTER);
    }

    private JButton createModernButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color buttonColor = new Color(160, 120, 80); // Couleur beige/marron

                if (getModel().isPressed()) {
                    g2d.setColor(buttonColor.darker());
                } else if (getModel().isRollover()) {
                    g2d.setColor(buttonColor.brighter());
                } else {
                    g2d.setColor(buttonColor);
                }
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                super.paintComponent(g);
            }
        };

        button.setForeground(Color.WHITE); // Texte en blanc
        button.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setContentAreaFilled(false); // IMPORTANT: false pour utiliser paintComponent
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(250, 245, 240));

        // Colonnes du tableau
        String[] columns = {"Titre", "Auteur", "Quantité", "État Stock", "Prix Vente (DA)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        stockTable = new JTable(tableModel);
        customizeStockTable();

        JScrollPane scrollPane = new JScrollPane(stockTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(220, 195, 170)),
                "Détail du Stock"
        ));
        scrollPane.getViewport().setBackground(new Color(255, 250, 245));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void customizeStockTable() {
        stockTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        stockTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        stockTable.setRowHeight(35);
        stockTable.setFillsViewportHeight(true);
        stockTable.setShowGrid(false);

        // En-tête du tableau
        JTableHeader header = stockTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(245, 235, 225));
        header.setForeground(new Color(60, 45, 30));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(220, 195, 170)));
        header.setReorderingAllowed(false);

        // Centrer le texte dans l'en-tête
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setHorizontalAlignment(JLabel.CENTER);
        stockTable.getTableHeader().setDefaultRenderer(headerRenderer);

        // Colorer les lignes selon l'état du stock
        stockTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (!isSelected) {
                    // Alternance de couleurs pour les lignes
                    if (row % 2 == 0) {
                        c.setBackground(new Color(255, 250, 245));
                    } else {
                        c.setBackground(new Color(245, 235, 225));
                    }

                    // Coloration spéciale pour la colonne État Stock
                    if (column == 3) {
                        String etatStock = value != null ? value.toString() : "";
                        JLabel label = (JLabel) c;

                        if (etatStock.contains("En stock")) {
                            label.setForeground(new Color(76, 153, 0));
                            label.setFont(new Font("Segoe UI", Font.BOLD, 12));
                        } else if (etatStock.contains("Stock faible")) {
                            label.setForeground(new Color(204, 102, 0));
                            label.setFont(new Font("Segoe UI", Font.BOLD, 12));
                        } else if (etatStock.contains("En commande")) {
                            label.setForeground(new Color(74, 107, 136));
                            label.setFont(new Font("Segoe UI", Font.BOLD, 12));
                        } else if (etatStock.contains("Épuisé")) {
                            label.setForeground(new Color(153, 0, 0));
                            label.setFont(new Font("Segoe UI", Font.BOLD, 12));
                        } else {
                            label.setForeground(new Color(60, 45, 30));
                        }
                    } else {
                        c.setForeground(new Color(60, 45, 30));
                    }
                }

                // Centrer le contenu de toutes les colonnes
                ((JLabel) c).setHorizontalAlignment(JLabel.CENTER);

                return c;
            }
        });

        // Largeur des colonnes
        stockTable.getColumnModel().getColumn(0).setPreferredWidth(250);
        stockTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        stockTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        stockTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        stockTable.getColumnModel().getColumn(4).setPreferredWidth(100);
    }

    private void loadStockData() {
        tableModel.setRowCount(0);
        List<Livre> livres = livreDAO.getAll();

        for (Livre livre : livres) {
            String etatStock = getEtatStockText(livre.getEtatStock());
            Object[] row = {
                    livre.getTitre(),
                    livre.getAuteur(),
                    livre.getQuantite(),
                    etatStock,
                    String.format("%.2f DA", livre.getPrixVente())
            };
            tableModel.addRow(row);
        }
    }

    private String getEtatStockText(Livre.EtatStock etatStock) {
        if (etatStock == null) {
            return "Inconnu";
        }
        switch (etatStock) {
            case EN_STOCK: return "En stock";
            case EN_COMMANDE: return "En commande";
            case EPUISE: return "Épuisé";
            default: return "Inconnu";
        }
    }
}