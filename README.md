# BiblioJDBCL3

Application console Java de gestion d'une bibliothèque universitaire : catégories, auteurs, livres, étudiants et emprunts.
Toute la persistance passe par **JDBC pur** (pas de JPA, pas d'Hibernate), avec **PostgreSQL** ou **MySQL**.

Projet de Licence 3 – Abdoulaye GAYE, Software Engineer, DevOps.

## Prérequis

- Java 17 ou supérieur
- Maven 3.8+
- Docker (recommandé) ou un PostgreSQL 16+ / MySQL 8.4+ installé localement

## Mise en place

### 1. Cloner le projet

```bash
git clone https://github.com/abdoulayegaye/biblio-jdbc-l3.git
cd biblio-jdbc-l3
```

### 2. Configurer la connexion

```bash
cp src/main/resources/db.properties.example src/main/resources/db.properties
```

`db.properties` n'est pas versionné (voir `.gitignore`). Pour passer à MySQL, il suffit de changer `db.url` :
le code Java ne change pas, les deux drivers sont déjà dans le `pom.xml`.

### 3. Démarrer la base de données

Avec Docker, le schéma et les données d'exemple sont chargés **automatiquement** au premier démarrage :

```bash
docker compose up -d postgres     # PostgreSQL sur localhost:5432
# ou
docker compose up -d mysql        # MySQL sur localhost:3306
```

Vérifier que le conteneur est prêt :

```bash
docker logs biblio-postgres       # attendre "ready to accept connections"
```

Vérifier les tables et les données :

```bash
# lister les tables
docker exec -it biblio-postgres psql -U biblio -d biblio_l3 -c "\dt"

# compter les lignes par table
docker exec -it biblio-postgres psql -U biblio -d biblio_l3 \
  -c "SELECT 'category' AS table, COUNT(*) FROM category
      UNION ALL SELECT 'author',  COUNT(*) FROM author
      UNION ALL SELECT 'book',    COUNT(*) FROM book
      UNION ALL SELECT 'student', COUNT(*) FROM student
      UNION ALL SELECT 'loan',    COUNT(*) FROM loan;"
```

Pour repartir d'une base vide (réexécute les scripts SQL) : `docker compose down -v`.

**Sans Docker**, créez une base `biblio_l3` et un utilisateur `biblio` / `biblio`, puis exécutez :

```bash
# PostgreSQL
psql -U biblio -d biblio_l3 -f sql/schema-postgres.sql -f sql/data.sql

# MySQL
mysql -u biblio -pbiblio biblio_l3 < sql/schema-mysql.sql
mysql -u biblio -pbiblio biblio_l3 < sql/data.sql
```

### 4. Compiler et lancer

```bash
mvn compile                              # compiler uniquement
mvn exec:java                            # lancer depuis Maven
mvn clean package                        # compiler + tests + jar exécutable
java -jar target/biblio-jdbc-l3.jar      # lancer le jar
```

Les tests de `LoanTest` n'ont pas besoin de base. Les tests de `LoanServiceIntegrationTest` utilisent la base
de `db.properties` : ils sont **ignorés** (pas en échec) si la base n'est pas joignable.

## Structure du projet

```text
biblio-jdbc-l3/
├── pom.xml
├── docker-compose.yml
├── sql/
│   ├── schema-postgres.sql      création des 5 tables
│   ├── schema-mysql.sql
│   └── data.sql                 5 catégories, 10 auteurs, 30 livres, 15 étudiants, 20 emprunts
└── src/
    ├── main/java/sn/isi/biblio/
    │   ├── Main.java            point d'entrée : assemble DAO → services → console
    │   ├── config/              DatabaseConnection (lit db.properties)
    │   ├── model/               Category, Author, Book, Student, Loan  (@Getter/@Setter Lombok)
    │   ├── dao/                 interfaces (GenericDao, BookDao, LoanDao…)
    │   ├── dao/impl/            implémentations JDBC (PreparedStatement, try-with-resources)
    │   ├── service/             règles métier et transactions
    │   ├── ui/                  menus console
    │   └── exception/           DaoException, BusinessRuleException
    ├── main/resources/          db.properties(.example)
    └── test/java/sn/isi/biblio/ LoanTest, LoanServiceIntegrationTest
```

Chaque couche n'appelle que celle du dessous : **ui → service → dao → base**. Aucune requête SQL hors de `dao/impl`.

## Connexion à la base

| Paramètre | Valeur |
|-----------|--------|
| Hôte | `localhost` |
| Port | `5432` (PostgreSQL) · `3306` (MySQL) |
| Base | `biblio_l3` |
| Utilisateur | `biblio` |
| Mot de passe | `biblio` |

## Règles métier

| Règle | Où |
|-------|----|
| Durée d'emprunt : 14 jours | `Loan.LOAN_DURATION_DAYS` |
| Au plus 3 emprunts en cours par étudiant | `LoanService.MAX_ACTIVE_LOANS` |
| Aucun emprunt si l'étudiant a un retard en cours | `LoanService.checkBusinessRules` |
| Emprunt refusé s'il ne reste aucun exemplaire | `BookDao.decrementAvailableCopies` |
| Pénalité : 100 FCFA par jour de retard, calculée au retour | `Loan.computePenalty` |
| Suppression refusée : catégorie/auteur avec livres, livre emprunté, étudiant avec historique | services |

L'emprunt et le retour touchent deux tables (`loan` et `book`) : ils s'exécutent dans **une seule transaction**
(`setAutoCommit(false)`, `commit()`, `rollback()`), avec la même `Connection` passée aux deux DAO.
Voir `LoanService.borrowBook`.

## Données d'exemple

Les ISBN, éditeurs, nombres de pages, étudiants et emprunts sont fictifs. Les emprunts sont datés de
septembre à novembre 2026 : trois sont déjà en retard au 1er décembre 2026, les autres arrivent à échéance
entre le 9 et le 14 décembre 2026.

## Pour aller plus loin

- Pool de connexions avec HikariCP
- Export CSV des emprunts en retard
- Tests d'intégration avec Testcontainers
