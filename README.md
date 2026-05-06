# WishMeGift

Ce projet est un POC pédagogique destiné à illustrer une API REST avec Spring Boot, JPA, PostgreSQL, des relations entre entités et une collection de tests HTTP avec Bruno.

## Lancement du projet

### 1. Prérequis

Avant de lancer l'application, il faut disposer de :

- Java 21
- PostgreSQL en local

### 2. Configuration de la base de données

La configuration se trouve dans le fichier :

```txt
src/main/resources/application.properties
```

Configuration actuelle :

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/postgres
spring.datasource.username=postgres
spring.datasource.password=change-password-here
spring.jpa.hibernate.ddl-auto=create-drop
```

À adapter selon votre environnement local, notamment :

- le nom de la base de données
- le nom d'utilisateur PostgreSQL
- le mot de passe PostgreSQL.

> Attention : `spring.jpa.hibernate.ddl-auto=create-drop` recrée les tables au lancement et les supprime à l'arrêt de l'application. Ce comportement est pratique pour un POC, mais il ne conserve pas les données entre deux exécutions.

### 3. Démarrer l'application

Depuis la racine du projet :

```bash
./mvnw spring-boot:run
```

Sous Windows :

```bash
mvnw.cmd spring-boot:run
```

L'API démarre par défaut sur :

```txt
http://localhost:8080
```

## Swagger

La documentation Swagger est accessible à l'adresse suivante :

```txt
http://localhost:8080
```

## Données initiales

Au démarrage, la classe `DataInitializer` insère des données de démonstration.

Utilisateurs créés :

| Email | Mot de passe |
|---|---|
| `user@example.com` | `SecurePassword$1` |
| `guest1@example.com` | `SecurePassword$1` |
| `guest2@example.com` | `SecurePassword$1` |

Une wishlist de démonstration est également créée, avec plusieurs cadeaux et certains cadeaux déjà réservés.

## Collection Bruno

Une collection Bruno est fournie dans le dossier :

```txt
collections/WishMeGift
```

Elle contient des requêtes prêtes à l'emploi pour tester les principales routes de l'API :

- utilisateurs / authentification
- wishlists
- gifts
- partage
- réservation de cadeaux.

## Routes API

### Authentification

| Méthode | Route | Description | Body |
|---|---|---|---|
| `POST` | `/api/auth/register` | Crée un nouvel utilisateur | `AuthDTO` |
| `POST` | `/api/auth/login` | Connecte un utilisateur | `AuthDTO` |

### Wishlists

| Méthode | Route | Description | Body |
|---|---|---|---|
| `POST` | `/api/wishlists/users/{userId}` | Crée une wishlist pour un utilisateur | `WishlistEntity` |
| `GET` | `/api/wishlists/users/{userId}` | Récupère les wishlists créées par un utilisateur | Aucun |
| `GET` | `/api/wishlists/{wishlistId}` | Récupère une wishlist par son identifiant | Aucun |
| `PUT` | `/api/wishlists/{wishlistId}` | Modifie une wishlist existante | `WishlistEntity` |
| `DELETE` | `/api/wishlists/{wishlistId}` | Supprime une wishlist | Aucun |

### Partage de wishlists

| Méthode | Route | Description | Body |
|---|---|---|---|
| `POST` | `/api/wishlists/{wishlistId}/shares/{userId}` | Partage une wishlist avec un utilisateur | Aucun |
| `DELETE` | `/api/wishlists/{wishlistId}/shares/{userId}` | Retire le partage d'une wishlist pour un utilisateur | Aucun |

### Gifts

| Méthode | Route | Description | Body |
|---|---|---|---|
| `POST` | `/api/wishlists/{wishlistId}/gifts` | Ajoute un cadeau à une wishlist | `GiftEntity` |
| `GET` | `/api/wishlists/{wishlistId}/gifts` | Récupère les cadeaux d'une wishlist | Aucun |
| `GET` | `/api/wishlists/{wishlistId}/gifts/{giftId}` | Récupère un cadeau d'une wishlist | Aucun |
| `PUT` | `/api/wishlists/{wishlistId}/gifts/{giftId}` | Modifie un cadeau | `GiftEntity` |
| `DELETE` | `/api/wishlists/{wishlistId}/gifts/{giftId}` | Supprime un cadeau d'une wishlist | Aucun |

### Réservation de cadeaux

| Méthode | Route | Description | Body |
|---|---|---|---|
| `POST` | `/api/wishlists/{wishlistId}/gifts/{giftId}/booked/{bookedByUserId}` | Réserve un cadeau pour un utilisateur | Aucun |
| `DELETE` | `/api/wishlists/{wishlistId}/gifts/{giftId}/booked/{bookedByUserId}` | Annule la réservation d'un cadeau pour un utilisateur | Aucun |

## Format des données

### AuthDTO

Utilisé pour l'inscription et la connexion.

```json
{
  "email": "user@example.com",
  "password": "SecurePassword$1"
}
```

Réponse attendue :

```json
{
  "id": 1,
  "email": "user@example.com"
}
```

Le champ `password` est accepté en entrée, mais n'est pas renvoyé dans les réponses JSON.

Lors de l'inscription, le mot de passe doit respecter les règles suivantes :

- au moins 12 caractères
- au moins une minuscule
- au moins une majuscule
- au moins un chiffre
- au moins un caractère spécial.

Les mots de passe sont hashés avec BCrypt avant d'être enregistrés en base de données.

### Wishlist

Exemple de création ou de modification de wishlist :

```json
{
  "title": "Liste de Noël",
  "description": "Idées cadeaux pour Noël",
  "eventDate": "2026-12-25",
  "theme": "CHRISTMAS"
}
```

Valeurs possibles pour `theme` :

- `CHRISTMAS`
- `BABY_SHOWER`
- `BIRTHDAY`
- `WEDDING`
- `OTHER`

### Gift

Exemple de création ou de modification de cadeau :

```json
{
  "name": "Livre",
  "description": "Roman d'aventure",
  "link": "https://example.com/livre",
  "price": 19.99,
  "desireLevel": "LEVEL3"
}
```

Valeurs possibles pour `desireLevel` :

- `LEVEL1`
- `LEVEL2`
- `LEVEL3`
- `LEVEL4`
- `LEVEL5`
