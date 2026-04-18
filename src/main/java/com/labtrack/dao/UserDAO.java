package com.labtrack.dao;

import com.labtrack.DatabaseConnection;
import com.labtrack.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** CRUD operations for the Users table. */
public class UserDAO {

    private static final String[] VALID_ROLES =
            {"Student", "Researcher", "Faculty", "Staff"};

    public static boolean isValidRole(String role) {
        for (String r : VALID_ROLES) if (r.equalsIgnoreCase(role)) return true;
        return false;
    }

    // ----- CREATE --------------------------------------------------------

    public boolean create(User user) throws SQLException {
        String sql = "INSERT INTO Users (name, role) VALUES (?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getRole());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) user.setUserId(keys.getInt(1));
                }
                return true;
            }
        }
        return false;
    }

    // ----- READ ----------------------------------------------------------

    public List<User> getAll() throws SQLException {
        List<User> list = new ArrayList<>();
        String sql = "SELECT user_id, name, role FROM Users ORDER BY user_id";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new User(rs.getInt("user_id"),
                                  rs.getString("name"),
                                  rs.getString("role")));
            }
        }
        return list;
    }

    public User getById(int id) throws SQLException {
        String sql = "SELECT user_id, name, role FROM Users WHERE user_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(rs.getInt("user_id"),
                                    rs.getString("name"),
                                    rs.getString("role"));
                }
            }
        }
        return null;
    }

    // ----- UPDATE --------------------------------------------------------

    public boolean update(User user) throws SQLException {
        String sql = "UPDATE Users SET name = ?, role = ? WHERE user_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getRole());
            ps.setInt(3, user.getUserId());
            return ps.executeUpdate() > 0;
        }
    }

    // ----- DELETE --------------------------------------------------------

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM Users WHERE user_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
