package DAO;

import model.LigneVente;

import model.Livre;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LigneVenteDAO implements Dao<LigneVente> {

    private VenteDAO venteDAO;
    private final LivreDAO livreDAO;

    public LigneVenteDAO(VenteDAO venteDAO, LivreDAO livreDAO) {
        this.venteDAO = venteDAO;
        this.livreDAO = livreDAO;
    }

    @Override
    public Optional<LigneVente> get(int id) {
        String sql = "SELECT * FROM lignevente WHERE idLigne = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                LigneVente ligne = createLigneFromResultSet(rs);
                return Optional.of(ligne);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la récupération de la ligne de vente: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return Optional.empty();
    }

    @Override
    public List<LigneVente> getAll() {
        List<LigneVente> lignes = new ArrayList<>();
        String sql = "SELECT * FROM lignevente";
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);

            while (rs.next()) {
                LigneVente ligne = createLigneFromResultSet(rs);
                lignes.add(ligne);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la récupération des lignes de vente: " + e.getMessage());
        } finally {
            closeResources(rs, stmt, conn);
        }
        return lignes;
    }

    @Override
    public int save(LigneVente ligne) {
        if (ligne.getVente() == null || ligne.getVente().getIdVente() <= 0) {
            System.err.println("❌ ERREUR: La vente n'a pas d'ID valide");
            return -1;
        }

        if (ligne.getLivre() == null || ligne.getLivre().getIdLivre() <= 0) {
            System.err.println("❌ ERREUR: Le livre n'a pas d'ID valide");
            return -1;
        }

        String sql = "INSERT INTO lignevente (idVente, idLivre, quantite, prixUnitaire) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet generatedKeys = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            pstmt.setInt(1, ligne.getVente().getIdVente());
            pstmt.setInt(2, ligne.getLivre().getIdLivre());
            pstmt.setInt(3, ligne.getQuantite());
            pstmt.setDouble(4, ligne.getPrixUnitaire());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int id = generatedKeys.getInt(1);
                    ligne.setIdLigne(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur sauvegarde ligne vente: " + e.getMessage());
        } finally {
            closeResources(generatedKeys, pstmt, conn);
        }
        return -1;
    }

    @Override
    public boolean update(LigneVente ligne) {
        String sql = "UPDATE lignevente SET idVente = ?, idLivre = ?, quantite = ?, prixUnitaire = ? WHERE idLigne = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);

            setLigneParameters(pstmt, ligne);
            pstmt.setInt(5, ligne.getIdLigne());

            boolean success = pstmt.executeUpdate() > 0;

            if (success) {
                venteDAO.calculerTotalVente(ligne.getVente().getIdVente());
            }

            return success;
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la mise à jour: " + e.getMessage());
        } finally {
            closeResources(null, pstmt, conn);
        }
        return false;
    }

    public void setVenteDAO(VenteDAO venteDAO) {
        this.venteDAO = venteDAO;
    }

    @Override
    public boolean delete(LigneVente ligne) {
        String sql = "DELETE FROM lignevente WHERE idLigne = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);

            int idVente = ligne.getVente().getIdVente();
            pstmt.setInt(1, ligne.getIdLigne());

            boolean success = pstmt.executeUpdate() > 0;

            if (success) {
                venteDAO.calculerTotalVente(idVente);
            }

            return success;
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la suppression: " + e.getMessage());
        } finally {
            closeResources(null, pstmt, conn);
        }
        return false;
    }

    private LigneVente createLigneFromResultSet(ResultSet rs) throws SQLException {
        int idVente = rs.getInt("idVente");
        int idLivre = rs.getInt("idLivre");

        if (livreDAO == null) {
            throw new SQLException("livreDAO n'est pas initialisé");
        }

        Optional<Livre> livre = livreDAO.get(idLivre);
        if (livre.isEmpty()) {
            System.err.println("❌ Livre non trouvé ID: " + idLivre);
            return null;
        }

        LigneVente ligne = new LigneVente(
                livre.get(),
                rs.getDouble("prixUnitaire"),
                rs.getInt("quantite")
        );
        ligne.setIdLigne(rs.getInt("idLigne"));

        return ligne;
    }


    private void setLigneParameters(PreparedStatement pstmt, LigneVente ligne) throws SQLException {
        pstmt.setInt(1, ligne.getVente().getIdVente());
        pstmt.setInt(2, ligne.getLivre().getIdLivre());
        pstmt.setInt(3, ligne.getQuantite());
        pstmt.setDouble(4, ligne.getPrixUnitaire());
    }

    public List<LigneVente> getByVente(int idVente) {
        List<LigneVente> lignes = new ArrayList<>();
        String sql = "SELECT * FROM lignevente WHERE idVente = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idVente);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    LigneVente ligne = createLigneFromResultSet(rs);
                    if (ligne != null) {
                        lignes.add(ligne);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur recherche par vente: " + e.getMessage());
        }
        return lignes;
    }




    public boolean deleteByVente(int idVente) {
        String sql = "DELETE FROM lignevente WHERE idVente = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idVente);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Erreur suppression par vente: " + e.getMessage());
        } finally {
            closeResources(null, pstmt, conn);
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

    public int save(LigneVente ligne, Connection conn) throws SQLException {
        String sql = "INSERT INTO lignevente (idVente, idLivre, quantite, prixUnitaire) VALUES (?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, ligne.getVente().getIdVente());
            pstmt.setInt(2, ligne.getLivre().getIdLivre());
            pstmt.setInt(3, ligne.getQuantite());
            pstmt.setDouble(4, ligne.getPrixUnitaire());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int id = generatedKeys.getInt(1);
                        ligne.setIdLigne(id);
                        return id;
                    }
                }
            }
        }
        return -1;
    }
}