-- ════════════════════════════════════════════════════════════════════════════
-- QuizAI — Seed Data (init.sql)
-- Run automatically by Docker on first container start.
-- ════════════════════════════════════════════════════════════════════════════

USE quizai_db;

-- ── Subjects ─────────────────────────────────────────────────────────────
INSERT IGNORE INTO subjects (id, name, description, is_active) VALUES
(1, 'Physics',     'Mechanics, Thermodynamics, Optics, Modern Physics', TRUE),
(2, 'Chemistry',   'Physical, Organic and Inorganic Chemistry',         TRUE),
(3, 'Biology',     'Botany, Zoology, Human Physiology, Genetics',       TRUE),
(4, 'Mathematics', 'Algebra, Calculus, Trigonometry, Coordinate Geometry', TRUE);

-- ── Physics Chapters ──────────────────────────────────────────────────────
INSERT IGNORE INTO chapters (id, subject_id, name, order_index, is_active) VALUES
(1,  1, 'Physical World and Measurement',  1, TRUE),
(2,  1, 'Kinematics',                      2, TRUE),
(3,  1, 'Laws of Motion',                  3, TRUE),
(4,  1, 'Work, Energy and Power',          4, TRUE),
(5,  1, 'System of Particles & Rotational Motion', 5, TRUE),
(6,  1, 'Gravitation',                     6, TRUE),
(7,  1, 'Properties of Bulk Matter',       7, TRUE),
(8,  1, 'Thermodynamics',                  8, TRUE),
(9,  1, 'Kinetic Theory of Gases',         9, TRUE),
(10, 1, 'Oscillations and Waves',          10, TRUE),
(11, 1, 'Electrostatics',                  11, TRUE),
(12, 1, 'Current Electricity',             12, TRUE),
(13, 1, 'Magnetic Effects of Current',     13, TRUE),
(14, 1, 'Electromagnetic Induction',       14, TRUE),
(15, 1, 'Optics',                          15, TRUE),
(16, 1, 'Modern Physics',                  16, TRUE);

-- ── Chemistry Chapters ────────────────────────────────────────────────────
INSERT IGNORE INTO chapters (id, subject_id, name, order_index, is_active) VALUES
(17, 2, 'Some Basic Concepts of Chemistry', 1, TRUE),
(18, 2, 'Structure of Atom',               2, TRUE),
(19, 2, 'Classification of Elements',      3, TRUE),
(20, 2, 'Chemical Bonding',                4, TRUE),
(21, 2, 'States of Matter',               5, TRUE),
(22, 2, 'Thermodynamics',                  6, TRUE),
(23, 2, 'Equilibrium',                     7, TRUE),
(24, 2, 'Redox Reactions',                8, TRUE),
(25, 2, 'Hydrogen',                        9, TRUE),
(26, 2, 'The s-Block Elements',           10, TRUE),
(27, 2, 'Organic Chemistry — Basics',     11, TRUE),
(28, 2, 'Hydrocarbons',                   12, TRUE),
(29, 2, 'Electrochemistry',               13, TRUE),
(30, 2, 'Biomolecules',                   14, TRUE);

-- ── Biology Chapters ──────────────────────────────────────────────────────
INSERT IGNORE INTO chapters (id, subject_id, name, order_index, is_active) VALUES
(31, 3, 'The Living World',               1, TRUE),
(32, 3, 'Biological Classification',      2, TRUE),
(33, 3, 'Plant Kingdom',                  3, TRUE),
(34, 3, 'Animal Kingdom',                 4, TRUE),
(35, 3, 'Morphology of Flowering Plants', 5, TRUE),
(36, 3, 'Cell: The Unit of Life',         6, TRUE),
(37, 3, 'Biomolecules',                   7, TRUE),
(38, 3, 'Cell Cycle and Cell Division',   8, TRUE),
(39, 3, 'Photosynthesis',                 9, TRUE),
(40, 3, 'Respiration in Plants',         10, TRUE),
(41, 3, 'Human Physiology',              11, TRUE),
(42, 3, 'Reproduction',                  12, TRUE),
(43, 3, 'Genetics and Evolution',        13, TRUE),
(44, 3, 'Human Health and Disease',      14, TRUE),
(45, 3, 'Ecology',                       15, TRUE);

-- ── Mathematics Chapters ──────────────────────────────────────────────────
INSERT IGNORE INTO chapters (id, subject_id, name, order_index, is_active) VALUES
(46, 4, 'Sets, Relations and Functions',  1, TRUE),
(47, 4, 'Complex Numbers',               2, TRUE),
(48, 4, 'Sequences and Series',          3, TRUE),
(49, 4, 'Permutations and Combinations', 4, TRUE),
(50, 4, 'Binomial Theorem',              5, TRUE),
(51, 4, 'Straight Lines',               6, TRUE),
(52, 4, 'Conic Sections',               7, TRUE),
(53, 4, 'Limits, Continuity & Differentiability', 8, TRUE),
(54, 4, 'Applications of Derivatives',  9, TRUE),
(55, 4, 'Integrals',                   10, TRUE),
(56, 4, 'Differential Equations',      11, TRUE),
(57, 4, 'Vectors',                     12, TRUE),
(58, 4, 'Three Dimensional Geometry',  13, TRUE),
(59, 4, 'Probability',                 14, TRUE),
(60, 4, 'Statistics',                  15, TRUE);

-- ── Default Admin User (password: Admin@1234) ─────────────────────────────
-- BCrypt hash of "Admin@1234" with strength 12
INSERT IGNORE INTO users (id, name, email, password, role, is_verified, is_banned)
VALUES (1, 'QuizAI Admin', 'admin@quizai.in',
        '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TiGniubMDCImFGEJcRK5RHwK6CzS',
        'ADMIN', TRUE, FALSE);

-- ── Sample Physics Question ───────────────────────────────────────────────
INSERT IGNORE INTO questions
  (id, chapter_id, content, question_type, difficulty, explanation, is_ai_generated, is_verified, topic_tag, created_by)
VALUES
(1, 3, 'A body of mass 5 kg is acted upon by a net force of 20 N. What is its acceleration?',
 'MCQ', 'EASY', 'From Newton''s second law, F = ma. Therefore, a = F/m = 20/5 = 4 m/s².',
 FALSE, TRUE, 'Laws of Motion', 1),

(2, 3, 'Which of the following is NOT a contact force?',
 'MCQ', 'MEDIUM', 'Gravitational force acts at a distance without physical contact, making it a non-contact force.',
 FALSE, TRUE, 'Laws of Motion', 1),

(3, 8, 'In a thermodynamic process, if ΔU = 0, the process is:',
 'MCQ', 'MEDIUM', 'If internal energy change ΔU = 0, then by the first law Q = W. This is characteristic of an isothermal process for an ideal gas.',
 FALSE, TRUE, 'Thermodynamics', 1);

-- ── Options for Question 1 ────────────────────────────────────────────────
INSERT IGNORE INTO question_options (question_id, option_text, is_correct, option_label) VALUES
(1, '2 m/s²',  FALSE, 'A'),
(1, '4 m/s²',  TRUE,  'B'),
(1, '6 m/s²',  FALSE, 'C'),
(1, '10 m/s²', FALSE, 'D');

-- ── Options for Question 2 ────────────────────────────────────────────────
INSERT IGNORE INTO question_options (question_id, option_text, is_correct, option_label) VALUES
(2, 'Friction',            FALSE, 'A'),
(2, 'Normal Force',        FALSE, 'B'),
(2, 'Gravitational Force', TRUE,  'C'),
(2, 'Tension',             FALSE, 'D');

-- ── Options for Question 3 ────────────────────────────────────────────────
INSERT IGNORE INTO question_options (question_id, option_text, is_correct, option_label) VALUES
(3, 'Adiabatic',   FALSE, 'A'),
(3, 'Isobaric',    FALSE, 'B'),
(3, 'Isothermal',  TRUE,  'C'),
(3, 'Isochoric',   FALSE, 'D');

-- ── Sample Mock Quiz ──────────────────────────────────────────────────────
INSERT IGNORE INTO quizzes
  (id, title, description, quiz_type, subject_id, duration_minutes,
   total_questions, total_marks, negative_marking, marks_per_question, is_published, created_by)
VALUES
(1, 'Physics Chapter 3 — Laws of Motion',
 'Test your understanding of Newton''s Laws of Motion',
 'CHAPTER', 1, 30, 3, 12, 1.0, 4, TRUE, 1);

-- ── Link questions to quiz ────────────────────────────────────────────────
INSERT IGNORE INTO quiz_questions (quiz_id, question_id, marks, order_index) VALUES
(1, 1, 4, 1),
(1, 2, 4, 2),
(1, 3, 4, 3);

SELECT 'QuizAI seed data loaded successfully.' AS status;
