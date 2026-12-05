-- =====================================================================
-- BiblioJDBCL3 - Jeu de données d'exemple (PostgreSQL et MySQL)
-- 5 catégories, 10 auteurs, 30 livres.
-- ISBN, éditeurs et nombres de pages sont fictifs.
-- À exécuter juste après le schéma, sur une base vide (les id commencent à 1).
-- =====================================================================

INSERT INTO category (label) VALUES
 ('Roman'),                    -- 1
 ('Poésie'),                   -- 2
 ('Informatique'),             -- 3
 ('Histoire et société'),      -- 4
 ('Littérature anglophone');   -- 5

INSERT INTO author (last_name, first_name, nationality) VALUES
 ('Kane',     'Cheikh Hamidou',  'Sénégalaise'),   -- 1
 ('Bâ',       'Mariama',         'Sénégalaise'),   -- 2
 ('Sembène',  'Ousmane',         'Sénégalaise'),   -- 3
 ('Senghor',  'Léopold Sédar',   'Sénégalaise'),   -- 4
 ('Sow Fall', 'Aminata',         'Sénégalaise'),   -- 5
 ('Diop',     'Boubacar Boris',  'Sénégalaise'),   -- 6
 ('Achebe',   'Chinua',          'Nigériane'),     -- 7
 ('Martin',   'Robert C.',       'Américaine'),    -- 8
 ('Bloch',    'Joshua',          'Américaine'),    -- 9
 ('Diop',     'Cheikh Anta',     'Sénégalaise');   -- 10

INSERT INTO book (isbn, title, publication_year, publisher, page_count, total_copies, available_copies, category_id, author_id) VALUES
 ('978-2-1000-0001-0', 'L''Aventure ambiguë',               1961, 'Julliard',              191, 4, 4, 1, 1),
 ('978-2-1000-0002-0', 'Les Gardiens du temple',             1995, 'Stock',                 336, 2, 2, 1, 1),
 ('978-2-1000-0003-0', 'Une si longue lettre',               1979, 'NEA',                   131, 5, 5, 1, 2),
 ('978-2-1000-0004-0', 'Un chant écarlate',                  1981, 'NEA',                   250, 2, 2, 1, 2),
 ('978-2-1000-0005-0', 'Les Bouts de bois de Dieu',          1960, 'Le Livre contemporain', 380, 3, 3, 1, 3),
 ('978-2-1000-0006-0', 'Xala',                               1973, 'Présence Africaine',    170, 2, 2, 1, 3),
 ('978-2-1000-0007-0', 'Le Mandat',                          1966, 'Présence Africaine',    190, 2, 2, 1, 3),
 ('978-2-1000-0008-0', 'Ô pays, mon beau peuple !',          1957, 'Amiot-Dumont',          250, 1, 1, 1, 3),
 ('978-2-1000-0009-0', 'Chants d''ombre',                    1945, 'Seuil',                  80, 2, 2, 2, 4),
 ('978-2-1000-0010-0', 'Hosties noires',                     1948, 'Seuil',                  90, 2, 2, 2, 4),
 ('978-2-1000-0011-0', 'Éthiopiques',                        1956, 'Seuil',                 100, 2, 2, 2, 4),
 ('978-2-1000-0012-0', 'Nocturnes',                          1961, 'Seuil',                  80, 1, 1, 2, 4),
 ('978-2-1000-0013-0', 'La Grève des bàttu',                 1979, 'NEA',                   140, 3, 3, 1, 5),
 ('978-2-1000-0014-0', 'Le Revenant',                        1976, 'NEA',                   130, 2, 2, 1, 5),
 ('978-2-1000-0015-0', 'L''Appel des arènes',                1982, 'NEA',                   150, 2, 2, 1, 5),
 ('978-2-1000-0016-0', 'Murambi, le livre des ossements',    2000, 'Stock',                 230, 2, 2, 1, 6),
 ('978-2-1000-0017-0', 'Le Cavalier et son ombre',           1997, 'Stock',                 300, 1, 1, 1, 6),
 ('978-2-1000-0018-0', 'Things Fall Apart',                  1958, 'Heinemann',             210, 3, 3, 5, 7),
 ('978-2-1000-0019-0', 'No Longer at Ease',                  1960, 'Heinemann',             170, 2, 2, 5, 7),
 ('978-2-1000-0020-0', 'Arrow of God',                       1964, 'Heinemann',             230, 2, 2, 5, 7),
 ('978-2-1000-0021-0', 'Anthills of the Savannah',           1987, 'Heinemann',             230, 1, 1, 5, 7),
 ('978-2-1000-0022-0', 'Clean Code',                         2008, 'Prentice Hall',         464, 4, 4, 3, 8),
 ('978-2-1000-0023-0', 'The Clean Coder',                    2011, 'Prentice Hall',         256, 2, 2, 3, 8),
 ('978-2-1000-0024-0', 'Clean Architecture',                 2017, 'Prentice Hall',         432, 3, 3, 3, 8),
 ('978-2-1000-0025-0', 'Clean Agile',                        2019, 'Pearson',               240, 1, 1, 3, 8),
 ('978-2-1000-0026-0', 'Effective Java',                     2018, 'Addison-Wesley',        412, 4, 4, 3, 9),
 ('978-2-1000-0027-0', 'Java Puzzlers',                      2005, 'Addison-Wesley',        312, 1, 1, 3, 9),
 ('978-2-1000-0028-0', 'Nations nègres et culture',          1954, 'Présence Africaine',    570, 2, 2, 4, 10),
 ('978-2-1000-0029-0', 'L''Afrique noire précoloniale',      1960, 'Présence Africaine',    280, 2, 2, 4, 10),
 ('978-2-1000-0030-0', 'Civilisation ou barbarie',           1981, 'Présence Africaine',    530, 2, 2, 4, 10);
