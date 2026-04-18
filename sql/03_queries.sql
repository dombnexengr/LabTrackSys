-- =============================================================
-- Laboratory Equipment Tracking System
-- Script 3: Report Queries (DQL — SELECT, JOIN, GROUP BY)
-- =============================================================

USE LabTrackDB;
GO

-- =============================================================
-- REPORT 1: Most Borrowed Equipment
-- Shows total borrow count per equipment item, highest first.
-- Uses: JOIN + GROUP BY + ORDER BY
-- =============================================================
PRINT '=== REPORT 1: Most Borrowed Equipment ===';
SELECT
    e.equipment_id,
    e.name              AS equipment_name,
    e.category,
    COUNT(l.loan_id)    AS total_borrows
FROM Equipment e
LEFT JOIN Loans l ON e.equipment_id = l.equipment_id
GROUP BY e.equipment_id, e.name, e.category
ORDER BY total_borrows DESC;
GO

-- =============================================================
-- REPORT 2: Equipment Currently On Loan
-- Shows every item that has not yet been returned.
-- Uses: JOIN + WHERE return_date IS NULL
-- =============================================================
PRINT '=== REPORT 2: Equipment Currently On Loan ===';
SELECT
    l.loan_id,
    e.name              AS equipment_name,
    e.category,
    u.name              AS borrower_name,
    u.role,
    l.borrow_date,
    DATEDIFF(DAY, l.borrow_date, CAST(GETDATE() AS DATE)) AS days_out
FROM Loans l
JOIN Equipment e ON l.equipment_id = e.equipment_id
JOIN Users     u ON l.user_id      = u.user_id
WHERE l.return_date IS NULL
ORDER BY l.borrow_date;
GO

-- =============================================================
-- REPORT 3: Number of Loans Per User
-- Uses: JOIN + GROUP BY + HAVING (shows users with ≥1 loan)
-- =============================================================
PRINT '=== REPORT 3: Loans Per User ===';
SELECT
    u.user_id,
    u.name              AS user_name,
    u.role,
    COUNT(l.loan_id)    AS total_loans,
    SUM(CASE WHEN l.return_date IS NULL THEN 1 ELSE 0 END) AS active_loans
FROM Users u
LEFT JOIN Loans l ON u.user_id = l.user_id
GROUP BY u.user_id, u.name, u.role
ORDER BY total_loans DESC;
GO

-- =============================================================
-- BONUS: Equipment inventory by location
-- =============================================================
PRINT '=== BONUS: Inventory by Location ===';
SELECT
    loc.lab_name,
    COUNT(e.equipment_id)                                      AS total_equipment,
    SUM(CASE WHEN e.status = 'Available'          THEN 1 ELSE 0 END) AS available,
    SUM(CASE WHEN e.status = 'On Loan'            THEN 1 ELSE 0 END) AS on_loan,
    SUM(CASE WHEN e.status = 'Under Maintenance'  THEN 1 ELSE 0 END) AS under_maintenance
FROM Locations loc
LEFT JOIN Equipment e ON loc.location_id = e.location_id
GROUP BY loc.location_id, loc.lab_name
ORDER BY loc.lab_name;
GO

-- =============================================================
-- CRUD DEMOS
-- =============================================================

-- UPDATE: mark an equipment item as returned
-- UPDATE Equipment SET status = 'Available' WHERE equipment_id = 2;
-- UPDATE Loans SET return_date = CAST(GETDATE() AS DATE) WHERE loan_id = 1;

-- DELETE: remove a loan record
-- DELETE FROM Loans WHERE loan_id = 8;

-- DELETE: remove equipment (FK check — must have no loans)
-- DELETE FROM Equipment WHERE equipment_id = 9;
GO
