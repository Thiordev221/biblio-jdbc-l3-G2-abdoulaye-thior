-- =====================================================
-- 1. NETTOYAGE DES DONNEES
-- =====================================================

TRUNCATE TABLE loan, book, student, author, category
RESTART IDENTITY CASCADE;


-- =====================================================
-- 2. CATEGORIES
-- =====================================================

INSERT INTO category (id, label) VALUES
                                     (1, 'Informatique'),
                                     (2, 'Roman'),
                                     (3, 'Histoire et société'),
                                     (4, 'Littérature anglophone'),
                                     (5, 'Poésie');


-- =====================================================
-- 3. AUTEURS
-- =====================================================

INSERT INTO author (id, last_name, first_name, nationality) VALUES
                                                                (1, 'Martin', 'Robert', 'Américaine'),
                                                                (2, 'Fowler', 'Martin', 'Britannique'),
                                                                (3, 'Bloch', 'Joshua', 'Américaine'),
                                                                (4, 'Kane', 'Cheikh Hamidou', 'Sénégalaise'),
                                                                (5, 'Achebe', 'Chinua', 'Nigériane'),
                                                                (6, 'Diop', 'Cheikh Anta', 'Sénégalaise'),
                                                                (7, 'Shakespeare', 'William', 'Britannique'),
                                                                (8, 'Senghor', 'Léopold Sédar', 'Sénégalaise');


-- =====================================================
-- 4. LIVRES
-- =====================================================

INSERT INTO book (
    id, isbn, title, publication_year, publisher,
    page_count, total_copies, available_copies,
    category_id, author_id
) VALUES

      (1, '9780132350884', 'Clean Code', 2008, 'Prentice Hall',
       464, 10, 8, 1, 1),

      (2, '9780134494166', 'Clean Architecture', 2017, 'Prentice Hall',
       432, 8, 7, 1, 2),

      (3, '9780134685991', 'Effective Java', 2018, 'Addison-Wesley',
       416, 7, 6, 1, 3),

      (4, '9782723606689', 'L''Aventure ambiguë', 1961, 'Julliard',
       191, 8, 7, 2, 4),

      (5, '9780435905255', 'Things Fall Apart', 1958, 'Heinemann',
       209, 8, 7, 2, 5),

      (6, '9782723600008', 'Une si longue lettre', 1979, 'Le Serpent à Plumes',
       165, 7, 6, 2, 4),

      (7, '9782708705001', 'Nations nègres et culture', 1954, 'Présence Africaine',
       512, 7, 6, 3, 6),

      (8, '9780743273565', 'Hamlet', 1603, 'Simon & Schuster',
       342, 6, 5, 4, 7),

      (9, '9782708700006', 'Chants d''ombre', 1945, 'Seuil',
       120, 6, 5, 5, 8);


-- =====================================================
-- 5. ETUDIANTS
-- =====================================================

INSERT INTO student (
    id, student_number, last_name, first_name,
    email, program, level
) VALUES

      (1, 'ETU001', 'Ndiaye', 'Awa',
       'awa.ndiaye@example.com', 'Informatique', 'L3'),

      (2, 'ETU002', 'Ba', 'Aïssatou',
       'aissatou.ba@example.com', 'Informatique', 'L3'),

      (3, 'ETU003', 'Diallo', 'Mamadou',
       'mamadou.diallo@example.com', 'Informatique', 'L2'),

      (4, 'ETU004', 'Fall', 'Fatou',
       'fatou.fall@example.com', 'Informatique', 'L3'),

      (5, 'ETU005', 'Sarr', 'Ibrahima',
       'ibrahima.sarr@example.com', 'Informatique', 'L2'),

      (6, 'ETU006', 'Diop', 'Moussa',
       'moussa.diop@example.com', 'Informatique', 'L1'),

      (7, 'ETU007', 'Sy', 'Mariama',
       'mariama.sy@example.com', 'Informatique', 'L2'),

      (8, 'ETU008', 'Faye', 'Ousmane',
       'ousmane.faye@example.com', 'Informatique', 'L3'),

      (9, 'ETU009', 'Gueye', 'Aminata',
       'aminata.gueye@example.com', 'Informatique', 'L1'),

      (10, 'ETU010', 'Sow', 'Abdou',
       'abdou.sow@example.com', 'Informatique', 'L2'),

      (11, 'ETU011', 'Kane', 'Adama',
       'adama.kane@example.com', 'Informatique', 'L3'),

      (12, 'ETU012', 'Cissé', 'Mariam',
       'mariam.cisse@example.com', 'Informatique', 'L2'),

      (13, 'ETU013', 'Thiam', 'Cheikh',
       'cheikh.thiam@example.com', 'Informatique', 'L1'),

      (14, 'ETU014', 'Sène', 'Aïcha',
       'aicha.sene@example.com', 'Informatique', 'L3');


-- =====================================================
-- 6. EMPRUNTS
-- =====================================================

INSERT INTO loan (
    id, student_id, book_id,
    loan_date, due_date, return_date, penalty
) VALUES

-- Clean Code : 3 emprunts
(1, 1, 1, CURRENT_DATE - 20, CURRENT_DATE - 6, NULL, 0),
(2, 1, 1, CURRENT_DATE - 40, CURRENT_DATE - 26, CURRENT_DATE - 25, 100),
(3, 2, 1, CURRENT_DATE - 35, CURRENT_DATE - 21, CURRENT_DATE - 20, 100),

-- Clean Architecture : 2 emprunts
(4, 2, 2, CURRENT_DATE - 10, CURRENT_DATE + 4, NULL, 0),
(5, 3, 2, CURRENT_DATE - 30, CURRENT_DATE - 16, CURRENT_DATE - 15, 100),

-- Effective Java : 2 emprunts
(6, 3, 3, CURRENT_DATE - 8, CURRENT_DATE + 6, NULL, 0),
(7, 4, 3, CURRENT_DATE - 25, CURRENT_DATE - 11, CURRENT_DATE - 10, 100),

-- L'Aventure ambiguë : 2 emprunts
(8, 4, 4, CURRENT_DATE - 5, CURRENT_DATE + 9, NULL, 0),
(9, 5, 4, CURRENT_DATE - 22, CURRENT_DATE - 8, CURRENT_DATE - 7, 100),

-- Things Fall Apart : 2 emprunts
(10, 5, 5, CURRENT_DATE - 4, CURRENT_DATE + 10, NULL, 0),
(11, 6, 5, CURRENT_DATE - 18, CURRENT_DATE - 4, CURRENT_DATE - 3, 100),

-- Une si longue lettre : 3 emprunts
(12, 6, 6, CURRENT_DATE - 3, CURRENT_DATE + 11, NULL, 0),
(13, 7, 6, CURRENT_DATE - 15, CURRENT_DATE - 1, CURRENT_DATE, 0),
(14, 8, 6, CURRENT_DATE - 12, CURRENT_DATE + 2, NULL, 0),

-- Nations nègres et culture : 2 emprunts
(15, 7, 7, CURRENT_DATE - 2, CURRENT_DATE + 12, NULL, 0),
(16, 8, 7, CURRENT_DATE - 10, CURRENT_DATE + 4, NULL, 0),

-- Hamlet : 2 emprunts
(17, 9, 8, CURRENT_DATE - 1, CURRENT_DATE + 13, NULL, 0),
(18, 10, 8, CURRENT_DATE - 8, CURRENT_DATE + 6, NULL, 0),

-- Chants d'ombre : 2 emprunts
(19, 11, 9, CURRENT_DATE - 1, CURRENT_DATE + 13, NULL, 0),
(20, 12, 9, CURRENT_DATE - 6, CURRENT_DATE + 8, NULL, 0);


-- =====================================================
-- 7. SYNCHRONISATION DES SEQUENCES
-- =====================================================

SELECT setval(pg_get_serial_sequence('category', 'id'),
              (SELECT MAX(id) FROM category));

SELECT setval(pg_get_serial_sequence('author', 'id'),
              (SELECT MAX(id) FROM author));

SELECT setval(pg_get_serial_sequence('book', 'id'),
              (SELECT MAX(id) FROM book));

SELECT setval(pg_get_serial_sequence('student', 'id'),
              (SELECT MAX(id) FROM student));

SELECT setval(pg_get_serial_sequence('loan', 'id'),
              (SELECT MAX(id) FROM loan));
