package com.labtrack.dao;

import com.labtrack.DatabaseConnection;
import com.labtrack.model.Equipment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** CRUD operations for the Equipment table. */
public class EquipmentDAO {

    private static final String[] VALID_STATUSES =
            {"Available", "On Loan", "Under Maintenance"};

    public static boolean isValidStatus(String status) {
        for (String s : VALID_STATUSES) if (s.equalsIgnoreCase(status)) return true;
        return false;
    }

    // ----- CREATE --------------------------------------------------------

    public boolean create(Equipment eq) throws SQLException {
        String sql = "INSERT INTO Equipment (name, category, status, location_id) "
                   + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, eq.getName());
            ps.setString(2, eq.getCategory());
            ps.setString(3, eq.getStatus());
            ps.setInt(4, eq.getLocationId());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) eq.setEquipmentId(keys.getInt(1));
                }
                return true;
            }
        }
        return false;
    }

    // ----- READ ----------------------------------------------------------

    public List<Equipment> getAll() throws SQLException {
        List<Equipment> list = new ArrayList<>();
        String sql =
            "SELECT e.equipment_id, e.name, e.category, e.status, "
          + "       e.location_id, l.lab_name "
          + "FROM Equipment e "
          + "JOIN Locations l ON e.location_id = l.location_id "
          + "ORDER BY e.equipment_id";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Equipment eq = new Equipment(
                    rs.getInt("equipment_id"),
                    rs.getString("name"),
                    rs.getString("category"),
                    rs.getString("status"),
                    rs.getInt("location_id")
                );
                eq.setLabName(rs.getString("lab_name"));
                list.add(eq);
            }
        }
        return list;
    }

    public Equipment getById(int id) throws SQLException {
        String sql =
            "SELECT e.equipment_id, e.name, e.category, e.status, "
          + "       e.location_id, l.lab_name "
          + "FROM Equipment e "
          + "JOIN Locations l ON e.location_id = l.location_id "
          + "WHERE e.equipment_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Equipment eq = new Equipment(
                        rs.getInt("equipment_id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getString("status"),
                        rs.getInt("location_id")
                    );
                    eq.setLabName(rs.getString("lab_name"));
                    return eq;
                }
            }
        }
        return null;
    }

    // ----- UPDATE --------------------------------------------------------

    public boolean update(Equipment eq) throws SQLException {
        String sql =
            "UPDATE Equipment SET name = ?, category = ?, status = ?, "
          + "location_id = ? WHERE equipment_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql)) {
            ps.setString(1, eq.getName());
            ps.setString(2, eq.getCategory());
            ps.setString(3, eq.getStatus());
            ps.setInt(4, eq.getLocationId());
            ps.setInt(5, eq.getEquipmentId());
            return ps.executeUpdate() > 0;
        }
    }

    // ----- DELETE --------------------------------------------------------

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM Equipment WHERE equipment_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
