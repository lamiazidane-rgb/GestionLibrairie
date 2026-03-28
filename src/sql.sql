//table livre
CREATE TABLE `livre` (
                         `idLivre` int(11) NOT NULL AUTO_INCREMENT,
                         `ISBN` varchar(20) NOT NULL,
                         `titre` varchar(100) NOT NULL,
                         `auteur` varchar(80) NOT NULL,
                         `editeur` varchar(80) NOT NULL,
                         `prixAchat` decimal(10,2) NOT NULL,
                         `prixVente` decimal(10,2) NOT NULL,
                         `quantite` int(11) NOT NULL DEFAULT 0 CHECK (`quantite` >= 0),
                         `etatStock` enum('EN_STOCK','EN_COMMANDE','EPUISÉ') NOT NULL DEFAULT 'EN_STOCK',
                         `datePublication` date DEFAULT NULL,
                         `langue` enum('Français','Anglais','Arabe','Espagnol','Allemand','Italien','Portugais','Turc','Chinois','Japonais','Coréen','Russe','Hindi','Persan','Latin') DEFAULT 'Français',
                         `idFournisseur` int(11) NOT NULL,
                         `categories` set('SCIENCE_FICTION','ROMAN','HISTOIRE','AVENTURE','EDUCATION') NOT NULL,
                         PRIMARY KEY (`idLivre`),
                         UNIQUE KEY `ISBN` (`ISBN`),
                         KEY `idFournisseur` (`idFournisseur`),
                         CONSTRAINT `livre_ibfk_1` FOREIGN KEY (`idFournisseur`) REFERENCES `fournisseur` (`idFournisseur`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci


//table fournisseur
CREATE TABLE `fournisseur` (
                               `idFournisseur` int(11) NOT NULL AUTO_INCREMENT,
                               `nom` varchar(80) NOT NULL,
                               `prenom` varchar(80) NOT NULL,
                               `adresse` varchar(100) NOT NULL,
                               `telephone` varchar(20) NOT NULL,
                               `email` varchar(50) NOT NULL,
                               `specialite` enum('SCIENCE_FICTION','ROMAN','AVENTURE','HISTOIRE','EDUCATION') NOT NULL,
                               PRIMARY KEY (`idFournisseur`),
                               UNIQUE KEY `telephone` (`telephone`),
                               UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci


//table commandefournisseur
CREATE TABLE `commandefournisseur` (
                                       `idCommande` int(11) NOT NULL AUTO_INCREMENT,
                                       `idFournisseur` int(11) NOT NULL,
                                       `dateCommande` date DEFAULT curdate(),
                                       `montantTotal` decimal(10,2) DEFAULT 0.00,
                                       `statut` enum('EN_ATTENTE','EN_COURS','RECUE','ANNULEE') NOT NULL,
                                       PRIMARY KEY (`idCommande`),
                                       KEY `idFournisseur` (`idFournisseur`),
                                       CONSTRAINT `commandefournisseur_ibfk_1` FOREIGN KEY (`idFournisseur`) REFERENCES `fournisseur` (`idFournisseur`)
) ENGINE=InnoDB AUTO_INCREMENT=20 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci


//table ligne commande
CREATE TABLE `lignecommande` (
                                 `idLigne` int(11) NOT NULL AUTO_INCREMENT,
                                 `idCommande` int(11) NOT NULL,
                                 `idLivre` int(11) NOT NULL,
                                 `quantite` int(11) NOT NULL CHECK (`quantite` > 0),
                                 `prixAchat` decimal(10,2) NOT NULL,
                                 PRIMARY KEY (`idLigne`),
                                 KEY `idCommande` (`idCommande`),
                                 KEY `idLivre` (`idLivre`),
                                 CONSTRAINT `lignecommande_ibfk_1` FOREIGN KEY (`idCommande`) REFERENCES `commandefournisseur` (`idCommande`),
                                 CONSTRAINT `lignecommande_ibfk_2` FOREIGN KEY (`idLivre`) REFERENCES `livre` (`idLivre`)
) ENGINE=InnoDB AUTO_INCREMENT=30 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci

//ligne vente
CREATE TABLE `lignevente` (
                              `idLigne` int(11) NOT NULL AUTO_INCREMENT,
                              `idVente` int(11) NOT NULL,
                              `idLivre` int(11) NOT NULL,
                              `quantite` int(11) NOT NULL CHECK (`quantite` > 0),
                              `prixUnitaire` decimal(10,2) NOT NULL,
                              PRIMARY KEY (`idLigne`),
                              KEY `idVente` (`idVente`),
                              KEY `idLivre` (`idLivre`),
                              CONSTRAINT `lignevente_ibfk_1` FOREIGN KEY (`idVente`) REFERENCES `vente` (`idVente`),
                              CONSTRAINT `lignevente_ibfk_2` FOREIGN KEY (`idLivre`) REFERENCES `livre` (`idLivre`)
) ENGINE=InnoDB AUTO_INCREMENT=98 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci

//table utilisateur
CREATE TABLE `utilisateur` (
                               `idUtilisateur` int(11) NOT NULL AUTO_INCREMENT,
                               `nom` varchar(100) NOT NULL,
                               `prenom` varchar(100) NOT NULL,
                               `email` varchar(255) NOT NULL,
                               `nomUtilisateur` varchar(50) NOT NULL,
                               `motDePasse` varchar(255) NOT NULL,
                               `role` enum('ADMIN','GERANT','VENDEUR') NOT NULL,
                               `actif` tinyint(1) DEFAULT 1,
                               `dateCreation` timestamp NOT NULL DEFAULT current_timestamp(),
                               PRIMARY KEY (`idUtilisateur`),
                               UNIQUE KEY `email` (`email`),
                               UNIQUE KEY `nomUtilisateur` (`nomUtilisateur`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci


//table vente
CREATE TABLE `vente` (
                         `idVente` int(11) NOT NULL AUTO_INCREMENT,
                         `dateVente` date DEFAULT curdate(),
                         `total` decimal(10,2) DEFAULT 0.00,
                         `idUtilisateur` int(11) DEFAULT NULL,
                         PRIMARY KEY (`idVente`),
                         KEY `fk_vente_vendeur` (`idUtilisateur`),
                         CONSTRAINT `fk_vente_vendeur` FOREIGN KEY (`idUtilisateur`) REFERENCES `utilisateur` (`idUtilisateur`)
) ENGINE=InnoDB AUTO_INCREMENT=75 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
