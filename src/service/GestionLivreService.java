package service;

import DAO.LivreDAO;
import DAO.FournisseurDAO;
import model.Livre;
import model.Fournisseur;

import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import java.util.stream.Collectors;

public class GestionLivreService {
    private LivreDAO livreDAO;
    private FournisseurDAO fournisseurDAO;

    public GestionLivreService() {
        this.fournisseurDAO = new FournisseurDAO();
        this.livreDAO = new LivreDAO(fournisseurDAO);
    }



    public boolean ajouterLivre(Livre livre) {
        try {

            if (livre == null) {
                System.err.println(" Le livre ne peut pas être null");
                return false;
            }

            if (!validerLivre(livre)) {
                System.err.println(" Validation du livre échouée");
                return false;
            }
            if (existeParISBN(livre.getISBN())) {
                System.err.println("Un livre avec cet ISBN existe déjà: " + livre.getISBN());
                return false;
            }

            return livreDAO.save(livre) > 0;
        } catch (Exception e) {
            System.err.println("Erreur lors de l'ajout du livre: " + e.getMessage());
            return false;
        }
    }

    public boolean modifierLivre(Livre livre) {
        try {
            if (livre == null) {
                System.err.println("Le livre ne peut pas être null");
                return false;
            }

            if (!validerLivre(livre)) {
                return false;
            }
            if (existeParISBNPourAutreLivre(livre.getISBN(), livre.getIdLivre())) {
                System.err.println(" Un autre livre avec cet ISBN existe déjà: " + livre.getISBN());
                return false;
            }

            return livreDAO.update(livre);
        } catch (Exception e) {
            System.err.println("Erreur lors de la modification du livre: " + e.getMessage());
            return false;
        }
    }

    public boolean supprimerLivre(int idLivre) {
        try {
            Livre livre = getLivreById(idLivre);
            if (livre != null) {
                return livreDAO.delete(livre);
            }
            return false;
        } catch (Exception e) {
            System.err.println(" Erreur lors de la suppression du livre: " + e.getMessage());
            return false;
        }
    }

    public List<Livre> getAllLivres() {
        try {
            return livreDAO.getAll();
        } catch (Exception e) {
            System.err.println("Erreur lors de la récupération des livres: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public Livre getLivreById(int id) {
        try {
            Optional<Livre> result = livreDAO.get(id);
            return result.orElse(null);
        } catch (Exception e) {
            System.err.println("Erreur lors de la récupération du livre: " + e.getMessage());
            return null;
        }
    }

    public List<Livre> rechercherParISBN(String isbn) {
        try {
            if (isbn == null || isbn.trim().isEmpty()) {
                return new ArrayList<>();
            }
            Optional<Livre> livreOpt = livreDAO.getByISBN(isbn);
            List<Livre> result = new ArrayList<>();
            if (livreOpt.isPresent()) {
                result.add(livreOpt.get());
            }
            return result;

        } catch (Exception e) {
            System.err.println(" Erreur lors de la recherche par ISBN: " + e.getMessage());
            return new ArrayList<>();
        }

    }





















    // ===== MÉTHODES DE VÉRIFICATION =====

    public boolean existeParISBN(String isbn) {
        try {
            if (isbn == null || isbn.trim().isEmpty()) {
                return false;
            }

            List<Livre> livres = rechercherParISBN(isbn);
            return !livres.isEmpty();
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la vérification d'existence par ISBN: " + e.getMessage());
            return false;
        }
    }

    public boolean existeParISBNPourAutreLivre(String isbn, int idLivreActuel) {
        try {
            if (isbn == null || isbn.trim().isEmpty()) {
                return false;
            }

            List<Livre> livres = rechercherParISBN(isbn);
            return livres.stream()
                    .anyMatch(livre -> livre.getIdLivre() != idLivreActuel);
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la vérification d'unicité ISBN: " + e.getMessage());
            return false;
        }
    }

    // ===== MÉTHODES DE VALIDATION =====

    public boolean validerLivre(Livre livre) {
        if (livre == null) {
            return false;
        }

        try {
            // Validation du titre
            if (livre.getTitre() == null || livre.getTitre().trim().isEmpty()) {
                System.err.println("❌ Le titre du livre est obligatoire");
                return false;
            }

            // Validation de l'ISBN
            if (livre.getISBN() == null || livre.getISBN().trim().isEmpty()) {
                System.err.println("❌ L'ISBN du livre est obligatoire");
                return false;
            }

            // Validation de l'auteur
            if (livre.getAuteur() == null || livre.getAuteur().trim().isEmpty()) {
                System.err.println("❌ L'auteur du livre est obligatoire");
                return false;
            }

            // Validation de l'éditeur
            if (livre.getEditeur() == null || livre.getEditeur().trim().isEmpty()) {
                System.err.println("❌ L'éditeur du livre est obligatoire");
                return false;
            }

            // Validation des prix
            if (livre.getPrixAchat() < 0) {
                System.err.println("❌ Le prix d'achat ne peut pas être négatif");
                return false;
            }

            if (livre.getPrixVente() < 0) {
                System.err.println("❌ Le prix de vente ne peut pas être négatif");
                return false;
            }

            if (livre.getPrixVente() < livre.getPrixAchat()) {
                System.err.println("❌ Le prix de vente ne peut pas être inférieur au prix d'achat");
                return false;
            }

            // Validation de la quantité
            if (livre.getQuantite() < 0) {
                System.err.println("❌ La quantité ne peut pas être négative");
                return false;
            }

            // Validation du fournisseur
            if (livre.getFournisseur() == null) {
                System.err.println("❌ Un fournisseur doit être assigné au livre");
                return false;
            }

            // Vérifier que le fournisseur existe
            Fournisseur fournisseur = livre.getFournisseur();
            if (fournisseurDAO.get(fournisseur.getIdFournisseur()).isEmpty()) {
                System.err.println("❌ Le fournisseur assigné n'existe pas");
                return false;
            }

            // Validation des catégories
            if (livre.getCategories() == null || livre.getCategories().isEmpty()) {
                System.err.println("❌ Au moins une catégorie doit être assignée au livre");
                return false;
            }

            return true;

        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la validation du livre: " + e.getMessage());
            return false;
        }
    }











}