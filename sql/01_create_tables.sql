-- =============================================================
-- Laboratory Equipment Tracking System
-- Script 1: Database and Table Creation
-- =============================================================

-- Create and use the database
IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = 'LabTrackDB')
    CREATE DATABASE LabTrackDB;
GO

USE LabTrackDB;
GO

-- Drop tables in reverse FK order (for re-runs)
IF OBJECT_ID('Loans',     'U') IS NOT NULL DROP TABLE Loans;
IF OBJECT_ID('Equipment', 'U') IS NOT NULL DROP TABLE Equipment;
IF OBJECT_ID('Users',     'U') IS NOT NULL DROP TABLE Users;
IF OBJECT_ID('Locations', 'U') IS NOT NULL DROP TABLE Locations;
GO

-- =============================================================
-- TABLE 1: Locations
-- Stores the physical labs where equipment is kept.
-- =============================================================
CREATE TABLE Locations (
    location_id INT          IDENTITY(1,1) PRIMARY KEY,
    lab_name    VARCHAR(100) NOT NULL
);
GO

-- =============================================================
-- TABLE 2: Equipment
-- Stores every piece of lab equipment.
-- FK -> Locations (one location has many equipment items)
-- =============================================================
CREATE TABLE Equipment (
    equipment_id INT         IDENTITY(1,1) PRIMARY KEY,
    name         VARCHAR(100) NOT NULL,
    category     VARCHAR(50)  NOT NULL,
    status       VARCHAR(20)  NOT NULL DEFAULT 'Available'
                              CONSTRAINT CK_Equipment_Status
                              CHECK (status IN ('Available','On Loan','Under Maintenance')),
    location_id  INT          NOT NULL,
    CONSTRAINT FK_Equipment_Location
        FOREIGN KEY (location_id) REFERENCES Locations(location_id)
);
GO

-- =============================================================
-- TABLE 3: Users
-- Stores system users (students, faculty, researchers).
-- =============================================================
CREATE TABLE Users (
    user_id INT          IDENTITY(1,1) PRIMARY KEY,
    name    VARCHAR(100) NOT NULL,
    role    VARCHAR(50)  NOT NULL
                         CONSTRAINT CK_Users_Role
                         CHECK (role IN ('Student','Researcher','Faculty','Staff'))
);
GO

-- =============================================================
-- TABLE 4: Loans
-- Records each borrowing event.
-- FK -> Equipment (equipment can be loaned many times)
-- FK -> Users     (one user can have many loans)
-- return_date NULL means the item is still on loan.
-- =============================================================
CREATE TABLE Loans (
    loan_id       INT  IDENTITY(1,1) PRIMARY KEY,
    equipment_id  INT  NOT NULL,
    user_id       INT  NOT NULL,
    borrow_date   DATE NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    return_date   DATE NULL,
    CONSTRAINT FK_Loans_Equipment
        FOREIGN KEY (equipment_id) REFERENCES Equipment(equipment_id),
    CONSTRAINT FK_Loans_User
        FOREIGN KEY (user_id) REFERENCES Users(user_id),
    CONSTRAINT CK_Loans_Dates
        CHECK (return_date IS NULL OR return_date >= borrow_date)
);
GO

PRINT 'All tables created successfully.';
GO
