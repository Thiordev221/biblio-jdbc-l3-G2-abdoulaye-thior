# BiblioJDBCL3

Application de gestion de bibliothèque développée en Java avec JDBC et PostgreSQL. Ce projet permet de gérer les livres, les auteurs, les catégories, les étudiants et les emprunts, tout en assurant le respect des règles métier et la cohérence des données.

## 1. Présentation du projet

**BiblioJDBCL3** est une application de gestion de bibliothèque réalisée dans le cadre d'un projet académique.

Elle permet de centraliser la gestion des ressources documentaires et des emprunts effectués par les étudiants.

Le projet repose sur une architecture en couches afin de séparer les responsabilités entre l'interface utilisateur, la logique métier, l'accès aux données et la base de données.

L'accès à la base de données est réalisé exclusivement avec **JDBC**, sans utiliser d'ORM tel que Hibernate ou JPA.

## 2. Fonctionnalités

### Gestion des livres
- Ajouter un livre.
- Rechercher un livre par identifiant ou ISBN.
- Rechercher des livres par titre.
- Consulter les livres d'un auteur ou d'une catégorie.
- Afficher la liste des livres.
- Modifier les informations d'un livre.
- Supprimer un livre.

### Gestion des auteurs
- Ajouter un auteur.
- Rechercher un auteur par identifiant.
- Rechercher des auteurs par nom ou nationalité.
- Afficher la liste des auteurs.
- Modifier les informations d'un auteur.
- Supprimer un auteur.

### Gestion des catégories
- Ajouter une catégorie.
- Rechercher une catégorie par identifiant ou libellé.
- Afficher toutes les catégories.
- Modifier une catégorie.
- Supprimer une catégorie.

### Gestion des étudiants
- Inscrire un étudiant.
- Rechercher un étudiant par identifiant, numéro étudiant ou adresse e-mail.
- Afficher la liste des étudiants.
- Modifier les informations d'un étudiant.
- Supprimer un étudiant.

### Gestion des emprunts
- Enregistrer un emprunt.
- Enregistrer le retour d'un livre.
- Consulter les emprunts d'un étudiant.
- Consulter les emprunts actifs d'un étudiant.
- Afficher tous les emprunts actifs.
- Consulter les emprunts en retard.
- Calculer automatiquement les pénalités de retard.

### Statistiques
- Afficher les livres les plus empruntés.
- Consulter le nombre d'emprunts par catégorie.
- Identifier les étudiants les plus actifs.
- Calculer le taux d'occupation de la bibliothèque.

## 3. Technologies utilisées

| Technologie | Utilisation |
|---|---|
| Java 25 | Langage de programmation |
| Maven | Gestion des dépendances et construction du projet |
| JDBC | Accès aux données |
| PostgreSQL 16 | Système de gestion de base de données |
| Docker | Conteneurisation de PostgreSQL |
| Docker Compose | Orchestration des services |
| JUnit 5 | Tests unitaires |
| Git / GitHub | Gestion de versions |

## 4. Architecture du projet

Le projet adopte une architecture en couches :

```text
┌──────────────────────────────┐
│       Présentation           │
│            UI                │
├──────────────────────────────┤
│       Couche Service         │
│       Logique métier         │
├──────────────────────────────┤
│        Couche DAO            │
│     Accès aux données        │
├──────────────────────────────┤
│        PostgreSQL            │
│        Base de données       │
└──────────────────────────────┘
```

### Responsabilités des couches

**UI (User Interface)**

Gère les interactions avec l'utilisateur à travers une interface console.

**Service**

Contient les règles métier, les validations et la gestion des transactions.

**DAO (Data Access Object)**

Centralise les opérations d'accès à la base de données : création, lecture, modification et suppression des données.

**Model**

Contient les classes représentant les entités métier de l'application.

**Config**

Centralise la configuration et la gestion des connexions à la base de données.

**Exception**

Contient les exceptions personnalisées utilisées pour distinguer les erreurs d'accès aux données des erreurs liées aux règles métier.

## 5. Structure du projet

```text
BiblioJDBCL3/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── sn/isi/biblio/
│   │   │       ├── config/
│   │   │       ├── dao/
│   │   │       │   └── impl/
│   │   │       ├── exception/
│   │   │       ├── model/
│   │   │       ├── service/
│   │   │       │   └── impl/
│   │   │       ├── ui/
│   │   │       └── Main.java
│   │   │
│   │   └── resources/
│   │       └── db.properties.example
│   │
│   └── test/
│       └── java/
│           └── sn/isi/biblio/
│
├── sql/
│   ├── schema-postgres.sql
│   └── data.sql
│
├── .env.example
├── .gitignore
├── docker-compose.yml
├── pom.xml
└── README.md
```

## 6. Prérequis

Avant de commencer, assurez-vous de disposer des éléments suivants :

- Java Development Kit (JDK) 25.
- Apache Maven.
- Docker.
- Docker Compose.
- Git.

## 7. Installation et configuration

### 7.1. Cloner le dépôt

```bash
git clone <URL_DU_DEPOT>
```

Se placer ensuite dans le répertoire du projet :

```bash
cd BiblioJDBCL3
```

### 7.2. Configurer les variables d'environnement Docker

Le fichier `.env.example` contient les paramètres nécessaires à la configuration du conteneur PostgreSQL.

Créer une copie de ce fichier :

```bash
cp .env.example .env
```

Sous Windows PowerShell, utiliser :

```powershell
Copy-Item .env.example .env
```

Modifier ensuite le fichier `.env` :

```env
DB_USER=biblio
DB_PASSWORD=CHANGE_ME
DB_PORT=5432
```

Vous pouvez personnaliser ces valeurs selon votre environnement.

**Important :** le fichier `.env` contient des informations de configuration qui ne doivent pas être publiées sur GitHub.

### 7.3. Configurer la connexion JDBC

Le projet utilise un fichier `db.properties` pour configurer la connexion à PostgreSQL.

Un fichier exemple est fourni dans :

```text
src/main/resources/db.properties.example
```

Il faut en créer une copie et la renommer en `db.properties`.

Sous Linux ou macOS :

```bash
cp src/main/resources/db.properties.example src/main/resources/db.properties
```

Sous Windows PowerShell :

```powershell
Copy-Item src/main/resources/db.properties.example src/main/resources/db.properties
```

Ouvrir ensuite `src/main/resources/db.properties` et renseigner les paramètres de connexion :

```properties
db.url=jdbc:postgresql://localhost:5432/biblio_l3
db.user=biblio
db.password=CHANGE_ME
```

**Attention :**
- Le nom de la base de données doit correspondre à celui défini dans `docker-compose.yml`.
- L'utilisateur et le mot de passe doivent correspondre aux valeurs définies dans `.env`.
- Le port doit correspondre à `DB_PORT` dans `.env`.

Le fichier `db.properties.example` sert uniquement de modèle. L'application charge le fichier `db.properties`.

### 7.4. Démarrer PostgreSQL avec Docker Compose

Une fois les fichiers de configuration préparés, démarrer le conteneur :

```bash
docker compose up -d
```

Vérifier son état :

```bash
docker compose ps
```

Les scripts SQL suivants sont automatiquement exécutés lors de l'initialisation d'une nouvelle base de données :

- `sql/schema-postgres.sql` : création des tables et des contraintes.
- `sql/data.sql` : insertion des données initiales.

**Remarque :** les scripts d'initialisation de PostgreSQL ne sont exécutés automatiquement que lorsque le volume de données est initialisé pour la première fois.

Si le volume existe déjà, modifier les scripts SQL ne déclenche pas leur réexécution.

Pour réinitialiser complètement la base de données :

```bash
docker compose down -v
docker compose up -d
```

**Attention :** la commande `docker compose down -v` supprime également le volume PostgreSQL et toutes les données qu'il contient. À utiliser uniquement si vous souhaitez repartir de zéro.

## 8. Compilation et exécution

### 8.1. Compiler le projet

Depuis la racine du projet :

```bash
mvn clean compile
```

### 8.2. Exécuter les tests

Pour lancer les tests unitaires :

```bash
mvn test
```

Pour effectuer une compilation complète avec exécution des tests :

```bash
mvn clean verify
```

### 8.3. Lancer l'application

L'application possède un point d'entrée dans la classe :

```text
sn.isi.biblio.Main
```

Vous pouvez lancer cette classe directement depuis votre IDE (IntelliJ IDEA, Eclipse, etc.).

Vérifiez que PostgreSQL est démarré et que `db.properties` est correctement configuré avant de lancer l'application.

## 9. Règles métier

L'application applique plusieurs règles afin de garantir la cohérence des opérations.

### Gestion des emprunts

- Un étudiant ne peut pas avoir plus de trois emprunts actifs simultanément.
- Un étudiant ayant un emprunt en retard ne peut pas effectuer un nouvel emprunt.
- Un livre ne peut être emprunté que si au moins un exemplaire est disponible.
- La durée d'un emprunt est de 14 jours.
- Un emprunt est considéré comme actif tant que sa date de retour n'est pas renseignée.

### Gestion des retours

- Un emprunt déjà retourné ne peut pas être retourné une seconde fois.
- Le retour d'un livre augmente automatiquement le nombre d'exemplaires disponibles.
- Les pénalités sont calculées automatiquement en fonction du nombre de jours de retard.

### Pénalités

La pénalité appliquée est de **100 FCFA par jour de retard**.

### Gestion du stock

- Le nombre total d'exemplaires ne peut pas être négatif.
- Le nombre d'exemplaires disponibles ne peut pas être négatif.
- Le nombre d'exemplaires disponibles ne peut pas dépasser le nombre total d'exemplaires.
- Le nombre total d'exemplaires ne peut pas être inférieur au nombre d'emprunts actifs du livre.

### Transactions

Les opérations d'emprunt et de retour sont réalisées dans des transactions JDBC afin de garantir la cohérence entre les emprunts et le stock des livres.

En cas d'échec, les modifications sont annulées à l'aide d'un rollback.

## 10. Gestion des exceptions

Le projet utilise deux exceptions personnalisées :

**DaoException**

Utilisée pour encapsuler les erreurs liées à l'accès aux données, notamment les `SQLException`.

**BusinessRuleException**

Utilisée lorsqu'une règle métier n'est pas respectée.

Cette séparation permet de mieux identifier les erreurs et d'éviter d'exposer directement les détails techniques de la base de données à l'utilisateur.

## 11. Sécurité et bonnes pratiques

Quelques précautions sont appliquées dans le projet :

- Utilisation de `PreparedStatement` pour les requêtes SQL paramétrées.
- Utilisation de `try-with-resources` pour libérer les ressources JDBC.
- Centralisation de la gestion des connexions à la base de données.
- Séparation des responsabilités entre les différentes couches.
- Gestion des transactions au niveau Service.
- Utilisation de fichiers exemples pour partager la configuration sans exposer les credentials.

Les fichiers suivants ne doivent pas être versionnés :

```text
.env
src/main/resources/db.properties
```

En revanche, les fichiers suivants doivent être présents dans le dépôt :

```text
.env.example
src/main/resources/db.properties.example
```

## 12. Auteur

Projet académique réalisé dans le cadre de la formation en développement logiciel.
