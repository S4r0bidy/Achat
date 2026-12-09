# Cahier des charges fonctionnel et technique
## Application indépendante de gestion des achats

**Version :** 1.0  
**Statut :** Base de spécification pour le développement  
**Périmètre :** Gestion du processus d'achat, de l'expression du besoin au règlement fournisseur  
**Devise de référence :** Ariary (Ar)

---

## 1. Présentation du projet

### 1.1. Objectif

L'application de gestion des achats permet de centraliser, sécuriser, contrôler et tracer l'ensemble du cycle d'achat d'une organisation.

Elle couvre les étapes suivantes :

1. Expression et soumission d'une demande d'achat.
2. Analyse de la disponibilité du stock.
3. Vérification et validation financière.
4. Consultation des fournisseurs.
5. Réception et comparaison des offres.
6. Sélection justifiée d'un fournisseur.
7. Approbation de l'achat.
8. Émission du bon de commande.
9. Réception physique des marchandises ou constatation du service.
10. Gestion des écarts, reliquats, surplus, retours et quarantaine.
11. Réception et contrôle des factures.
12. Rapprochement entre commande, réception et facture.
13. Enregistrement et suivi des paiements.

L'application doit garantir la traçabilité des décisions, le respect des habilitations et l'application systématique des règles métier.

### 1.2. Indépendance vis-à-vis de Gestion RH

L'application Achat constitue un projet applicatif indépendant de Gestion RH :

- code source, base de données métier, migrations, contrôleurs, modèles, services, interfaces et déploiement propres ;
- réutilisation des comptes utilisateurs existants de Gestion RH ;
- aucune création d'un second compte ou stockage d'un second mot de passe ;
- utilisation de l'identifiant RH comme référence d'identité dans les données Achat ;
- rôles et permissions Achat gérés indépendamment des rôles RH ;
- un utilisateur peut posséder plusieurs rôles Achat ;
- un utilisateur désactivé dans Gestion RH ne doit plus pouvoir accéder à Achat.

Le mécanisme exact de partage de l'authentification (session, jeton ou fournisseur d'identité) doit être défini lors de la conception technique. L'application doit également définir son comportement lorsque Gestion RH ou son mécanisme d'authentification est temporairement indisponible.

### 1.3. Principes directeurs

- Les contrôles métier sont exécutés côté serveur. L'interface ne constitue jamais une garantie de sécurité.
- Toute décision importante est associée à un utilisateur, une date, un statut et, lorsque nécessaire, un motif.
- Les transitions de statut sont contrôlées et historisées.
- Les données financières et les prix historiques sont conservés tels qu'ils étaient au moment de la transaction.
- Les opérations qui créent des mouvements de stock ou des règlements doivent être protégées contre les doubles exécutions.
- Les seuils et tolérances identifiés comme configurables ne doivent pas être codés en dur.
- Les liens entre modules sont matérialisés par des identifiants, des clés étrangères, des statuts et des données persistées.
- Les données et décisions antérieures ne doivent pas être effacées lorsqu'un document évolue : les versions et historiques nécessaires sont conservés.

---

## 2. Périmètre fonctionnel

### 2.1. Inclus dans le périmètre

| Domaine | Fonctionnalités |
|---|---|
| Identité et accès | Authentification commune RH, session Achat, rôles et permissions Achat |
| Administration | Référentiels, paramètres métier, seuils, tolérances |
| Demandes d'achat | Création, lignes, soumission, modification, annulation, historique |
| Analyse du stock | Disponibilité, satisfaction totale ou partielle, orientation vers achat |
| Finance | Contrôle budgétaire, décision et revalidation |
| Consultation | Mise en concurrence, fournisseurs, pro-formas, comparaison |
| Approbation | Circuit N1, N2, N3, décisions et motifs |
| Commandes | Bon de commande, version, approbation, PDF et transmission |
| Réception | Quantités reçues, acceptées, refusées et contrôle |
| Écarts | Reliquats, surplus, retours, quarantaine |
| Facturation | Saisie, validation, blocage, déblocage, anti-doublon |
| Rapprochement | Contrôle commande-réception-facture |
| Paiement | Paiements partiels, affectations, échéances et soldes |
| Pilotage | Tableau de bord, compteurs et suivi des opérations |
| Traçabilité | Historique métier et journal d'audit |

### 2.2. Hors périmètre ou non spécifié

Les éléments suivants ne sont pas suffisamment définis dans le cadrage initial et ne doivent pas être considérés comme acquis :

- comptabilité générale complète et génération automatique d'écritures comptables ;
- gestion complète d'un entrepôt (emplacements, inventaires tournants, lots, numéros de série) ;
- gestion des immobilisations ;
- gestion des contrats fournisseurs à long terme ;
- gestion des appels d'offres réglementaires ;
- signature électronique ;
- intégration bancaire ou exécution réelle des virements ;
- gestion détaillée des budgets par période, ligne budgétaire ou projet ;
- gestion multi-société, multi-devise ou multi-établissement ;
- portail fournisseur externe.

Ces fonctions pourront faire l'objet d'une extension si les règles correspondantes sont définies.

---

## 3. Acteurs métier, utilisateurs et rôles

Un acteur métier représente une fonction dans le processus. Un rôle Achat représente un ensemble de permissions attribuées à un compte RH existant. Une même personne peut cumuler plusieurs rôles, sous réserve des règles de séparation des fonctions.

### 3.1. Rôles Achat

| Rôle | Responsabilité fonctionnelle |
|---|---|
| Administrateur Achat | Administration des rôles Achat, permissions, référentiels et paramètres |
| Demandeur | Expression du besoin, création et suivi des demandes d'achat |
| Acheteur | Consultation des fournisseurs, analyse des offres, sélection, commandes et traitement des surplus selon habilitation |
| Finance | Contrôle budgétaire, revalidation, contrôle des factures et décisions financières |
| Magasinier | Réception physique, contrôle des quantités et gestion des mouvements de stock selon habilitation |
| Approbateur N1 | Décision d'approbation de niveau 1 |
| Approbateur N2 | Décision d'approbation de niveau 2 |
| Approbateur N3 | Décision d'approbation de niveau 3 |

### 3.2. Principes d'habilitation

- Les rôles Achat ne sont pas hérités des rôles RH.
- Les permissions sont propres à l'application Achat.
- Un compte peut cumuler plusieurs rôles Achat.
- L'accès est refusé si le compte RH est désactivé.
- Toute attribution, modification ou suppression de rôle est auditée.
- Chaque opération métier vérifie côté serveur le rôle et la permission requis.
- Le créateur d'un document ne peut pas être son approbateur.
- Une décision d'approbation doit être prise par un utilisateur habilité au niveau concerné.
- Les droits de consultation, création, modification, soumission, validation, rejet, annulation et administration doivent être distingués.

### 3.3. Matrice fonctionnelle minimale

La matrice détaillée des permissions doit être formalisée avant la mise en production. La matrice ci-dessous indique les responsabilités métier minimales, sans remplacer le contrôle fin des permissions.

| Fonction | Rôle principalement concerné |
|---|---|
| Gérer les rôles et paramètres | Administrateur Achat |
| Créer une demande | Demandeur |
| Consulter ses demandes | Demandeur |
| Traiter les demandes d'achat | Acheteur |
| Analyser la disponibilité du stock | Magasinier / fonction stock habilitée |
| Décider du contrôle budgétaire | Finance |
| Gérer les consultations et pro-formas | Acheteur |
| Comparer et sélectionner une offre | Acheteur |
| Approuver selon le niveau requis | Approbateur N1, N2 ou N3 |
| Émettre et suivre les commandes | Acheteur |
| Enregistrer et contrôler une réception | Magasinier |
| Contrôler et traiter les factures | Finance |
| Enregistrer et affecter les paiements | Finance |
| Accepter un surplus conservé | Acheteur et Finance, double décision obligatoire |

Les permissions précises de modification après soumission, annulation, déblocage d'une facture, traitement d'une exception et clôture doivent être définies dans la matrice finale.

---

## 4. Cycle de vie global d'un achat

### 4.1. Workflow nominal

```text
Demande d'achat
      |
      v
Soumission de la demande
      |
      v
Analyse de la disponibilité du stock
      |
      +---- Stock suffisant ----> Satisfaction par le stock
      |                              |
      |                              v
      |                         Clôture de la demande
      |
      +---- Stock insuffisant / absent
                     |
                     v
             Validation financière
                     |
                     v
              Consultation fournisseurs
                     |
                     v
              Réception des pro-formas
                     |
                     v
              Comparaison des offres
                     |
                     v
             Choix justifié du fournisseur
                     |
                     v
              Revalidation Finance
                     |
                     v
              Circuit d'approbation
                     |
                     v
               Bon de commande
                     |
                     v
                  Réception
                     |
          +----------+-----------+
          |          |           |
          v          v           v
       Conforme   Reliquat    Surplus / refus
          |          |           |
          +----------+-----------+
                     |
                     v
          Réception acceptée et stock
                     |
                     v
             Facture fournisseur
                     |
                     v
       Rapprochement commande / réception /
                   facture
                     |
                     v
             Facture validée
                     |
                     v
                  Paiement
                     |
                     v
              Facture soldée
```

Le diagramme représente le parcours métier général. Les cas partiels, les rejets, les retours et les exceptions sont détaillés dans les modules correspondants.

### 4.2. Règles de chaînage

- Une consultation doit référencer une demande d'achat éligible.
- Une approbation doit référencer le document soumis à décision.
- Un bon de commande doit référencer la demande initiale et les lignes approuvées.
- Une réception doit référencer le bon de commande concerné.
- Une facture doit être rapprochée des éléments de commande et de réception concernés.
- Un paiement doit être affecté à une ou plusieurs factures.
- Les liens entre les documents doivent rester consultables après clôture.
- Une étape ne doit pas être considérée comme accomplie uniquement parce qu'un écran a été affiché : la décision ou l'opération doit être persistée.

---

## 5. Module 1 — Identité, authentification et habilitations

### 5.1. Objectif

Permettre aux utilisateurs déjà enregistrés dans Gestion RH d'accéder à l'application Achat avec une identité commune et des autorisations propres à Achat.

### 5.2. Fonctionnalités

- Vérifier l'identité de l'utilisateur connecté via le mécanisme RH.
- Ouvrir, fermer et contrôler une session Achat.
- Récupérer l'identifiant RH et les informations nécessaires à l'affichage.
- Refuser l'accès à un compte RH désactivé.
- Attribuer plusieurs rôles Achat à un même utilisateur.
- Créer, consulter, modifier et retirer les affectations de rôles.
- Contrôler les permissions sur chaque endpoint et chaque opération.
- Construire le menu selon les permissions effectives.
- Auditer les authentifications et les changements d'habilitation.

### 5.3. Données minimales

- Référence de l'utilisateur RH.
- Rôle Achat.
- Affectation utilisateur-rôle.
- État de l'affectation.
- Date de création et de modification.
- Auteur de l'affectation ou de la modification.
- Historique des changements.

Aucune table de comptes ou de mots de passe Achat ne doit dupliquer les comptes RH.

### 5.4. Critères de validation

- Un utilisateur RH actif et autorisé peut accéder à Achat.
- Un utilisateur RH désactivé ne peut plus accéder à Achat.
- Un utilisateur sans rôle Achat ne dispose d'aucune permission métier par défaut.
- Un utilisateur ayant plusieurs rôles obtient l'union des permissions explicitement accordées, sous réserve des règles de séparation des fonctions.
- Une attribution ou suppression de rôle est historisée et auditée.
- Une requête non autorisée est rejetée côté serveur.

---

## 6. Module 2 — Référentiels et configuration

### 6.1. Référentiels

Le module administre les données communes utilisées par les autres modules :

- fournisseurs ;
- produits et articles ;
- catégories ;
- unités de mesure ;
- services ;
- centres de coût ;
- taux de TVA.

Chaque référentiel doit disposer, au minimum, d'un identifiant stable, d'un libellé, d'un état actif/inactif et des informations de traçabilité nécessaires.

Les règles de suppression physique ne sont pas définies. Par défaut, une donnée déjà utilisée dans une transaction ne doit pas être supprimée au point de rendre l'historique incohérent ; son archivage ou sa désactivation doit être privilégié.

### 6.2. Paramètres métier

Les paramètres suivants doivent être administrables :

| Paramètre | Valeur ou règle de référence |
|---|---|
| Seuil du circuit simplifié | 200 000 Ar |
| Validation Finance sous le seuil | Activable ou désactivable par configuration |
| Seuil d'approbation N1 | Jusqu'à 1 000 000 Ar |
| Seuil d'approbation N2 | Jusqu'à 5 000 000 Ar |
| Seuil d'approbation N3 | Au-delà de 5 000 000 Ar |
| Nombre minimum de fournisseurs | 3 |
| Tolérance de prix | Configurable |
| Tolérance de quantité | Configurable |
| Délais de livraison | Paramétrables |
| Délais de paiement | Paramétrables |
| Gestion des surplus | Règles paramétrables |

Les valeurs initiales doivent être chargées par configuration et non dispersées dans le code.

### 6.3. Critères de validation

- Les référentiels peuvent être créés, consultés et modifiés selon les permissions.
- Les données déjà utilisées conservent leur cohérence historique.
- Les paramètres modifiés sont audités.
- Une modification de seuil s'applique selon une règle temporelle à définir ; elle ne doit pas recalculer silencieusement les décisions déjà prises.
- Les paramètres invalides ou incohérents sont refusés.

---

## 7. Module 3 — Demandes d'achat

### 7.1. Objectif

Permettre à un demandeur de formaliser un besoin, de le justifier, de le soumettre et d'en suivre le traitement.

### 7.2. Informations d'une demande

Une demande contient au minimum :

- demandeur ;
- besoin et justification ;
- service demandeur ;
- centre de coût ;
- date souhaitée ;
- priorité : prix ou délai de livraison ;
- statut ;
- date de création et de soumission ;
- historique des décisions et modifications.

Chaque ligne de demande contient :

- produit, article ou service ;
- description si nécessaire ;
- quantité ;
- unité de mesure ;
- informations nécessaires à l'évaluation du besoin.

Les informations supplémentaires obligatoires (budget, pièce jointe, spécification technique, adresse de livraison) restent à confirmer.

### 7.3. Opérations

- Créer une demande en brouillon.
- Ajouter, modifier et supprimer des lignes tant que la demande est modifiable.
- Consulter une demande et ses lignes.
- Soumettre la demande.
- Annuler une demande selon les règles d'autorisation et d'état.
- Consulter la liste des demandes et leur historique.
- Enregistrer les motifs de rejet.
- Conserver les modifications et décisions successives.

### 7.4. Statuts de référence

`BROUILLON → SOUMIS → APPROUVÉ / REJETÉ → COMMANDÉ`

Ce cycle doit être complété par des états de traitement du stock et de satisfaction partielle si nécessaire. La liste exhaustive des statuts et les transitions exactes doivent être formalisées dans la machine à états.

### 7.5. Seuil de 200 000 Ar

- En dessous du seuil : circuit simplifié.
- Au-dessus du seuil : circuit complet obligatoire.
- Le seuil est configurable.
- La validation Finance sous le seuil peut être activée ou désactivée par configuration.

Le cadrage ne précise pas le traitement d'un montant exactement égal à 200 000 Ar. Cette borne doit être explicitement tranchée avant implémentation.

Le mode de calcul du montant de référence (HT, TTC, estimation initiale ou montant consolidé des lignes) doit également être défini.

### 7.6. Critères de validation

- Une demande ne peut être soumise sans ses informations obligatoires.
- Les lignes doivent avoir une quantité positive et une unité valide.
- Une demande soumise ne peut pas être modifiée librement ; toute correction doit suivre une règle contrôlée et historisée.
- Un rejet exige un motif.
- Une annulation respecte les états autorisés et conserve l'historique.
- Le seuil applicable est lu depuis la configuration.
- Le demandeur et les dates de création/soumission sont conservés.

---

## 8. Module 4 — Analyse du stock et validation financière

### 8.1. Analyse de stock

À la soumission d'une demande, l'application vérifie automatiquement la disponibilité des articles concernés.

Pour chaque ligne, l'analyse doit déterminer les quantités disponibles et les quantités non couvertes.

#### Cas A — Stock suffisant

- Présenter les quantités disponibles.
- Proposer la satisfaction du besoin par le stock.
- Créer ou préparer une demande de sortie et de livraison au service demandeur.
- Tracer la sortie de stock.
- Clôturer la demande si elle est entièrement satisfaite.

#### Cas B — Stock insuffisant ou indisponible

- Conserver la demande et ses lignes d'origine.
- Identifier les quantités manquantes.
- Orienter les quantités à acheter vers la consultation fournisseurs.

#### Cas C — Satisfaction partielle

- Distinguer la quantité satisfaite par le stock et la quantité restant à acheter.
- Conserver le lien avec la demande initiale.
- Empêcher la double satisfaction d'une même quantité.
- Ne clôturer complètement la demande que lorsque toutes ses lignes ou quantités sont traitées.

Le cadrage ne précise pas le modèle complet des sorties de stock ni les règles de réservation. Ces éléments doivent être définis avant le développement détaillé du sous-module stock.

### 8.2. Validation financière

La validation financière permet de vérifier la disponibilité budgétaire et d'enregistrer une décision Finance.

Fonctions :

- consulter les demandes à contrôler ;
- vérifier la disponibilité budgétaire ;
- accepter ou refuser ;
- enregistrer la décision, l'auteur et la date ;
- exiger un motif en cas de refus ;
- appliquer la règle configurable de validation sous le seuil ;
- conserver les décisions dans l'historique.

### 8.3. Critères de validation

- L'analyse de stock est déclenchée à la soumission selon le workflow défini.
- Les quantités disponibles et manquantes sont distinguées.
- Une quantité déjà sortie ne peut pas être sortie une seconde fois par la même opération.
- Une demande partiellement couverte reste traçable pour son reliquat.
- Une décision Finance est liée à la demande et à son état au moment de la décision.
- Un refus Finance exige un motif.
- Une demande refusée ne peut pas poursuivre le circuit normal sans traitement explicite du refus.

---

## 9. Module 5 — Consultation fournisseurs et pro-formas

### 9.1. Objectif

Organiser la mise en concurrence des fournisseurs pour les quantités à acheter et conserver les offres reçues.

### 9.2. Consultation

Une consultation est liée à une demande d'achat éligible.

Fonctions :

- créer une consultation ;
- associer les fournisseurs sollicités ;
- consulter et lister les consultations ;
- ajouter ou retirer un fournisseur selon l'état ;
- clôturer une consultation ;
- conserver l'historique.

### 9.3. Règle des trois fournisseurs

- Au moins trois fournisseurs doivent être proposés.
- La consultation est bloquée si le nombre est inférieur à trois.
- Une exception est possible uniquement avec une justification obligatoire.
- L'exception et son motif sont historisés.

Le cadrage ne définit pas les profils autorisés à accorder cette exception : cette permission doit être précisée dans la matrice des rôles.

### 9.4. Pro-forma

Une pro-forma représente une offre d'un fournisseur pour une consultation.

Informations par offre :

- fournisseur ;
- prix unitaire ;
- quantité ;
- TVA ;
- délai de livraison ;
- délai de paiement ;
- validité de l'offre ;
- conditions particulières.

Fonctions :

- créer et modifier une pro-forma ;
- ajouter et supprimer des lignes selon son état ;
- soumettre une offre ;
- consulter les offres ;
- conserver l'historique.

Les règles de pièces jointes, de devise, de validité expirée et de conversion des unités restent à préciser si elles sont nécessaires.

### 9.5. Comparaison des offres

L'application présente un tableau comparatif des pro-formas et calcule un score à partir de trois critères :

1. prix le plus bas ;
2. délai de livraison le plus court ;
3. délai de paiement le plus long.

La pondération dépend de la priorité de la demande :

- priorité « prix » : poids renforcé du critère prix ;
- priorité « délai » : poids renforcé du critère délai de livraison.

Les formules de normalisation, les coefficients exacts, le traitement des critères manquants et les règles d'égalité ne sont pas définis dans le cadrage. Ils doivent être formalisés avant de rendre le score opposable à une décision.

### 9.6. Sélection du fournisseur

- Le fournisseur retenu est associé à la consultation.
- La justification du choix est obligatoire.
- L'application affiche les fournisseurs ayant obtenu un meilleur score que le fournisseur sélectionné.
- Si un fournisseur moins bien classé est choisi, les offres mieux classées et les scores correspondants sont présentés.
- La raison de l'écart de classement est enregistrée.
- Le choix déclenche une revalidation Finance.

### 9.7. Critères de validation

- Une consultation standard ne peut pas être clôturée avec moins de trois fournisseurs, sauf exception justifiée.
- Une pro-forma soumise ne peut pas être modifiée sans mécanisme de révision tracé.
- Le comparatif présente les mêmes critères pour les offres comparées.
- Le score est reproductible à partir des données et paramètres enregistrés.
- La sélection exige une justification.
- Tout choix non conforme au classement exige une explication.
- La sélection du fournisseur déclenche le contrôle financier prévu.

---

## 10. Module 6 — Revalidation financière et approbations

### 10.1. Revalidation Finance

Après la sélection du fournisseur, le montant et les conditions de l'offre retenue doivent être soumis à une nouvelle validation Finance.

La décision doit être liée à l'offre retenue et au montant contrôlé. Un changement significatif de prix ou de quantité après cette validation doit déclencher une nouvelle vérification selon des tolérances à définir.

### 10.2. Circuit d'approbation

Seuils de référence :

| Niveau | Montant de référence |
|---|---:|
| N1 | Jusqu'à 1 000 000 Ar |
| N2 | Jusqu'à 5 000 000 Ar |
| N3 | Au-delà de 5 000 000 Ar |

Les seuils sont configurables.

Les validations peuvent être cumulatives ou non selon la configuration. Le paramétrage doit donc préciser, pour chaque tranche, les niveaux requis et l'ordre des décisions.

Le montant de référence et le traitement exact des bornes doivent être définis sans ambiguïté avant implémentation.

### 10.3. Décisions

Pour chaque étape d'approbation :

- approbateur désigné ;
- niveau ;
- décision ;
- date de décision ;
- motif ou commentaire ;
- document concerné.

Décisions possibles au minimum : approbation ou rejet.

Le rejet doit être motivé. Les décisions antérieures restent consultables.

### 10.4. Séparation créateur / approbateur

Le créateur d'un document ne peut pas être son approbateur. Cette règle est contrôlée côté serveur, même si l'interface masque les actions interdites.

### 10.5. Notifications

Les approbateurs doivent être notifiés des décisions à prendre par email et/ou notification interne. Le canal exact, les modèles de notification, les relances et les règles d'escalade restent à préciser.

### 10.6. Double validation d'un surplus conservé

L'acceptation d'un surplus qui sera conservé exige deux décisions distinctes :

- validation Acheteur ;
- validation Finance.

Les deux décisions sont enregistrées dans le suivi des approbations. Le surplus ne peut être accepté sur la seule base d'une des deux validations.

### 10.7. Critères de validation

- Le circuit est déterminé à partir des paramètres applicables.
- Seuls les approbateurs autorisés peuvent décider.
- Le créateur ne peut pas approuver son propre document.
- Les décisions et motifs sont conservés.
- Un rejet bloque la suite normale du workflow.
- Une configuration cumulative impose toutes les validations prévues.
- Un surplus conservé reste bloqué tant que les deux validations ne sont pas positives.

---

## 11. Module 7 — Bons de commande

### 11.1. Objectif

Formaliser l'engagement d'achat auprès du fournisseur retenu.

### 11.2. Création

Le bon de commande est généré à partir des lignes approuvées et conserve la référence à la demande d'achat initiale.

Il contient au minimum :

- référence du bon de commande ;
- demande d'achat d'origine ;
- fournisseur ;
- désignation des produits ou services ;
- quantités ;
- prix convenus ;
- taxes ;
- délais de livraison ;
- conditions de paiement ;
- statut ;
- informations de validation.

### 11.3. Règles

- Seules les lignes approuvées peuvent être commandées.
- Le bon de commande conserve le lien vers la demande initiale.
- Un bon de commande approuvé ne crée aucun stock physique.
- Toute modification après approbation doit être enregistrée sous forme d'avenant ou de nouvelle version.
- Une modification nécessitant une nouvelle validation repasse par le circuit d'approbation applicable.
- Le bon de commande peut être généré en PDF et transmis au fournisseur.
- Le bon de commande peut être clôturé automatiquement ou manuellement selon les règles de traitement des quantités.

### 11.4. Critères de validation

- Un bon de commande ne peut pas être créé à partir d'une demande ou d'une sélection non approuvée.
- Les montants et quantités correspondent aux lignes approuvées.
- La version approuvée reste consultable.
- Une modification postérieure ne remplace pas silencieusement la version approuvée.
- L'approbation du bon de commande ne modifie pas le stock.
- La génération du PDF reprend les données enregistrées du bon de commande.

---

## 12. Module 8 — Réception, reliquats, surplus, retours et quarantaine

### 12.1. Réception

La réception compare :

- les quantités du bon de commande ;
- les quantités indiquées sur le bon de livraison fournisseur ;
- les quantités physiquement reçues.

Pour chaque ligne, distinguer :

- quantité commandée ;
- quantité livrée/présentée ;
- quantité réellement reçue ;
- quantité acceptée ;
- quantité refusée.

Seule la quantité acceptée devient du stock disponible.

### 12.2. Contrôle des quantités

Le cumul des quantités acceptées ne doit pas dépasser les quantités commandées, sauf traitement explicite d'un surplus.

Une réception doit être validée avant de produire ses effets sur le stock.

Une réception validée ne doit augmenter le stock qu'une seule fois, même si la requête est répétée ou relancée. L'opération doit être idempotente.

### 12.3. Reliquat

Lorsqu'une livraison est incomplète :

- calculer la quantité restant à livrer ;
- générer un bon de reste à livrer ;
- conserver la référence au bon de commande et à la réception ;
- transmettre l'information au fournisseur ;
- enregistrer la date de livraison prévue ;
- appliquer les conditions et dates de paiement configurées.

Le reliquat ne doit pas être confondu avec une nouvelle commande.

### 12.4. Quantité refusée

Les quantités refusées sont enregistrées séparément des quantités acceptées. Elles ne deviennent pas du stock disponible.

Les modalités de remplacement, retour physique et avoir fournisseur doivent être liées au traitement du refus lorsque nécessaire.

### 12.5. Surplus reçu

Un surplus correspond à une quantité reçue au-delà de la quantité commandée.

Deux traitements sont prévus.

#### Surplus conservé

- signaler l'écart au fournisseur ;
- demander une date et des conditions de paiement ;
- obtenir la validation de l'Acheteur ;
- obtenir la validation de Finance ;
- enregistrer les deux décisions ;
- isoler le surplus en quarantaine jusqu'à sa mise à disposition.

#### Surplus retourné

- créer un retour fournisseur ;
- tracer la sortie physique ;
- conserver la référence à la réception et au fournisseur ;
- gérer un éventuel avoir fournisseur.

### 12.6. Stock de quarantaine

Le surplus non encore accepté est conservé dans un stock séparé du stock disponible.

- Il ne peut pas être considéré comme disponible pour une consommation normale.
- Un service peut demander à bénéficier du surplus.
- Le transfert vers le stock disponible intervient uniquement au moment de la décision de mise à disposition.
- Chaque transfert génère un mouvement de stock traçable.
- La quantité transférée ne peut pas dépasser la quantité encore en quarantaine.

### 12.7. Clôture du bon de commande

La clôture peut être automatique ou manuelle. Les conditions précises doivent être déterminées : livraison complète, reliquats annulés ou soldés, surplus traités et éventuels litiges résolus.

### 12.8. Critères de validation

- Les quantités reçues, acceptées et refusées sont distinctes.
- Une quantité refusée ou en quarantaine n'augmente pas le stock disponible.
- Une réception validée ne génère qu'une seule entrée en stock.
- Le cumul accepté est contrôlé par rapport à la quantité commandée.
- Un reliquat est calculé et traçable.
- Un surplus conservé exige les deux validations.
- Un surplus retourné produit une trace de retour.
- Un transfert depuis la quarantaine produit un mouvement de stock.
- Chaque mouvement identifie son origine, sa destination, sa quantité, sa date et son auteur.

---

## 13. Module 9 — Factures et rapprochement à trois pièces

### 13.1. Factures fournisseurs

Fonctions :

- créer une facture ;
- modifier une facture tant qu'elle est modifiable ;
- consulter et lister les factures ;
- valider ou bloquer une facture ;
- débloquer une facture après résolution autorisée ;
- conserver l'historique.

Données minimales :

- fournisseur ;
- numéro de facture fournisseur ;
- date de facture ;
- échéance ;
- lignes facturées ;
- quantités ;
- prix unitaires ;
- TVA ;
- totaux HT, TVA et TTC ;
- statut ;
- références aux commandes et réceptions.

Le numéro de facture fournisseur doit être contrôlé pour éviter les doublons selon une clé métier à préciser (au minimum fournisseur + numéro de facture).

### 13.2. Calculs financiers

L'application calcule :

- total hors taxes ;
- montant de TVA ;
- total toutes taxes comprises.

Les taux de TVA et les prix historiques doivent être conservés avec la facture. Une modification ultérieure du référentiel TVA ne doit pas modifier une facture déjà enregistrée.

Les règles d'arrondi doivent être définies et appliquées uniformément.

### 13.3. Rapprochement à trois pièces

Le rapprochement compare :

1. bon de commande ;
2. réception acceptée ;
3. facture fournisseur.

Le contrôle s'effectue ligne par ligne sur les quantités et les prix.

Les tolérances de quantité et de prix sont configurables. Tout écart dépassant la tolérance bloque la facture.

Exemple de règle : si 55 unités sont acceptées en réception et que la facture porte sur 60 unités, les 5 unités excédentaires doivent être bloquées.

### 13.4. Litiges Finance

Lorsqu'un rapprochement échoue :

- enregistrer l'écart ;
- bloquer la facture ;
- permettre le traitement du litige par Finance ;
- enregistrer la résolution ;
- permettre une exception motivée si elle est autorisée ;
- enregistrer l'autorisation de comptabilisation et de paiement.

Une facture bloquée ne peut pas être payée tant qu'elle n'a pas été débloquée selon une décision autorisée.

### 13.5. Anti-doublon et facturation cumulée

- Contrôler les factures fournisseurs en doublon.
- Suivre les quantités déjà facturées pour chaque ligne de commande/réception.
- Empêcher la facturation répétée d'une même quantité au-delà des règles autorisées.
- Tenir compte des factures partielles si cette possibilité est activée.
- Conserver les rapprochements précédents et les corrections.

### 13.6. Critères de validation

- Une facture ne peut pas être validée sans informations obligatoires.
- Une facture en doublon est rejetée ou placée en anomalie.
- Les quantités facturées sont comparées aux quantités acceptées.
- Les prix sont comparés aux prix convenus, selon les tolérances.
- Un dépassement de tolérance bloque la facture.
- Les montants HT, TVA et TTC sont cohérents.
- Une facture bloquée ne peut pas être payée.
- Toute exception est autorisée, motivée et auditée.

---

## 14. Module 10 — Paiements et échéances

### 14.1. Objectif

Suivre les règlements fournisseurs, y compris les paiements partiels et les paiements répartis sur plusieurs factures.

### 14.2. Fonctionnalités

- créer un paiement ;
- consulter et lister les paiements ;
- affecter un paiement à une ou plusieurs factures ;
- modifier une affectation selon les règles d'autorisation ;
- consulter l'historique ;
- suivre les montants payés et restant dus ;
- calculer les échéances à partir des délais de paiement fournisseur ;
- alerter sur les échéances proches ou dépassées.

### 14.3. Statuts

- `À PAYER`
- `PARTIELLEMENT PAYÉE`
- `SOLDÉE`

La validation d'une facture et son règlement sont deux états distincts. Une facture validée n'est pas automatiquement payée.

### 14.4. Règles de gestion

- Un paiement peut être partiel.
- Un paiement peut être affecté à plusieurs factures.
- Une facture peut recevoir plusieurs paiements.
- Le montant affecté ne peut pas dépasser le montant disponible du paiement.
- Le cumul des affectations ne peut pas dépasser le montant restant dû de la facture, sauf règle d'avoir ou de trop-perçu à définir.
- Seules les factures éligibles et non bloquées peuvent recevoir un paiement.
- Chaque affectation est historisée.
- Le solde restant est recalculé à partir des paiements effectivement affectés.

Le cadrage ne précise pas les moyens de paiement, les références bancaires, la gestion des avances, des acomptes, des avoirs ou des trop-perçus. Ces règles sont à compléter si elles sont nécessaires.

### 14.5. Critères de validation

- Un paiement peut être réparti entre plusieurs factures.
- Une facture peut être réglée en plusieurs fois.
- Les totaux affectés ne dépassent pas les montants autorisés.
- Le statut de paiement est calculé à partir du montant restant dû.
- La validation de facture ne déclenche pas un règlement automatique.
- Les échéances proches et dépassées sont identifiables.

---

## 15. Module 11 — Tableau de bord et pilotage

### 15.1. Objectif

Donner une vue synthétique de l'activité Achat en fonction des droits de l'utilisateur.

### 15.2. Indicateurs attendus

Le tableau de bord doit pouvoir présenter, selon les données disponibles :

- nombre de demandes en brouillon ;
- demandes soumises ;
- demandes en attente de validation ;
- demandes rejetées ;
- demandes satisfaites par le stock ;
- consultations en cours ;
- pro-formas à analyser ;
- approbations en attente ;
- bons de commande en cours ;
- réceptions attendues ou incomplètes ;
- reliquats ouverts ;
- surplus en quarantaine ;
- factures bloquées ;
- factures à payer ;
- factures partiellement payées ;
- factures soldées ;
- échéances proches ou dépassées.

Les indicateurs doivent être calculés à partir des données persistées des modules. Ils ne doivent pas dépendre d'appels directs aux services métier d'autres modules.

### 15.3. Règles

- Les compteurs respectent les permissions de l'utilisateur.
- Chaque indicateur doit permettre, lorsque pertinent, d'accéder à la liste des éléments qui le composent.
- Les filtres et périodes disponibles doivent être définis.
- Les règles de calcul de chaque indicateur doivent être documentées.

---

## 16. Données métier et entités principales

Les entités suivantes sont identifiées dans le cadrage. Les attributs détaillés, contraintes SQL, index, cardinalités et règles de suppression doivent être précisés dans le modèle de données physique.

| Domaine | Entités principales |
|---|---|
| Identité et habilitations | Utilisateur RH référencé, rôle Achat, permission, affectation utilisateur-rôle |
| Administration | Fournisseur, produit/article, catégorie, unité, service, centre de coût, taux TVA, configuration |
| Demande | Demande d'achat, ligne de demande, validation financière, analyse de stock |
| Consultation | Consultation, pro-forma, ligne de pro-forma, comparaison fournisseur |
| Approbation | Étape d'approbation, décision, historique |
| Commande | Bon de commande, ligne de commande, version/avenant |
| Réception | Réception, ligne de réception, bon de livraison, reliquat, retour, quarantaine |
| Stock | Mouvement de stock |
| Facturation | Facture, ligne de facture, rapprochement, litige |
| Paiement | Paiement, affectation de paiement |
| Transversal | Historique métier, journal d'audit, notification |

### 16.1. Références et intégrité

- Toute référence à un utilisateur utilise l'identifiant RH.
- Les identifiants des documents sont stables et uniques.
- Les lignes appartiennent à un document parent.
- Les documents aval référencent les documents amont.
- Les statuts doivent être stockés sous forme de valeurs contrôlées.
- Les montants sont stockés avec une précision adaptée aux règles monétaires.
- Les dates métier et dates de création/modification sont conservées.
- Les suppressions ne doivent pas rompre la traçabilité des opérations.

### 16.2. Historique

L'historique métier conserve au minimum :

- type et identifiant du document ;
- action effectuée ;
- ancien état et nouvel état lorsque pertinent ;
- utilisateur RH à l'origine de l'action ;
- date et heure ;
- motif ou commentaire ;
- données de contexte nécessaires à la compréhension de la décision.

L'audit des actions sensibles est distinct de l'historique fonctionnel et doit permettre d'identifier les opérations d'administration, d'accès et de décision.

---

## 17. API et contrats fonctionnels

Les routes ci-dessous sont des familles d'API indicatives issues du cadrage. Les méthodes HTTP, schémas JSON, codes de réponse, règles de pagination et conventions de nommage doivent être figés dans le contrat d'API.

| Domaine | Famille d'API indicative |
|---|---|
| Utilisateurs | `/api/utilisateurs` |
| Rôles | `/api/roles` |
| Permissions | `/api/permissions` |
| Référentiels | `/api/referentiels` |
| Configuration | `/api/configuration` |
| Demandes | `/api/demandes-achat` |
| Soumission | `/api/demandes-achat/{id}/soumettre` |
| Analyse de stock | `/api/demandes-achat/{id}/analyse-stock` |
| Validation financière | `/api/demandes-achat/{id}/validation-financiere` |
| Consultations | `/api/consultations` |
| Pro-formas | `/api/proformas` |
| Comparaisons | `/api/comparaisons` |
| Approbations | `/api/approbations` |
| Commandes | `/api/commandes` |
| Réceptions | `/api/receptions` |
| Reliquats | `/api/reliquats` |
| Retours | `/api/retours` |
| Rapprochements | `/api/rapprochements` |
| Factures | `/api/factures` |
| Paiements | `/api/paiements` |

### 17.1. Exigences communes aux API

- Authentification commune RH vérifiée.
- Autorisation Achat vérifiée côté serveur.
- Validation des données entrantes.
- Réponses d'erreur cohérentes et documentées.
- Codes HTTP adaptés au résultat.
- Pagination et filtres pour les listes.
- Protection contre les soumissions répétées des opérations sensibles.
- Transactions SQL pour les opérations multi-tables devant rester atomiques.
- Historisation des décisions et opérations importantes.
- Aucun endpoint ne doit permettre de contourner une transition de statut.

---

## 18. Règles transversales de validation

### 18.1. Validation des données

- Les champs obligatoires sont contrôlés côté serveur.
- Les identifiants référencés doivent exister et être actifs lorsque requis.
- Les quantités doivent être positives, sauf opération explicitement prévue pour une correction.
- Les montants doivent être valides et cohérents.
- Les dates doivent respecter les contraintes métier définies.
- Les unités et taux de TVA doivent appartenir aux référentiels autorisés.

### 18.2. Validation des workflows

- Une transition n'est possible que depuis un statut autorisé.
- Une action ne peut pas être exécutée deux fois si elle produit un effet non répétable.
- Un rejet exige un motif.
- Une exception exige une justification et une permission dédiée.
- Une décision déjà enregistrée ne peut pas être effacée sans mécanisme de correction audité.
- Les opérations aval vérifient l'éligibilité réelle du document amont.

### 18.3. Sécurité

- Contrôle d'accès côté serveur sur chaque opération.
- Aucune confiance accordée au rôle ou à l'identifiant envoyé par le navigateur.
- Vérification de l'état actif du compte RH.
- Protection des sessions et des jetons selon le mécanisme d'authentification retenu.
- Protection contre les accès directs à des documents non autorisés.
- Journalisation des actions sensibles.
- Secrets et paramètres sensibles conservés dans la configuration sécurisée, pas dans le code source.

### 18.4. Cohérence et concurrence

- Les opérations financières et de stock doivent utiliser des transactions.
- Les mises à jour concurrentes d'un même document doivent être contrôlées.
- Les mouvements de stock et affectations de paiement doivent être idempotents ou protégés contre les doublons.
- Les totaux sont recalculés à partir des données de référence côté serveur.
- Une modification de configuration ne doit pas altérer rétroactivement les décisions historiques.

---

## 19. Interfaces attendues

Les écrans fonctionnels minimums sont :

| Domaine | Écrans |
|---|---|
| Accès | Connexion/contrôle de session, accès refusé |
| Administration | Utilisateurs et rôles Achat, permissions, référentiels, configuration |
| Pilotage | Tableau de bord Achat |
| Demandes | Liste, création, modification, fiche détaillée, demandes à traiter |
| Stock et Finance | Analyse du stock, traitement des demandes, validation financière |
| Consultation | Liste des consultations, détail, fournisseurs sollicités |
| Pro-formas | Saisie, modification, détail des offres |
| Comparaison | Tableau comparatif, scores, justification du choix |
| Approbations | Liste des décisions en attente, détail, approbation/rejet |
| Commandes | Liste, détail, version, PDF |
| Réceptions | Saisie, contrôle des quantités, validation |
| Écarts | Reliquats, surplus, quarantaine, retours |
| Factures | Liste, saisie, détail, blocage/déblocage |
| Rapprochement | Comparaison des trois pièces, écarts et litiges |
| Paiements | Liste, création, affectations, échéancier |

Chaque écran doit afficher les actions permises par les habilitations et l'état du document. Les contrôles côté interface améliorent l'expérience mais ne remplacent jamais les validations serveur.

---

## 20. Notifications

Les notifications sont prévues au minimum pour les approbateurs.

Événements pouvant déclencher une notification :

- demande soumise ;
- validation financière attendue ;
- consultation à traiter ;
- offre sélectionnée et revalidation attendue ;
- approbation en attente ;
- commande émise ;
- réception attendue ou incomplète ;
- reliquat à suivre ;
- facture bloquée ;
- facture validée et à payer ;
- échéance proche ou dépassée.

Les canaux, destinataires, modèles, fréquence des relances et règles d'escalade doivent être définis dans la conception détaillée.

---

## 21. Critères d'acceptation de bout en bout

L'application est fonctionnellement acceptable lorsque les scénarios suivants sont vérifiés.

### Scénario 1 — Accès et habilitations

- Un utilisateur RH actif accède à Achat.
- Ses rôles Achat déterminent ses permissions.
- Un utilisateur RH désactivé est refusé.
- Les rôles RH ne confèrent pas automatiquement des droits Achat.

### Scénario 2 — Demande couverte par le stock

- Une demande est créée et soumise.
- Le stock disponible est analysé.
- La quantité demandée est satisfaite par le stock.
- Le mouvement de sortie est tracé.
- La demande est clôturée lorsque la totalité du besoin est satisfaite.

### Scénario 3 — Demande non couverte par le stock

- Une demande est soumise.
- Le stock est absent ou insuffisant.
- Les quantités manquantes sont identifiées.
- Le contrôle financier est exécuté selon la configuration.
- La demande éligible est orientée vers une consultation.

### Scénario 4 — Consultation et choix fournisseur

- Une consultation est créée.
- Trois fournisseurs au minimum sont proposés, ou une exception motivée est enregistrée.
- Les pro-formas sont saisies.
- Les offres sont comparées selon les critères et pondérations.
- Le fournisseur est sélectionné avec justification.
- Les fournisseurs mieux classés que le fournisseur retenu sont visibles en cas d'écart.
- La revalidation Finance est effectuée.

### Scénario 5 — Approbation et commande

- Le circuit correspondant au montant est initialisé.
- Les approbateurs requis prennent leurs décisions.
- Le créateur ne peut pas approuver son document.
- Le bon de commande est créé à partir des lignes approuvées.
- Le PDF est généré.
- Aucun stock n'est créé par la seule approbation de la commande.

### Scénario 6 — Réception et écarts

- La réception compare commande, bon de livraison et quantités physiques.
- Les quantités acceptées et refusées sont distinguées.
- Une réception validée ne crée le stock qu'une fois.
- Le reliquat est calculé.
- Le surplus est soit retourné, soit soumis à double validation et placé en quarantaine.
- Le transfert depuis la quarantaine est tracé.

### Scénario 7 — Facture et rapprochement

- Une facture est saisie.
- Le rapprochement compare commande, réception acceptée et facture.
- Un écart au-delà de la tolérance bloque la facture.
- Le cas de 55 unités acceptées pour 60 facturées bloque les 5 unités excédentaires.
- Un litige peut être résolu par une décision autorisée et motivée.
- Les doublons de facture sont détectés.

### Scénario 8 — Paiement

- Une facture validée est éligible au paiement.
- Une facture bloquée ne peut pas être payée.
- Un paiement partiel est enregistré.
- Un paiement peut être affecté à plusieurs factures.
- Les statuts À payer, Partiellement payée et Soldée sont cohérents avec les montants affectés.
- Les échéances sont suivies.

---

## 22. Tests attendus

Chaque module doit comporter des tests unitaires et des tests d'intégration couvrant au minimum :

| Domaine | Cas de test |
|---|---|
| Authentification | Utilisateur actif, utilisateur désactivé, session invalide |
| Habilitations | Rôle absent, rôle multiple, permission insuffisante |
| Référentiels | Référence inexistante, donnée inactive, modification auditée |
| Demandes | Brouillon, soumission, rejet, annulation, seuil |
| Stock | Stock suffisant, insuffisant, partiel, double sortie |
| Finance | Acceptation, refus, motif obligatoire, règle sous seuil |
| Consultation | Moins de trois fournisseurs, exception motivée |
| Comparaison | Score, pondération, égalité, fournisseur moins bien classé |
| Approbation | Seuil N1/N2/N3, cumul, rejet, créateur approbateur interdit |
| Commande | Création depuis lignes approuvées, version après approbation |
| Réception | Quantité partielle, refus, surplus, cumul accepté |
| Stock | Idempotence, quarantaine, transfert, retour |
| Facturation | Calcul HT/TVA/TTC, doublon, facture partielle |
| Rapprochement | Écart de quantité, écart de prix, tolérance, blocage |
| Paiement | Paiement partiel, multi-factures, dépassement, solde |
| Audit | Auteur, horodatage, motif et historique disponibles |

---

## 23. Ordre logique de développement fonctionnel

L'ordre ci-dessous suit les dépendances métier. Il ne constitue pas une répartition de responsabilités.

1. **Socle applicatif et intégration RH** : identité, authentification, session, rôles, permissions et audit.
2. **Référentiels et configuration** : fournisseurs, articles, unités, services, centres de coût, TVA et paramètres.
3. **Demandes d'achat** : création, lignes, soumission, statuts et historique.
4. **Analyse du stock et validation financière** : disponibilité, satisfaction partielle, décision budgétaire.
5. **Consultations et pro-formas** : fournisseurs sollicités et offres reçues.
6. **Comparaison et sélection** : score, justification, exception et revalidation Finance.
7. **Approbations** : circuits N1/N2/N3, séparation créateur/approbateur et notifications.
8. **Bons de commande** : création depuis les lignes approuvées, versions, PDF.
9. **Réceptions et gestion des écarts** : acceptation, refus, reliquats, surplus, retours et quarantaine.
10. **Factures et rapprochement** : anti-doublon, calculs, contrôle trois pièces et litiges.
11. **Paiements** : affectations, paiements partiels, soldes et échéances.
12. **Tableau de bord** : indicateurs consolidés et accès selon permissions.
13. **Vérification de bout en bout** : parcours réel complet, cohérence des données, droits et audit.

Chaque module doit définir ses contrats d'entrée et de sortie, ses statuts, ses règles de validation, ses erreurs fonctionnelles, ses tests et ses interfaces avant d'être considéré comme terminé.

---

## 24. Points à arbitrer avant une spécification technique définitive

Le cadrage initial contient plusieurs règles, mais certains détails indispensables à une implémentation sans ambiguïté ne sont pas encore définis. Ils doivent être décidés explicitement, sans être supposés par le développement.

### 24.1. Montants et seuils

- Le seuil de 200 000 Ar s'applique-t-il au montant HT ou TTC ?
- Quelle règle s'applique exactement à 200 000 Ar ?
- Le montant de référence est-il estimatif, celui des pro-formas retenues ou celui du bon de commande ?
- Les seuils N1/N2/N3 sont-ils évalués sur le montant total, par demande ou par commande ?
- Comment les bornes exactes de 1 000 000 Ar et 5 000 000 Ar sont-elles traitées ?
- Les seuils sont-ils évalués avant ou après taxes ?

### 24.2. Budget et Finance

- Comment la disponibilité budgétaire est-elle représentée et calculée ?
- Existe-t-il une enveloppe budgétaire par service, centre de coût ou période ?
- Quelle permission permet de refuser ou d'accorder une exception ?
- Une revalidation est-elle obligatoire après toute modification de prix ou seulement au-delà d'une tolérance ?

### 24.3. Stock

- Quelle est la source initiale du stock disponible ?
- Les quantités peuvent-elles être réservées dès l'analyse ?
- Quel est le processus détaillé de sortie et de livraison au service demandeur ?
- Comment gérer les unités alternatives, conversions, lots et emplacements ?
- Quels statuts exacts s'appliquent à une demande partiellement satisfaite ?

### 24.4. Consultation et score

- Quels sont les coefficients exacts des critères du score ?
- Quelle formule normalise les prix et délais ?
- Comment traiter une offre incomplète ou expirée ?
- Qui peut autoriser une exception à la règle des trois fournisseurs ?
- Quelle est la durée et la règle de clôture d'une consultation ?

### 24.5. Approbations

- Quelle configuration exacte définit les validations cumulatives ou non ?
- Comment les approbateurs sont-ils désignés : par rôle, utilisateur, service ou délégation ?
- Existe-t-il des suppléants ou délégations ?
- Quelles sont les règles en cas d'absence ou de dépassement de délai ?
- Quels changements imposent une nouvelle approbation ?

### 24.6. Réception et surplus

- Quelle est la procédure de contrôle qualité ?
- Qui peut accepter ou refuser une quantité ?
- Comment gérer les livraisons en plusieurs fois ?
- Quelle est la règle de clôture en présence d'un reliquat ?
- À quel moment le surplus accepté devient-il facturable ?
- Quelle preuve ou pièce est nécessaire pour un retour fournisseur ?
- Qui autorise la mise à disposition d'un surplus en quarantaine ?

### 24.7. Factures et paiements

- Une facture peut-elle couvrir plusieurs bons de commande ?
- Un bon de commande peut-il être facturé par plusieurs factures ?
- Comment gérer les acomptes, avances, avoirs et trop-perçus ?
- Quels moyens de paiement et justificatifs sont requis ?
- Quelle règle d'arrondi est appliquée aux taxes et totaux ?
- Quelle clé exacte identifie un doublon de facture fournisseur ?

### 24.8. Documents, notifications et exploitation

- Quelles pièces jointes sont obligatoires pour chaque type de document ?
- Quels formats, tailles et règles de conservation sont autorisés ?
- Les notifications sont-elles internes, par email ou les deux ?
- Quelles sont les règles de relance et d'escalade ?
- Quelle est la durée de conservation des documents et journaux ?
- Quel est le comportement attendu lorsque Gestion RH est indisponible ?
- Quel mécanisme d'authentification commun est retenu ?

---

## 25. Définition de terminé — critères qualité

Un module ou une fonctionnalité est considéré comme terminé lorsque :

- les règles métier documentées sont implémentées côté serveur ;
- les rôles et permissions sont vérifiés côté serveur ;
- les données utilisent les identifiants RH sans créer de comptes dupliqués ;
- les transitions de statut sont contrôlées ;
- les actions sensibles sont autorisées, horodatées et auditées ;
- l'historique métier est conservé ;
- les erreurs suivent le format commun de l'application ;
- les validations de données sont présentes ;
- les opérations sensibles sont protégées contre les doublons ;
- les transactions assurent la cohérence des opérations multi-tables ;
- les tests unitaires et d'intégration passent ;
- les interfaces prévues sont connectées aux API ;
- les critères d'acceptation du module sont vérifiés ;
- la documentation fonctionnelle et technique est à jour.

---

## 26. Résumé du produit attendu

À terme, l'application Achat doit fournir un processus centralisé et traçable permettant :

- à un utilisateur RH existant d'accéder à Achat sans compte supplémentaire ;
- à chaque utilisateur de disposer de permissions Achat propres ;
- de formaliser et suivre les demandes d'achat ;
- de vérifier si le besoin peut être satisfait par le stock ;
- de contrôler la disponibilité budgétaire ;
- de comparer les fournisseurs sur des critères transparents ;
- de justifier le fournisseur sélectionné ;
- d'appliquer les circuits d'approbation selon les seuils configurés ;
- de produire des bons de commande fiables ;
- de contrôler les livraisons et les quantités acceptées ;
- de gérer les reliquats, surplus, retours et quarantaines ;
- de vérifier les factures par rapprochement avec la commande et la réception ;
- de suivre les paiements partiels et les échéances ;
- de conserver l'historique complet des documents et des décisions ;
- de piloter l'activité par des indicateurs fiables.

**Principe final : aucune opération métier importante ne doit être considérée comme valide sans contrôle d'autorisation, vérification des règles applicables, persistance de la décision et traçabilité suffisante.**
