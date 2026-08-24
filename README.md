# MicroBank Manager

## Présentation

MicroBank Manager est une application web de gestion d’une institution de microfinance. Elle permet aux agents de gérer les clients, les comptes bancaires et les opérations financières effectuées sur ces comptes.

Le projet a été réalisé dans le cadre du module de développement web Java/Jakarta EE en Licence 3 IAGE. Il met en pratique les Servlets, les JSP, JSTL, HttpSession, JPA, EntityManager, les transactions, les DAO et l’architecture MVC.

L’objectif est de proposer une application simple, fonctionnelle et compréhensible, conforme aux notions étudiées en cours. Spring Boot et Spring MVC ne sont pas utilisés.

## Fonctionnalités

### Authentification et sécurité

L’application possède une page de connexion utilisant `HttpSession`. Les pages privées sont protégées par `AuthFilter`. Un utilisateur non connecté est redirigé vers la page de connexion. La déconnexion invalide la session et les pages privées utilisent des en-têtes anti-cache afin d’éviter leur réapparition avec le bouton Retour du navigateur.

Un compte administrateur de démonstration est créé automatiquement au premier démarrage s’il n’existe pas déjà.

| Élément        | Valeur
|----------------|-----------
| Login          | `admin` 
| Mot de passe   | `admin123` 
| Rôle           | `ADMIN` 
| Statut         | `ACTIVE` 

Ce compte est destiné au développement local. Il doit être modifié avant toute utilisation réelle.

### Gestion des clients

L’application permet d’ajouter, de consulter, de modifier et de supprimer des clients. La suppression est contrôlée : un client possédant encore un compte ne peut pas être supprimé afin de préserver l’intégrité référentielle de la base de données.

La liste des clients propose une recherche par nom, prénom, téléphone ou numéro de pièce. La pagination est réalisée directement avec JPA grâce à `setFirstResult()` et `setMaxResults()`.

### Gestion des comptes

Un client peut posséder plusieurs comptes. L’application permet d’ouvrir un compte courant ou un compte épargne avec un numéro unique et un dépôt initial. La page de détail affiche le titulaire, le type de compte, le solde, la date d’ouverture, le statut et les opérations associées.

### Opérations bancaires

Les opérations disponibles sont le dépôt, le retrait et le virement. Chaque opération vérifie les règles métier suivantes : le montant doit être positif, le compte doit exister et être actif, et un retrait ou un virement ne peut pas dépasser le solde disponible.

Un virement débite le compte source, crédite le compte destination et enregistre les deux opérations dans une même transaction. En cas d’erreur, un `rollback` annule les modifications. Un message de succès ou d’erreur est affiché après chaque opération.

### Historique, filtres et pagination

L’historique d’un compte affiche la date, la référence, le type, le montant, le solde après opération et la description. Les opérations peuvent être filtrées par type, période, montant minimum et montant maximum. L’historique est paginé côté base de données avec JPA.

### Relevé PDF et export CSV

Un relevé PDF peut être téléchargé pour un compte. Il contient les informations du client, le compte, le type de compte, le solde final, la liste des opérations et les totaux des dépôts et des retraits.

L’historique peut également être exporté au format CSV. Les filtres sélectionnés sont conservés lors de l’export.

### Tableau de bord

Le tableau de bord affiche les statistiques réelles provenant de PostgreSQL : nombre de clients, nombre de comptes, nombre d’opérations et solde total.

### Gestion des utilisateurs

Un administrateur peut consulter les utilisateurs et modifier leur statut `ACTIVE` ou `INACTIVE`. L’accès à cette fonctionnalité est réservé aux utilisateurs possédant le rôle `ADMIN`.

## Technologies et outils utilisés

| Technologie ou Outil | Utilisation 
|----------------------|-----------------------------------
| Java 21              | Langage de programmation
| Jakarta EE 10        | Plateforme web côté serveur
| Jakarta Servlets 6   | Traitement des requêtes HTTP
| JSP                  | Génération des pages web
| JSTL                 | Conditions et boucles dans les JSP
| HttpSession          | Gestion de l’authentification
| JPA 3.1              | Persistance des entités
| Hibernate ORM        | Implémentation de JPA
| EntityManager        | Accès et transactions avec la base
| PostgreSQL           | Système de gestion de base de données
| Maven                | Compilation et gestion des dépendances
| Apache Tomcat 10.1   | Serveur d’application
| Bootstrap 5.3        | Interface responsive
| OpenPDF              | Génération des relevés PDF
| Lombok               | Réduction du code répétitif des modèles
| Git                  | Gestion des versions
| Visual Studio Code   | Environnement de développement

## Architecture MVC

Le projet respecte une architecture MVC simple :

src/main/java/com/microbank-manager
    controller
        LoginServlet.java
        LogoutServlet.java
        DashboardServlet.java
        ClientServlet.java
        ClientDetailsServlet.java
        AccountServlet.java
        AccountDetailsServlet.java
        OperationServlet.java
        OperationCsvServlet.java
        StatementPdfServlet.java
        UserServlet.java
    dao
        UserDAO.java
        ClientDAO.java
        AccountDAO.java
        OperationDAO.java
        DashboardDAO.java
    model
        User.java
        Client.java
        Account.java
        Operation.java
        Role.java
        UserStatus.java
        AccountType.java
        OperationType.java
    service
        OperationService.java
    filter
        AuthFilter.java
    util
        JPAUtil.java
        PasswordUtil.java
        DataInitializer.java

Les JSP sont organisées dans :

src/main/webapp/WEB-INF/views
    auth/login.jsp
    dashboard/index.jsp
    clients/list.jsp
    clients/form.jsp
    clients/edit.jsp
    clients/details.jsp
    accounts/list.jsp
    accounts/form.jsp
    accounts/details.jsp
    operations/form.jsp
    users/list.jsp

Les contrôleurs reçoivent les requêtes HTTP, les DAO communiquent avec la base de données, les services contiennent les règles métier et les JSP affichent les résultats.

## Modèle de données

Les relations principales sont les suivantes :

Client 1 -------- plusieurs Account
Account 1 ------- plusieurs Operation
User 1 ---------- plusieurs Operation

Les entités sont persistées avec JPA et déclarées dans :

src/main/resources/META-INF/persistence.xml

Les entités principales sont `User`, `Client`, `Account` et `Operation`.

## Prérequis

Avant de lancer le projet, installer :

- JDK 21 ;
- Apache Maven 3.9 ou une version compatible ;
- PostgreSQL ;
- Apache Tomcat 10.1 ;
- Visual Studio Code avec Extension Pack for Java et Maven for Java.

Vérifier Java et Maven :

powershell
java -version
mvn -version

Maven doit utiliser Java 21.

## Création de la base de données

Créer une base PostgreSQL nommée :

microbank_db

Avec pgAdmin, faire un clic droit sur `Databases`, choisir `Create > Database`, puis saisir `microbank_db`.

Il est également possible d’utiliser le fichier :

database.sql

La configuration actuelle utilise `hibernate.hbm2ddl.auto=update`, ce qui permet à Hibernate de créer ou mettre à jour les tables pendant le développement.

## Configuration PostgreSQL

Ouvrir :

src/main/resources/META-INF/persistence.xml

Adapter les propriétés suivantes à l’installation locale :

xml
    <property name="jakarta.persistence.jdbc.url" value="jdbc:postgresql://localhost:5432/microbank_db"/>
    <property name="jakarta.persistence.jdbc.user" value="postgres"/>
    <property name="jakarta.persistence.jdbc.password" value="MOT_DE_PASSE_POSTGRES"/>

Remplacer `MOT_DE_PASSE_POSTGRES` par le mot de passe local de l’utilisateur PostgreSQL `postgres`.

Ne jamais publier un vrai mot de passe dans un dépôt Git public.

## Compilation

Depuis la racine du projet :

```powershell
mvn clean package
```

En cas de réussite, Maven génère :

```text
target/microbank-manager.war
```

## Déploiement sur Tomcat sous Windows

Définir les variables d’environnement dans PowerShell :

```powershell
$env:CATALINA_HOME = "C:\apache-tomcat-10.1.55"
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
```

Copier le fichier WAR :

```powershell
Copy-Item ".\target\microbank-manager.war" "$env:CATALINA_HOME\webapps\microbank-manager.war" -Force
```

Démarrer Tomcat :

```powershell
& "$env:CATALINA_HOME\bin\startup.bat"
```

L’application est accessible à l’adresse :

```text
http://localhost:8080/microbank-manager/login
```

Pour arrêter Tomcat :

```powershell
& "$env:CATALINA_HOME\bin\shutdown.bat"
```

## Scénario de démonstration

Pour vérifier l’application, se connecter avec le compte administrateur, créer un client, modifier ses informations, consulter son détail, ouvrir un compte avec un dépôt initial, effectuer un dépôt, effectuer un retrait, réaliser un virement vers un second compte, consulter l’historique, utiliser les filtres, tester la pagination, télécharger le relevé PDF et exporter le CSV.

Le tableau de bord permet ensuite de vérifier que les statistiques correspondent aux données enregistrées.

Il faut également tester un retrait supérieur au solde afin de vérifier que le message `Solde insuffisant` est affiché.

## Validation métier

Les règles suivantes sont contrôlées côté serveur :

- le montant d’une opération doit être supérieur à zéro ;
- le compte doit exister ;
- le compte doit être actif ;
- le solde doit être suffisant pour un retrait ;
- les comptes source et destination d’un virement doivent être différents ;
- un client possédant encore un compte ne peut pas être supprimé ;
- seuls les administrateurs peuvent gérer les utilisateurs.

## Transactions

Les opérations financières utilisent `EntityManager` et une transaction locale. Pour un virement, le débit du compte source, le crédit du compte destination et l’enregistrement des opérations sont réalisés dans une même transaction.

Si une erreur est rencontrée, la transaction est annulée avec `rollback()`. Cela évite de conserver un débit sans crédit correspondant.

## Difficultés rencontrées

Les principales difficultés ont concerné la configuration de Java 21 pour Maven, la définition de `CATALINA_HOME` pour Tomcat, la configuration du mot de passe PostgreSQL, le redéploiement propre du fichier WAR et la gestion des relations JPA avec Lombok.

Une attention particulière a été portée à la protection des pages après déconnexion, à la gestion des messages de succès et d’erreur, ainsi qu’à la pagination effectuée côté base de données.

## Limites du projet

Cette application est un projet pédagogique destiné à démontrer les fondamentaux de Jakarta EE. Elle ne doit pas être utilisée telle quelle pour gérer de véritables opérations financières.

Une application réelle nécessiterait notamment un hachage de mot de passe plus robuste, des migrations de base versionnées, une journalisation sécurisée, une protection CSRF, une gestion fine des autorisations, des tests automatisés complets et une configuration des secrets en dehors du code source.

## Contraintes respectées

Le projet respecte les principales contraintes du sujet :

- développement en Java Jakarta EE ;
- utilisation de Servlets et de JSP ;
- utilisation de JSTL ;
- gestion des sessions avec `HttpSession` ;
- persistance avec JPA et `EntityManager` ;
- configuration avec `persistence.xml` ;
- architecture MVC et couche DAO ;
- transactions pour les opérations financières ;
- interface Bootstrap ;
- absence de Spring Boot et de Spring MVC.

## Auteur

Projet réalisé dans le cadre du module de développement web Java/Jakarta EE — Licence 3 IAGE.
