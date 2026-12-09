# Application de gestion des achats

Implementation du cahier des charges `cahier_des_charges_application_achats.md`.

- **Code** : dossier `demo/` (Spring Boot 4.2, Java 21)
- **Base** : MySQL / MariaDB, base `achat`
- **Vues** : Thymeleaf + Bootstrap 5 (CSS et JS deja presents dans `demo/src/main/resources/static`)
- **Devise** : Ariary (Ar)

## Demarrage

1. Demarrer MySQL (XAMPP).
2. Creer le schema et charger les donnees de reference :
   ```bash
   mysql -u root -p < database/schema.sql
   mysql -u root -p < database/data.sql
   ```
   (ou dans phpMyAdmin : Importer les deux fichiers, dans cet ordre).
3. Configurer `demo/src/main/resources/application.properties` si besoin
   (utilisateur / mot de passe MySQL).
4. Lancer :
   ```bash
   cd demo
   ./mvnw spring-boot:run      # ou : mvn spring-boot:run
   ```
5. Ouvrir http://127.0.0.1:8080

L'application n'execute plus de creation de schema par Hibernate : les deux scripts
sont la seule source de verite. Elle les rejoue aussi au demarrage
(`spring.sql.init`), ils sont donc idempotents.

## Base de donnees

| Fichier | Contenu |
|---|---|
| `database/schema.sql` | 31 tables, cles primaires, cles etrangeres, index et contraintes uniques |
| `database/data.sql` | Parametres metier, referentiels, articles, comptes de demonstration |

Les deux fichiers existent aussi dans `demo/src/main/resources/` : ce sont des copies
executees automatiquement au demarrage (`spring.sql.init.mode=always`,
`spring.jpa.hibernate.ddl-auto=none`).

Les inserts sont en `INSERT IGNORE` avec des identifiants fixes : rejouer un script
ne cree pas de doublon. Aucune donnee metier n'est codee dans les classes Java.

## Comptes de demonstration

| Identifiant | Mot de passe | Roles Achat |
|---|---|---|
| admin | admin123 | Administrateur Achat |
| demandeur | demandeur123 | Demandeur |
| acheteur | acheteur123 | Acheteur |
| finance | finance123 | Finance |
| magasinier | magasinier123 | Magasinier |
| appro1 | appro1-123 | Approbateur N1 |
| appro2 | appro2-123 | Approbateur N2 |
| appro3 | appro3-123 | Approbateur N3 |
| sortant | sortant123 | Demandeur, mais compte RH desactive (acces refuse) |

## Parcours fonctionnel couvert

1. Demande d'achat : brouillon, lignes, soumission, annulation motivee, historique.
2. Analyse de stock automatique a la soumission : sortie de stock tracee une seule
   fois par ligne, quantite manquante identifiee, cloture si besoin entierement couvert.
3. Validation Finance initiale selon le seuil configurable.
4. Consultation : minimum de fournisseurs, exception justifiee, pro-formas.
5. Comparaison : score sur 100 (prix, delai de livraison, delai de paiement), pondere
   selon la priorite de la demande, recalculable a partir des donnees enregistrees.
6. Selection du fournisseur avec justification ; si une offre mieux classee existe,
   l'ecart de classement est enregistre dans l'historique.
7. Revalidation Finance sur l'offre retenue, puis circuit d'approbation N1/N2/N3.
8. Bon de commande depuis les lignes approuvees, emission, version imprimable / PDF.
9. Reception : quantites livree / recue / acceptee / refusee, validation idempotente,
   reliquats, surplus en quarantaine, retour fournisseur, mise a disposition tracee.
10. Facture : anti-doublon fournisseur + numero, rapprochement trois pieces,
    blocage hors tolerance, recontrole, deblocage par exception Finance motivee.
11. Paiements partiels, affectation multi-factures, soldes et echeances.
12. Tableau de bord, stock, referentiels, parametres, historique metier, journal d'audit.

## Regles d'arbitrage retenues

Le cahier des charges laissait plusieurs points ouverts (section 24). Les choix
suivants sont implementes et configurables dans `Parametres` :

| Point | Choix | Parametre |
|---|---|---|
| Montant de reference du seuil | Montant estime **HT** des lignes restant a acheter | `seuil.circuit.simplifie` |
| Borne du seuil | Circuit **complet** a partir de 200 000 Ar inclus | idem |
| Validation Finance sous le seuil | Desactivee par defaut | `finance.validation.sous.seuil` |
| Seuils d'approbation | Sur le montant **TTC** de l'offre retenue ; N1 <= 1 000 000, N2 <= 5 000 000, N3 au-dela | `approbation.seuil.n1`, `.n2` |
| Circuit cumulatif | Un seul niveau requis par tranche (ordre explicite dans le code) | - |
| Minimum de fournisseurs | 3, exception possible avec justification obligatoire | `consultation.nb.fournisseurs.min` |
| Ponderation du score | prix 0,5 / livraison 0,3 / paiement 0,2 ; x1,4 sur le critere prioritaire, puis normalisation a 1 | `comparaison.poids.*` |
| Tolerance prix facture | 2 % | `facture.tolerance.prix` |
| Tolerance quantite facture | 0 | `facture.tolerance.quantite` |
| Doublon de facture | Cle fournisseur + numero de facture (insensible a la casse) | - |
| Arrondis | 2 decimales, `HALF_UP`, calcule cote serveur | - |

Un surplus conserve exige **deux validations distinctes** (Acheteur puis Finance) ;
il reste en quarantaine et n'entre en stock disponible qu'a la mise a disposition,
avec mouvement trace.

## Authentification

Le module RH n'est pas disponible dans ce livrable. L'application ne cree aucune
table de comptes metier : la table `utilisateur` reference l'identifiant RH
(`identifiant_rh`), porte les roles Achat et un mot de passe local **de remplacement**
pour la demonstration. Le point d'extension est `SecurityConfig.userDetailsService` :
il suffit de remplacer la lecture locale par l'appel au fournisseur d'identite RH
(SSO, jeton ou session partagee). Un compte desactive est refuse des la connexion.

## Structure

```
database/
  schema.sql     structure de la base
  data.sql       donnees de reference et comptes de demonstration

demo/
  src/main/java/com/sarobidy/achat/
    domain/       entites JPA et enumerations de statut
    repository/   acces aux donnees
    service/      regles metier, workflow, stock, audit, parametres
    web/          controleurs MVC + formulaires
    config/       securite
  src/main/resources/templates/   pages Thymeleaf
  src/test/java/...               tests du rapprochement facture
```

Chaque transition est verifiee cote serveur, horodatee, attribuee a un utilisateur
et journalisee (`historique` pour le metier, `audit_log` pour les actions sensibles).
Le createur d'un document ne peut jamais etre son approbateur ou son decideur Finance.

## Tests

```bash
cd demo
mvn test
```

`FactureServiceTest` couvre : facture conforme, excedent de quantite
(55 acceptees / 60 facturees), ecart de prix hors tolerance, correspondance des
niveaux d'approbation.

## Points non couverts (hors perimetre du cahier des charges)

- Comptabilite generale, immobilisations, contrats fournisseurs, appels d'offres.
- Notifications email : les decisions en attente sont visibles dans l'ecran
  `Approbations` et sur le tableau de bord ; aucun serveur mail n'est configure.
- PDF : le bon de commande est une vue imprimable (`/commandes/{id}/imprimer`),
  a enregistrer en PDF depuis le navigateur.
- Multi-societe, multi-devise, portail fournisseur.
