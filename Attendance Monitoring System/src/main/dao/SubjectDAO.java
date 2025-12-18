package main.dao;

import main.model.Subject;
import main.util.DatabaseConnection;

import java.sql.*;

public class SubjectDAO {

    // Main method used by your panel
    public Subject getOrCreateByName(String name) throws SQLException {
        Subject found = findByName(name);
        if (found != null) return found;

        return create(name);
    }

    // ----------------------------------------
    // FIND SUBJECT BY NAME
    // ----------------------------------------
    public Subject findByName(String name) throws SQLException {
        String sql = "SELECT * FROM subjects WHERE name = ? LIMIT 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Subject s = new Subject();
                    s.setId(rs.getInt("id"));
                    s.setCode(rs.getString("code"));
                    s.setName(rs.getString("name"));
                    s.setTeacher(rs.getString("teacher"));
                    return s;
                }
            }
        }
        return null;
    }

    // ----------------------------------------
    // CREATE SUBJECT
    // ----------------------------------------
    public Subject create(String name) throws SQLException {

        // Insert ONLY required column (name)
        String sql = "INSERT INTO subjects (name) VALUES (?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, name);

            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new SQLException("Failed to insert subject, no rows affected.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    Subject s = new Subject();
                    s.setId(rs.getInt(1));
                    s.setName(name);
                    s.setCode(null);
                    s.setTeacher(null);
                    return s;
                } else {
                    throw new SQLException("Failed to insert subject, no ID returned.");
                }
            }
        }
    }
}
