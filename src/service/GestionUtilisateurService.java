package service;

import model.Utilisateur;
import model.Role;
import DAO.UtilisateurDAO;
import java.util.List;
import java.util.Optional;

public class GestionUtilisateurService {
    private UtilisateurDAO utilisateurDAO;
    private AuthentificationService authService;

    public GestionUtilisateurService(AuthentificationService authService) {
        this.utilisateurDAO = new UtilisateurDAO();
        this.authService = authService;
    }

    public boolean ajouterVendeur(String nom, String prenom, String email,
                                  String nomUtilisateur, String motDePasse) {
        if (!authService.estAdmin()) {
            System.err.println(" Permission refusée : Seul l'administrateur peut ajouter des utilisateurs");
            return false;
        }

        try {
            if (utilisateurDAO.nomUtilisateurExiste(nomUtilisateur)) {
                System.err.println(" Ce nom d'utilisateur est déjà utilisé");
                return false;
            }

            if (utilisateurDAO.emailExiste(email)) {
                System.err.println(" Cet email est déjà utilisé");
                return false;
            }

            Utilisateur nouveauVendeur = new Utilisateur(nom, prenom, email, nomUtilisateur, motDePasse, Role.VENDEUR);
            int id = utilisateurDAO.save(nouveauVendeur);

            if (id != -1) {
                System.out.println(" Vendeur ajouté avec succès - ID: " + id);
                return true;
            } else {
                System.err.println("Erreur lors de l'ajout du vendeur");
                return false;
            }
        } catch (Exception e) {
            System.err.println("Erreur lors de l'ajout du vendeur: " + e.getMessage());
            return false;
        }
    }

    public boolean ajouterGerant(String nom, String prenom, String email,
                                 String nomUtilisateur, String motDePasse) {
        if (!authService.estAdmin()) {
            System.err.println("Permission refusée : Seul l'administrateur peut ajouter des gérants");
            return false;
        }
        try {
            if (utilisateurDAO.nomUtilisateurExiste(nomUtilisateur)) {
                System.err.println("Ce nom d'utilisateur est déjà utilisé");
                return false;
            }

            if (utilisateurDAO.emailExiste(email)) {
                System.err.println("Cet email est déjà utilisé");
                return false;
            }

            Utilisateur nouveauGerant = new Utilisateur(nom, prenom, email, nomUtilisateur, motDePasse, Role.GERANT);
            int id = utilisateurDAO.save(nouveauGerant);

            if (id != -1) {
                System.out.println("Gérant ajouté avec succès - ID: " + id);
                return true;
            } else {
                System.err.println("Erreur lors de l'ajout du gérant");
                return false;
            }
        } catch (Exception e) {
            System.err.println("Erreur lors de l'ajout du gérant: " + e.getMessage());
            return false;
        }
    }

    public boolean activerUtilisateur(int idUtilisateur) {
        if (!authService.estAdmin()) {
            System.err.println("Permission refusée : Seul l'administrateur peut activer les utilisateurs");
            return false;
        }

        try {
            Optional<Utilisateur> utilisateurOpt = utilisateurDAO.get(idUtilisateur);
            if (utilisateurOpt.isEmpty()) {
                System.err.println("Utilisateur non trouvé");
                return false;
            }

            Utilisateur utilisateur = utilisateurOpt.get();
            utilisateur.setActif(true);
            boolean success = utilisateurDAO.update(utilisateur);

            if (success) {
                System.out.println("Utilisateur activé avec succès");
            } else {
                System.err.println("Erreur lors de l'activation de l'utilisateur");
            }
            return success;

        } catch (Exception e) {
            System.err.println("Erreur lors de l'activation de l'utilisateur: " + e.getMessage());
            return false;
        }
    }

    public boolean desactiverUtilisateur(int idUtilisateur) {
        if (!authService.estAdmin()) {
            System.err.println("Permission refusée : Seul l'administrateur peut désactiver les utilisateurs");
            return false;
        }

        try {
            Optional<Utilisateur> utilisateurOpt = utilisateurDAO.get(idUtilisateur);
            if (utilisateurOpt.isEmpty()) {
                System.err.println("Utilisateur non trouvé");
                return false;
            }

            Utilisateur utilisateur = utilisateurOpt.get();

            if (utilisateur.estGerant() && utilisateur.getIdUtilisateur() == 1) {
                System.err.println("Impossible de désactiver le compte gérant principal");
                return false;
            }

            if (utilisateur.getIdUtilisateur() == authService.getUtilisateurConnecte().getIdUtilisateur()) {
                System.err.println("Impossible de désactiver votre propre compte");
                return false;
            }

            utilisateur.setActif(false);
            boolean success = utilisateurDAO.update(utilisateur);

            if (success) {
                System.out.println("Utilisateur désactivé avec succès");
            } else {
                System.err.println("Erreur lors de la désactivation de l'utilisateur");
            }
            return success;

        } catch (Exception e) {
            System.err.println("Erreur lors de la désactivation de l'utilisateur: " + e.getMessage());
            return false;
        }
    }

    public boolean modifierUtilisateur(int idUtilisateur, String nom, String prenom, String email,
                                       String nomUtilisateur, Role role) {
        if (!authService.estAdmin()) {
            System.err.println("Permission refusée : Seul l'administrateur peut modifier les utilisateurs");
            return false;
        }
        try {
            Optional<Utilisateur> utilisateurOpt = utilisateurDAO.get(idUtilisateur);
            if (utilisateurOpt.isEmpty()) {
                System.err.println("Utilisateur non trouvé");
                return false;
            }

            Utilisateur utilisateur = utilisateurOpt.get();

            if (utilisateur.estGerant() && utilisateur.getIdUtilisateur() == 1) {
                System.err.println("Impossible de modifier le compte gérant principal");
                return false;
            }

            Optional<Utilisateur> existant = utilisateurDAO.getByNomUtilisateur(nomUtilisateur);
            if (existant.isPresent() && existant.get().getIdUtilisateur() != idUtilisateur) {
                System.err.println("Ce nom d'utilisateur est déjà utilisé");
                return false;
            }

            if (utilisateurDAO.emailExiste(email) && !utilisateur.getEmail().equals(email)) {
                System.err.println("Cet email est déjà utilisé");
                return false;
            }

            utilisateur.setNom(nom);
            utilisateur.setPrenom(prenom);
            utilisateur.setEmail(email);
            utilisateur.setNomUtilisateur(nomUtilisateur);
            utilisateur.setRole(role);

            boolean success = utilisateurDAO.update(utilisateur);
            if (success) {
                System.out.println("Utilisateur modifié avec succès");
            } else {
                System.err.println("Erreur lors de la modification de l'utilisateur");
            }
            return success;

        } catch (Exception e) {
            System.err.println("Erreur lors de la modification de l'utilisateur: " + e.getMessage());
            return false;
        }
    }



    public List<Utilisateur> listerTousUtilisateurs() {
        if (!authService.estAdmin()) {
            System.err.println("Permission refusée : Seul l'administrateur peut lister tous les utilisateurs");
            return List.of();
        }
        return utilisateurDAO.getAll();
    }

    public boolean reinitialiserMotDePasse(int idUtilisateur, String nouveauMotDePasse) {
        if (!authService.estAdmin()) {
            System.err.println("Permission refusée : Seul l'administrateur peut réinitialiser les mots de passe");
            return false;
        }

        try {
            Optional<Utilisateur> utilisateurOpt = utilisateurDAO.get(idUtilisateur);
            if (utilisateurOpt.isEmpty()) {
                System.err.println("Utilisateur non trouvé");
                return false;
            }

            Utilisateur utilisateur = utilisateurOpt.get();
            utilisateur.setMotDePasse(nouveauMotDePasse);

            boolean success = utilisateurDAO.update(utilisateur);
            if (success) {
                System.out.println("Mot de passe réinitialisé avec succès");
            } else {
                System.err.println("Erreur lors de la réinitialisation du mot de passe");
            }
            return success;

        } catch (Exception e) {
            System.err.println("Erreur lors de la réinitialisation du mot de passe: " + e.getMessage());
            return false;
        }
    }
}