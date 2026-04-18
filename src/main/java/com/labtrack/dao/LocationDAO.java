package com.labtrack.dao;

import com.labtrack.DatabaseConnection;
import com.labtrack.model.Location;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** CRUD operations for the Locations table. */
public class LocationDAO {

    // ----- CREATE --------------------------------------------------------

    public boolean create(Location location) throws SQLException {
        String sql = "INSERT INTO Locations (lab_name) VALUES (?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, location.getLabName());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) location.setLocationId(keys.getInt(1));
                }
                return true;
            }
        }
        return false;
    }

    // ----- READ ----------------------------------------------------------

    public List<Location> getAll() throws SQLException {
        List<Location> list = new ArrayList<>();
        String sql = "SELECT location_id, lab_name FROM Locations ORDER BY location_id";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Location(rs.getInt("location_id"),
                                      rs.getString("lab_name")));
            }
        }
        return list;
    }

    public Location getById(int id) throws SQLException {
        String sql = "SELECT location_id, lab_name FROM Locations WHERE location_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Location(rs.getInt("location_id"),
                                        rs.getString("lab_name"));
                }
            }
        }
        return null;
    }

    // ----- UPDATE --------------------------------------------------------

    public boolean update(Location location) throws SQLException {
        String sql = "UPDATE Locations SET lab_name = ? WHERE location_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql)) {
            ps.setString(1, location.getLabName());
            ps.setInt(2, location.getLocationId());
            return ps.executeUpdate() > 0;
        }
    }

    // ----- DELETE --------------------------------------------------------

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM Locations WHERE location_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
