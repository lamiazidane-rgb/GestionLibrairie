package DAO;


import model.Livre;
import model.Fournisseur;
import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

public class LivreDAO implements Dao<Livre> {

    private FournisseurDAO fournisseurDAO;
    public LivreDAO() {
        this.fournisseurDAO = new FournisseurDAO();

    }
    public LivreDAO(FournisseurDAO fournisseurDAO) {
        this.fournisseurDAO = fournisseurDAO;

    }
    public boolean isLivreEnCommande(int idLivre) {
        String sql = "SELECT COUNT(*) FROM lignecommande lc " +
                "JOIN commandefournisseur cf ON lc.idCommande = cf.idCommande " +
                "WHERE lc.idLivre = ? AND cf.statut IN ('EN_ATTENTE', 'EN_COURS')";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idLivre);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur vérification commande livre: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return false;
    }
    private void closeResources(ResultSet rs, Statement stmt, Connection conn) {
        try {
            if (rs != null) rs.close();
        } catch (SQLException e) {
            System.err.println("❌ Erreur fermeture ResultSet: " + e.getMessage());
        }

        try {
            if (stmt != null) stmt.close();
        } catch (SQLException e) {
            System.err.println("❌ Erreur fermeture Statement: " + e.getMessage());
        }

        try {
            if (conn != null) conn.close();
        } catch (SQLException e) {
            System.err.println("❌ Erreur fermeture Connection: " + e.getMessage());
        }
    }


    @Override
    public Optional<Livre> get(int id) {
        String sql = "SELECT * FROM livre WHERE idLivre = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                Livre livre = createLivreSansFournisseurSansEtat(rs);

                int quantite = livre.getQuantite();

                if (quantite > 0) {
                    livre.setEtatStock(Livre.EtatStock.EN_STOCK);
                } else if (quantite == 0) {
                    boolean enCommande = isLivreEnCommande(id);
                    livre.setEtatStock(enCommande ?
                            Livre.EtatStock.EN_COMMANDE :
                            Livre.EtatStock.EPUISE);
                }

                return Optional.of(livre);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur récupération livre ID " + id + ": " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return Optional.empty();
    }

    @Override
    public List<Livre> getAll() {
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT * FROM livre";
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);

            List<Integer> livresQuantiteZero = new ArrayList<>();
            Map<Integer, Livre> livresMap = new HashMap<>();

            while (rs.next()) {
                Livre livre = createLivreFromResultSet(rs);
                livresMap.put(livre.getIdLivre(), livre);

                if (livre.getQuantite() == 0) {
                    livresQuantiteZero.add(livre.getIdLivre());
                }
            }
            Map<Integer, Boolean> enCommandeMap = getLivresEnCommandeMap(livresQuantiteZero);

            for (Livre livre : livresMap.values()) {
                int quantite = livre.getQuantite();

                if (quantite > 0) {
                    livre.setEtatStock(Livre.EtatStock.EN_STOCK);
                } else if (quantite == 0) {
                    boolean enCommande = enCommandeMap.getOrDefault(livre.getIdLivre(), false);
                    livre.setEtatStock(enCommande ?
                            Livre.EtatStock.EN_COMMANDE :
                            Livre.EtatStock.EPUISE);
                }

                livres.add(livre);
            }


        } catch (SQLException e) {
            System.err.println("❌ Erreur récupération de tous les livres: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(rs, stmt, conn);
        }
        return livres;
    }
    private Livre createLivreSansFournisseurSansEtat(ResultSet rs) throws SQLException {
        Livre livre = new Livre();
        livre.setIdLivre(rs.getInt("idLivre"));
        livre.setISBN(rs.getString("ISBN"));

        String titreDB = rs.getString("titre");
        livre.setTitre(titreDB != null ? titreDB.trim() : "Titre inconnu");

        livre.setAuteur(rs.getString("auteur"));
        livre.setEditeur(rs.getString("editeur"));
        livre.setPrixAchat(rs.getDouble("prixAchat"));
        livre.setPrixVente(rs.getDouble("prixVente"));
        livre.setQuantite(rs.getInt("quantite"));

        java.sql.Date dateSql = rs.getDate("datePublication");
        if (dateSql != null) {
            livre.setDatePublication(new java.util.Date(dateSql.getTime()));
        }

        try {
            String langueStr = rs.getString("langue");
            if (langueStr != null && !langueStr.trim().isEmpty()) {
                livre.setLangue(langueStr);
            } else {
                livre.setLangue("FR");
            }
        } catch (Exception e) {
            livre.setLangue("FR");
        }


        try {
            String categoriesStr = rs.getString("categories");
            if (categoriesStr != null && !categoriesStr.trim().isEmpty()) {
                livre.setCategoriesFromString(categoriesStr);
            }
        } catch (Exception e) {

        }

        return livre;
    }



    @Override
    public int save(Livre livre) {
        // Vérifications avant insertion
        if (livre.getFournisseur() == null || livre.getFournisseur().getIdFournisseur() <= 0) {
            System.err.println("❌ ERREUR: Le livre doit avoir un fournisseur valide");
            return -1;
        }

        if (livre.getQuantite() < 0) {
            System.err.println("❌ ERREUR: La quantité ne peut pas être négative");
            return -1;
        }

        // Vérifier si l'ISBN existe déjà
        if (isbnExists(livre.getISBN())) {
            System.err.println("❌ ERREUR: ISBN déjà existant: " + livre.getISBN());
            return -1;
        }

        String sql = "INSERT INTO livre (ISBN, titre, auteur, editeur, prixAchat, prixVente, " +
                "quantite, etatStock, datePublication, langue, idFournisseur, categories) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet generatedKeys = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            setLivreParameters(pstmt, livre);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    livre.setIdLivre(generatedId);
                    return generatedId;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur insertion livre: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(generatedKeys, pstmt, conn);
        }
        return -1;
    }

    @Override
    public boolean update(Livre livre) {
        // Vérifier si l'ISBN est déjà utilisé par un autre livre
        if (isbnExistsForOtherLivre(livre.getISBN(), livre.getIdLivre())) {
            System.err.println("❌ ERREUR: ISBN déjà utilisé par un autre livre");
            return false;
        }

        String sql = "UPDATE livre SET ISBN = ?, titre = ?, auteur = ?, editeur = ?, " +
                "prixAchat = ?, prixVente = ?, quantite = ?, etatStock = ?, " +
                "datePublication = ?, langue = ?, idFournisseur = ?, categories = ? " +
                "WHERE idLivre = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);

            setLivreParameters(pstmt, livre);
            pstmt.setInt(13, livre.getIdLivre());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Erreur mise à jour livre: " + e.getMessage());
        } finally {
            closeResources(null, pstmt, conn);
        }
        return false;
    }

    @Override
    public boolean delete(Livre livre) {
        if (isLivreUsed(livre.getIdLivre())) {
            System.err.println("❌ Impossible de supprimer: le livre est utilisé dans des commandes ou ventes");
            return false;
        }

        String sql = "DELETE FROM livre WHERE idLivre = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, livre.getIdLivre());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Erreur suppression livre: " + e.getMessage());
        } finally {
            closeResources(null, pstmt, conn);
        }
        return false;
    }



    public List<Livre> getByTitre(String titre) {
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT * FROM livre WHERE titre LIKE ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + titre + "%");
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Livre livre = createLivreFromResultSet(rs);
                livres.add(livre);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur recherche par titre: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return livres;
    }

    public Optional<Livre> getByISBN(String isbn) {
        String sql = "SELECT * FROM livre WHERE ISBN = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, isbn);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                Livre livre = createLivreFromResultSet(rs);
                return Optional.of(livre);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur recherche par ISBN: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return Optional.empty();
    }

    public List<Livre> getByCategorie(Livre.Categorie categorie) {
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT * FROM livre WHERE FIND_IN_SET(?, categories) > 0";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, categorie.name());
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Livre livre = createLivreFromResultSet(rs);
                livres.add(livre);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur recherche par catégorie: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return livres;
    }

    public List<Livre> getByFournisseur(int idFournisseur) {
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT * FROM livre WHERE idFournisseur = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idFournisseur);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Livre livre = createLivreFromResultSet(rs);
                livres.add(livre);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur recherche par fournisseur: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return livres;
    }



    // ===== GESTION DU STOCK =====

    public boolean mettreAJourStock(int idLivre, int nouvelleQuantite) {
        if (nouvelleQuantite < 0) {
            System.err.println("❌ ERREUR: La quantité ne peut pas être négative");
            return false;
        }

        String sql = "UPDATE livre SET quantite = ?, etatStock = ? WHERE idLivre = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, nouvelleQuantite);

            // Déterminer l'état du stock selon ta table ENUM
            String etatStock;
            if (nouvelleQuantite == 0) {
                etatStock = "EPUISÉ";
            } else if (nouvelleQuantite <= 5) {
                etatStock = "EN_COMMANDE";
            } else {
                etatStock = "EN_STOCK";
            }

            pstmt.setString(2, etatStock);
            pstmt.setInt(3, idLivre);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Erreur mise à jour stock: " + e.getMessage());
        } finally {
            closeResources(null, pstmt, conn);
        }
        return false;
    }

    public boolean augmenterStock(int idLivre, int quantite) {
        if (quantite <= 0) {
            System.err.println("❌ ERREUR: La quantité à ajouter doit être positive");
            return false;
        }

        String sql = "UPDATE livre SET quantite = quantite + ?, etatStock = ? WHERE idLivre = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, quantite);
            pstmt.setInt(3, idLivre);

            // Déterminer le nouvel état après augmentation
            Optional<Livre> livreOpt = get(idLivre);
            if (livreOpt.isPresent()) {
                int nouvelleQuantite = livreOpt.get().getQuantite() + quantite;
                String etatStock = (nouvelleQuantite == 0) ? "EPUISÉ" :
                        (nouvelleQuantite <= 5) ? "EN_COMMANDE" : "EN_STOCK";
                pstmt.setString(2, etatStock);
            } else {
                pstmt.setString(2, "EN_STOCK");
            }

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Erreur augmentation stock: " + e.getMessage());
        } finally {
            closeResources(null, pstmt, conn);
        }
        return false;
    }

    public boolean diminuerStock(int idLivre, int quantite) {
        if (quantite <= 0) {
            System.err.println("❌ ERREUR: La quantité à retirer doit être positive");
            return false;
        }

        // Vérifier si le stock est suffisant
        Optional<Livre> livreOpt = get(idLivre);
        if (livreOpt.isEmpty()) {
            System.err.println("❌ ERREUR: Livre non trouvé");
            return false;
        }

        Livre livre = livreOpt.get();
        if (livre.getQuantite() < quantite) {
            System.err.println("❌ ERREUR: Stock insuffisant. Disponible: " + livre.getQuantite() + ", Demandé: " + quantite);
            return false;
        }

        String sql = "UPDATE livre SET quantite = quantite - ?, etatStock = ? WHERE idLivre = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, quantite);
            pstmt.setInt(3, idLivre);

            int nouvelleQuantite = livre.getQuantite() - quantite;
            String etatStock = (nouvelleQuantite == 0) ? "EPUISÉ" :
                    (nouvelleQuantite <= 5) ? "EN_COMMANDE" : "EN_STOCK";
            pstmt.setString(2, etatStock);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Erreur diminution stock: " + e.getMessage());
        } finally {
            closeResources(null, pstmt, conn);
        }
        return false;
    }

    public List<Livre> getLivresFaibleStock() {
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT * FROM livre WHERE quantite > 0 AND quantite <= 5 ORDER BY quantite ASC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Livre livre = createLivreFromResultSet(rs);
                livres.add(livre);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur récupération faible stock: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return livres;
    }

    public List<Livre> getLivresEnRupture() {
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT * FROM livre WHERE quantite = 0 ORDER BY titre ASC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Livre livre = createLivreFromResultSet(rs);
                livres.add(livre);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur récupération rupture: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return livres;
    }

    public List<Livre> getLivresEnStock() {
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT * FROM livre WHERE quantite > 0 ORDER BY titre ASC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Livre livre = createLivreFromResultSet(rs);
                livres.add(livre);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur récupération en stock: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return livres;
    }

    // ===== STATISTIQUES =====

    public int getNombreTotalLivres() {
        String sql = "SELECT COUNT(*) FROM livre";
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur comptage total livres: " + e.getMessage());
        } finally {
            closeResources(rs, stmt, conn);
        }
        return 0;
    }

    public int getNombreLivresEnStock() {
        String sql = "SELECT COUNT(*) FROM livre WHERE quantite > 0";
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur comptage en stock: " + e.getMessage());
        } finally {
            closeResources(rs, stmt, conn);
        }
        return 0;
    }

    public int getNombreLivresEnRupture() {
        String sql = "SELECT COUNT(*) FROM livre WHERE quantite = 0";
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur comptage rupture: " + e.getMessage());
        } finally {
            closeResources(rs, stmt, conn);
        }
        return 0;
    }

    public double getValeurTotaleStock() {
        String sql = "SELECT SUM(prixAchat * quantite) FROM livre WHERE quantite > 0";
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);

            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur calcul valeur stock: " + e.getMessage());
        } finally {
            closeResources(rs, stmt, conn);
        }
        return 0.0;
    }



    // ===== MÉTHODES UTILITAIRES PRIVÉES =====

    private Livre createLivreSansFournisseur(ResultSet rs) throws SQLException {
        Livre livre = new Livre();
        livre.setIdLivre(rs.getInt("idLivre"));
        livre.setISBN(rs.getString("ISBN"));

        String titreDB = rs.getString("titre");
        livre.setTitre(titreDB != null ? titreDB.trim() : "Titre inconnu");

        livre.setAuteur(rs.getString("auteur"));
        livre.setEditeur(rs.getString("editeur"));
        livre.setPrixAchat(rs.getDouble("prixAchat"));
        livre.setPrixVente(rs.getDouble("prixVente"));
        livre.setQuantite(rs.getInt("quantite"));

        // État stock
        String etatStockStr = rs.getString("etatStock");
        if (etatStockStr != null) {
            try {
                // Nettoyer la chaîne (enlever accents)
                String cleanEtat = etatStockStr.toUpperCase()
                        .replace("É", "E")
                        .replace("È", "E")
                        .replace("Ê", "E");
                livre.setEtatStock(Livre.EtatStock.valueOf(cleanEtat));
            } catch (IllegalArgumentException e) {
                // Déterminer automatiquement
                int quantite = livre.getQuantite();
                if (quantite > 0) {
                    livre.setEtatStock(Livre.EtatStock.EN_STOCK);
                } else if (quantite == 0) {
                    livre.setEtatStock(Livre.EtatStock.EPUISE);
                }
            }
        }

        // Date
        java.sql.Date dateSql = rs.getDate("datePublication");
        if (dateSql != null) {
            livre.setDatePublication(new java.util.Date(dateSql.getTime()));
        }

        // Langue
        try {
            String langueStr = rs.getString("langue");
            if (langueStr != null && !langueStr.trim().isEmpty()) {
                livre.setLangue(langueStr);
            } else {
                livre.setLangue("FR");
            }
        } catch (Exception e) {
            livre.setLangue("FR");
        }

        // Catégories
        try {
            String categoriesStr = rs.getString("categories");
            if (categoriesStr != null && !categoriesStr.trim().isEmpty()) {
                livre.setCategoriesFromString(categoriesStr);
            }
        } catch (Exception e) {
            // Ignorer
        }

        return livre;
    }
    // Dans LivreDAO.java - Ajoute cette méthode pour optimisation
    private Map<Integer, Boolean> getLivresEnCommandeMap(List<Integer> idsLivres) {
        Map<Integer, Boolean> map = new HashMap<>();

        if (idsLivres.isEmpty()) {
            return map;
        }

        // Créer la liste des paramètres (?,?,?...)
        String placeholders = idsLivres.stream()
                .map(id -> "?")
                .collect(Collectors.joining(","));

        String sql = "SELECT DISTINCT lc.idLivre FROM lignecommande lc " +
                "JOIN commandefournisseur cf ON lc.idCommande = cf.idCommande " +
                "WHERE lc.idLivre IN (" + placeholders + ") " +
                "AND cf.statut IN ('EN_ATTENTE', 'EN_COURS')";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);

            // Set chaque paramètre
            for (int i = 0; i < idsLivres.size(); i++) {
                pstmt.setInt(i + 1, idsLivres.get(i));
            }

            rs = pstmt.executeQuery();

            while (rs.next()) {
                int idLivre = rs.getInt("idLivre");
                map.put(idLivre, true);
            }

            // Remplir les livres non en commande avec false
            for (Integer id : idsLivres) {
                map.putIfAbsent(id, false);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur vérification commandes batch: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }

        return map;
    }

    private Livre createLivreFromResultSet(ResultSet rs) throws SQLException {
        // Créer le livre de base
        Livre livre = new Livre();
        livre.setIdLivre(rs.getInt("idLivre"));
        livre.setISBN(rs.getString("ISBN"));

        String titreDB = rs.getString("titre");
        livre.setTitre(titreDB != null ? titreDB.trim() : "Titre inconnu");

        livre.setAuteur(rs.getString("auteur"));
        livre.setEditeur(rs.getString("editeur"));
        livre.setPrixAchat(rs.getDouble("prixAchat"));
        livre.setPrixVente(rs.getDouble("prixVente"));
        livre.setQuantite(rs.getInt("quantite"));

        // État stock - IMPORTANT: charger depuis la base
        String etatStockStr = rs.getString("etatStock");
        if (etatStockStr != null) {
            try {
                // Nettoyer la chaîne
                String cleanEtat = etatStockStr.toUpperCase()
                        .replace("É", "E")
                        .replace("È", "E")
                        .replace("Ê", "E")
                        .replace(" ", "_");
                livre.setEtatStock(Livre.EtatStock.valueOf(cleanEtat));
            } catch (IllegalArgumentException e) {
                // Déterminer automatiquement si non trouvé
                int quantite = livre.getQuantite();
                if (quantite > 0) {
                    livre.setEtatStock(Livre.EtatStock.EN_STOCK);
                } else {
                    livre.setEtatStock(Livre.EtatStock.EPUISE);
                }
            }
        }

        // Date
        java.sql.Date dateSql = rs.getDate("datePublication");
        if (dateSql != null) {
            livre.setDatePublication(new java.util.Date(dateSql.getTime()));
        }

        // Langue
        try {
            String langueStr = rs.getString("langue");
            if (langueStr != null && !langueStr.trim().isEmpty()) {
                livre.setLangue(langueStr);
            }
        } catch (Exception e) {
            livre.setLangue("FR");
        }

        // Catégories
        try {
            String categoriesStr = rs.getString("categories");
            if (categoriesStr != null && !categoriesStr.trim().isEmpty()) {
                livre.setCategoriesFromString(categoriesStr);
            }
        } catch (Exception e) {
            // Ignorer
        }

        // CRITIQUE: Charger le fournisseur
        int idFournisseur = rs.getInt("idFournisseur");

        if (idFournisseur > 0) {
            try {
                // IMPORTANT: Charger le fournisseur depuis la base
                Optional<Fournisseur> fournisseurOpt = fournisseurDAO.get(idFournisseur);
                if (fournisseurOpt.isPresent()) {
                    livre.setFournisseur(fournisseurOpt.get());

                } else {
                    System.err.println("❌ Fournisseur non trouvé ID: " + idFournisseur);
                    livre.setFournisseur(null);
                }
            } catch (Exception e) {
                System.err.println("❌ Erreur chargement fournisseur ID " + idFournisseur + ": " + e.getMessage());
                e.printStackTrace();
                livre.setFournisseur(null);
            }
        } else {
            System.err.println("❌ Pas d'ID fournisseur pour livre ID: " + livre.getIdLivre());
            livre.setFournisseur(null);
        }

        return livre;
    }

    private void setLivreParameters(PreparedStatement pstmt, Livre livre) throws SQLException {
        pstmt.setString(1, livre.getISBN());
        pstmt.setString(2, livre.getTitre());
        pstmt.setString(3, livre.getAuteur());
        pstmt.setString(4, livre.getEditeur());
        pstmt.setDouble(5, livre.getPrixAchat());
        pstmt.setDouble(6, livre.getPrixVente());
        pstmt.setInt(7, livre.getQuantite());

        // État stock avec accent pour la base
        String etatStock = livre.getEtatStock().name();
        if ("EPUISE".equals(etatStock)) {
            etatStock = "EPUISÉ";
        }
        pstmt.setString(8, etatStock);

        // Date
        java.util.Date date = livre.getDatePublication();
        if (date != null) {
            pstmt.setDate(9, new java.sql.Date(date.getTime()));
        } else {
            pstmt.setNull(9, java.sql.Types.DATE);
        }

        // Langue
        pstmt.setString(10, livre.getLangue().toString());

        // Fournisseur (OBLIGATOIRE)
        pstmt.setInt(11, livre.getFournisseur().getIdFournisseur());

        // Catégories
        pstmt.setString(12, livre.getCategoriesString());
    }

    // ===== VÉRIFICATIONS =====

    private boolean isbnExists(String isbn) {
        String sql = "SELECT COUNT(*) FROM livre WHERE ISBN = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, isbn);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur vérification ISBN: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return false;
    }

    private boolean isbnExistsForOtherLivre(String isbn, int idLivre) {
        String sql = "SELECT COUNT(*) FROM livre WHERE ISBN = ? AND idLivre != ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, isbn);
            pstmt.setInt(2, idLivre);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur vérification ISBN autre livre: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return false;
    }

    private boolean isLivreUsed(int idLivre) {
        String sql = "SELECT COUNT(*) FROM (" +
                "SELECT idLivre FROM lignecommande WHERE idLivre = ? " +
                "UNION ALL " +
                "SELECT idLivre FROM lignevente WHERE idLivre = ? " +
                ") AS usage_livre";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idLivre);
            pstmt.setInt(2, idLivre);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur vérification usage livre: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return false;
    }


}