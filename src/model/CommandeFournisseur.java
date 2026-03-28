package model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class CommandeFournisseur {
    private int idCommande;
    private Date dateCommande;
    private double montantTotal;

    public enum Statut {
        EN_ATTENTE, EN_COURS, RECUE, ANNULEE
    }

    private Statut statut;
    private Fournisseur fournisseur;
    private List<LigneCommande> ligneCommandes;

    public CommandeFournisseur(Fournisseur fournisseur) {
        try {
            if (fournisseur == null) {
                throw new IllegalArgumentException("Le fournisseur ne peut pas être null");
            }
            this.fournisseur = fournisseur;
            this.ligneCommandes = new ArrayList<>();
            this.montantTotal = 0.0;
            this.dateCommande = new Date();
            this.statut = Statut.EN_ATTENTE;
        } catch (IllegalArgumentException e) {
            System.err.println("Erreur lors de la création de la commande : " + e.getMessage());
            throw e;
        }
    }



    public int getIdCommande() {
        return idCommande;
    }

    public void setIdCommande(int idCommande) {
        try {
            if (idCommande <= 0) {
                throw new IllegalArgumentException("L'identifiant de commande doit être positif");
            }
            this.idCommande = idCommande;
        } catch (IllegalArgumentException e) {
            System.err.println("Erreur setIdCommande : " + e.getMessage());
            throw e;
        }
    }

    public Date getDateCommande() {
        return dateCommande;
    }

    public void setDateCommande(Date dateCommande) {
        try {
            if (dateCommande == null) {
                throw new IllegalArgumentException("La date de commande ne peut pas être null");
            }
            if (dateCommande.after(new Date())) {
                throw new IllegalArgumentException("La date de commande ne peut pas être dans le futur");
            }
            this.dateCommande = dateCommande;
        } catch (IllegalArgumentException e) {
            System.err.println("Erreur setDateCommande : " + e.getMessage());
            throw e;
        }
    }

    public double getMontantTotal() {
        return montantTotal;
    }

    public void setMontantTotal(double montantTotal) {
        try {
            if (montantTotal < 0) {
                throw new IllegalArgumentException("Le montant total ne peut pas être négatif");
            }
            this.montantTotal = montantTotal;
        } catch (IllegalArgumentException e) {
            System.err.println("Erreur setMontantTotal : " + e.getMessage());
            throw e;
        }
    }

    public Statut getStatut() {
        return statut;
    }

    public void setStatut(Statut statut) {
        try {
            if (statut == null) {
                throw new IllegalArgumentException("Le statut ne peut pas être null");
            }
            this.statut = statut;
        } catch (IllegalArgumentException e) {
            System.err.println("Erreur setStatut : " + e.getMessage());
            throw e;
        }
    }

    public Fournisseur getFournisseur() {
        return fournisseur;
    }

    public void setFournisseur(Fournisseur fournisseur) {
        try {
            if (fournisseur == null) {
                throw new IllegalArgumentException("Le fournisseur ne peut pas être null");
            }
            this.fournisseur = fournisseur;
        } catch (IllegalArgumentException e) {
            System.err.println("Erreur setFournisseur : " + e.getMessage());
            throw e;
        }
    }

    public List<LigneCommande> getLigneCommandes() {
        return new ArrayList<>(ligneCommandes);
    }

    public void setLigneCommandes(List<LigneCommande> ligneCommandes) {
        try {
            if (ligneCommandes == null) {
                throw new IllegalArgumentException("La liste de lignes de commande ne peut pas être null");
            }
            this.ligneCommandes = new ArrayList<>(ligneCommandes);
            recalculerMontantTotal();
        } catch (IllegalArgumentException e) {
            System.err.println("Erreur setLigneCommandes : " + e.getMessage());
            throw e;
        }
    }


    public void ajouterLigneCommande(LigneCommande ligne) {
        try {
            if (ligne == null) {
                throw new IllegalArgumentException("La ligne de commande ne peut pas être null");
            }
            if (ligne.getQuantite() <= 0) {
                throw new IllegalArgumentException("La quantité doit être supérieure à 0");
            }
            if (this.statut == Statut.RECUE || this.statut == Statut.ANNULEE) {
                throw new IllegalStateException("Impossible d'ajouter une ligne à une commande " + this.statut);
            }


            for (LigneCommande existingLigne : ligneCommandes) {
                if (existingLigne.getLivre().equals(ligne.getLivre())) {
                    throw new IllegalArgumentException("Ce livre est déjà présent dans la commande");
                }
            }

            this.ligneCommandes.add(ligne);
            this.montantTotal += ligne.getMontantLigne();

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.err.println("Erreur ajouterLigneCommande : " + e.getMessage());
            throw e;
        }
    }



    public void recalculerMontantTotal() {
        this.montantTotal = 0;
        for (LigneCommande ligne : ligneCommandes) {
            this.montantTotal += ligne.getMontantLigne();
        }
    }




    public boolean estModifiable() {
        return this.statut == Statut.EN_ATTENTE || this.statut == Statut.EN_COURS;
    }



    @Override
    public String toString() {
        return "CommandeFournisseur{" +
                "idCommande=" + idCommande +
                ", dateCommande=" + dateCommande +
                ", montantTotal=" + montantTotal +
                ", statut=" + statut +
                ", fournisseur=" + (fournisseur != null ? fournisseur.getNom() : "Aucun") +
                ", nbLignes=" + ligneCommandes.size() +
                '}';
    }
}