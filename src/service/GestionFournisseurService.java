package service;

import DAO.DatabaseConnection;
import DAO.FournisseurDAO;
import model.Fournisseur;

import java.sql.Connection;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class GestionFournisseurService {
    private FournisseurDAO fournisseurDAO;

    public GestionFournisseurService() {
        this.fournisseurDAO = new FournisseurDAO();
    }

    public boolean ajouterFournisseur(Fournisseur fournisseur) {
        try {

            if (fournisseur == null) {
                System.err.println("Le fournisseur ne peut pas être null");
                return false;
            }

            if (fournisseurDAO.emailExists(fournisseur.getEmail())) {
                System.err.println("Un fournisseur avec cet email existe déjà: " + fournisseur.getEmail());
                return false;
            }


            if (fournisseurDAO.telephoneExists(fournisseur.getTelephone())) {
                System.err.println("Un fournisseur avec ce téléphone existe déjà: " + fournisseur.getTelephone());
                return false;
            }

            return fournisseurDAO.save(fournisseur) > 0;
        } catch (Exception e) {
            System.err.println("Erreur lors de l'ajout du fournisseur: " + e.getMessage());
            return false;
        }
    }

    public boolean modifierFournisseur(Fournisseur fournisseur) {
        try {
            if (fournisseur == null) {
                System.err.println("❌ Le fournisseur ne peut pas être null");
                return false;
            }


            if (fournisseurDAO.emailExistsForOtherFournisseur(fournisseur.getEmail(), fournisseur.getIdFournisseur())) {
                System.err.println("❌ Un autre fournisseur avec cet email existe déjà: " + fournisseur.getEmail());
                return false;
            }


            if (fournisseurDAO.telephoneExistsForOtherFournisseur(fournisseur.getTelephone(), fournisseur.getIdFournisseur())) {
                System.err.println("Un autre fournisseur avec ce téléphone existe déjà: " + fournisseur.getTelephone());
                return false;
            }

            return fournisseurDAO.update(fournisseur);
        } catch (Exception e) {
            System.err.println("Erreur lors de la modification du fournisseur: " + e.getMessage());
            return false;
        }
    }

    public boolean supprimerFournisseur(int idFournisseur) {
        try {
            Fournisseur fournisseur = getFournisseurById(idFournisseur);
            if (fournisseur != null) {
                return fournisseurDAO.delete(fournisseur);
            }
            return false;
        } catch (Exception e) {
            System.err.println("Erreur lors de la suppression du fournisseur: " + e.getMessage());
            return false;
        }
    }

    public List<Fournisseur> getAllFournisseurs() {
        try {
            return fournisseurDAO.getAll();
        } catch (Exception e) {
            System.err.println(" Erreur lors de la récupération des fournisseurs: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public Fournisseur getFournisseurById(int id) {
        try {
            java.util.Optional<Fournisseur> result = fournisseurDAO.get(id);
            return result.orElse(null);
        } catch (Exception e) {
            System.err.println("Erreur lors de la récupération du fournisseur: " + e.getMessage());
            return null;
        }
    }










}