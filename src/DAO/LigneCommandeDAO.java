package DAO;



import model.LigneCommande;

import model.Livre;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LigneCommandeDAO implements Dao<LigneCommande> {

    private CommandeFournisseurDAO commandeDAO;
    private LivreDAO livreDAO;
    public LigneCommandeDAO() {
    }

    public void setCommandeFournisseurDAO(CommandeFournisseurDAO commandeDAO) {
        this.commandeDAO = commandeDAO;
    }

    @Override
    public Optional<LigneCommande> get(int id) {
        String sql = "SELECT * FROM LigneCommande WHERE idLigne = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                LigneCommande ligne = createLigneFromResultSet(rs);
                return Optional.of(ligne);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération de la ligne de commande: " + e.getMessage());
        }
        return Optional.empty();
    }


    private LigneCommande createLigneFromResultSet(ResultSet rs) throws SQLException {
        int idLivre = rs.getInt("idLivre");

        if (livreDAO == null) {
            throw new SQLException("livreDAO n'est pas initialisé");
        }
        Optional<Livre> livre = livreDAO.get(idLivre);
        if (livre.isEmpty()) {
            throw new SQLException("Livre non trouvé pour la ligne de commande");
        }


        LigneCommande ligne = new LigneCommande();
        ligne.setIdLigne(rs.getInt("idLigne"));
        ligne.setLivre(livre.get());
        ligne.setQuantite(rs.getInt("quantite"));
        ligne.setPrixAchat(rs.getDouble("prixAchat"));
        return ligne;
    }


    public void setLivreDAO(LivreDAO livreDAO) {
        this.livreDAO = livreDAO;
    }

    @Override
    public List<LigneCommande> getAll() {
        List<LigneCommande> lignes = new ArrayList<>();
        String sql = "SELECT * FROM LigneCommande";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                LigneCommande ligne = createLigneFromResultSet(rs);
                lignes.add(ligne);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des lignes de commande: " + e.getMessage());
        }
        return lignes;
    }

    @Override
    public int save(LigneCommande ligne) {
        String sql = "INSERT INTO LigneCommande (idCommande, idLivre, quantite, prixAchat) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            setLigneParameters(pstmt, ligne);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int generatedId = generatedKeys.getInt(1);
                        ligne.setIdLigne(generatedId);
                        return generatedId;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'insertion de la ligne de commande: " + e.getMessage());
        }
        return -1;
    }

    @Override
    public boolean update(LigneCommande ligne) {
        String sql = "UPDATE LigneCommande SET idCommande = ?, idLivre = ?, quantite = ?, " +
                "prixAchat = ? WHERE idLigne = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            setLigneParameters(pstmt, ligne);
            pstmt.setInt(5, ligne.getIdLigne());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur lors de la mise à jour de la ligne de commande: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean delete(LigneCommande ligne) {
        String sql = "DELETE FROM LigneCommande WHERE idLigne = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, ligne.getIdLigne());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur lors de la suppression de la ligne de commande: " + e.getMessage());
        }
        return false;
    }

    private void setLigneParameters(PreparedStatement pstmt, LigneCommande ligne) throws SQLException {
        pstmt.setInt(1, ligne.getCommandeFournisseur().getIdCommande());
        pstmt.setInt(2, ligne.getLivre().getIdLivre());
        pstmt.setInt(3, ligne.getQuantite());
        pstmt.setDouble(4, ligne.getPrixAchat());
    }

    public List<LigneCommande> getByCommande(int idCommande) {
        List<LigneCommande> lignes = new ArrayList<>();
        String sql = "SELECT * FROM LigneCommande WHERE idCommande = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idCommande);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                LigneCommande ligne = createLigneFromResultSet(rs);
                lignes.add(ligne);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la recherche par commande: " + e.getMessage());
        }
        return lignes;
    }

    public boolean delete(int idLigne) {
        String sql = "DELETE FROM LigneCommande WHERE idLigne = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idLigne);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur lors de la suppression de la ligne de commande: " + e.getMessage());
        }
        return false;
    }
    public List<LigneCommande> getLignesByCommande(int idCommande) {
        return getByCommande(idCommande);
    }
}
