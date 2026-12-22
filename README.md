# chatop

Api back-end Java offrant des fonctionnalités de création, de modification et de consultation de locations. Et cela, de façon sécurisé avec Spring Security et une athentification par JWT.

## Installation et lancement

### Prérequis
- **JDK 21**
- **Maven**
- **MySQL 8.x**
- Un compte **Cloudinary**

### Installation
Intaller un environnement MySQL et y créer la base de données, les tables ainsi qu'un utilisateur applicatif
```sql
CREATE DATABASE IF NOT EXISTS chatop_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `chatop_db`;

CREATE USER IF NOT EXISTS 'openclassroom'@'localhost' IDENTIFIED BY '********';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, references
  ON chatop_db.* TO 'openclassroom'@'localhost';

CREATE TABLE `USERS` (
  `id` integer PRIMARY KEY AUTO_INCREMENT,
  `email` varchar(255) NOT NULL,
  `name` varchar(255) NOT NULL,
  `password` varchar(255) NOT NULL,
  `created_at` timestamp default CURRENT_TIMESTAMP(),
  `updated_at` timestamp default CURRENT_TIMESTAMP() on update CURRENT_TIMESTAMP(),
  constraint `UQ_users_email` unique (`email`)
);

CREATE TABLE `RENTALS` (
  `id` integer PRIMARY KEY AUTO_INCREMENT,
  `name` varchar(255) NOT NULL,
  `surface` numeric NOT NULL,
  `price` numeric NOT NULL,
  `picture` varchar(255),
  `description` varchar(2000),
  `owner_id` integer NOT NULL,
  `created_at` timestamp default CURRENT_TIMESTAMP(),
  `updated_at` timestamp default CURRENT_TIMESTAMP() on update CURRENT_TIMESTAMP(),
  CONSTRAINT `FK_rentals_owner` FOREIGN KEY (`owner_id`) REFERENCES `USERS` (`id`) ON DELETE cascade
);

CREATE TABLE `MESSAGES` (
  `id` integer PRIMARY KEY AUTO_INCREMENT,
  `rental_id` integer NOT NULL,
  `user_id` integer NOT NULL,
  `message` varchar(2000) NOT NULL,
  `created_at` timestamp default CURRENT_TIMESTAMP(),
  `updated_at` timestamp default CURRENT_TIMESTAMP() on update CURRENT_TIMESTAMP(),
  CONSTRAINT `FK_messages_rental` FOREIGN KEY (`rental_id`) REFERENCES `RENTALS` (`id`) ON DELETE CASCADE,
  CONSTRAINT `FK_messages_user` FOREIGN KEY (`user_id`) REFERENCES `USERS` (`id`) ON DELETE CASCADE
);
```

### Configuration (`application.properties`)
Connecter cette base de données en remplaçant les informations suivantes dans **application.properties** :
```
spring.datasource.url=jdbc:mysql://localhost:3306/chatop_db?serverTimezone=UTC
spring.datasource.username=openclassroom
spring.datasource.password=${DB_PASSWORD}

cloudinary.url=${CLOUDINARY_URL:}

app.jwt.private-key=classpath:certs/test_key.pem
app.jwt.public-key=classpath:certs/test_key.pem.pub
```

#### Variables attendues au démarrage :
- `DB_PASSWORD` : mot de passe de l'utilisateur MySQL
- `CLOUDINARY_URL` : URL de connexion Cloudinary (`cloudinary://<api_key>:<api_secret>@<cloud_name>`)

#### Clés JWT (RS256)
- Placer les fichiers dans `src/main/resources/certs/` (`test_key.pem` et `test_key.pem.pub`).
- Génération rapide en local :
```
openssl genrsa -out test_key.pem 2048
openssl rsa -in src/main/resources/certs/test_key.pem -outform PEM -pubout -out src/main/resources/certs/test_key.pem.pub
```

### Lancement en développement

#### Depuis IntelliJ IDEA
1. Ouvrir le projet dans IntelliJ IDEA.
2. Ouvrir le fichier ChatopApplication, puis cliquer sur Run.
3. Dans Run / Debug Configurations, ajouter les variables d'environnement (`DB_PASSWORD`, `CLOUDINARY_URL`) dans Environment variables.
Accessible sur `http://localhost:8080/api`.

#### En ligne de commande
```bash
export DB_PASSWORD="votre_mot_de_passe"
export CLOUDINARY_URL="cloudinary://..."
./mvnw spring-boot:run
```

- API : http://localhost:8080/api
- Swagger UI : http://localhost:8080/api/swagger-ui/index.html

## Endpoints
- `/api/auth` : Connection, inscription et accès aux données de l'utilisateur connecté.
- `/api/rentals` : Création, Modification et lecture données de locations.
- `/api/messages` : Envoi de message en lien avec une location.
- `/api/user` : Lecture de données utilisateur en fonction de l'id.

## Structure du projet
Aperçu rapide de l'organisation du code :
- `controller/` : enpoints de l'api
- `dto/` : `record` pour la lecture ou l'envoi de données JSON
- `model/` : classes liés directement aux tables de bases de données via **Spring Data JPA**
- `security/` : configuration et accès aux informations liés à **Spring Security** et aux **JWT**
- `service/` : logiques métier triés par type de données traités

## Limites actuelles
- Absence de tests automatisés
- Gestion des erreurs HTTP encore incomplète sur certains cas limites.