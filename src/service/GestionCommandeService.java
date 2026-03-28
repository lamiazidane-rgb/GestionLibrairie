package service;

import DAO.*;
import model.*;


import javax.swing.*;


public class GestionCommandeService {

    private CommandeFournisseurDAO commandeDAO;
    private LivreDAO livreDAO;
    private FournisseurDAO fournisseurDAO;
    private LigneCommandeDAO ligneCommandeDAO;
    private JFrame parentFrame;

    public GestionCommandeService() {
        this.fournisseurDAO = new FournisseurDAO();
        this.livreDAO = new LivreDAO(fournisseurDAO);
        this.commandeDAO = new CommandeFournisseurDAO();
        this.ligneCommandeDAO = new LigneCommandeDAO();


        ligneCommandeDAO.setLivreDAO(livreDAO);
        ligneCommandeDAO.setCommandeFournisseurDAO(commandeDAO);

        commandeDAO.setLigneCommandeDAO(ligneCommandeDAO);
    }









}