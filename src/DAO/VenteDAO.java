package DAO;

import model.Vente;
import model.LigneVente;
import model.Livre;
import model.Utilisateur;
import java.sql.*;
import java.util.*;
import java.util.Date;

public class VenteDAO implements Dao<Vente> {

    private final LigneVenteDAO ligneVenteDAO;
    private final LivreDAO livreDAO;

    public VenteDAO(LigneVenteDAO ligneVenteDAO, LivreDAO livreDAO) {
        this.ligneVenteDAO = ligneVenteDAO;
        this.livreDAO = livreDAO;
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
    public Optional<Vente> get(int id) {
        String sql = "SELECT * FROM vente WHERE idVente = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                Vente vente = createVenteFromResultSet(rs);

                List<LigneVente> lignes = ligneVenteDAO.getByVente(id);
                vente.setLigneVentes(lignes);

                return Optional.of(vente);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur récupération vente " + id + ": " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return Optional.empty();
    }

    @Override
    public List<Vente> getAll() {
        List<Vente> ventes = new ArrayList<>();
        String sql = "SELECT * FROM vente ORDER BY dateVente DESC";
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);

            while (rs.next()) {
                Vente vente = createVenteFromResultSet(rs);


                List<LigneVente> lignes = ligneVenteDAO.getByVente(vente.getIdVente());
                vente.setLigneVentes(lignes);

                ventes.add(vente);
            }



        } catch (SQLException e) {
            System.err.println("❌ Erreur récupération toutes ventes: " + e.getMessage());
        } finally {
            closeResources(rs, stmt, conn);
        }
        return ventes;
    }



    @Override
    public int save(Vente vente) {

        if (vente.getDateVente() == null) {
            vente.setDateVente(new Date());
        }

        if (vente.getTotal() < 0) {
            System.err.println("❌ ERREUR: Le total ne peut pas être négatif");
            return -1;
        }

        String sql = "INSERT INTO vente (dateVente, total, idUtilisateur) VALUES (?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet generatedKeys = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            pstmt.setDate(1, new java.sql.Date(vente.getDateVente().getTime()));
            pstmt.setDouble(2, vente.getTotal());

            if (vente.getVendeur() != null && vente.getVendeur().getIdUtilisateur() > 0) {
                pstmt.setInt(3, vente.getVendeur().getIdUtilisateur());
            } else {
                pstmt.setNull(3, Types.INTEGER);
            }

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    vente.setIdVente(generatedId);

                    return generatedId;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur sauvegarde vente: " + e.getMessage());
        } finally {
            closeResources(generatedKeys, pstmt, conn);
        }
        return -1;
    }


    public int save(Vente vente, Connection conn) throws SQLException {



        String sql = "INSERT INTO vente (dateVente, total, idUtilisateur) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setDate(1, new java.sql.Date(vente.getDateVente().getTime()));
            pstmt.setDouble(2, 0.0);

            if (vente.getVendeur() != null && vente.getVendeur().getIdUtilisateur() > 0) {
                pstmt.setInt(3, vente.getVendeur().getIdUtilisateur());
            } else {
                pstmt.setNull(3, Types.INTEGER);
            }

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int generatedId = generatedKeys.getInt(1);
                        vente.setIdVente(generatedId);
                        return generatedId;
                    }
                }
            }
        }
        return -1;
    }


    @Override
    public boolean update(Vente vente) {
        String sql = "UPDATE vente SET dateVente = ?, total = ?, idUtilisateur = ? WHERE idVente = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setDate(1, new java.sql.Date(vente.getDateVente().getTime()));
            pstmt.setDouble(2, vente.getTotal());

            if (vente.getVendeur() != null && vente.getVendeur().getIdUtilisateur() > 0) {
                pstmt.setInt(3, vente.getVendeur().getIdUtilisateur());
            } else {
                pstmt.setNull(3, Types.INTEGER);
            }

            pstmt.setInt(4, vente.getIdVente());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Erreur mise à jour vente: " + e.getMessage());
        } finally {
            closeResources(null, pstmt, conn);
        }
        return false;
    }

    @Override
    public boolean delete(Vente vente) {
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);


            if (!ligneVenteDAO.deleteByVente(vente.getIdVente())) {
                conn.rollback();
                return false;
            }


            String sql = "DELETE FROM vente WHERE idVente = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, vente.getIdVente());
                int rowsAffected = pstmt.executeUpdate();

                if (rowsAffected > 0) {
                    conn.commit();
                    return true;
                } else {
                    conn.rollback();
                    return false;
                }
            }
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                }
            }
            System.err.println("❌ Erreur suppression vente: " + e.getMessage());
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                }
            }
        }
    }



    public int saveVenteComplete(Vente vente) {
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);




            if (vente.getLigneVentes() == null || vente.getLigneVentes().isEmpty()) {
                throw new SQLException("La vente ne contient aucun article");
            }


            if (vente.getDateVente() == null) {
                vente.setDateVente(new Date());
            }


            int idVente = save(vente, conn);
            if (idVente <= 0) {
                conn.rollback();
                throw new SQLException("Échec de la sauvegarde de la vente");
            }




            for (LigneVente ligne : vente.getLigneVentes()) {

                Livre livre = ligne.getLivre();
                if (livre.getQuantite() < ligne.getQuantite()) {
                    conn.rollback();
                    throw new SQLException("Stock insuffisant pour: " + livre.getTitre() +
                            " (Stock: " + livre.getQuantite() + ", Demandé: " + ligne.getQuantite() + ")");
                }


                if (ligne.getQuantite() <= 0) {
                    conn.rollback();
                    throw new SQLException("Quantité invalide pour: " + livre.getTitre() +
                            " (Quantité: " + ligne.getQuantite() + ")");
                }


                ligne.setVente(vente);


                int idLigne = ligneVenteDAO.save(ligne, conn);
                if (idLigne <= 0) {
                    conn.rollback();
                    throw new SQLException("Échec de la sauvegarde de la ligne de vente pour: " + livre.getTitre());
                }


                int nouveauStock = livre.getQuantite() - ligne.getQuantite();

                String updateStockSQL = "UPDATE livre SET quantite = ?, etatStock = ? WHERE idLivre = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(updateStockSQL)) {
                    pstmt.setInt(1, nouveauStock);
                    String etatStock;
                    if (nouveauStock == 0) {
                        boolean enCommande = verifierSiEnCommande(conn, livre.getIdLivre());
                        etatStock = enCommande ? "EN_COMMANDE" : "EPUISÉ";
                    } else if (nouveauStock <= 5) {
                        etatStock = "EN_COMMANDE";
                    } else {
                        etatStock = "EN_STOCK";
                    }

                    pstmt.setString(2, etatStock);
                    pstmt.setInt(3, livre.getIdLivre());

                    int updated = pstmt.executeUpdate();
                    if (updated <= 0) {
                        conn.rollback();
                        throw new SQLException("Échec de la mise à jour du stock pour: " + livre.getTitre());
                    }
                }


            }


            if (!calculerTotalVente(idVente, conn)) {
                conn.rollback();
                throw new SQLException("Échec du calcul du total de la vente");
            }

            try (PreparedStatement pstmt = conn.prepareStatement("SELECT total FROM vente WHERE idVente = ?")) {
                pstmt.setInt(1, idVente);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        vente.setTotal(rs.getDouble("total"));
                    }
                }
            }

            conn.commit();

            return idVente;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    System.err.println("❌ Rollback de la transaction...");
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("❌ Erreur lors du rollback: " + ex.getMessage());
                }
            }
            System.err.println("❌ Erreur sauvegarde vente complète: " + e.getMessage());
            return -1;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                }
            }
        }
    }

    private boolean verifierSiEnCommande(Connection conn, int idLivre) throws SQLException {
        String sql = "SELECT COUNT(*) FROM lignecommande lc " +
                "JOIN commandefournisseur cf ON lc.idCommande = cf.idCommande " +
                "WHERE lc.idLivre = ? AND cf.statut IN ('EN_ATTENTE', 'EN_COURS')";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idLivre);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    private Vente createVenteFromResultSet(ResultSet rs) throws SQLException {
        Vente vente = new Vente();
        vente.setIdVente(rs.getInt("idVente"));

        java.sql.Date dateSql = rs.getDate("dateVente");
        if (dateSql != null) {
            vente.setDateVente(new java.util.Date(dateSql.getTime()));
        } else {
            vente.setDateVente(new java.util.Date());
        }

        vente.setTotal(rs.getDouble("total"));



        return vente;
    }


    public double getChiffreAffairesTotal() {
        String sql = "SELECT COALESCE(SUM(total), 0) as total FROM vente";
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);

            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur CA total: " + e.getMessage());
        } finally {
            closeResources(rs, stmt, conn);
        }
        return 0.0;
    }


    public boolean calculerTotalVente(int idVente) {
        String sql = "UPDATE vente v " +
                "SET total = (SELECT COALESCE(SUM(quantite * prixUnitaire), 0) " +
                "FROM lignevente WHERE idVente = ?) " +
                "WHERE idVente = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idVente);
            pstmt.setInt(2, idVente);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Erreur calcul total vente: " + e.getMessage());
        } finally {
            closeResources(null, pstmt, conn);
        }
        return false;
    }

    public boolean calculerTotalVente(int idVente, Connection conn) throws SQLException {
        String sql = "UPDATE vente v " +
                "SET total = (SELECT COALESCE(SUM(quantite * prixUnitaire), 0) " +
                "FROM lignevente WHERE idVente = ?) " +
                "WHERE idVente = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idVente);
            pstmt.setInt(2, idVente);
            return pstmt.executeUpdate() > 0;
        }
    }

    public int getNombreVentesTotal() {
        String sql = "SELECT COUNT(*) as total FROM vente";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                int total = rs.getInt("total");

                return total;
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur comptage ventes totales: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return 0;
    }


}