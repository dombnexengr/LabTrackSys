package com.labtrack;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Portable embedded-database connection using H2.
 *
 * No installation required — H2 creates labtrackdb.mv.db in the
 * current working directory on first run.
 *
 * MODE=MSSQLServer lets us reuse standard SQL Server syntax
 * (IDENTITY, GETDATE, TOP, etc.) without changes.
 */
public class DatabaseConnection {

    // File stored in the working directory as labtrackdb.mv.db
    private static final String URL =
            "jdbc:h2:./labtrackdb"
            + ";MODE=MSSQLServer"          // SQL Server dialect compatibility
            + ";DATABASE_TO_LOWER=TRUE"    // keeps column names lowercase in ResultSet
            + ";NON_KEYWORDS=VALUE";       // avoids keyword conflicts

    private static final String USER     = "sa";
    private static final String PASSWORD = "";   // H2 embedded needs no password

    private static Connection connection = null;

    private DatabaseConnection() {}

    /** Returns (or opens) the shared connection, initialising the DB on first use. */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            DatabaseInitializer.initialize(connection);  // idempotent: CREATE IF NOT EXISTS
        }
        return connection;
    }

    public static void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) connection.close();
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }
}
