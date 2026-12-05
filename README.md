# BiblioJDBCL3 – Configuration et connexion à la base

Point de départ du projet de gestion d'une bibliothèque universitaire en **JDBC pur**
(pas de JPA, pas d'Hibernate), avec **PostgreSQL** ou **MySQL**.

Cette branche ne contient que la configuration de la base, la connexion JDBC et Docker Compose.

Projet de Licence 3 – Abdoulaye GAYE, Software Engineer, DevOps.

## Prérequis

- Java 17 ou supérieur
- Maven 3.8+
- Docker (recommandé) ou un PostgreSQL 15+ / MySQL 8+ installé localement

## 1. Démarrer la base de données

Avec Docker, le schéma et les données d'exemple sont chargés automatiquement au premier démarrage :

```bash
docker compose up -d postgres     # PostgreSQL sur localhost:5432
# ou
docker compose up -d mysql        # MySQL sur localhost:3306
```

Pour repartir d'une base vide : `docker compose down -v`.

Sans Docker, créez une base `biblio_l3` et un utilisateur `biblio` / `biblio`, puis exécutez :

```bash
# PostgreSQL
psql -U biblio -d biblio_l3 -f sql/schema-postgres.sql -f sql/data.sql

# MySQL
mysql -u biblio -p biblio_l3 < sql/schema-mysql.sql
mysql -u biblio -p biblio_l3 < sql/data.sql
```

## 2. Configurer la connexion

Copiez le modèle puis adaptez si besoin :

```bash
cp src/main/resources/db.properties.example src/main/resources/db.properties
```

`db.properties` n'est pas versionné (voir `.gitignore`). Pour passer à MySQL, il suffit de changer `db.url` :
le code Java ne change pas, les deux drivers sont déjà dans le `pom.xml`.

## 3. Tester la connexion

```bash
mvn compile exec:java
```

Si tout va bien, le programme affiche la base utilisée et la liste des tables :

```text
Connecté à PostgreSQL 16.x
URL : jdbc:postgresql://localhost:5432/biblio_l3
Tables :
  - author
  - book
  - category
  - loan
  - student
```

Sinon, il affiche la cause de l'erreur (base arrêtée, mauvais mot de passe, mauvaise URL...).

## Structure

```text
biblio-jdbc-l3/
├── pom.xml                      drivers PostgreSQL et MySQL
├── docker-compose.yml           services postgres et mysql
├── sql/
│   ├── schema-postgres.sql
│   ├── schema-mysql.sql
│   └── data.sql                 5 catégories, 10 auteurs, 30 livres, 15 étudiants, 20 emprunts
└── src/main/
    ├── java/sn/isi/biblio/
    │   ├── Main.java            teste la connexion et liste les tables
    │   └── config/              DatabaseConnection (lit db.properties)
    └── resources/               db.properties(.example)
```

`DatabaseConnection.getConnection()` ouvre une **nouvelle** connexion à chaque appel : l'appelant la ferme
avec un try-with-resources.
