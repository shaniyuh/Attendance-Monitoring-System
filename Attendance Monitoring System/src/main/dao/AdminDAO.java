package main.dao;

import main.util.DatabaseConnection;
import java.sql.*;

public class AdminDAO {

    public boolean validateLogin(String username, String password) {
        try {
            Connection conn = DatabaseConnection.getConnection();

            String sql = "SELECT password_hash FROM admins WHERE username = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String storedHash = rs.getString("password_hash");

                // Compute hash of provided password
                String inputHash = sha256(password);

                return storedHash.equals(inputHash); // true = correct login
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false; // default return false
    }

    private String sha256(String password) throws Exception {
        java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
        byte[] hashBytes = md.digest(password.getBytes("UTF-8"));

        StringBuilder sb = new StringBuilder();
        for (byte b : hashBytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}

