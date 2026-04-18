-- =============================================================
-- Laboratory Equipment Tracking System
-- H2 Portable SQL — runs without SQL Server
-- Open with: java -cp h2-2.2.224.jar org.h2.tools.Shell
--   or paste into the H2 Console (http://localhost:8082)
--   URL: jdbc:h2:./labtrackdb;MODE=MSSQLServer
-- =============================================================

-- Drop tables in reverse FK order (safe re-run)
DROP TABLE IF EXISTS Loans;
DROP TABLE IF EXISTS Equipment;
DROP TABLE IF EXISTS Users;
DROP TABLE IF EXISTS Locations;

-- -----------------------------------------------
-- TABLE 1: Locations
-- -----------------------------------------------
CREATE TABLE Locations (
    location_id INT          IDENTITY(1,1) PRIMARY KEY,
    lab_name    VARCHAR(100) NOT NULL
);

-- -----------------------------------------------
-- TABLE 2: Equipment
-- -----------------------------------------------
CREATE TABLE Equipment (
    equipment_id INT          IDENTITY(1,1) PRIMARY KEY,
    name         VARCHAR(100) NOT NULL,
    category     VARCHAR(50)  NOT NULL,
    status       VARCHAR(20)  NOT NULL DEFAULT 'Available'
                              CHECK (status IN ('Available','On Loan','Under Maintenance')),
    location_id  INT          NOT NULL,
    CONSTRAINT FK_Equipment_Location
        FOREIGN KEY (location_id) REFERENCES Locations(location_id)
);

-- -----------------------------------------------
-- TABLE 3: Users
-- -----------------------------------------------
CREATE TABLE Users (
    user_id INT          IDENTITY(1,1) PRIMARY KEY,
    name    VARCHAR(100) NOT NULL,
    role    VARCHAR(50)  NOT NULL
                         CHECK (role IN ('Student','Researcher','Faculty','Staff'))
);

-- -----------------------------------------------
-- TABLE 4: Loans
-- -----------------------------------------------
CREATE TABLE Loans (
    loan_id      INT  IDENTITY(1,1) PRIMARY KEY,
    equipment_id INT  NOT NULL,
    user_id      INT  NOT NULL,
    borrow_date  DATE NOT NULL DEFAULT CURRENT_DATE,
    return_date  DATE NULL,
    CONSTRAINT FK_Loans_Equipment FOREIGN KEY (equipment_id) REFERENCES Equipment(equipment_id),
    CONSTRAINT FK_Loans_User      FOREIGN KEY (user_id)      REFERENCES Users(user_id),
    CONSTRAINT CK_Loans_Dates     CHECK (return_date IS NULL OR return_date >= borrow_date)
);

-- -----------------------------------------------
-- Sample Data
-- -----------------------------------------------
INSERT INTO Locations (lab_name) VALUES
    ('Biology Lab A'),
    ('Chemistry Lab B'),
    ('Physics Lab C'),
    ('Computer Science Lab'),
    ('General Science Storage');

INSERT INTO Users (name, role) VALUES
    ('Alice Santos',   'Student'),
    ('Bob Reyes',      'Student'),
    ('Dr. Clara Moon', 'Faculty'),
    ('Dan Ortiz',      'Researcher'),
    ('Eva Lim',        'Staff'),
    ('Frank Torres',   'Student');

INSERT INTO Equipment (name, category, status, location_id) VALUES
    ('Optical Microscope',    'Microscopy',  'Available',         1),
    ('Digital Centrifuge',    'Separation',  'On Loan',           1),
    ('pH Meter',              'Measurement', 'Available',         2),
    ('Spectrophotometer',     'Measurement', 'Under Maintenance', 2),
    ('Oscilloscope',          'Electronics', 'Available',         3),
    ('Function Generator',    'Electronics', 'On Loan',           3),
    ('Laptop - Lab Unit A',   'Computing',   'Available',         4),
    ('Laptop - Lab Unit B',   'Computing',   'Available',         4),
    ('Bunsen Burner Set',     'Heating',     'Available',         5),
    ('Analytical Balance',    'Measurement', 'On Loan',           2);

INSERT INTO Loans (equipment_id, user_id, borrow_date, return_date) VALUES
    (2,  1, '2026-04-01', NULL),
    (6,  2, '2026-04-03', NULL),
    (10, 4, '2026-04-05', NULL),
    (1,  3, '2026-03-10', '2026-03-15'),
    (3,  1, '2026-03-12', '2026-03-14'),
    (5,  6, '2026-03-20', '2026-03-22'),
    (1,  2, '2026-04-08', '2026-04-10'),
    (7,  5, '2026-04-10', '2026-04-12');

-- -----------------------------------------------
-- Report Queries (H2 syntax)
-- -----------------------------------------------

-- Report 1: Most borrowed equipment
SELECT e.equipment_id, e.name, e.category,
       COUNT(l.loan_id) AS total_borrows
FROM Equipment e
LEFT JOIN Loans l ON e.equipment_id = l.equipment_id
GROUP BY e.equipment_id, e.name, e.category
ORDER BY total_borrows DESC;

-- Report 2: Equipment currently on loan
SELECT l.loan_id, e.name AS equipment_name,
       u.name AS borrower, u.role, l.borrow_date,
       DATEDIFF('DAY', l.borrow_date, CURRENT_DATE) AS days_out
FROM Loans l
JOIN Equipment e ON l.equipment_id = e.equipment_id
JOIN Users     u ON l.user_id      = u.user_id
WHERE l.return_date IS NULL
ORDER BY l.borrow_date;

-- Report 3: Loans per user
SELECT u.user_id, u.name, u.role,
       COUNT(l.loan_id) AS total_loans,
       SUM(CASE WHEN l.return_date IS NULL THEN 1 ELSE 0 END) AS active_loans
FROM Users u
LEFT JOIN Loans l ON u.user_id = l.user_id
GROUP BY u.user_id, u.name, u.role
ORDER BY total_loans DESC;
