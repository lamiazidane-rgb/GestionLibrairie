package model;

import java.util.*;
import java.util.stream.Collectors;

public class Livre {
    private String imagePath;
    private String description;
    private int idLivre;
    private String ISBN;
    private String titre;
    private String auteur;
    private String editeur;
    private double prixAchat;
    private double prixVente;
    private int quantite;
    private Date datePublication;
    private EtatStock etatStock;
    private Langue langue;
    private Set<Categorie> categories;
    private Fournisseur fournisseur;

    public enum EtatStock {
        EN_STOCK, EN_COMMANDE, EPUISE
    }

    public enum Langue {
        FRANCAIS("Français"),
        ANGLAIS("Anglais"),
        ARABE("Arabe"),
        ESPAGNOL("Espagnol"),
        ALLEMAND("Allemand"),
        ITALIEN("Italien"),
        PORTUGAIS("Portugais"),
        TAMAZIGHT("Tamazight"),
        RUSSE("Russe");


        private final String nomAffichage;

        Langue(String nomAffichage) {
            this.nomAffichage = nomAffichage;
        }

        public String getNomAffichage() {
            return nomAffichage;
        }

        @Override
        public String toString() {
            return nomAffichage;
        }

        public static Langue fromString(String text) {
            for (Langue langue : Langue.values()) {
                if (langue.nomAffichage.equalsIgnoreCase(text)) {
                    return langue;
                }
            }
            return FRANCAIS;
        }
    }


    public enum Categorie {

        SCIENCE_FICTION("Science-Fiction"),
        ROMAN("Roman"),
        HISTOIRE("Histoire"),
        AVENTURE("Aventeure"),
        EDUCATION("Eduction")
        ;

        private final String nomAffichage;

        Categorie(String nomAffichage) {
            this.nomAffichage = nomAffichage;
        }

        public String getNomAffichage() {
            return nomAffichage;
        }

        @Override
        public String toString() {
            return nomAffichage;
        }

        public static Categorie fromString(String text) {
            for (Categorie categorie : Categorie.values()) {
                if (categorie.nomAffichage.equalsIgnoreCase(text) ||
                        categorie.name().equalsIgnoreCase(text)) {
                    return categorie;
                }
            }
            return AVENTURE;
        }

        public static Set<Categorie> fromStringSet(String categoriesString) {
            if (categoriesString == null || categoriesString.trim().isEmpty()) {
                return EnumSet.noneOf(Categorie.class);
            }

            Set<Categorie> categories = EnumSet.noneOf(Categorie.class);
            String[] parts = categoriesString.split(",");
            for (String part : parts) {
                try {
                    categories.add(Categorie.fromString(part.trim()));
                } catch (IllegalArgumentException e) {

                }
            }
            return categories;
        }

        public static String toStringSet(Set<Categorie> categories) {
            if (categories == null || categories.isEmpty()) {
                return "";
            }
            return categories.stream()
                    .map(Categorie::name)
                    .collect(Collectors.joining(","));
        }
    }


    public Livre() {
        this.categories = EnumSet.noneOf(Categorie.class);
        this.datePublication = new Date();
        this.langue = Langue.FRANCAIS;
        this.etatStock = EtatStock.EN_STOCK;
        this.quantite = 0;
    }

    public Livre(String titre, double prixVente, int quantite) {
        this();
        this.titre = titre;
        this.prixVente = prixVente;
        this.quantite = quantite;
        mettreAJourEtatStock();
    }

    public Livre(String ISBN, String titre, String auteur, String editeur,
                 double prixAchat, double prixVente, int quantite) {
        this();
        this.ISBN = ISBN;
        this.titre = titre;
        this.auteur = auteur;
        this.editeur = editeur;
        this.prixAchat = prixAchat;
        this.prixVente = prixVente;
        this.quantite = quantite;
        mettreAJourEtatStock();
    }


    public int getIdLivre() { return idLivre; }
    public String getISBN() { return ISBN; }
    public String getTitre() { return titre; }
    public String getAuteur() { return auteur; }
    public String getEditeur() { return editeur; }
    public double getPrixAchat() { return prixAchat; }
    public double getPrixVente() { return prixVente; }
    public int getQuantite() { return quantite; }
    public Date getDatePublication() { return datePublication; }
    public EtatStock getEtatStock() { return etatStock; }
    public Langue getLangue() { return langue; }
    public Set<Categorie> getCategories() { return EnumSet.copyOf(categories); } // Retourne une copie
    public Fournisseur getFournisseur() { return fournisseur; }
    public String getImagePath() { return imagePath; }
    public String getDescription() { return description; }

    // Setters
    public void setIdLivre(int idLivre) {
        if (idLivre <= 0) throw new IllegalArgumentException("ID livre invalide");
        this.idLivre = idLivre;
    }

    public void setISBN(String ISBN) {
        if (ISBN == null || ISBN.trim().isEmpty()) {
            throw new IllegalArgumentException("ISBN invalide: ne peut pas être vide");
        }

        String cleanISBN = ISBN.replaceAll("[\\s-]", "");


        if (cleanISBN.length() != 10 && cleanISBN.length() != 13) {
            throw new IllegalArgumentException(
                    "ISBN invalide: doit contenir 10 ou 13 chiffres (actuel: " + cleanISBN.length() + ")"
            );
        }

        if (cleanISBN.length() == 10) {
            if (!cleanISBN.substring(0, 9).matches("\\d{9}")) {
                throw new IllegalArgumentException("ISBN-10 invalide: les 9 premiers caractères doivent être des chiffres");
            }
            char lastChar = cleanISBN.charAt(9);
            if (!Character.isDigit(lastChar) && lastChar != 'X' && lastChar != 'x') {
                throw new IllegalArgumentException("ISBN-10 invalide: le dernier caractère doit être un chiffre ou 'X'");
            }
        } else if (cleanISBN.length() == 13) {
            if (!cleanISBN.matches("\\d{13}")) {
                throw new IllegalArgumentException("ISBN-13 invalide: doit contenir exactement 13 chiffres");
            }
        }

        this.ISBN = ISBN;
    }

    public void setTitre(String titre) {
        if (titre == null || titre.trim().isEmpty())
            throw new IllegalArgumentException("Titre invalide");
        this.titre = titre.trim();
    }

    public void setAuteur(String auteur) {
        this.auteur = (auteur != null) ? auteur.trim() : "";
    }

    public void setEditeur(String editeur) {
        this.editeur = (editeur != null) ? editeur.trim() : "";
    }

    public void setPrixAchat(double prixAchat) {
        if (prixAchat < 0) throw new IllegalArgumentException("Prix d'achat invalide");
        this.prixAchat = prixAchat;
    }

    public void setPrixVente(double prixVente) {
        if (prixVente < 0) throw new IllegalArgumentException("Prix de vente invalide");
        this.prixVente = prixVente;
    }

    public void setQuantite(int quantite) {
        if (quantite < 0) throw new IllegalArgumentException("Quantité invalide");
        this.quantite = quantite;
        mettreAJourEtatStock();
    }

    public void setDatePublication(Date datePublication) {
        this.datePublication = (datePublication != null) ? datePublication : new Date();
    }

    public void setEtatStock(EtatStock etatStock) {
        if (etatStock == null) throw new IllegalArgumentException("État stock invalide");
        this.etatStock = etatStock;
    }

    public void setLangue(Langue langue) {
        if (langue == null) throw new IllegalArgumentException("Langue invalide");
        this.langue = langue;
    }

    public void setLangue(String langue) {
        this.langue = Langue.fromString(langue);
    }

    public void setCategories(Set<Categorie> categories) {
        this.categories = (categories != null) ? EnumSet.copyOf(categories) : EnumSet.noneOf(Categorie.class);
    }

    public void setCategoriesFromString(String categoriesString) {
        this.categories = Categorie.fromStringSet(categoriesString);
    }

    public void setFournisseur(Fournisseur fournisseur) {
        if (fournisseur == null) {
            throw new IllegalArgumentException("Un livre doit avoir un fournisseur");
        }
        this.fournisseur = fournisseur;
    }


    public void setDescription(String description) {
        this.description = description;
    }
    public void mettreAJourEtatStock() {
        if (quantite == 0) {
            this.etatStock = EtatStock.EPUISE;
        } else if (quantite < 5) {
            this.etatStock = EtatStock.EN_COMMANDE;
        } else {
            this.etatStock = EtatStock.EN_STOCK;
        }
    }


    public String getCategoriesString() {
        return Categorie.toStringSet(categories);
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Livre livre = (Livre) obj;
        return idLivre == livre.idLivre &&
                Objects.equals(ISBN, livre.ISBN);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idLivre, ISBN);
    }

    @Override
    public String toString() {
        return String.format("Livre{id=%d, titre='%s', auteur='%s', stock=%d, prix=%.2f, fournisseur=%s, categories=%s}",
                idLivre, titre, auteur, quantite, prixVente,
                (fournisseur != null) ? fournisseur.getNom() : "Aucun",
                getCategoriesString());
    }


    public static class Builder {
        private String titre;
        private String ISBN;
        private String auteur;
        private String editeur;
        private double prixAchat;
        private double prixVente;
        private int quantite;
        private Fournisseur fournisseur;
        private Langue langue = Langue.FRANCAIS;
        private Set<Categorie> categories = EnumSet.noneOf(Categorie.class);

        public Builder titre(String titre) {
            this.titre = titre;
            return this;
        }

        public Builder ISBN(String ISBN) {
            this.ISBN = ISBN;
            return this;
        }

        public Builder auteur(String auteur) {
            this.auteur = auteur;
            return this;
        }

        public Builder editeur(String editeur) {
            this.editeur = editeur;
            return this;
        }

        public Builder prixAchat(double prixAchat) {
            this.prixAchat = prixAchat;
            return this;
        }

        public Builder prixVente(double prixVente) {
            this.prixVente = prixVente;
            return this;
        }

        public Builder quantite(int quantite) {
            this.quantite = quantite;
            return this;
        }

        public Builder fournisseur(Fournisseur fournisseur) {
            this.fournisseur = fournisseur;
            return this;
        }

        public Builder langue(Langue langue) {
            this.langue = langue;
            return this;
        }



        public Livre build() {
            Livre livre = new Livre();
            livre.setTitre(titre);
            livre.setISBN(ISBN);
            livre.setAuteur(auteur);
            livre.setEditeur(editeur);
            livre.setPrixAchat(prixAchat);
            livre.setPrixVente(prixVente);
            livre.setQuantite(quantite);
            livre.setFournisseur(fournisseur);
            livre.setLangue(langue);
            livre.setCategories(categories);
            return livre;
        }
    }


    public static Builder builder() {
        return new Builder();
    }
}