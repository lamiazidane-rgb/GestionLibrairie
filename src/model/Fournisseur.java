package model;

import java.util.Objects;

public class Fournisseur {
    private int idFournisseur;
    private String nom;
    private String prenom;
    private String adresse;
    private String telephone;
    private String email;
    private Specialite specialite;


    public enum Specialite {

        SCIENCE_FICTION,
        ROMAN,
        AVENTURE,

        HISTOIRE,
        EDUCATION;

        public static Specialite fromString(String text) {
            for (Specialite specialite : Specialite.values()) {
                if (specialite.name().equalsIgnoreCase(text)) {
                    return specialite;
                }
            }
            return AVENTURE;
        }
    }


    public Fournisseur() {
        this.specialite = Specialite.AVENTURE; // Valeur par défaut
    }

    public Fournisseur(String nom, String prenom, String adresse, String telephone, String email) {
        this();
        this.nom = nom;
        this.prenom = prenom;
        this.adresse = adresse;
        this.telephone = telephone;
        this.email = email;
    }

    public Fournisseur(String nom, String prenom, String adresse, String telephone,
                       String email, Specialite specialite) {
        this(nom, prenom, adresse, telephone, email);
        this.specialite = specialite;
    }


    public int getIdFournisseur() {
        return idFournisseur;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getAdresse() {
        return adresse;
    }

    public String getTelephone() {
        return telephone;
    }

    public String getEmail() {
        return email;
    }

    public Specialite getSpecialite() {
        return specialite;
    }


    public void setIdFournisseur(int idFournisseur) {
        if (idFournisseur <= 0)
            throw new IllegalArgumentException("ID fournisseur invalide");
        this.idFournisseur = idFournisseur;
    }

    public void setNom(String nom) {
        if (nom == null || nom.trim().isEmpty())
            throw new IllegalArgumentException("Nom invalide");
        this.nom = nom.trim();
    }

    public void setPrenom(String prenom) {
        this.prenom = (prenom != null) ? prenom.trim() : "";
    }

    public void setAdresse(String adresse) {
        this.adresse = (adresse != null) ? adresse.trim() : "";
    }

    public void setTelephone(String telephone) {
        if (telephone == null || telephone.trim().isEmpty())
            throw new IllegalArgumentException("Téléphone invalide");
        this.telephone = telephone.trim();
    }

    public void setEmail(String email) {
        if (email == null || email.trim().isEmpty())
            throw new IllegalArgumentException("Email invalide");
        if (!isValidEmail(email))
            throw new IllegalArgumentException("Format d'email invalide");
        this.email = email.trim().toLowerCase();
    }

    public void setSpecialite(Specialite specialite) {
        if (specialite == null)
            throw new IllegalArgumentException("Spécialité invalide");
        this.specialite = specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = Specialite.fromString(specialite);
    }


    public String getNomComplet() {
        return nom + " " + prenom;
    }

    public boolean peutFournirCategorie(Livre.Categorie categorie) {

        Specialite specialiteCorrespondante = convertCategorieToSpecialite(categorie);
        return this.specialite == specialiteCorrespondante;
    }

    private Specialite convertCategorieToSpecialite(Livre.Categorie categorie) {
        switch (categorie) {

            case SCIENCE_FICTION: return Specialite.SCIENCE_FICTION;
            case ROMAN: return Specialite.ROMAN;

            case EDUCATION:return Specialite.EDUCATION;
            case HISTOIRE: return Specialite.HISTOIRE;

            default: return Specialite.AVENTURE;
        }
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Fournisseur that = (Fournisseur) obj;
        return idFournisseur == that.idFournisseur &&
                Objects.equals(email, that.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idFournisseur, email);
    }

    @Override
    public String toString() {
        return String.format("Fournisseur{id=%d, nom='%s', prenom='%s', email='%s', specialite=%s}",
                idFournisseur, nom, prenom, email, specialite);
    }




}