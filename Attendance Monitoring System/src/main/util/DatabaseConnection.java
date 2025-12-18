package main.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static Connection conn;

    public static Connection getConnection() throws SQLException {
        if (conn == null || conn.isClosed()) {
            try {
                String url = "jdbc:mysql://localhost:3306/block_c_attendance?serverTimezone=UTC";
                String user = "root";
                String pass = "";  // ⬅ EMPTY PASSWORD

                conn = DriverManager.getConnection(url, user, pass);

            } catch (Exception e) {
                throw new SQLException("Failed to connect to database: " + e.getMessage(), e);
            }
        }
        return conn;
    }
}
