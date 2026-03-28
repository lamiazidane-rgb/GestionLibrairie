package DAO;

import model.CommandeFournisseur;
import model.Fournisseur;
import model.LigneCommande;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CommandeFournisseurDAO implements Dao<CommandeFournisseur> {

    private FournisseurDAO fournisseurDAO = new FournisseurDAO();
    private LigneCommandeDAO ligneCommandeDAO = new LigneCommandeDAO();

    public CommandeFournisseurDAO() {
        this.fournisseurDAO = new FournisseurDAO();
    }

    public void setLigneCommandeDAO(LigneCommandeDAO ligneCommandeDAO) {
        this.ligneCommandeDAO = ligneCommandeDAO;
    }
    public List<CommandeFournisseur> getByPeriodeSQL(java.sql.Date dateDebut, java.sql.Date dateFin) {
        List<CommandeFournisseur> commandes = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        if (dateDebut == null || dateFin == null) {
            System.err.println("❌ Les dates ne peuvent pas être null");
            return commandes;
        }

        String sql = "SELECT * FROM commandefournisseur WHERE dateCommande BETWEEN ? AND ? ORDER BY dateCommande DESC";

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setDate(1, dateDebut);
            pstmt.setDate(2, dateFin);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                CommandeFournisseur commande = createCommandeFromResultSet(rs);
                commandes.add(commande);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la récupération des commandes par période: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return commandes;
    }

    public List<CommandeFournisseur> getByFournisseur(int idFournisseur) {
        List<CommandeFournisseur> commandes = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        String sql = "SELECT * FROM commandefournisseur WHERE idFournisseur = ? ORDER BY dateCommande DESC";

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, idFournisseur);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                CommandeFournisseur commande = createCommandeFromResultSet(rs);
                commandes.add(commande);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la récupération des commandes par fournisseur: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return commandes;
    }

    @Override
    public Optional<CommandeFournisseur> get(int id) {
        String sql = "SELECT * FROM CommandeFournisseur WHERE idCommande = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                CommandeFournisseur commande = createCommandeFromResultSet(rs);
                return Optional.of(commande);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération de la commande: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return Optional.empty();
    }

    @Override
    public List<CommandeFournisseur> getAll() {
        List<CommandeFournisseur> commandes = new ArrayList<>();
        String sql = "SELECT * FROM CommandeFournisseur";
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);

            while (rs.next()) {
                CommandeFournisseur commande = createCommandeFromResultSet(rs);
                commandes.add(commande);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des commandes: " + e.getMessage());
        } finally {
            closeResources(rs, stmt, conn);
        }
        return commandes;
    }

    @Override
    public int save(CommandeFournisseur commande) {
        String sql = "INSERT INTO CommandeFournisseur (dateCommande, montantTotal, statut, idFournisseur) " +
                "VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet generatedKeys = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            setCommandeParameters(pstmt, commande);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    commande.setIdCommande(generatedId);


                    for (LigneCommande ligne : commande.getLigneCommandes()) {
                        ligneCommandeDAO.save(ligne);
                    }
                    return generatedId;
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'insertion de la commande: " + e.getMessage());
        } finally {
            closeResources(generatedKeys, pstmt, conn);
        }
        return -1;
    }

    @Override
    public boolean update(CommandeFournisseur commande) {
        String sql = "UPDATE CommandeFournisseur SET dateCommande = ?, montantTotal = ?, " +
                "statut = ?, idFournisseur = ? WHERE idCommande = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            setCommandeParameters(pstmt, commande);
            pstmt.setInt(5, commande.getIdCommande());

            int rowsAffected = pstmt.executeUpdate();

            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Erreur lors de la mise à jour de la commande: " + e.getMessage());
        } finally {
            closeResources(null, pstmt, conn);
        }
        return false;
    }

    @Override
    public boolean delete(CommandeFournisseur commande) {
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);


            for (LigneCommande ligne : commande.getLigneCommandes()) {
                ligneCommandeDAO.delete(ligne);
            }

            String sql = "DELETE FROM CommandeFournisseur WHERE idCommande = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, commande.getIdCommande());
                boolean success = pstmt.executeUpdate() > 0;

                if (success) {
                    conn.commit();
                } else {
                    conn.rollback();
                }
                return success;
            }
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) {}
            }
            System.err.println("Erreur lors de la suppression de la commande: " + e.getMessage());
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {}
            }
        }
        return false;
    }

    private void setCommandeParameters(PreparedStatement pstmt, CommandeFournisseur commande) throws SQLException {
        pstmt.setDate(1, new java.sql.Date(commande.getDateCommande().getTime()));
        pstmt.setDouble(2, commande.getMontantTotal());
        pstmt.setString(3, commande.getStatut().name());
        pstmt.setInt(4, commande.getFournisseur().getIdFournisseur());
    }

    public List<CommandeFournisseur> getByStatut(String statut) {
        List<CommandeFournisseur> commandes = new ArrayList<>();
        String sql = "SELECT * FROM CommandeFournisseur WHERE statut = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, statut);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                CommandeFournisseur commande = createCommandeFromResultSet(rs);
                commandes.add(commande);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la recherche par statut: " + e.getMessage());
        } finally {
            closeResources(rs, pstmt, conn);
        }
        return commandes;
    }



    public boolean delete(int idCommande) {
        Optional<CommandeFournisseur> commandeOpt = get(idCommande);
        if (commandeOpt.isPresent()) {
            return delete(commandeOpt.get());
        }
        return false;
    }

    private CommandeFournisseur createCommandeFromResultSet(ResultSet rs) throws SQLException {
        int idFournisseur = rs.getInt("idFournisseur");
        Optional<Fournisseur> fournisseur = fournisseurDAO.get(idFournisseur);

        if (fournisseur.isEmpty()) {
            throw new SQLException("Fournisseur non trouvé pour la commande");
        }

        CommandeFournisseur commande = new CommandeFournisseur(fournisseur.get());
        commande.setIdCommande(rs.getInt("idCommande"));
        commande.setDateCommande(rs.getDate("dateCommande"));
        commande.setMontantTotal(rs.getDouble("montantTotal"));

        String statutFromDB = rs.getString("statut");
        CommandeFournisseur.Statut statut = convertToStatut(statutFromDB);
        commande.setStatut(statut);


        if (ligneCommandeDAO != null) {

            List<LigneCommande> lignes = ligneCommandeDAO.getByCommande(commande.getIdCommande());


            for (LigneCommande ligne : lignes) {
                ligne.setCommandeFournisseur(commande);
            }

            commande.setLigneCommandes(lignes);
        }

        return commande;
    }

    private CommandeFournisseur.Statut convertToStatut(String statutFromDB) {
        if (statutFromDB == null) {
            return CommandeFournisseur.Statut.EN_ATTENTE;
        }

        String statutNormalise = statutFromDB.trim().toUpperCase()
                .replace("É", "E")
                .replace("Ê", "E")
                .replace("Ë", "E")
                .replace("À", "A")
                .replace("Â", "A")
                .replace(" ", "_")
                .replace("-", "_")
                .replace("'", "")
                .replace("`", "");


        switch (statutNormalise) {
            case "EN_ATTENTE":
            case "ENATTENTE":
            case "ATTENTE":
            case "PENDING":
                return CommandeFournisseur.Statut.EN_ATTENTE;

            case "EN_COURS":
            case "ENCOURS":
            case "COURS":
            case "IN_PROGRESS":
            case "PROGRESS":
                return CommandeFournisseur.Statut.EN_COURS;

            case "RECUE":
            case "RECU":
            case "RECEPTIONNEE":
            case "RECEPTIONNE":
            case "RECUË":
            case "RECEPTION":
            case "RECUEE":
            case "RECEIVED":
            case "DELIVERED":
            case "COMPLETED":
                return CommandeFournisseur.Statut.RECUE;

            case "ANNULE":
            case "ANNULÉE":
            case "ANNULÉ":
            case "ANNULEE":
            case "CANCELLED":
            case "CANCELED":
                return CommandeFournisseur.Statut.ANNULEE;

            default:
                System.err.println("Statut inconnu: " + statutFromDB + " (normalisé: " + statutNormalise + "), utilisation de EN_ATTENTE par défaut");
                return CommandeFournisseur.Statut.EN_ATTENTE;
        }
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
}