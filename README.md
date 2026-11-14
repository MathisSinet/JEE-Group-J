# Projet JEE 2026 - Groupe J

Dépôt pour le site web fictif AssurGuest pour le projet JEE 2026 pour le groupe J.

Il s'agit d'un serveur web développé avec le framework Jakarta EE pour exécution
sur un serveur Tomcat.

## Dépendances

- Java (JDK 21 minimum recommandé)
- Tomcat (10 minimum, 11 recommandé)
- mySQL

## Setup

### Création de la base de données

Exécuter le script SQL suivant dans une console mysql root pour créer la
base de données.
```mysql
CREATE DATABASE jee_j_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

CREATE USER 'jee_j_app'@'localhost'
IDENTIFIED BY 'motdepasse';

GRANT SELECT, INSERT, UPDATE, DELETE,
CREATE, ALTER, INDEX, DROP, REFERENCES
ON jee_j_db.*
TO 'jee_j_app'@'localhost';
```

### Définition des variables d'environnement

Le serveur a besoin de deux variables d'environnement pour accéder à la base de
données :

- `JEE_J_USERNAME` pour le nom d'utilisateur de la base de données
  (par exemple `jee_j_app` dans le script donné)
- `JEE_J_PASSWORD` pour le mot de passe de la base de données
  (par exemple `motdepasse` dans le script donné)

Le serveur attend que la base de données soit accessible sur le port 3306.
