package model;

public class LigneCommande {
    private int idLigne;
    private CommandeFournisseur commandeFournisseur;
    private Livre livre;
    private int quantite;
    private double prixAchat;
    public LigneCommande() {

    }




    public int getIdLigne() {
        return idLigne;
    }

    public CommandeFournisseur getCommandeFournisseur() {
        return commandeFournisseur;
    }

    public Livre getLivre() {
        return livre;
    }

    public int getQuantite() {
        return quantite;
    }

    public double getPrixAchat() {
        return prixAchat;
    }


    public void setIdLigne(int idLigne) {
        try {
            if (idLigne <= 0) {
                throw new IllegalArgumentException("L'identifiant de ligne doit être positif");
            }
            this.idLigne = idLigne;
        } catch (IllegalArgumentException e) {
            System.err.println("Erreur setIdLigne : " + e.getMessage());
            throw e;
        }
    }

    public void setCommandeFournisseur(CommandeFournisseur commandeFournisseur) {
        try {
            if (commandeFournisseur == null) {
                throw new IllegalArgumentException("La commande fournisseur ne peut pas être null");
            }
            this.commandeFournisseur = commandeFournisseur;
        } catch (IllegalArgumentException e) {
            System.err.println("Erreur setCommandeFournisseur : " + e.getMessage());
            throw e;
        }
    }

    public void setLivre(Livre livre) {
        try {
            if (livre == null) {
                throw new IllegalArgumentException("Le livre ne peut pas être null");
            }
            this.livre = livre;
        } catch (IllegalArgumentException e) {
            System.err.println("Erreur setLivre : " + e.getMessage());
            throw e;
        }
    }

    public void setQuantite(int quantite) {
        try {
            if (quantite <= 0) {
                throw new IllegalArgumentException("La quantité doit être supérieure à 0");
            }
            if (commandeFournisseur != null && !commandeFournisseur.estModifiable()) {
                throw new IllegalStateException("Impossible de modifier une ligne d'une commande non modifiable");
            }
            this.quantite = quantite;
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.err.println("Erreur setQuantite : " + e.getMessage());
            throw e;
        }
    }

    public void setPrixAchat(double prixAchat) {
        try {
            if (prixAchat < 0) {
                throw new IllegalArgumentException("Le prix d'achat ne peut pas être négatif");
            }
            if (commandeFournisseur != null && !commandeFournisseur.estModifiable()) {
                throw new IllegalStateException("Impossible de modifier une ligne d'une commande non modifiable");
            }
            this.prixAchat = prixAchat;
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.err.println("Erreur setPrixAchat : " + e.getMessage());
            throw e;
        }
    }

    public double getMontantLigne() {
        return quantite * prixAchat;
    }



    @Override
    public String toString() {
        return "LigneCommande{" +
                "idLigne=" + idLigne +
                ", livre=" + (livre != null ? livre.getTitre() : "Aucun") +
                ", quantite=" + quantite +
                ", prixAchat=" + prixAchat +
                ", montantLigne=" + getMontantLigne() +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        LigneCommande that = (LigneCommande) obj;
        return idLigne == that.idLigne;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(idLigne);
    }
}