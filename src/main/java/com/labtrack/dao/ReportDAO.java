package com.labtrack.dao;

import com.labtrack.DatabaseConnection;

import java.sql.*;

/** Executes the three required analytical reports plus a bonus report. */
public class ReportDAO {

    private static final String LINE =
            "=".repeat(75);

    // ----- REPORT 1: Most borrowed equipment ----------------------------

    public void reportMostBorrowed() throws SQLException {
        System.out.println("\n" + LINE);
        System.out.println("  REPORT 1 — Most Borrowed Equipment");
        System.out.println(LINE);
        System.out.printf("%-5s %-30s %-18s %s%n",
                "ID", "Equipment Name", "Category", "Total Borrows");
        System.out.println("-".repeat(75));

        String sql =
            "SELECT e.equipment_id, e.name, e.category, "
          + "       COUNT(l.loan_id) AS total_borrows "
          + "FROM Equipment e "
          + "LEFT JOIN Loans l ON e.equipment_id = l.equipment_id "
          + "GROUP BY e.equipment_id, e.name, e.category "
          + "ORDER BY total_borrows DESC";

        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            int rank = 1;
            while (rs.next()) {
                System.out.printf("%-5d %-30s %-18s %d%n",
                    rs.getInt("equipment_id"),
                    rs.getString("name"),
                    rs.getString("category"),
                    rs.getInt("total_borrows"));
                rank++;
            }
        }
        System.out.println(LINE);
    }

    // ----- REPORT 2: Equipment currently on loan ------------------------

    public void reportCurrentlyOnLoan() throws SQLException {
        System.out.println("\n" + LINE);
        System.out.println("  REPORT 2 — Equipment Currently On Loan");
        System.out.println(LINE);
        System.out.printf("%-5s %-28s %-22s %-12s %s%n",
                "LID", "Equipment", "Borrower", "Borrowed", "Days Out");
        System.out.println("-".repeat(75));

        String sql =
            "SELECT l.loan_id, e.name AS equipment_name, "
          + "       u.name AS user_name, u.role, l.borrow_date, "
          + "       DATEDIFF('DAY', l.borrow_date, CURRENT_DATE) AS days_out "
          + "FROM Loans l "
          + "JOIN Equipment e ON l.equipment_id = e.equipment_id "
          + "JOIN Users     u ON l.user_id      = u.user_id "
          + "WHERE l.return_date IS NULL "
          + "ORDER BY l.borrow_date";

        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("%-5d %-28s %-22s %-12s %d day(s)%n",
                    rs.getInt("loan_id"),
                    rs.getString("equipment_name"),
                    rs.getString("user_name") + " (" + rs.getString("role") + ")",
                    rs.getDate("borrow_date"),
                    rs.getInt("days_out"));
            }
            if (!found) System.out.println("  No equipment is currently on loan.");
        }
        System.out.println(LINE);
    }

    // ----- REPORT 3: Loans per user -------------------------------------

    public void reportLoansPerUser() throws SQLException {
        System.out.println("\n" + LINE);
        System.out.println("  REPORT 3 — Number of Loans Per User");
        System.out.println(LINE);
        System.out.printf("%-5s %-28s %-14s %-14s %s%n",
                "UID", "User Name", "Role", "Total Loans", "Active Loans");
        System.out.println("-".repeat(75));

        String sql =
            "SELECT u.user_id, u.name, u.role, "
          + "       COUNT(l.loan_id) AS total_loans, "
          + "       SUM(CASE WHEN l.return_date IS NULL THEN 1 ELSE 0 END) AS active_loans "
          + "FROM Users u "
          + "LEFT JOIN Loans l ON u.user_id = l.user_id "
          + "GROUP BY u.user_id, u.name, u.role "
          + "ORDER BY total_loans DESC";

        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf("%-5d %-28s %-14s %-14d %d%n",
                    rs.getInt("user_id"),
                    rs.getString("name"),
                    rs.getString("role"),
                    rs.getInt("total_loans"),
                    rs.getInt("active_loans"));
            }
        }
        System.out.println(LINE);
    }

    // ----- BONUS: Inventory by location ---------------------------------

    public void reportInventoryByLocation() throws SQLException {
        System.out.println("\n" + LINE);
        System.out.println("  BONUS REPORT — Inventory Summary by Location");
        System.out.println(LINE);
        System.out.printf("%-25s %-8s %-12s %-10s %s%n",
                "Lab Name", "Total", "Available", "On Loan", "Maintenance");
        System.out.println("-".repeat(75));

        String sql =
            "SELECT loc.lab_name, COUNT(e.equipment_id) AS total, "
          + "  SUM(CASE WHEN e.status = 'Available'         THEN 1 ELSE 0 END) AS available, "
          + "  SUM(CASE WHEN e.status = 'On Loan'           THEN 1 ELSE 0 END) AS on_loan, "
          + "  SUM(CASE WHEN e.status = 'Under Maintenance' THEN 1 ELSE 0 END) AS maintenance "
          + "FROM Locations loc "
          + "LEFT JOIN Equipment e ON loc.location_id = e.location_id "
          + "GROUP BY loc.location_id, loc.lab_name "
          + "ORDER BY loc.lab_name";

        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf("%-25s %-8d %-12d %-10d %d%n",
                    rs.getString("lab_name"),
                    rs.getInt("total"),
                    rs.getInt("available"),
                    rs.getInt("on_loan"),
                    rs.getInt("maintenance"));
            }
        }
        System.out.println(LINE);
    }
}
