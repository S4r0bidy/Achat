-- =====================================================================
-- Application de gestion des achats - schema de la base de donnees
-- MySQL / MariaDB - base : achat - encodage : utf8mb4
--
-- Import : mysql -u root -p < database/schema.sql
-- Ou via phpMyAdmin : Importer > database/schema.sql
-- =====================================================================

CREATE DATABASE IF NOT EXISTS `achat` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `achat`;

SET FOREIGN_KEY_CHECKS = 0;

CREATE TABLE IF NOT EXISTS `affectation_paiement` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `date_affectation` datetime(6) NOT NULL,
  `montant` decimal(15,2) NOT NULL,
  `facture_id` bigint(20) NOT NULL,
  `paiement_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKkran5pl5gb1bsbt9xa58j7x4g` (`facture_id`),
  KEY `FK1s0obt3svucaw1gcbcukmlua` (`paiement_id`),
  CONSTRAINT `FK1s0obt3svucaw1gcbcukmlua` FOREIGN KEY (`paiement_id`) REFERENCES `paiement` (`id`),
  CONSTRAINT `FKkran5pl5gb1bsbt9xa58j7x4g` FOREIGN KEY (`facture_id`) REFERENCES `facture` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `approbation` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `date_creation` datetime(6) NOT NULL,
  `date_decision` datetime(6) DEFAULT NULL,
  `document_id` bigint(20) NOT NULL,
  `montant` decimal(15,2) NOT NULL,
  `motif` varchar(500) DEFAULT NULL,
  `niveau` int(11) NOT NULL,
  `reference_document` varchar(30) DEFAULT NULL,
  `statut` enum('APPROUVEE','EN_ATTENTE','REJETEE') NOT NULL,
  `type_document` enum('COMMANDE','CONSULTATION','DEMANDE','FACTURE','PAIEMENT','RECEPTION','SURPLUS') NOT NULL,
  `approbateur_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKs2k4xsi90bjmv91d5esias2db` (`approbateur_id`),
  CONSTRAINT `FKs2k4xsi90bjmv91d5esias2db` FOREIGN KEY (`approbateur_id`) REFERENCES `utilisateur` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `article` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `actif` bit(1) NOT NULL,
  `code` varchar(30) NOT NULL,
  `designation` varchar(180) NOT NULL,
  `prix_reference` decimal(15,2) NOT NULL,
  `stock_disponible` decimal(15,2) NOT NULL,
  `stock_quarantaine` decimal(15,2) NOT NULL,
  `categorie_id` bigint(20) DEFAULT NULL,
  `unite_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK3otu0qlvnsc9wsl3uv7mq8l9w` (`code`),
  KEY `FKqnmbf0yfa804hxcw8c9gneb0v` (`categorie_id`),
  KEY `FKjvgfg7w988yfu152tll2v4sj2` (`unite_id`),
  CONSTRAINT `FKjvgfg7w988yfu152tll2v4sj2` FOREIGN KEY (`unite_id`) REFERENCES `unite_mesure` (`id`),
  CONSTRAINT `FKqnmbf0yfa804hxcw8c9gneb0v` FOREIGN KEY (`categorie_id`) REFERENCES `categorie` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `audit_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `action` varchar(80) NOT NULL,
  `cible` varchar(200) NOT NULL,
  `date_action` datetime(6) NOT NULL,
  `details` varchar(800) DEFAULT NULL,
  `utilisateur` varchar(40) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `bon_commande` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `date_cloture` date DEFAULT NULL,
  `date_creation` datetime(6) NOT NULL,
  `date_emission` date DEFAULT NULL,
  `delai_livraison_jours` int(11) NOT NULL,
  `delai_paiement_jours` int(11) NOT NULL,
  `montant_ht` decimal(15,2) NOT NULL,
  `montant_ttc` decimal(15,2) NOT NULL,
  `montant_tva` decimal(15,2) NOT NULL,
  `observations` varchar(1000) DEFAULT NULL,
  `reference` varchar(30) NOT NULL,
  `statut` enum('BROUILLON','CLOTUREE','EMISE','PARTIELLEMENT_RECEPTIONNEE','RECEPTIONNEE') NOT NULL,
  `version` int(11) NOT NULL,
  `cree_par_id` bigint(20) DEFAULT NULL,
  `demande_id` bigint(20) NOT NULL,
  `fournisseur_id` bigint(20) NOT NULL,
  `proforma_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKq3l037p5je5o9n0n3bdwc06re` (`reference`),
  KEY `FKm4rtt5m4746hi50u8w0snmauj` (`cree_par_id`),
  KEY `FKmuaxchyf57lhaqrh752cktejf` (`demande_id`),
  KEY `FKjq3oefb0ohos81co3jggq6uxd` (`fournisseur_id`),
  KEY `FKpfvsbmepbd2r9flr4pxxsx83f` (`proforma_id`),
  CONSTRAINT `FKjq3oefb0ohos81co3jggq6uxd` FOREIGN KEY (`fournisseur_id`) REFERENCES `fournisseur` (`id`),
  CONSTRAINT `FKm4rtt5m4746hi50u8w0snmauj` FOREIGN KEY (`cree_par_id`) REFERENCES `utilisateur` (`id`),
  CONSTRAINT `FKmuaxchyf57lhaqrh752cktejf` FOREIGN KEY (`demande_id`) REFERENCES `demande_achat` (`id`),
  CONSTRAINT `FKpfvsbmepbd2r9flr4pxxsx83f` FOREIGN KEY (`proforma_id`) REFERENCES `proforma` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `categorie` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `actif` bit(1) NOT NULL,
  `libelle` varchar(100) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK201klrwuww0os41kte46ac6lq` (`libelle`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `consultation` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `date_cloture` datetime(6) DEFAULT NULL,
  `date_creation` datetime(6) NOT NULL,
  `justification_exception` varchar(800) DEFAULT NULL,
  `reference` varchar(30) NOT NULL,
  `statut` enum('CLOTUREE','OUVERTE','SELECTIONNEE') NOT NULL,
  `auteur_id` bigint(20) NOT NULL,
  `demande_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKruy2nl2y091jshry6litibl0u` (`reference`),
  KEY `FKcym5t4i4q2lfbl7j8rbajgdht` (`auteur_id`),
  KEY `FK3eun250nvjp1tewl47x82ck11` (`demande_id`),
  CONSTRAINT `FK3eun250nvjp1tewl47x82ck11` FOREIGN KEY (`demande_id`) REFERENCES `demande_achat` (`id`),
  CONSTRAINT `FKcym5t4i4q2lfbl7j8rbajgdht` FOREIGN KEY (`auteur_id`) REFERENCES `utilisateur` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `consultation_fournisseur` (
  `consultation_id` bigint(20) NOT NULL,
  `fournisseur_id` bigint(20) NOT NULL,
  PRIMARY KEY (`consultation_id`,`fournisseur_id`),
  KEY `FK56casgnup7ifb2m1oi8y13a00` (`fournisseur_id`),
  CONSTRAINT `FK56casgnup7ifb2m1oi8y13a00` FOREIGN KEY (`fournisseur_id`) REFERENCES `fournisseur` (`id`),
  CONSTRAINT `FKrgx6vlvd22o2astaj85kcsxgd` FOREIGN KEY (`consultation_id`) REFERENCES `consultation` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `demande_achat` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `besoin` varchar(500) NOT NULL,
  `date_cloture` datetime(6) DEFAULT NULL,
  `date_creation` datetime(6) NOT NULL,
  `date_souhaitee` date NOT NULL,
  `date_soumission` datetime(6) DEFAULT NULL,
  `justification` varchar(2000) DEFAULT NULL,
  `montant_estime` decimal(15,2) NOT NULL,
  `motif_rejet` varchar(500) DEFAULT NULL,
  `priorite` enum('DELAI','PRIX') NOT NULL,
  `reference` varchar(30) NOT NULL,
  `statut` enum('ANNULEE','APPROUVEE','BROUILLON','CLOTUREE','COMMANDEE','EN_APPROBATION','EN_CONSULTATION','EN_VALIDATION_FINANCIERE','OFFRE_SELECTIONNEE','PARTIELLEMENT_SATISFAITE','REJETEE','SOUMISE','VALIDEE_FINANCE') NOT NULL,
  `stock_analyse` bit(1) NOT NULL,
  `demandeur_id` bigint(20) NOT NULL,
  `service_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK1hjyd8jd06ikbhsjqc87w8lj8` (`reference`),
  KEY `FKof2eukv662c0htgq9k5k0x8f0` (`demandeur_id`),
  KEY `FKqg2aeddavibar02hhifg1s87k` (`service_id`),
  CONSTRAINT `FKof2eukv662c0htgq9k5k0x8f0` FOREIGN KEY (`demandeur_id`) REFERENCES `utilisateur` (`id`),
  CONSTRAINT `FKqg2aeddavibar02hhifg1s87k` FOREIGN KEY (`service_id`) REFERENCES `service_demandeur` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `facture` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `date_creation` datetime(6) NOT NULL,
  `date_echeance` date NOT NULL,
  `date_facture` date NOT NULL,
  `date_validation` datetime(6) DEFAULT NULL,
  `montant_ht` decimal(15,2) NOT NULL,
  `montant_ttc` decimal(15,2) NOT NULL,
  `montant_tva` decimal(15,2) NOT NULL,
  `motif_blocage` varchar(800) DEFAULT NULL,
  `numero_fournisseur` varchar(60) NOT NULL,
  `reference` varchar(30) NOT NULL,
  `statut` enum('BLOQUEE','SAISIE','VALIDEE') NOT NULL,
  `commande_id` bigint(20) DEFAULT NULL,
  `fournisseur_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_facture_fournisseur_numero` (`fournisseur_id`,`numero_fournisseur`),
  UNIQUE KEY `UKslna3novd6b96numg6oxcr2wa` (`reference`),
  KEY `FKa8yqdiwv8vql4iqvehsfkktxd` (`commande_id`),
  CONSTRAINT `FK7977vs18wuq7r5pfallo1il0t` FOREIGN KEY (`fournisseur_id`) REFERENCES `fournisseur` (`id`),
  CONSTRAINT `FKa8yqdiwv8vql4iqvehsfkktxd` FOREIGN KEY (`commande_id`) REFERENCES `bon_commande` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `fournisseur` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `actif` bit(1) NOT NULL,
  `adresse` varchar(255) DEFAULT NULL,
  `code` varchar(30) NOT NULL,
  `delai_paiement_jours` int(11) NOT NULL,
  `email` varchar(160) DEFAULT NULL,
  `nom` varchar(150) NOT NULL,
  `telephone` varchar(40) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKm1j8vmd6ymrnoe2pi907bsoqh` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `historique` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `action` varchar(160) NOT NULL,
  `ancien_etat` varchar(80) DEFAULT NULL,
  `date_action` datetime(6) NOT NULL,
  `document_id` bigint(20) NOT NULL,
  `motif` varchar(800) DEFAULT NULL,
  `nouvel_etat` varchar(80) DEFAULT NULL,
  `reference_document` varchar(30) NOT NULL,
  `type_document` enum('COMMANDE','CONSULTATION','DEMANDE','FACTURE','PAIEMENT','RECEPTION','SURPLUS') NOT NULL,
  `utilisateur` varchar(40) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `ligne_commande` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `designation` varchar(180) NOT NULL,
  `prix_unitaire` decimal(15,2) NOT NULL,
  `quantite` decimal(15,2) NOT NULL,
  `quantite_facturee` decimal(15,2) NOT NULL,
  `quantite_recue` decimal(15,2) NOT NULL,
  `taux_tva` decimal(5,2) NOT NULL,
  `article_id` bigint(20) NOT NULL,
  `commande_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKqwhv97lbsukr2km48144ebwba` (`article_id`),
  KEY `FK6hp4dfxc2yjjbk4x90v49knmd` (`commande_id`),
  CONSTRAINT `FK6hp4dfxc2yjjbk4x90v49knmd` FOREIGN KEY (`commande_id`) REFERENCES `bon_commande` (`id`),
  CONSTRAINT `FKqwhv97lbsukr2km48144ebwba` FOREIGN KEY (`article_id`) REFERENCES `article` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `ligne_demande` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `description` varchar(400) DEFAULT NULL,
  `prix_estime` decimal(15,2) NOT NULL,
  `quantite` decimal(15,2) NOT NULL,
  `quantite_satisfaite_stock` decimal(15,2) NOT NULL,
  `article_id` bigint(20) NOT NULL,
  `demande_id` bigint(20) NOT NULL,
  `unite_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FK1o1cveqsqpuvvapwkjepkyq3l` (`article_id`),
  KEY `FKd9ajq85p8pcuqhabcy0yedlrf` (`demande_id`),
  KEY `FK5ukb7yoejtkq3950txwi07w4c` (`unite_id`),
  CONSTRAINT `FK1o1cveqsqpuvvapwkjepkyq3l` FOREIGN KEY (`article_id`) REFERENCES `article` (`id`),
  CONSTRAINT `FK5ukb7yoejtkq3950txwi07w4c` FOREIGN KEY (`unite_id`) REFERENCES `unite_mesure` (`id`),
  CONSTRAINT `FKd9ajq85p8pcuqhabcy0yedlrf` FOREIGN KEY (`demande_id`) REFERENCES `demande_achat` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `ligne_facture` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `designation` varchar(180) NOT NULL,
  `prix_unitaire` decimal(15,2) NOT NULL,
  `quantite` decimal(15,2) NOT NULL,
  `taux_tva` decimal(5,2) NOT NULL,
  `facture_id` bigint(20) NOT NULL,
  `ligne_commande_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKsqu9tafl4p72j8lym8xl42kg1` (`facture_id`),
  KEY `FKk0q5bverbo9961ri83mvuikv0` (`ligne_commande_id`),
  CONSTRAINT `FKk0q5bverbo9961ri83mvuikv0` FOREIGN KEY (`ligne_commande_id`) REFERENCES `ligne_commande` (`id`),
  CONSTRAINT `FKsqu9tafl4p72j8lym8xl42kg1` FOREIGN KEY (`facture_id`) REFERENCES `facture` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `ligne_proforma` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `designation` varchar(180) DEFAULT NULL,
  `prix_unitaire` decimal(15,2) NOT NULL,
  `quantite` decimal(15,2) NOT NULL,
  `taux_tva` decimal(5,2) NOT NULL,
  `ligne_demande_id` bigint(20) DEFAULT NULL,
  `proforma_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKo18ev0i93vspfu105dg1l0jl` (`ligne_demande_id`),
  KEY `FK2mf4c70m2sxnjw41ua4yioaa7` (`proforma_id`),
  CONSTRAINT `FK2mf4c70m2sxnjw41ua4yioaa7` FOREIGN KEY (`proforma_id`) REFERENCES `proforma` (`id`),
  CONSTRAINT `FKo18ev0i93vspfu105dg1l0jl` FOREIGN KEY (`ligne_demande_id`) REFERENCES `ligne_demande` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `ligne_reception` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `quantite_acceptee` decimal(15,2) NOT NULL,
  `quantite_livree` decimal(15,2) NOT NULL,
  `quantite_recue` decimal(15,2) NOT NULL,
  `quantite_refusee` decimal(15,2) NOT NULL,
  `ligne_commande_id` bigint(20) NOT NULL,
  `reception_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKosenm1lnf5dsexvfmryidl79n` (`ligne_commande_id`),
  KEY `FKmmve91iinkcyqb72xo31p3vt` (`reception_id`),
  CONSTRAINT `FKmmve91iinkcyqb72xo31p3vt` FOREIGN KEY (`reception_id`) REFERENCES `reception` (`id`),
  CONSTRAINT `FKosenm1lnf5dsexvfmryidl79n` FOREIGN KEY (`ligne_commande_id`) REFERENCES `ligne_commande` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `mouvement_stock` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `date_mouvement` datetime(6) NOT NULL,
  `quantite` decimal(15,2) NOT NULL,
  `reference_document` varchar(40) NOT NULL,
  `type` enum('ENTREE_QUARANTAINE','ENTREE_STOCK','RETOUR_FOURNISSEUR','SORTIE_QUARANTAINE','SORTIE_STOCK') NOT NULL,
  `type_document` enum('COMMANDE','CONSULTATION','DEMANDE','FACTURE','PAIEMENT','RECEPTION','SURPLUS') NOT NULL,
  `article_id` bigint(20) NOT NULL,
  `auteur_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FK51dy257n5wru0vad10wj0arfk` (`article_id`),
  KEY `FKp3o7046yqejvemppwmoior3tx` (`auteur_id`),
  CONSTRAINT `FK51dy257n5wru0vad10wj0arfk` FOREIGN KEY (`article_id`) REFERENCES `article` (`id`),
  CONSTRAINT `FKp3o7046yqejvemppwmoior3tx` FOREIGN KEY (`auteur_id`) REFERENCES `utilisateur` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `paiement` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `date_creation` datetime(6) NOT NULL,
  `date_paiement` date NOT NULL,
  `montant` decimal(15,2) NOT NULL,
  `montant_affecte` decimal(15,2) NOT NULL,
  `moyen` varchar(40) NOT NULL,
  `reference` varchar(30) NOT NULL,
  `reference_bancaire` varchar(80) DEFAULT NULL,
  `auteur_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK5f7mgcxv14tf1h0afkqgot3ar` (`reference`),
  KEY `FKrn352cdpsr4mfdy7pcpt6s2jf` (`auteur_id`),
  CONSTRAINT `FKrn352cdpsr4mfdy7pcpt6s2jf` FOREIGN KEY (`auteur_id`) REFERENCES `utilisateur` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `parametre` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `cle` varchar(80) NOT NULL,
  `date_modification` datetime(6) NOT NULL,
  `description` varchar(400) DEFAULT NULL,
  `libelle` varchar(180) NOT NULL,
  `valeur` varchar(120) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKjnqoi3fvkj3fy0der58w4xav0` (`cle`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `proforma` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `conditions` varchar(600) DEFAULT NULL,
  `date_creation` datetime(6) NOT NULL,
  `date_validite` date DEFAULT NULL,
  `delai_livraison_jours` int(11) NOT NULL,
  `delai_paiement_jours` int(11) NOT NULL,
  `justification_choix` varchar(800) DEFAULT NULL,
  `montant_ht` decimal(15,2) NOT NULL,
  `montant_ttc` decimal(15,2) NOT NULL,
  `montant_tva` decimal(15,2) NOT NULL,
  `retenue` bit(1) NOT NULL,
  `score` decimal(8,2) DEFAULT NULL,
  `statut` enum('BROUILLON','NON_RETENUE','RETENUE','SOUMISE') NOT NULL,
  `consultation_id` bigint(20) NOT NULL,
  `fournisseur_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKifpl6fjrjrte3ca4qtjjp6f92` (`consultation_id`),
  KEY `FKfpxpaxv5j53ke8nenur7qmooe` (`fournisseur_id`),
  CONSTRAINT `FKfpxpaxv5j53ke8nenur7qmooe` FOREIGN KEY (`fournisseur_id`) REFERENCES `fournisseur` (`id`),
  CONSTRAINT `FKifpl6fjrjrte3ca4qtjjp6f92` FOREIGN KEY (`consultation_id`) REFERENCES `consultation` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `rapprochement` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `conforme` bit(1) NOT NULL,
  `date_controle` datetime(6) NOT NULL,
  `ecart_prix` decimal(15,2) NOT NULL,
  `ecart_quantite` decimal(15,2) NOT NULL,
  `message` varchar(1000) NOT NULL,
  `controleur_id` bigint(20) DEFAULT NULL,
  `facture_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKlgb92s2nlgh069psc0gr9usj9` (`controleur_id`),
  KEY `FKo7mhul0yrq6e0undnhu1jvl5g` (`facture_id`),
  CONSTRAINT `FKlgb92s2nlgh069psc0gr9usj9` FOREIGN KEY (`controleur_id`) REFERENCES `utilisateur` (`id`),
  CONSTRAINT `FKo7mhul0yrq6e0undnhu1jvl5g` FOREIGN KEY (`facture_id`) REFERENCES `facture` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `reception` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `date_reception` date NOT NULL,
  `date_validation` datetime(6) DEFAULT NULL,
  `numero_bon_livraison` varchar(60) DEFAULT NULL,
  `reference` varchar(30) NOT NULL,
  `statut` enum('BROUILLON','VALIDEE') NOT NULL,
  `stock_applique` bit(1) NOT NULL,
  `auteur_id` bigint(20) NOT NULL,
  `commande_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK938sofpvw5ykaakx2m42m6ogd` (`reference`),
  KEY `FK7sxyc68kms4ts4s7awkklaw69` (`auteur_id`),
  KEY `FKe5v74g4jptusc4wdj0l1f7a1` (`commande_id`),
  CONSTRAINT `FK7sxyc68kms4ts4s7awkklaw69` FOREIGN KEY (`auteur_id`) REFERENCES `utilisateur` (`id`),
  CONSTRAINT `FKe5v74g4jptusc4wdj0l1f7a1` FOREIGN KEY (`commande_id`) REFERENCES `bon_commande` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `reliquat` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `date_creation` datetime(6) NOT NULL,
  `date_livraison_prevue` date DEFAULT NULL,
  `quantite_restante` decimal(15,2) NOT NULL,
  `statut` enum('OUVERT','SOLDE') NOT NULL,
  `commande_id` bigint(20) NOT NULL,
  `ligne_commande_id` bigint(20) NOT NULL,
  `reception_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKf17l7prm0flcrb650hac0e6x8` (`commande_id`),
  KEY `FK7t99w6v5sskmhalg7cl0vcgr0` (`ligne_commande_id`),
  KEY `FK4fhq5npers897ym3higxwjtdm` (`reception_id`),
  CONSTRAINT `FK4fhq5npers897ym3higxwjtdm` FOREIGN KEY (`reception_id`) REFERENCES `reception` (`id`),
  CONSTRAINT `FK7t99w6v5sskmhalg7cl0vcgr0` FOREIGN KEY (`ligne_commande_id`) REFERENCES `ligne_commande` (`id`),
  CONSTRAINT `FKf17l7prm0flcrb650hac0e6x8` FOREIGN KEY (`commande_id`) REFERENCES `bon_commande` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `service_demandeur` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `actif` bit(1) NOT NULL,
  `centre_cout` varchar(40) NOT NULL,
  `code` varchar(20) NOT NULL,
  `libelle` varchar(120) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK9u9un8mmk5pdygbs2voi6346d` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `taux_tva` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `actif` bit(1) NOT NULL,
  `libelle` varchar(40) NOT NULL,
  `taux` decimal(5,2) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `traitement_surplus` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `date_creation` datetime(6) NOT NULL,
  `mode` enum('CONSERVE','RETOURNE') NOT NULL,
  `motif` varchar(600) DEFAULT NULL,
  `quantite` decimal(15,2) NOT NULL,
  `statut` enum('APPROUVE','EN_ATTENTE','MIS_A_DISPOSITION','RETOURNE') NOT NULL,
  `validation_acheteur` bit(1) NOT NULL,
  `validation_finance` bit(1) NOT NULL,
  `auteur_acheteur_id` bigint(20) DEFAULT NULL,
  `auteur_finance_id` bigint(20) DEFAULT NULL,
  `ligne_reception_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKcj0599wagdao88ij0kb3ndttc` (`auteur_acheteur_id`),
  KEY `FKih2uhdx6ojg93ontk3hpeqytf` (`auteur_finance_id`),
  KEY `FK289v0unw408w0bxd5kofgidt1` (`ligne_reception_id`),
  CONSTRAINT `FK289v0unw408w0bxd5kofgidt1` FOREIGN KEY (`ligne_reception_id`) REFERENCES `ligne_reception` (`id`),
  CONSTRAINT `FKcj0599wagdao88ij0kb3ndttc` FOREIGN KEY (`auteur_acheteur_id`) REFERENCES `utilisateur` (`id`),
  CONSTRAINT `FKih2uhdx6ojg93ontk3hpeqytf` FOREIGN KEY (`auteur_finance_id`) REFERENCES `utilisateur` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `unite_mesure` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `actif` bit(1) NOT NULL,
  `code` varchar(20) NOT NULL,
  `libelle` varchar(60) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK2w4qlptp691t7yojf8f501mlv` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `utilisateur` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `actif` bit(1) NOT NULL,
  `date_creation` datetime(6) NOT NULL,
  `email` varchar(160) NOT NULL,
  `identifiant_rh` varchar(40) NOT NULL,
  `mot_de_passe` varchar(120) DEFAULT NULL,
  `nom_complet` varchar(120) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKmkhelr2y1twier16ij3btjwor` (`identifiant_rh`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `utilisateur_role` (
  `utilisateur_id` bigint(20) NOT NULL,
  `role` enum('ACHETEUR','ADMIN','APPROBATEUR_N1','APPROBATEUR_N2','APPROBATEUR_N3','DEMANDEUR','FINANCE','MAGASINIER') DEFAULT NULL,
  UNIQUE KEY `UKpiufigh4w1anrswkdtuhq5qvb` (`utilisateur_id`,`role`),
  CONSTRAINT `FK6kifvrsfkpqn502r5ipjl5pvu` FOREIGN KEY (`utilisateur_id`) REFERENCES `utilisateur` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `validation_financiere` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `date_decision` datetime(6) NOT NULL,
  `decision` enum('ACCEPTEE','REFUSEE') NOT NULL,
  `montant_controle` decimal(15,2) NOT NULL,
  `motif` varchar(500) DEFAULT NULL,
  `type` enum('INITIALE','REVALIDATION') NOT NULL,
  `auteur_id` bigint(20) NOT NULL,
  `demande_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK18wexnw853en0l5t1eoxbcvei` (`auteur_id`),
  KEY `FKlb00tlql4c0fri0d032ft2cue` (`demande_id`),
  CONSTRAINT `FK18wexnw853en0l5t1eoxbcvei` FOREIGN KEY (`auteur_id`) REFERENCES `utilisateur` (`id`),
  CONSTRAINT `FKlb00tlql4c0fri0d032ft2cue` FOREIGN KEY (`demande_id`) REFERENCES `demande_achat` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SET FOREIGN_KEY_CHECKS = 1;
