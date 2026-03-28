package service;

import model.Utilisateur;
import model.Role;
import DAO.UtilisateurDAO;
import java.util.Optional;

public class AuthentificationService {
    private UtilisateurDAO utilisateurDAO;
    private Utilisateur utilisateurConnecte;

    public AuthentificationService() {
        this.utilisateurDAO = new UtilisateurDAO();
        this.utilisateurConnecte = null;
    }

    public boolean connecter(String nomUtilisateur, String motDePasse) {
        Optional<Utilisateur> utilisateurOpt = utilisateurDAO.authentifier(nomUtilisateur, motDePasse);

        if (utilisateurOpt.isPresent()) {
            this.utilisateurConnecte = utilisateurOpt.get();
            System.out.println(" Connexion réussie Bienvenue " + utilisateurConnecte.getNomComplet());
            return true;
        } else {
            System.err.println("echec de la connexion  Nom d'utilisateur ou mot de passe incorrect");
            return false;
        }
    }

    public void deconnecter() {
        if (utilisateurConnecte != null) {
            System.out.println(" Déconnexion de " + utilisateurConnecte.getNomComplet());
            this.utilisateurConnecte = null;
        }
    }

    public boolean estConnecte() {
        return utilisateurConnecte != null;
    }
    public String getUtilisateurConnecteRole() {
        return utilisateurConnecte != null ? utilisateurConnecte.getRole().name() : null;
    }

    public Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
    }




    public boolean estAdmin() {
        return estConnecte() && utilisateurConnecte.getRole() == Role.ADMIN;
    }

    public boolean peutGererUtilisateurs() {
        return estAdmin() ;
    }


}