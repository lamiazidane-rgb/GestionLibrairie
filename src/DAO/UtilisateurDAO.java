package DAO;

import model.Utilisateur;
import model.Role;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UtilisateurDAO implements Dao<Utilisateur> {

    @Override
    public Optional<Utilisateur> get(int id) {
        String sql = "SELECT * FROM utilisateur WHERE idUtilisateur = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Utilisateur utilisateur = createUtilisateurFromResultSet(rs);
                return Optional.of(utilisateur);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération de l'utilisateur: " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public List<Utilisateur> getAll() {
        List<Utilisateur> utilisateurs = new ArrayList<>();
        String sql = "SELECT * FROM utilisateur";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Utilisateur utilisateur = createUtilisateurFromResultSet(rs);
                utilisateurs.add(utilisateur);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des utilisateurs: " + e.getMessage());
        }
        return utilisateurs;
    }

    @Override
    public int save(Utilisateur utilisateur) {
        String sql = "INSERT INTO utilisateur (nom, prenom, email, nomUtilisateur, motDePasse, role, actif) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            setUtilisateurParameters(pstmt, utilisateur);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int generatedId = generatedKeys.getInt(1);
                        utilisateur.setIdUtilisateur(generatedId);
                        return generatedId;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'insertion de l'utilisateur: " + e.getMessage());
        }
        return -1;
    }

    @Override
    public boolean update(Utilisateur utilisateur) {
        String sql = "UPDATE utilisateur SET nom = ?, prenom = ?, email = ?, nomUtilisateur = ?, " +
                "motDePasse = ?, role = ?, actif = ? WHERE idUtilisateur = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            setUtilisateurParameters(pstmt, utilisateur);
            pstmt.setInt(8, utilisateur.getIdUtilisateur());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur lors de la mise à jour de l'utilisateur: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean delete(Utilisateur utilisateur) {

        String sql = "UPDATE utilisateur SET actif = false WHERE idUtilisateur = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, utilisateur.getIdUtilisateur());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur lors de la désactivation de l'utilisateur: " + e.getMessage());
        }
        return false;
    }


    private Utilisateur createUtilisateurFromResultSet(ResultSet rs) throws SQLException {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setIdUtilisateur(rs.getInt("idUtilisateur"));
        utilisateur.setNom(rs.getString("nom"));
        utilisateur.setPrenom(rs.getString("prenom"));
        utilisateur.setEmail(rs.getString("email"));
        utilisateur.setNomUtilisateur(rs.getString("nomUtilisateur"));
        utilisateur.setMotDePasse(rs.getString("motDePasse"));
        utilisateur.setRole(Role.valueOf(rs.getString("role")));
        utilisateur.setActif(rs.getBoolean("actif"));

        return utilisateur;
    }

    private void setUtilisateurParameters(PreparedStatement pstmt, Utilisateur utilisateur) throws SQLException {
        pstmt.setString(1, utilisateur.getNom());
        pstmt.setString(2, utilisateur.getPrenom());
        pstmt.setString(3, utilisateur.getEmail());
        pstmt.setString(4, utilisateur.getNomUtilisateur());
        pstmt.setString(5, utilisateur.getMotDePasse());
        pstmt.setString(6, utilisateur.getRole().name());
        pstmt.setBoolean(7, utilisateur.isActif());
    }


    public Optional<Utilisateur> getByNomUtilisateur(String nomUtilisateur) {
        String sql = "SELECT * FROM utilisateur WHERE nomUtilisateur = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nomUtilisateur);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Utilisateur utilisateur = createUtilisateurFromResultSet(rs);
                return Optional.of(utilisateur);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la recherche par nom d'utilisateur: " + e.getMessage());
        }
        return Optional.empty();
    }

    public boolean nomUtilisateurExiste(String nomUtilisateur) {
        String sql = "SELECT COUNT(*) FROM utilisateur WHERE nomUtilisateur = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nomUtilisateur);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la vérification du nom d'utilisateur: " + e.getMessage());
        }
        return false;
    }

    public boolean emailExiste(String email) {
        String sql = "SELECT COUNT(*) FROM utilisateur WHERE email = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la vérification de l'email: " + e.getMessage());
        }
        return false;
    }

    public List<Utilisateur> getByRole(Role role) {
        List<Utilisateur> utilisateurs = new ArrayList<>();
        String sql = "SELECT * FROM utilisateur WHERE role = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, role.name());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Utilisateur utilisateur = createUtilisateurFromResultSet(rs);
                utilisateurs.add(utilisateur);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la recherche par rôle: " + e.getMessage());
        }
        return utilisateurs;
    }

    public Optional<Utilisateur> authentifier(String nomUtilisateur, String motDePasse) {
        String sql = "SELECT * FROM utilisateur WHERE nomUtilisateur = ? AND motDePasse = ? AND actif = true";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nomUtilisateur);
            pstmt.setString(2, motDePasse);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Utilisateur utilisateur = createUtilisateurFromResultSet(rs);
                return Optional.of(utilisateur);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'authentification: " + e.getMessage());
        }
        return Optional.empty();
    }
}