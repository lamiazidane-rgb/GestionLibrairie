package model;

public class LigneVente {
    private int idLigne;
    private Vente vente;
    private Livre livre;
    private int quantite;
    private double prixUnitaire;


    public Vente getVente() {  // Nouveau getter
        return vente;
    }

    public void setVente(Vente vente) {  // Nouveau setter
        this.vente = vente;
    }
    public LigneVente() {
    }

    public LigneVente(Livre livre, double prixUnitaire, int quantite) {
        this.livre = livre;
        this.prixUnitaire = prixUnitaire;
        this.quantite = quantite;
    }

    public int getIdLigne() {
        return idLigne;
    }

    public void setIdLigne(int idLigne) {
        this.idLigne = idLigne;
    }




    public Livre getLivre() {
        return livre;
    }

    public void setLivre(Livre livre) {
        this.livre = livre;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive");
        }
        this.quantite = quantite;
    }

    public double getPrixUnitaire() {
        return prixUnitaire;
    }

    public void setPrixUnitaire(double prixUnitaire) {
        if (prixUnitaire < 0) {
            throw new IllegalArgumentException("Le prix unitaire ne peut pas être négatif");
        }
        this.prixUnitaire = prixUnitaire;
    }

    public double getMontantLigne() {
        return quantite * prixUnitaire;
    }

    @Override
    public String toString() {
        return "LigneVente{" +
                "idLigne=" + idLigne +
                ", idVente=" + (vente != null ? vente.getIdVente() : "null") +
                ", livre=" + (livre != null ? livre.getTitre() : "null") +
                ", quantite=" + quantite +
                ", prixUnitaire=" + prixUnitaire +
                ", montantLigne=" + getMontantLigne() +
                '}';
    }
}