package view;

import service.AuthentificationService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import model.Role;

public class LoginFrame extends JFrame {
    private AuthentificationService authService;
    private ApplicationAccueil mainApp;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private Image backgroundImage;
    private JLayeredPane layeredPane;


    private final Color GLASS_COLOR = new Color(255, 255, 255, 35);
    private final Color GLASS_BORDER = new Color(255, 255, 255, 80);
    private final Color ACCENT_COLOR = new Color(160, 120, 80);     // Vert forêt #2E8B57
    private final Color SECONDARY_ACCENT =  new Color(210, 180, 140);// Vert émeraude #10B981
    private final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private final Color ERROR_COLOR = new Color(231, 76, 60);
    private final Color TEXT_WHITE = new Color(255, 255, 255);
    private final Color TEXT_LIGHT = new Color(200, 220, 255);

    public LoginFrame(AuthentificationService authService, ApplicationAccueil mainApp) {
        this.authService = authService;
        this.mainApp = mainApp;
        loadBackgroundImage();
        initializeUI();
    }

    private void loadBackgroundImage() {
        try {
            java.net.URL imageUrl = getClass().getResource("/images/whis.jpg");
            if (imageUrl != null) {
                backgroundImage = new ImageIcon(imageUrl).getImage();
            }
        } catch (Exception e) {
            System.out.println("Erreur chargement image de fond: " + e.getMessage());
        }
    }

    private void initializeUI() {
        setTitle("Book Store Manager - Connexion Premium");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setResizable(false);

        // Utiliser JLayeredPane avec layout null pour le positionnement absolu
        layeredPane = new JLayeredPane();
        layeredPane.setLayout(null);

        // Panel principal avec effets avancés
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                if (backgroundImage != null) {
                    g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                } else {
                    GradientPaint gradient = new GradientPaint(0, 0, new Color(10, 20, 40),
                            getWidth(), getHeight(), new Color(30, 50, 80));
                    g2d.setPaint(gradient);
                    g2d.fillRect(0, 0, getWidth(), getHeight());
                }

                g2d.setColor(new Color(10, 15, 30, 160));
                g2d.fillRect(0, 0, getWidth(), getHeight());
                drawLightEffects(g2d);
            }

            private void drawLightEffects(Graphics2D g2d) {
                RadialGradientPaint light1 = new RadialGradientPaint(
                        new Point(getWidth()/3, getHeight()/4),
                        getWidth()/4,
                        new float[]{0.0f, 0.7f},
                        new Color[]{new Color(255, 255, 255, 15), new Color(255, 255, 255, 0)}
                );
                g2d.setPaint(light1);
                g2d.fillRect(0, 0, getWidth(), getHeight());

                RadialGradientPaint light2 = new RadialGradientPaint(
                        new Point(getWidth()*2/3, getHeight()*3/4),
                        getWidth()/3,
                        new float[]{0.0f, 0.8f},
                        new Color[]{new Color(100, 180, 255, 10), new Color(100, 180, 255, 0)}
                );
                g2d.setPaint(light2);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new GridBagLayout());
        mainPanel.setBounds(0, 0, getWidth(), getHeight());

        // Panel de login glassmorphism
        JPanel loginPanel = createGlassLoginPanel();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(loginPanel, gbc);

        layeredPane.add(mainPanel, JLayeredPane.DEFAULT_LAYER);
        add(layeredPane);
        getRootPane().setDefaultButton(createLoginButton());
    }

    private JPanel createGlassLoginPanel() {
        JPanel loginPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2d.setColor(GLASS_COLOR);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 40, 40);

                g2d.setColor(GLASS_BORDER);
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, 40, 40);

                GradientPaint reflection = new GradientPaint(
                        0, 0, new Color(255, 255, 255, 60),
                        0, getHeight()/3, new Color(255, 255, 255, 0)
                );
                g2d.setPaint(reflection);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight()/3, 40, 40);
            }
        };

        loginPanel.setLayout(new BorderLayout());
        loginPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        loginPanel.setPreferredSize(new Dimension(500, 600)); // Augmenté la taille
        loginPanel.setOpaque(false);

        // Panel principal pour le contenu
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);

        // Icône avec effet de glow - CENTRÉ
        JLabel iconLabel = new JLabel("🔐");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 50));
        iconLabel.setForeground(TEXT_WHITE);
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        iconLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // Titre principal - CENTRÉ
        JLabel titleLabel = new JLabel("CONNEXION");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 34));
        titleLabel.setForeground(TEXT_WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));

        // Sous-titre - CENTRÉ
        JLabel subtitleLabel = new JLabel("Accédez à votre espace personnel");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        subtitleLabel.setForeground(TEXT_LIGHT);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 40, 0));

        // Panel pour les champs de saisie
        JPanel fieldsPanel = new JPanel();
        fieldsPanel.setLayout(new BoxLayout(fieldsPanel, BoxLayout.Y_AXIS));
        fieldsPanel.setOpaque(false);
        fieldsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);


        JPanel userPanel = new JPanel(new BorderLayout());
        userPanel.setOpaque(false);
        userPanel.setMaximumSize(new Dimension(400, 70));

        JLabel userLabel = new JLabel("Nom d'utilisateur");
        userLabel.setFont(new Font("Arial", Font.BOLD, 14));
        userLabel.setForeground(TEXT_LIGHT);
        userLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        usernameField = createGlassTextField();
        usernameField.setMaximumSize(new Dimension(400, 50));

        userPanel.add(userLabel, BorderLayout.NORTH);
        userPanel.add(usernameField, BorderLayout.CENTER);

        Component space1 = Box.createRigidArea(new Dimension(0, 20));

        // ========== CHAMP MOT DE PASSE ==========
        JPanel passPanel = new JPanel(new BorderLayout());
        passPanel.setOpaque(false);
        passPanel.setMaximumSize(new Dimension(400, 70));

        JLabel passLabel = new JLabel("Mot de passe");
        passLabel.setFont(new Font("Arial", Font.BOLD, 14));
        passLabel.setForeground(TEXT_LIGHT);
        passLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        // Panel pour le champ mot de passe avec bouton œil
        JPanel passwordFieldPanel = new JPanel(new BorderLayout());
        passwordFieldPanel.setOpaque(false);
        passwordFieldPanel.setMaximumSize(new Dimension(400, 50));

        passwordField = createGlassPasswordField();

        // Bouton pour afficher/masquer le mot de passe
        JButton togglePasswordBtn = new JButton("👁");
        togglePasswordBtn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        togglePasswordBtn.setForeground(TEXT_LIGHT);
        togglePasswordBtn.setContentAreaFilled(false);
        togglePasswordBtn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        togglePasswordBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        togglePasswordBtn.setFocusPainted(false);

        togglePasswordBtn.addActionListener(e -> {
            if (passwordField.getEchoChar() == '•') {
                passwordField.setEchoChar((char)0); // Afficher
                togglePasswordBtn.setText("👁‍🗨");
            } else {
                passwordField.setEchoChar('•'); // Masquer
                togglePasswordBtn.setText("👁");
            }
        });

        passwordFieldPanel.add(passwordField, BorderLayout.CENTER);
        passwordFieldPanel.add(togglePasswordBtn, BorderLayout.EAST);

        passPanel.add(passLabel, BorderLayout.NORTH);
        passPanel.add(passwordFieldPanel, BorderLayout.CENTER);

        Component space2 = Box.createRigidArea(new Dimension(0, 40));

        // ========== BOUTON CONNEXION ==========
        JButton loginButton = createLoginButton();
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(400, 60));

        Component space3 = Box.createRigidArea(new Dimension(0, 25));


        JButton backButton = createBackButton();
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        backButton.setMaximumSize(new Dimension(250, 45));


        fieldsPanel.add(userPanel);
        fieldsPanel.add(space1);
        fieldsPanel.add(passPanel);
        fieldsPanel.add(space2);
        fieldsPanel.add(loginButton);
        fieldsPanel.add(space3);
        fieldsPanel.add(backButton);

        contentPanel.add(iconLabel);
        contentPanel.add(titleLabel);
        contentPanel.add(subtitleLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        contentPanel.add(fieldsPanel);

        loginPanel.add(contentPanel, BorderLayout.CENTER);

        return loginPanel;
    }

    private JTextField createGlassTextField() {
        JTextField field = new JTextField(20);
        field.setFont(new Font("Arial", Font.PLAIN, 16));
        field.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        field.setOpaque(false);
        field.setForeground(TEXT_WHITE);
        field.setCaretColor(TEXT_WHITE);

        field.setText("votre_utilisateur");
        field.setForeground(new Color(200, 220, 255, 180));

        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (field.getText().equals("votre_utilisateur")) {
                    field.setText("");
                    field.setForeground(TEXT_WHITE);
                }
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (field.getText().isEmpty()) {
                    field.setText("votre_utilisateur");
                    field.setForeground(new Color(200, 220, 255, 180));
                }
            }
        });

        return field;
    }

    private JPasswordField createGlassPasswordField() {
        JPasswordField field = new JPasswordField(20);
        field.setFont(new Font("Arial", Font.PLAIN, 16));
        field.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        field.setOpaque(false);
        field.setForeground(TEXT_WHITE);
        field.setCaretColor(TEXT_WHITE);
        field.setEchoChar('•'); // Par défaut masqué

        field.setText("••••••••");
        field.setForeground(new Color(200, 220, 255, 180));

        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (new String(field.getPassword()).equals("••••••••")) {
                    field.setText("");
                    field.setForeground(TEXT_WHITE);
                    field.setEchoChar('•');
                }
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (field.getPassword().length == 0) {
                    field.setText("••••••••");
                    field.setForeground(new Color(200, 220, 255, 180));
                    field.setEchoChar((char)0);
                }
            }
        });

        return field;
    }

    private JButton createLoginButton() {
        JButton button = new JButton("SE CONNECTER") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);


                GradientPaint gradient = new GradientPaint(
                        0, 0, SECONDARY_ACCENT,
                        0, getHeight(), ACCENT_COLOR
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);

                // Bordure
                g2d.setColor(new Color(255, 255, 255, 100));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, 30, 30);

                super.paintComponent(g);
            }
        };

        button.setForeground(TEXT_WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 18));
        button.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(400, 60));

        button.addActionListener(e -> performLogin());

        return button;
    }

    private JButton createBackButton() {
        JButton backButton = new JButton("← Retour à l'accueil");
        backButton.setFont(new Font("Arial", Font.BOLD, 14));
        backButton.setForeground(TEXT_LIGHT);
        backButton.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        backButton.addActionListener(e -> {
            this.dispose();
            mainApp.showMainWindow();
        });

        backButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                backButton.setForeground(TEXT_WHITE);
                backButton.setFont(new Font("Arial", Font.BOLD, 14));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                backButton.setForeground(TEXT_LIGHT);
                backButton.setFont(new Font("Arial", Font.BOLD, 14));
            }
        });

        return backButton;
    }

    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        // Vérifier si ce sont les textes par défaut
        if (username.equals("votre_utilisateur") || username.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez saisir votre nom d'utilisateur",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            usernameField.requestFocus();
            return;
        }

        if (password.equals("••••••••") || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez saisir votre mot de passe",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            passwordField.requestFocus();
            return;
        }


        boolean success = authService.connecter(username, password);

        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Connexion réussie! Bienvenue " + authService.getUtilisateurConnecte().getNomComplet(),
                    "Connexion réussie",
                    JOptionPane.INFORMATION_MESSAGE);

            openDashboard();
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Nom d'utilisateur ou mot de passe incorrect",
                    "Erreur de connexion",
                    JOptionPane.ERROR_MESSAGE);
            passwordField.setText("••••••••");
            passwordField.setEchoChar((char)0);
            passwordField.setForeground(new Color(200, 220, 255, 180));
        }
    }





    private void openDashboard() {
        if (authService.estConnecte()) {
            Role role = authService.getUtilisateurConnecte().getRole();
            System.out.println("Utilisateur connecté avec le rôle: " + role);


            switch (role) {
                case ADMIN:
                    new AdminDashboardFrame(authService, mainApp).setVisible(true);
                    break;
                case GERANT:
                case VENDEUR:

                    new UnifiedDashboardFrame(authService, mainApp).setVisible(true);
                    break;
                default:
                    JOptionPane.showMessageDialog(this,
                            "Rôle non reconnu: " + role,
                            "Erreur",
                            JOptionPane.ERROR_MESSAGE);
                    return;
            }

            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Erreur de connexion. Veuillez réessayer.",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}