# PRD - Presentation Java ExpenseManager

Version: 1.0  
Date: 2026-02-17  
Produit: Application desktop Java Swing + MySQL

## 1. Contexte
ExpenseManager est une application Java qui aide un utilisateur a gerer ses revenus et depenses.  
Le besoin principal est de suivre les operations financieres, organiser les categories, et voir la balance en temps reel.

## 2. Objectif de la presentation
Montrer clairement:
- Le probleme resolu par l application
- Les fonctionnalites principales
- L architecture metier et technique
- Les interactions utilisateur via un diagramme de use case
- La structure OO via un diagramme de classes

## 3. Problemes a resoudre
- Difficulte a suivre ses depenses au quotidien
- Manque de vue globale (revenu, depense, balance)
- Absence de classification par categories

## 4. Utilisateur cible
- Etudiants
- Salaries
- Toute personne voulant suivre son budget personnel

## 5. Scope MVP
Inclus:
- Authentification (login + creation de compte)
- Gestion des categories (ajout, modification, suppression)
- Gestion des operations (ajout, modification, suppression)
- Tableau de bord avec filtres (type, categorie, mois, recherche)
- Calcul des totaux (revenu, depense, balance)

Hors scope MVP:
- Multi-devises
- Notifications automatiques

## 6. Use Cases (resume)
- Se connecter
- Creer un compte
- Ajouter une categorie
- Modifier/Supprimer une categorie
- Ajouter une operation
- Modifier/Supprimer une operation
- Filtrer les operations
- Consulter la balance
- Se deconnecter

## 7. Diagramme de Use Case
```mermaid
flowchart LR
    U[Utilisateur]

    UC1((Se connecter))
    UC2((Creer un compte))
    UC3((Gerer categories))
    UC4((Ajouter operation))
    UC5((Modifier operation))
    UC6((Supprimer operation))
    UC7((Filtrer operations))
    UC8((Consulter totaux et balance))
    UC9((Se deconnecter))

    U --> UC1
    U --> UC2
    U --> UC3
    U --> UC4
    U --> UC5
    U --> UC6
    U --> UC7
    U --> UC8
    U --> UC9
```

## 8. Diagramme de Classes
```mermaid
classDiagram

    class User {
      +int id
      +String username
      +String nom
      +String prenom
    }

    class Categorie {
      +int id
      +String nom
      +String type
      +int userId
    }

    class Operation {
      +int id
      +double amount
      +Date opDate
      +String note
      +String type
      +int userId
      +int categoryId
      +String categoryName
    }

    class DBConnection {
      +connect() void
      +getConnection() Connection
      +close() void
    }

    class UserDAO {
      +login(username, password) User
      +createUser(username, nom, prenom, password) boolean
      +usernameExists(username) boolean
    }

    class CategorieDAO {
      +addCategorie(nom, type, userId) boolean
      +findByUser(userId) List~Categorie~
      +findByUserAndType(userId, type) List~Categorie~
      +updateCategorie(id, nom, type, userId) int
      +deleteCategorie(id, userId) int
    }

    class OperationDAO {
      +addOperation(op) int
      +findByUser(userId) List~Operation~
      +updateOperation(op, userId) int
      +deleteOperation(opId, userId) int
    }

    class LoginUI
    class CreateAccountUI
    class DashboardUI
    class CreateCategoriesUI
    class AjouterOperationUI
    class ModifierUI

    User "1" --> "0..*" Categorie : possede
    User "1" --> "0..*" Operation : effectue
    Categorie "1" <-- "0..*" Operation : classification

    UserDAO ..> User
    CategorieDAO ..> Categorie
    OperationDAO ..> Operation

    UserDAO ..> DBConnection
    CategorieDAO ..> DBConnection
    OperationDAO ..> DBConnection

    LoginUI ..> UserDAO
    CreateAccountUI ..> UserDAO
    DashboardUI ..> OperationDAO
    DashboardUI ..> CategorieDAO
    CreateCategoriesUI ..> CategorieDAO
    AjouterOperationUI ..> OperationDAO
    AjouterOperationUI ..> CategorieDAO
    ModifierUI ..> OperationDAO
    ModifierUI ..> CategorieDAO
```

## 9. Exigences fonctionnelles
- RF1: Le systeme doit authentifier un utilisateur par username/password.
- RF2: Le systeme doit permettre la creation d un compte.
- RF3: Le systeme doit permettre CRUD sur categories.
- RF4: Le systeme doit permettre CRUD sur operations.
- RF5: Le systeme doit calculer automatiquement revenu, depense, balance.
- RF6: Le systeme doit permettre le filtrage des operations.

## 10. Exigences non fonctionnelles
- RNF1: Interface simple et rapide (desktop).
- RNF2: Requetes SQL stables sur MySQL.
- RNF3: Reponse fluide pour usage personnel (petit volume de donnees).
- RNF4: Separation claire des couches (UI / DAO / Model).

## 11. Plan de demo (presentation 8-10 min)
1. Ouvrir login et expliquer l objectif metier.
2. Creer un compte test.
3. Ajouter 2 categories (Revenu + Depense).
4. Ajouter 3 operations.
5. Montrer filtres + recherche.
6. Montrer modification/suppression.
7. Conclure avec balance finale.

## 12. Risques et ameliorations
Risques:
- Credentials DB hardcoded
- Certaines requetes SQL concatenees (a securiser)

Ameliorations:
- Dashboard graphique (charts)
- Tests unitaires + integration
- Configuration DB via fichier `.env` ou properties
