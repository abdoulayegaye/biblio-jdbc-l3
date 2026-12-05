-- =====================================================================
-- BiblioJDBCL3 - Schéma PostgreSQL
-- =====================================================================

DROP TABLE IF EXISTS loan;
DROP TABLE IF EXISTS book;
DROP TABLE IF EXISTS student;
DROP TABLE IF EXISTS author;
DROP TABLE IF EXISTS category;

CREATE TABLE category (
    id    SERIAL PRIMARY KEY,
    label VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE author (
    id          SERIAL PRIMARY KEY,
    last_name   VARCHAR(100) NOT NULL,
    first_name  VARCHAR(100),
    nationality VARCHAR(60)
);

CREATE TABLE book (
    id               SERIAL PRIMARY KEY,
    isbn             VARCHAR(17)  NOT NULL UNIQUE,
    title            VARCHAR(255) NOT NULL,
    publication_year INT,
    publisher        VARCHAR(150),
    page_count       INT CHECK (page_count > 0),
    total_copies     INT NOT NULL CHECK (total_copies >= 0),
    available_copies INT NOT NULL,
    category_id      INT NOT NULL REFERENCES category(id),
    author_id        INT NOT NULL REFERENCES author(id),
    CHECK (available_copies BETWEEN 0 AND total_copies)
);
