package DAO;

import model.Fournisseur;
import model.Livre;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FournisseurDAO implements Dao<Fournisseur> {

    @Override
    public Optional<Fournisseur> get(int id) {
        String sql = "SELECT * FROM Fournisseur WHERE idFournisseur = ?";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        Fournisseur fournisseur = createFournisseurFromResultSet(rs);
                        return Optional.of(fournisseur);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la récupération du fournisseur: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return Optional.empty();
    }

    @Override
    public List<Fournisseur> getAll() {
        List<Fournisseur> fournisseurs = new ArrayList<>();
        String sql = "SELECT * FROM Fournisseur";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                while (rs.next()) {
                    Fournisseur fournisseur = createFournisseurFromResultSet(rs);
                    fournisseurs.add(fournisseur);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la récupération des fournisseurs: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return fournisseurs;
    }

    @Override
    public int save(Fournisseur fournisseur) {
        String sql = "INSERT INTO Fournisseur (nom, prenom, adresse, telephone, email, specialite) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                setFournisseurParameters(pstmt, fournisseur);

                int affectedRows = pstmt.executeUpdate();

                if (affectedRows > 0) {
                    try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            int generatedId = generatedKeys.getInt(1);
                            fournisseur.setIdFournisseur(generatedId);
                            return generatedId;
                        }
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de l'insertion du fournisseur: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return -1;
    }

    @Override
    public boolean update(Fournisseur fournisseur) {
        String sql = "UPDATE Fournisseur SET nom = ?, prenom = ?, adresse = ?, telephone = ?, " +
                "email = ?, specialite = ? WHERE idFournisseur = ?";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

                setFournisseurParameters(pstmt, fournisseur);
                pstmt.setInt(7, fournisseur.getIdFournisseur());

                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la mise à jour du fournisseur: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return false;
    }

    @Override
    public boolean delete(Fournisseur fournisseur) {
        if (hasCommandes(fournisseur.getIdFournisseur())) {
            System.err.println("❌ Impossible de supprimer: le fournisseur a des commandes associées");
            return false;
        }

        String sql = "DELETE FROM Fournisseur WHERE idFournisseur = ?";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setInt(1, fournisseur.getIdFournisseur());
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la suppression du fournisseur: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return false;
    }


    public Optional<Fournisseur> getByEmail(String email) {
        String sql = "SELECT * FROM Fournisseur WHERE email = ?";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, email);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        Fournisseur fournisseur = createFournisseurFromResultSet(rs);
                        return Optional.of(fournisseur);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la recherche par email: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return Optional.empty();
    }

    public Optional<Fournisseur> getByTelephone(String telephone) {
        String sql = "SELECT * FROM Fournisseur WHERE telephone = ?";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, telephone);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        Fournisseur fournisseur = createFournisseurFromResultSet(rs);
                        return Optional.of(fournisseur);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la recherche par téléphone: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return Optional.empty();
    }

    public List<Fournisseur> rechercherParTerme(String terme) {
        List<Fournisseur> fournisseurs = new ArrayList<>();
        String sql = "SELECT * FROM Fournisseur WHERE nom LIKE ? OR prenom LIKE ? OR email LIKE ? OR telephone LIKE ?";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, "%" + terme + "%");
                pstmt.setString(2, "%" + terme + "%");
                pstmt.setString(3, "%" + terme + "%");
                pstmt.setString(4, "%" + terme + "%");

                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        Fournisseur fournisseur = createFournisseurFromResultSet(rs);
                        fournisseurs.add(fournisseur);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la recherche: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return fournisseurs;
    }


    public boolean emailExists(String email) {
        return getByEmail(email).isPresent();
    }

    public boolean telephoneExists(String telephone) {
        return getByTelephone(telephone).isPresent();
    }

    public boolean emailExistsForOtherFournisseur(String email, int idFournisseur) {
        String sql = "SELECT COUNT(*) FROM Fournisseur WHERE email = ? AND idFournisseur != ?";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, email);
                pstmt.setInt(2, idFournisseur);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1) > 0;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la vérification de l'email: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return false;
    }

    public boolean telephoneExistsForOtherFournisseur(String telephone, int idFournisseur) {
        String sql = "SELECT COUNT(*) FROM Fournisseur WHERE telephone = ? AND idFournisseur != ?";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, telephone);
                pstmt.setInt(2, idFournisseur);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1) > 0;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la vérification du téléphone: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return false;
    }



    private Fournisseur createFournisseurFromResultSet(ResultSet rs) throws SQLException {
        Fournisseur fournisseur = new Fournisseur(
                rs.getString("nom"),
                rs.getString("prenom"),
                rs.getString("adresse"),
                rs.getString("telephone"),
                rs.getString("email")
        );
        fournisseur.setIdFournisseur(rs.getInt("idFournisseur"));


        String specialiteStr = rs.getString("specialite");
        if (specialiteStr != null) {
            try {
                Fournisseur.Specialite specialite = Fournisseur.Specialite.valueOf(specialiteStr);
                fournisseur.setSpecialite(specialite);
            } catch (IllegalArgumentException e) {
                fournisseur.setSpecialite(Fournisseur.Specialite.AVENTURE);
                System.err.println("⚠️ Spécialité inconnue dans DB: " + specialiteStr + ", utilisation de AVENTURE par défaut");
            }
        } else {
            fournisseur.setSpecialite(Fournisseur.Specialite.AVENTURE);
        }

        return fournisseur;
    }

    private void setFournisseurParameters(PreparedStatement pstmt, Fournisseur fournisseur) throws SQLException {
        pstmt.setString(1, fournisseur.getNom());
        pstmt.setString(2, fournisseur.getPrenom());
        pstmt.setString(3, fournisseur.getAdresse());
        pstmt.setString(4, fournisseur.getTelephone());
        pstmt.setString(5, fournisseur.getEmail());
        pstmt.setString(6, fournisseur.getSpecialite().name());
    }

    private boolean hasCommandes(int idFournisseur) {
        String sql = "SELECT COUNT(*) FROM CommandeFournisseur WHERE idFournisseur = ?";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setInt(1, idFournisseur);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1) > 0;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la vérification des commandes: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        return false;
    }




}