package view;

import DAO.LigneVenteDAO;
import DAO.*;
import service.AuthentificationService;
import javax.swing.*;
import java.awt.*;

public class ApplicationAccueil extends JFrame {
    private  LivreDAO livreDAO;
    private AuthentificationService authService;
    private VenteDAO venteDAO;
    private LigneVenteDAO ligneVenteDAO;
    private Image backgroundImage;


    private final Color GLASS_COLOR = new Color(255, 255, 255, 25);
    private final Color GLASS_BORDER = new Color(255, 255, 255, 50);
    private final Color ACCENT_COLOR = new Color(139, 69, 19);
    private final Color SECONDARY_ACCENT = new Color(160, 120, 80);
    private final Color LIGHT_BROWN = new Color(210, 180, 140);
    private final Color TEXT_WHITE = new Color(255, 255, 255);
    private final Color TEXT_LIGHT = new Color(200, 220, 255);

    public ApplicationAccueil() {
        this.authService = new AuthentificationService();
        loadBackgroundImage();
        initializeUI();
    }
    private void loadBackgroundImage() {
        try {
            java.net.URL imageUrl = getClass().getResource("/images/k.jpg");
            if (imageUrl != null) {
                backgroundImage = new ImageIcon(imageUrl).getImage();
            }
        } catch (Exception e) {
            System.out.println("Erreur chargement image: " + e.getMessage());
        }
    }
    private void initializeUI() {
        setTitle("Book Store  ");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (backgroundImage != null) {

                    g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                }


                g2d.setColor(new Color(10, 15, 30, 100));
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new BorderLayout());


        mainPanel.add(createModernHeader(), BorderLayout.NORTH);


        mainPanel.add(createScrollableContent(), BorderLayout.CENTER);


        mainPanel.add(createModernFooter(), BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createModernHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Fond glassmorphism
                g2d.setColor(GLASS_COLOR);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 0, 0);

                // Bordure subtile
                g2d.setColor(GLASS_BORDER);
                g2d.setStroke(new BasicStroke(1));
                g2d.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 0, 0);
            }
        };
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(25, 50, 25, 50));
        header.setPreferredSize(new Dimension(getWidth(), 100));

        // Titre principal avec glow
        JLabel title = new JLabel("BOOK STORE ");
        title.setFont(new Font("Arial", Font.BOLD, 36));
        title.setForeground(TEXT_WHITE);
        title.setHorizontalAlignment(SwingConstants.CENTER);

        header.add(title, BorderLayout.CENTER);
        return header;
    }

    private JScrollPane createScrollableContent() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(30, 50, 50, 50));


        content.add(createWelcomeSection());

        // Espacement
        content.add(Box.createRigidArea(new Dimension(0, 40)));


        // ScrollPane avec style personnalisé
        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        // Personnalisation de la barre de défilement
        scrollPane.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(255, 255, 255, 80);
                this.trackColor = new Color(255, 255, 255, 20);
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createInvisibleButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createInvisibleButton();
            }

            private JButton createInvisibleButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));
                return button;
            }
        });

        return scrollPane;
    }

    private JPanel createWelcomeSection() {
        JPanel welcomePanel = new JPanel(new GridBagLayout());
        welcomePanel.setOpaque(false);
        welcomePanel.setMaximumSize(new Dimension(1000, 400));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(15, 0, 15, 0); // Espacement initial

        // Icône principale
        JLabel mainIcon = new JLabel("📖") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Effet de glow autour de l'icône
                g2d.setColor(new Color(255, 255, 255, 30));
                g2d.fillOval(-10, -10, getWidth()+20, getHeight()+20);

                super.paintComponent(g);
            }
        };
        mainIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 120));
        mainIcon.setForeground(TEXT_WHITE);
        welcomePanel.add(mainIcon, gbc);

        // Titre principal
        JLabel welcome = new JLabel("BIENVENUE AU BOOK STORE");
        welcome.setFont(new Font("Arial", Font.BOLD, 25));
        welcome.setForeground(TEXT_WHITE);
        welcomePanel.add(welcome, gbc);

        // Sous-titre
        JLabel subtitle = new JLabel("Le futur de votre librairie commence ici  " );
        subtitle.setFont(new Font("Serif", Font.BOLD, 25));
        subtitle.setForeground(TEXT_WHITE);
        welcomePanel.add(subtitle, gbc);

        gbc.insets = new Insets(20, 0, 20, 0); // Réduit de 20px l'espace au-dessus du bouton
        welcomePanel.add(Box.createVerticalStrut(10), gbc); // Réduit aussi cet espace

        // Bouton principal - Positionné plus haut
        JButton loginBtn = createNeonButton("Se Connecter");
        loginBtn.addActionListener(e -> openLoginWindow());
        gbc.insets = new Insets(10, 0, 0, 0); // Espacement réduit autour du bouton
        welcomePanel.add(loginBtn, gbc);

        return welcomePanel;
    }





    private JButton createNeonButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (getModel().isRollover()) {
                    // Effet survol - marron intense
                    g2d.setColor(new Color(139, 69, 19, 100));
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);

                    g2d.setColor(ACCENT_COLOR); // Marron
                    g2d.setStroke(new BasicStroke(3));
                    g2d.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, 30, 30);
                } else {
                    // État normal - glass avec bordure marron
                    g2d.setColor(GLASS_COLOR);
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);

                    g2d.setColor(ACCENT_COLOR); // Marron
                    g2d.setStroke(new BasicStroke(2));
                    g2d.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, 30, 30);
                }

                super.paintComponent(g);
            }
        };

        button.setForeground(TEXT_WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 18));
        button.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(300, 65));

        return button;
    }

    private JPanel createModernFooter() {
        JPanel footer = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2d.setColor(GLASS_COLOR);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 0, 0);
            }
        };
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(15, 50, 15, 50));
        footer.setPreferredSize(new Dimension(getWidth(), 70));

        JLabel copyright = new JLabel("© 2025 Book Store.Tous droits reserves  ");
        copyright.setFont(new Font("Arial", Font.PLAIN, 12));
        copyright.setForeground(TEXT_LIGHT);

        JLabel version = new JLabel("v2.0.1 ");
        version.setFont(new Font("Arial", Font.BOLD, 11));
        version.setForeground(ACCENT_COLOR);

        footer.add(copyright, BorderLayout.WEST);
        footer.add(version, BorderLayout.EAST);

        return footer;
    }

    private void openLoginWindow() {
        SwingUtilities.invokeLater(() -> {
            new LoginFrame(authService, this).setVisible(true);
            this.setVisible(false);
        });
    }

    public void showMainWindow() {
        SwingUtilities.invokeLater(() -> {
            this.setVisible(true);
            this.toFront();
            this.repaint();
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                System.setProperty("awt.useSystemAAFontSettings", "on");
                System.setProperty("swing.aatext", "true");
            } catch (Exception e) {
                e.printStackTrace();
            }
            new ApplicationAccueil().setVisible(true);
        });
    }

}