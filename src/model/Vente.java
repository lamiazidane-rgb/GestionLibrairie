package model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Vente {
    private int idVente;
    private Date dateVente;
    private double total;
    private List<LigneVente> ligneVentes;
    private Utilisateur vendeur;

    public Utilisateur getVendeur() {
        return vendeur;
    }

    public void setVendeur(Utilisateur vendeur) {
        this.vendeur = vendeur;
    }
    public Vente() {
        this.dateVente = new Date();
        this.total = 0.0;
        this.ligneVentes = new ArrayList<>();
    }

    public int getIdVente() {
        return idVente;
    }

    public void setIdVente(int idVente) {
        this.idVente = idVente;
    }

    public Date getDateVente() {
        return dateVente;
    }

    public void setDateVente(Date dateVente) {
        this.dateVente = dateVente;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public List<LigneVente> getLigneVentes() {
        return new ArrayList<>(ligneVentes);
    }

    public void setLigneVentes(List<LigneVente> ligneVentes) {
        this.ligneVentes = new ArrayList<>(ligneVentes);
        calculerMontantTotal();
    }



    public double calculerMontantTotal() {
        double somme = 0.0;
        for (LigneVente ligne : ligneVentes) {
            if (ligne != null) {
                somme += ligne.getMontantLigne();
            }
        }
        this.total = somme;
        return somme;
    }



    @Override
    public String toString() {
        return "Vente{" +
                "idVente=" + idVente +
                ", dateVente=" + dateVente +
                ", total=" + total +
                ", nbLignes=" + ligneVentes.size() +
                '}';
    }
}