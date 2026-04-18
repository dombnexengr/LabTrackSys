package com.labtrack;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Creates all tables and inserts sample data on first run.
 * Every statement is guarded by IF NOT EXISTS / row-count checks
 * so it is safe to call on every application start.
 */
public class DatabaseInitializer {

    // ---------------------------------------------------------------
    // DDL — table creation (idempotent)
    // ---------------------------------------------------------------
    private static final String[] CREATE_TABLES = {

        // TABLE 1: Locations
        """
        CREATE TABLE IF NOT EXISTS Locations (
            location_id INT          IDENTITY(1,1) PRIMARY KEY,
            lab_name    VARCHAR(100) NOT NULL
        )
        """,

        // TABLE 2: Equipment  (FK -> Locations)
        """
        CREATE TABLE IF NOT EXISTS Equipment (
            equipment_id INT          IDENTITY(1,1) PRIMARY KEY,
            name         VARCHAR(100) NOT NULL,
            category     VARCHAR(50)  NOT NULL,
            status       VARCHAR(20)  NOT NULL DEFAULT 'Available'
                                      CONSTRAINT CK_Equipment_Status
                                      CHECK (status IN ('Available','On Loan','Under Maintenance')),
            location_id  INT          NOT NULL,
            CONSTRAINT FK_Equipment_Location
                FOREIGN KEY (location_id) REFERENCES Locations(location_id)
        )
        """,

        // TABLE 3: Users
        """
        CREATE TABLE IF NOT EXISTS Users (
            user_id INT          IDENTITY(1,1) PRIMARY KEY,
            name    VARCHAR(100) NOT NULL,
            role    VARCHAR(50)  NOT NULL
                                 CONSTRAINT CK_Users_Role
                                 CHECK (role IN ('Student','Researcher','Faculty','Staff'))
        )
        """,

        // TABLE 4: Loans  (FK -> Equipment, FK -> Users)
        """
        CREATE TABLE IF NOT EXISTS Loans (
            loan_id      INT  IDENTITY(1,1) PRIMARY KEY,
            equipment_id INT  NOT NULL,
            user_id      INT  NOT NULL,
            borrow_date  DATE NOT NULL DEFAULT CURRENT_DATE,
            return_date  DATE NULL,
            CONSTRAINT FK_Loans_Equipment
                FOREIGN KEY (equipment_id) REFERENCES Equipment(equipment_id),
            CONSTRAINT FK_Loans_User
                FOREIGN KEY (user_id) REFERENCES Users(user_id),
            CONSTRAINT CK_Loans_Dates
                CHECK (return_date IS NULL OR return_date >= borrow_date)
        )
        """
    };

    // ---------------------------------------------------------------
    // DML — sample data (inserted only when each table is empty)
    // ---------------------------------------------------------------
    private static final String[] SEED_LOCATIONS = {
        "INSERT INTO Locations (lab_name) VALUES ('Biology Lab A')",
        "INSERT INTO Locations (lab_name) VALUES ('Chemistry Lab B')",
        "INSERT INTO Locations (lab_name) VALUES ('Physics Lab C')",
        "INSERT INTO Locations (lab_name) VALUES ('Computer Science Lab')",
        "INSERT INTO Locations (lab_name) VALUES ('General Science Storage')"
    };

    private static final String[] SEED_USERS = {
        "INSERT INTO Users (name, role) VALUES ('Alice Santos',   'Student')",
        "INSERT INTO Users (name, role) VALUES ('Bob Reyes',      'Student')",
        "INSERT INTO Users (name, role) VALUES ('Dr. Clara Moon', 'Faculty')",
        "INSERT INTO Users (name, role) VALUES ('Dan Ortiz',      'Researcher')",
        "INSERT INTO Users (name, role) VALUES ('Eva Lim',        'Staff')",
        "INSERT INTO Users (name, role) VALUES ('Frank Torres',   'Student')"
    };

    private static final String[] SEED_EQUIPMENT = {
        "INSERT INTO Equipment (name, category, status, location_id) VALUES ('Optical Microscope',  'Microscopy',  'Available',         1)",
        "INSERT INTO Equipment (name, category, status, location_id) VALUES ('Digital Centrifuge',  'Separation',  'On Loan',           1)",
        "INSERT INTO Equipment (name, category, status, location_id) VALUES ('pH Meter',            'Measurement', 'Available',         2)",
        "INSERT INTO Equipment (name, category, status, location_id) VALUES ('Spectrophotometer',   'Measurement', 'Under Maintenance', 2)",
        "INSERT INTO Equipment (name, category, status, location_id) VALUES ('Oscilloscope',        'Electronics', 'Available',         3)",
        "INSERT INTO Equipment (name, category, status, location_id) VALUES ('Function Generator',  'Electronics', 'On Loan',           3)",
        "INSERT INTO Equipment (name, category, status, location_id) VALUES ('Laptop - Lab Unit A', 'Computing',   'Available',         4)",
        "INSERT INTO Equipment (name, category, status, location_id) VALUES ('Laptop - Lab Unit B', 'Computing',   'Available',         4)",
        "INSERT INTO Equipment (name, category, status, location_id) VALUES ('Bunsen Burner Set',   'Heating',     'Available',         5)",
        "INSERT INTO Equipment (name, category, status, location_id) VALUES ('Analytical Balance',  'Measurement', 'On Loan',           2)"
    };

    private static final String[] SEED_LOANS = {
        "INSERT INTO Loans (equipment_id, user_id, borrow_date, return_date) VALUES (2,  1, '2026-04-01', NULL)",
        "INSERT INTO Loans (equipment_id, user_id, borrow_date, return_date) VALUES (6,  2, '2026-04-03', NULL)",
        "INSERT INTO Loans (equipment_id, user_id, borrow_date, return_date) VALUES (10, 4, '2026-04-05', NULL)",
        "INSERT INTO Loans (equipment_id, user_id, borrow_date, return_date) VALUES (1,  3, '2026-03-10', '2026-03-15')",
        "INSERT INTO Loans (equipment_id, user_id, borrow_date, return_date) VALUES (3,  1, '2026-03-12', '2026-03-14')",
        "INSERT INTO Loans (equipment_id, user_id, borrow_date, return_date) VALUES (5,  6, '2026-03-20', '2026-03-22')",
        "INSERT INTO Loans (equipment_id, user_id, borrow_date, return_date) VALUES (1,  2, '2026-04-08', '2026-04-10')",
        "INSERT INTO Loans (equipment_id, user_id, borrow_date, return_date) VALUES (7,  5, '2026-04-10', '2026-04-12')"
    };

    // ---------------------------------------------------------------

    public static void initialize(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement()) {

            // 1. Create tables
            for (String ddl : CREATE_TABLES) {
                st.execute(ddl);
            }

            // 2. Seed only if each table is empty (avoids duplicates on restart)
            if (isEmpty(conn, "Locations")) {
                for (String s : SEED_LOCATIONS) st.execute(s);
            }
            if (isEmpty(conn, "Users")) {
                for (String s : SEED_USERS) st.execute(s);
            }
            if (isEmpty(conn, "Equipment")) {
                for (String s : SEED_EQUIPMENT) st.execute(s);
            }
            if (isEmpty(conn, "Loans")) {
                for (String s : SEED_LOANS) st.execute(s);
            }
        }
    }

    private static boolean isEmpty(Connection conn, String table) throws SQLException {
        try (ResultSet rs = conn.createStatement()
                .executeQuery("SELECT COUNT(*) FROM " + table)) {
            return rs.next() && rs.getInt(1) == 0;
        }
    }
}
