-- =====================================================================
-- Donnees de reference et comptes de demonstration
-- A executer APRES database/schema.sql.
-- Idempotent : reexecutable sans creer de doublons (INSERT IGNORE).
-- =====================================================================

USE `achat`;

-- Comptes : reference RH + roles Achat + mot de passe local (BCrypt)
INSERT IGNORE INTO `utilisateur` (`id`, `actif`, `date_creation`, `email`, `identifiant_rh`, `mot_de_passe`, `nom_complet`) VALUES (1,b'1','2026-12-09 22:18:44.000000','admin@achat.local','admin','$2a$10$ffqUZoqw0xG5vG52EWdK9uSZJYBGhHwQ/5gq3r8BEX.7Dk7ivMXhG','Administrateur Achat');
INSERT IGNORE INTO `utilisateur` (`id`, `actif`, `date_creation`, `email`, `identifiant_rh`, `mot_de_passe`, `nom_complet`) VALUES (2,b'1','2026-12-09 22:18:44.000000','demandeur@achat.local','demandeur','$2a$10$vl1IBQuG1EUWsjk6ZZ8y4eaXdm3akluA2YdvoPRf58cYbXBYloWyO','Rakoto Demandeur');
INSERT IGNORE INTO `utilisateur` (`id`, `actif`, `date_creation`, `email`, `identifiant_rh`, `mot_de_passe`, `nom_complet`) VALUES (3,b'1','2026-12-09 22:18:44.000000','acheteur@achat.local','acheteur','$2a$10$QTbwDZVmIblWMLb9.I7aSuNjIEZP/aBPO2P.2FzIuWqbvgL7Skt5i','Rasoa Acheteur');
INSERT IGNORE INTO `utilisateur` (`id`, `actif`, `date_creation`, `email`, `identifiant_rh`, `mot_de_passe`, `nom_complet`) VALUES (4,b'1','2026-12-09 22:18:44.000000','finance@achat.local','finance','$2a$10$VAeERDaf1DPHMmWizfezMei.u3q.5XhZ/MYpL2gfPgMsO6PKtgE02','Rabe Finance');
INSERT IGNORE INTO `utilisateur` (`id`, `actif`, `date_creation`, `email`, `identifiant_rh`, `mot_de_passe`, `nom_complet`) VALUES (5,b'1','2026-12-09 22:18:44.000000','magasinier@achat.local','magasinier','$2a$10$q4NuqRjxPmXdBZ/HxKVo9.0pfk1i0czSmQUDZ6BKOQbx3Su6/VQbS','Randria Magasinier');
INSERT IGNORE INTO `utilisateur` (`id`, `actif`, `date_creation`, `email`, `identifiant_rh`, `mot_de_passe`, `nom_complet`) VALUES (6,b'1','2026-12-09 22:18:44.000000','appro1@achat.local','appro1','$2a$10$UZpVE7Z52NPA2Pa0/dROkOTFtOx2p7Oy2bA49HmiVQX11FDEal.tW','Andry Approbateur N1');
INSERT IGNORE INTO `utilisateur` (`id`, `actif`, `date_creation`, `email`, `identifiant_rh`, `mot_de_passe`, `nom_complet`) VALUES (7,b'1','2026-12-09 22:18:45.000000','appro2@achat.local','appro2','$2a$10$.CM4ZzLXWtQtlRGu7ucRWu8OpR3hIsw942RwwEKy5EbGTaD2wS5A2','Bao Approbateur N2');
INSERT IGNORE INTO `utilisateur` (`id`, `actif`, `date_creation`, `email`, `identifiant_rh`, `mot_de_passe`, `nom_complet`) VALUES (8,b'1','2026-12-09 22:18:45.000000','appro3@achat.local','appro3','$2a$10$PsWwkALQjJF0g55w/Jn9Lulo2ndC28HPZrDeVx6uCr8X.jYf3FjvC','Celia Approbateur N3');
INSERT IGNORE INTO `utilisateur` (`id`, `actif`, `date_creation`, `email`, `identifiant_rh`, `mot_de_passe`, `nom_complet`) VALUES (9,b'1','2026-12-09 22:18:45.000000','direction@achat.local','direction','$2a$10$QDrBYRehCtK6OUkCrJnK8eLNU9B5.IaRzc6X6GF0YkwwPRbcn/qC.','Direction Generale');
INSERT IGNORE INTO `utilisateur` (`id`, `actif`, `date_creation`, `email`, `identifiant_rh`, `mot_de_passe`, `nom_complet`) VALUES (10,'\0','2026-12-09 22:18:45.000000','sortant@achat.local','sortant','$2a$10$7EwJ2VW3aa0lAWABFaBh0uamE2DN1fWXw7vV1Qna6rq5PGg4DX7Dq','Salarie Sortant');

INSERT IGNORE INTO `utilisateur_role` (`utilisateur_id`, `role`) VALUES (1,'ADMIN');
INSERT IGNORE INTO `utilisateur_role` (`utilisateur_id`, `role`) VALUES (2,'DEMANDEUR');
INSERT IGNORE INTO `utilisateur_role` (`utilisateur_id`, `role`) VALUES (3,'ACHETEUR');
INSERT IGNORE INTO `utilisateur_role` (`utilisateur_id`, `role`) VALUES (4,'FINANCE');
INSERT IGNORE INTO `utilisateur_role` (`utilisateur_id`, `role`) VALUES (5,'MAGASINIER');
INSERT IGNORE INTO `utilisateur_role` (`utilisateur_id`, `role`) VALUES (6,'APPROBATEUR_N1');
INSERT IGNORE INTO `utilisateur_role` (`utilisateur_id`, `role`) VALUES (7,'APPROBATEUR_N2');
INSERT IGNORE INTO `utilisateur_role` (`utilisateur_id`, `role`) VALUES (8,'APPROBATEUR_N3');
INSERT IGNORE INTO `utilisateur_role` (`utilisateur_id`, `role`) VALUES (9,'ADMIN');
INSERT IGNORE INTO `utilisateur_role` (`utilisateur_id`, `role`) VALUES (9,'APPROBATEUR_N3');
INSERT IGNORE INTO `utilisateur_role` (`utilisateur_id`, `role`) VALUES (10,'DEMANDEUR');

-- Parametres metier (seuils, tolerances, ponderations)
INSERT IGNORE INTO `parametre` (`id`, `cle`, `date_modification`, `description`, `libelle`, `valeur`) VALUES (1,'seuil.circuit.simplifie','2026-12-09 22:18:45.000000','Montant estime HT a partir duquel le circuit complet est obligatoire.','Seuil du circuit simplifie (Ar)','200000');
INSERT IGNORE INTO `parametre` (`id`, `cle`, `date_modification`, `description`, `libelle`, `valeur`) VALUES (2,'finance.validation.sous.seuil','2026-12-09 22:18:45.000000','Active ou desactive la validation Finance pour les demandes sous le seuil.','Validation Finance sous le seuil','false');
INSERT IGNORE INTO `parametre` (`id`, `cle`, `date_modification`, `description`, `libelle`, `valeur`) VALUES (3,'approbation.seuil.n1','2026-12-09 22:18:45.000000','Montant TTC jusqu\'auquel une approbation N1 suffit.','Seuil d\'approbation N1 (Ar)','1000000');
INSERT IGNORE INTO `parametre` (`id`, `cle`, `date_modification`, `description`, `libelle`, `valeur`) VALUES (4,'approbation.seuil.n2','2026-12-09 22:18:45.000000','Montant TTC jusqu\'auquel une approbation N2 suffit.','Seuil d\'approbation N2 (Ar)','5000000');
INSERT IGNORE INTO `parametre` (`id`, `cle`, `date_modification`, `description`, `libelle`, `valeur`) VALUES (5,'consultation.nb.fournisseurs.min','2026-12-09 22:18:45.000000','Nombre minimum de fournisseurs consultes, sauf exception justifiee.','Nombre minimum de fournisseurs','3');
INSERT IGNORE INTO `parametre` (`id`, `cle`, `date_modification`, `description`, `libelle`, `valeur`) VALUES (6,'facture.tolerance.prix','2026-12-09 22:18:45.000000','Ecart de prix tolere lors du rapprochement facture.','Tolerance de prix (%)','2');
INSERT IGNORE INTO `parametre` (`id`, `cle`, `date_modification`, `description`, `libelle`, `valeur`) VALUES (7,'facture.tolerance.quantite','2026-12-09 22:18:45.000000','Ecart de quantite tolere lors du rapprochement facture.','Tolerance de quantite','0');
INSERT IGNORE INTO `parametre` (`id`, `cle`, `date_modification`, `description`, `libelle`, `valeur`) VALUES (8,'comparaison.poids.prix','2026-12-09 22:18:45.000000','Poids du prix dans le score de comparaison (priorite prix).','Poids du critere prix','0.5');
INSERT IGNORE INTO `parametre` (`id`, `cle`, `date_modification`, `description`, `libelle`, `valeur`) VALUES (9,'comparaison.poids.delai','2026-12-09 22:18:45.000000','Poids du delai de livraison dans le score de comparaison.','Poids du delai de livraison','0.3');
INSERT IGNORE INTO `parametre` (`id`, `cle`, `date_modification`, `description`, `libelle`, `valeur`) VALUES (10,'comparaison.poids.paiement','2026-12-09 22:18:45.000000','Poids du delai de paiement dans le score de comparaison.','Poids du delai de paiement','0.2');

-- Referentiels
INSERT IGNORE INTO `categorie` (`id`, `actif`, `libelle`) VALUES (1,b'1','Informatique');
INSERT IGNORE INTO `categorie` (`id`, `actif`, `libelle`) VALUES (2,b'1','Fournitures de bureau');
INSERT IGNORE INTO `categorie` (`id`, `actif`, `libelle`) VALUES (3,b'1','Maintenance');
INSERT IGNORE INTO `categorie` (`id`, `actif`, `libelle`) VALUES (4,b'1','Consommables');
INSERT IGNORE INTO `unite_mesure` (`id`, `actif`, `code`, `libelle`) VALUES (1,b'1','U','Unite');
INSERT IGNORE INTO `unite_mesure` (`id`, `actif`, `code`, `libelle`) VALUES (2,b'1','KG','Kilogramme');
INSERT IGNORE INTO `unite_mesure` (`id`, `actif`, `code`, `libelle`) VALUES (3,b'1','L','Litre');
INSERT IGNORE INTO `unite_mesure` (`id`, `actif`, `code`, `libelle`) VALUES (4,b'1','MOIS','Mois');
INSERT IGNORE INTO `unite_mesure` (`id`, `actif`, `code`, `libelle`) VALUES (5,b'1','FORFAIT','Forfait');
INSERT IGNORE INTO `unite_mesure` (`id`, `actif`, `code`, `libelle`) VALUES (6,b'1','BOITE','Boite');
INSERT IGNORE INTO `taux_tva` (`id`, `actif`, `libelle`, `taux`) VALUES (1,b'1','TVA 20%',20.00);
INSERT IGNORE INTO `taux_tva` (`id`, `actif`, `libelle`, `taux`) VALUES (2,b'1','TVA 10%',10.00);
INSERT IGNORE INTO `taux_tva` (`id`, `actif`, `libelle`, `taux`) VALUES (3,b'1','Exonere',0.00);
INSERT IGNORE INTO `service_demandeur` (`id`, `actif`, `centre_cout`, `code`, `libelle`) VALUES (1,b'1','CC-INFO','INFO','Service Informatique');
INSERT IGNORE INTO `service_demandeur` (`id`, `actif`, `centre_cout`, `code`, `libelle`) VALUES (2,b'1','CC-LOG','LOG','Service Logistique');
INSERT IGNORE INTO `service_demandeur` (`id`, `actif`, `centre_cout`, `code`, `libelle`) VALUES (3,b'1','CC-PROD','PROD','Service Production');
INSERT IGNORE INTO `service_demandeur` (`id`, `actif`, `centre_cout`, `code`, `libelle`) VALUES (4,b'1','CC-ADM','ADM','Service Administratif');
INSERT IGNORE INTO `fournisseur` (`id`, `actif`, `adresse`, `code`, `delai_paiement_jours`, `email`, `nom`, `telephone`) VALUES (1,b'1',NULL,'F001',30,'contact@alpha.mg','Alpha Informatique','034 11 111 11');
INSERT IGNORE INTO `fournisseur` (`id`, `actif`, `adresse`, `code`, `delai_paiement_jours`, `email`, `nom`, `telephone`) VALUES (2,b'1',NULL,'F002',45,'contact@beta.mg','Beta Solutions','034 22 222 22');
INSERT IGNORE INTO `fournisseur` (`id`, `actif`, `adresse`, `code`, `delai_paiement_jours`, `email`, `nom`, `telephone`) VALUES (3,b'1',NULL,'F003',15,'contact@gamma.mg','Gamma Fournitures','034 33 333 33');
INSERT IGNORE INTO `fournisseur` (`id`, `actif`, `adresse`, `code`, `delai_paiement_jours`, `email`, `nom`, `telephone`) VALUES (4,b'1',NULL,'F004',60,'contact@delta.mg','Delta Services','034 44 444 44');
INSERT IGNORE INTO `fournisseur` (`id`, `actif`, `adresse`, `code`, `delai_paiement_jours`, `email`, `nom`, `telephone`) VALUES (5,b'1',NULL,'F005',30,'contact@epsilon.mg','Epsilon Bureau','034 55 555 55');

-- Articles et stock initial
INSERT IGNORE INTO `article` (`id`, `actif`, `code`, `designation`, `prix_reference`, `stock_disponible`, `stock_quarantaine`, `categorie_id`, `unite_id`) VALUES (1,b'1','ART-001','Ordinateur portable 14 pouces',2500000.00,12.00,0.00,1,1);
INSERT IGNORE INTO `article` (`id`, `actif`, `code`, `designation`, `prix_reference`, `stock_disponible`, `stock_quarantaine`, `categorie_id`, `unite_id`) VALUES (2,b'1','ART-002','Ecran 24 pouces',650000.00,4.00,0.00,1,1);
INSERT IGNORE INTO `article` (`id`, `actif`, `code`, `designation`, `prix_reference`, `stock_disponible`, `stock_quarantaine`, `categorie_id`, `unite_id`) VALUES (3,b'1','ART-003','Ramette papier A4',18000.00,120.00,0.00,2,1);
INSERT IGNORE INTO `article` (`id`, `actif`, `code`, `designation`, `prix_reference`, `stock_disponible`, `stock_quarantaine`, `categorie_id`, `unite_id`) VALUES (4,b'1','ART-004','Stylo bille bleu',800.00,400.00,0.00,2,1);
INSERT IGNORE INTO `article` (`id`, `actif`, `code`, `designation`, `prix_reference`, `stock_disponible`, `stock_quarantaine`, `categorie_id`, `unite_id`) VALUES (5,b'1','ART-005','Cartouche d\'encre noire',145000.00,2.00,0.00,1,1);
INSERT IGNORE INTO `article` (`id`, `actif`, `code`, `designation`, `prix_reference`, `stock_disponible`, `stock_quarantaine`, `categorie_id`, `unite_id`) VALUES (6,b'1','ART-006','Onduleur 1000 VA',480000.00,0.00,0.00,1,1);
INSERT IGNORE INTO `article` (`id`, `actif`, `code`, `designation`, `prix_reference`, `stock_disponible`, `stock_quarantaine`, `categorie_id`, `unite_id`) VALUES (7,b'1','ART-007','Contrat maintenance serveur',1200000.00,0.00,0.00,3,4);
INSERT IGNORE INTO `article` (`id`, `actif`, `code`, `designation`, `prix_reference`, `stock_disponible`, `stock_quarantaine`, `categorie_id`, `unite_id`) VALUES (8,b'1','ART-008','Cable reseau RJ45',12000.00,60.00,0.00,1,1);

-- Taux de TVA applique par defaut aux pro-formas
INSERT IGNORE INTO `parametre` (`id`,`cle`,`date_modification`,`description`,`libelle`,`valeur`) VALUES (11,'tva.taux.defaut','2026-12-09 22:00:00.000000','Taux pre-rempli sur les pro-formas.','Taux de TVA par defaut (en pourcentage)','20');
