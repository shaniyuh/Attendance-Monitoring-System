package main.dao;

import main.model.DailyAttendance;
import main.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DailyAttendanceDAO implements AttendanceDAO<DailyAttendance> {

    // Check if attendance already exists for the block on that date
    @Override
    public boolean recordExists(String block, LocalDate date) throws SQLException {
        String sql = """
            SELECT COUNT(*) AS cnt
            FROM daily_attendance da
            JOIN students s ON da.student_id = s.id
            WHERE s.block = ? AND da.attendance_date = ?
        """;

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, block);
            ps.setDate(2, Date.valueOf(date));

            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("cnt") > 0;
            return false;
        }
    }

    // Save each student's attendance (ABSENT/PRESENT)
    @Override
    public void saveAll(List<DailyAttendance> entries) throws SQLException {
        String sql = """
            INSERT INTO daily_attendance (student_id, attendance_date, status)
            VALUES (?, ?, ?)
            ON DUPLICATE KEY UPDATE status = VALUES(status)
        """;

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            c.setAutoCommit(false);

            for (DailyAttendance d : entries) {
                ps.setInt(1, d.getStudentId());
                ps.setDate(2, d.getAttendanceDate());
                ps.setString(3, d.getStatus());
                ps.addBatch();
            }

            ps.executeBatch();
            c.commit();
        }
    }

    // NEW: Return Student Number + Full Name + Status
    public List<Object[]> findAttendanceByDate(String block, LocalDate date) throws SQLException {
        String sql = """
            SELECT 
                s.student_number AS student_id,
                CONCAT(s.last_name, ', ', s.first_name, ' ', s.middle_name) AS full_name,
                IFNULL(da.status, 'present') AS status
            FROM students s
            LEFT JOIN daily_attendance da
                ON da.student_id = s.id AND da.attendance_date = ?
            WHERE s.block = ?
            ORDER BY s.last_name, s.first_name
        """;

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(date));
            ps.setString(2, block);

            ResultSet rs = ps.executeQuery();
            List<Object[]> list = new ArrayList<>();

            while (rs.next()) {
                list.add(new Object[]{
                        rs.getString("student_id"),
                        rs.getString("full_name"),
                        rs.getString("status")
                });
            }

            return list;
        }
    }
}
