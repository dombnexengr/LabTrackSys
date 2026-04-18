-- =============================================================
-- Laboratory Equipment Tracking System
-- Script 2: Sample Data (DML - INSERT)
-- =============================================================

USE LabTrackDB;
GO

-- -----------------------------------------------
-- Locations (5 rows)
-- -----------------------------------------------
INSERT INTO Locations (lab_name) VALUES
    ('Biology Lab A'),
    ('Chemistry Lab B'),
    ('Physics Lab C'),
    ('Computer Science Lab'),
    ('General Science Storage');
GO

-- -----------------------------------------------
-- Users (6 rows)
-- -----------------------------------------------
INSERT INTO Users (name, role) VALUES
    ('Alice Santos',   'Student'),
    ('Bob Reyes',      'Student'),
    ('Dr. Clara Moon', 'Faculty'),
    ('Dan Ortiz',      'Researcher'),
    ('Eva Lim',        'Staff'),
    ('Frank Torres',   'Student');
GO

-- -----------------------------------------------
-- Equipment (10 rows)
-- -----------------------------------------------
INSERT INTO Equipment (name, category, status, location_id) VALUES
    ('Optical Microscope',    'Microscopy',    'Available',         1),
    ('Digital Centrifuge',    'Separation',    'On Loan',           1),
    ('pH Meter',              'Measurement',   'Available',         2),
    ('Spectrophotometer',     'Measurement',   'Under Maintenance', 2),
    ('Oscilloscope',          'Electronics',   'Available',         3),
    ('Function Generator',    'Electronics',   'On Loan',           3),
    ('Laptop - Lab Unit A',   'Computing',     'Available',         4),
    ('Laptop - Lab Unit B',   'Computing',     'Available',         4),
    ('Bunsen Burner Set',     'Heating',       'Available',         5),
    ('Analytical Balance',    'Measurement',   'On Loan',           2);
GO

-- -----------------------------------------------
-- Loans (8 rows)  — return_date NULL = still out
-- -----------------------------------------------
INSERT INTO Loans (equipment_id, user_id, borrow_date, return_date) VALUES
    (2,  1, '2026-04-01', NULL),          -- Centrifuge → Alice (active)
    (6,  2, '2026-04-03', NULL),          -- Function Gen → Bob (active)
    (10, 4, '2026-04-05', NULL),          -- Balance → Dan (active)
    (1,  3, '2026-03-10', '2026-03-15'),  -- Microscope → Dr. Clara (returned)
    (3,  1, '2026-03-12', '2026-03-14'),  -- pH Meter → Alice (returned)
    (5,  6, '2026-03-20', '2026-03-22'),  -- Oscilloscope → Frank (returned)
    (1,  2, '2026-04-08', '2026-04-10'),  -- Microscope → Bob (returned)
    (7,  5, '2026-04-10', '2026-04-12');  -- Laptop A → Eva (returned)
GO

PRINT 'Sample data inserted successfully.';
GO
