package com.labtrack.dao;

import com.labtrack.DatabaseConnection;
import com.labtrack.model.Loan;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** CRUD operations for the Loans table. */
public class LoanDAO {

    // ----- Helper: map ResultSet row → Loan ---------------------------

    private Loan map(ResultSet rs) throws SQLException {
        Loan loan = new Loan(
            rs.getInt("loan_id"),
            rs.getInt("equipment_id"),
            rs.getInt("user_id"),
            rs.getDate("borrow_date"),
            rs.getDate("return_date")      // may be null
        );
        // display fields from JOINed columns (null-safe)
        try { loan.setEquipmentName(rs.getString("equipment_name")); } catch (SQLException ignored) {}
        try { loan.setUserName(rs.getString("user_name"));           } catch (SQLException ignored) {}
        return loan;
    }

    // ----- CREATE -------------------------------------------------------

    public boolean create(Loan loan) throws SQLException {
        String sql =
            "INSERT INTO Loans (equipment_id, user_id, borrow_date) VALUES (?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, loan.getEquipmentId());
            ps.setInt(2, loan.getUserId());
            ps.setDate(3, loan.getBorrowDate());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) loan.setLoanId(keys.getInt(1));
                }
                return true;
            }
        }
        return false;
    }

    // ----- READ ---------------------------------------------------------

    public List<Loan> getAll() throws SQLException {
        List<Loan> list = new ArrayList<>();
        String sql =
            "SELECT l.loan_id, l.equipment_id, l.user_id, l.borrow_date, l.return_date, "
          + "       e.name AS equipment_name, u.name AS user_name "
          + "FROM Loans l "
          + "JOIN Equipment e ON l.equipment_id = e.equipment_id "
          + "JOIN Users     u ON l.user_id      = u.user_id "
          + "ORDER BY l.loan_id";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public Loan getById(int id) throws SQLException {
        String sql =
            "SELECT l.loan_id, l.equipment_id, l.user_id, l.borrow_date, l.return_date, "
          + "       e.name AS equipment_name, u.name AS user_name "
          + "FROM Loans l "
          + "JOIN Equipment e ON l.equipment_id = e.equipment_id "
          + "JOIN Users     u ON l.user_id      = u.user_id "
          + "WHERE l.loan_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    // ----- UPDATE -------------------------------------------------------

    public boolean update(Loan loan) throws SQLException {
        String sql =
            "UPDATE Loans SET equipment_id = ?, user_id = ?, "
          + "borrow_date = ?, return_date = ? WHERE loan_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql)) {
            ps.setInt(1, loan.getEquipmentId());
            ps.setInt(2, loan.getUserId());
            ps.setDate(3, loan.getBorrowDate());
            if (loan.getReturnDate() != null)
                ps.setDate(4, loan.getReturnDate());
            else
                ps.setNull(4, Types.DATE);
            ps.setInt(5, loan.getLoanId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Marks a loan as returned and sets the equipment status back to Available.
     * Uses a transaction so both changes succeed or both fail.
     */
    public boolean returnEquipment(int loanId, Date returnDate) throws SQLException {
        Connection conn = DatabaseConnection.getConnection();
        conn.setAutoCommit(false);
        try {
            // 1. Set return date on the loan
            String sqlLoan = "UPDATE Loans SET return_date = ? WHERE loan_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlLoan)) {
                ps.setDate(1, returnDate);
                ps.setInt(2, loanId);
                if (ps.executeUpdate() == 0) { conn.rollback(); return false; }
            }
            // 2. Mark the equipment available
            String sqlEq =
                "UPDATE Equipment SET status = 'Available' "
              + "WHERE equipment_id = (SELECT equipment_id FROM Loans WHERE loan_id = ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlEq)) {
                ps.setInt(1, loanId);
                ps.executeUpdate();
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    // ----- DELETE -------------------------------------------------------

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM Loans WHERE loan_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
