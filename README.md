# BiblioJDBCL3 – Catégories, auteurs et livres

Gestion d'une bibliothèque universitaire en **JDBC pur** (pas de JPA, pas d'Hibernate),
avec **PostgreSQL** ou **MySQL**.

Cette branche couvre la configuration de la base et la gestion des **catégories**, des **auteurs**
et des **livres**. Les étudiants, les emprunts et les statistiques viendront dans une séance suivante.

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

## 3. Compiler et lancer

```bash
mvn clean package                     # compile et produit target/biblio-jdbc-l3.jar
mvn exec:java                         # lance l'application depuis Maven
java -jar target/biblio-jdbc-l3.jar   # ou lance le jar exécutable
```

## Fonctionnalités

| Menu | Actions |
| --- | --- |
| Catégories | lister (avec nombre de livres), ajouter, renommer, supprimer |
| Auteurs | lister, rechercher par nom, livres d'un auteur, ajouter, modifier, supprimer |
| Livres | lister (10 par page), rechercher, livres d'une catégorie, détail, ajouter, modifier, supprimer |

## Règles métier

| Règle | Où |
| --- | --- |
| Libellé de catégorie unique | `CategoryService.create` / `rename` |
| ISBN unique | `BookService.create` / `update` |
| Nombre de pages positif, nombre d'exemplaires non négatif | `BookService.checkNumbers` |
| Suppression refusée : catégorie ou auteur ayant encore des livres | `CategoryService.delete`, `AuthorService.delete` |

## Structure

```text
biblio-jdbc-l3/
├── pom.xml
├── docker-compose.yml
├── sql/
│   ├── schema-postgres.sql
│   ├── schema-mysql.sql
│   └── data.sql                 5 catégories, 10 auteurs, 30 livres
└── src/main/
    ├── java/sn/isi/biblio/
    │   ├── Main.java            assemble DAO -> services -> console
    │   ├── config/              DatabaseConnection (lit db.properties)
    │   ├── model/               Category, Author, Book
    │   ├── dao/                 interfaces (GenericDao, CategoryDao, AuthorDao, BookDao)
    │   ├── dao/impl/            implémentations JDBC (PreparedStatement, try-with-resources)
    │   ├── service/             règles métier
    │   ├── ui/                  menus console
    │   └── exception/           DaoException, BusinessRuleException
    └── resources/               db.properties(.example)
```

Chaque couche n'appelle que celle du dessous : **ui → service → dao → base**. Aucune requête SQL hors de `dao/impl`.
