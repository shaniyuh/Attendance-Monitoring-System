package main.dao;

import main.model.SubjectAttendance;
import main.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

public class SubjectAttendanceDAO implements AttendanceDAO<SubjectAttendance> {

    // Check if any attendance exists for a subject on a given date (for the block)
    // We'll check by joining students -> subject_attendance similarly
   
    public boolean recordExists(String block, int subjectId, LocalDate date) throws SQLException {
        String sql = "SELECT COUNT(*) AS cnt FROM subject_attendance sa JOIN students s ON sa.student_id = s.id WHERE s.block = ? AND sa.subject_id = ? AND sa.attendance_date = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, block);
            ps.setInt(2, subjectId);
            ps.setDate(3, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("cnt") > 0;
            }
        }
        return false;
    }
    
        @Override
    public boolean recordExists(String block, LocalDate date) {
        return false; // or throw new UnsupportedOperationException();
    }


    // Save a batch of subject attendance records (INSERT ... ON DUPLICATE KEY UPDATE)
    @Override
    public void saveAll(List<SubjectAttendance> entries) throws SQLException {
        String sql = "INSERT INTO subject_attendance (student_id, subject_id, attendance_date, status) VALUES (?,?,?,?) ON DUPLICATE KEY UPDATE status = VALUES(status)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            c.setAutoCommit(false);
            for (SubjectAttendance e : entries) {
                ps.setInt(1, e.getStudentId());
                ps.setInt(2, e.getSubjectId());
                ps.setDate(3, e.getAttendanceDate());
                ps.setString(4, e.getStatus());
                ps.addBatch();
            }
            ps.executeBatch();
            c.commit();
        } catch (SQLException ex) {
            throw ex;
        }
    }
    

    // Optional: get records by subject & date (not required right now)
    public List<SubjectAttendance> findBySubjectAndDate(int subjectId, LocalDate date) throws SQLException {
        String sql = "SELECT * FROM subject_attendance WHERE subject_id = ? AND attendance_date = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, subjectId);
            ps.setDate(2, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                List<SubjectAttendance> res = new ArrayList<>();
                while (rs.next()) {
                    SubjectAttendance sa = new SubjectAttendance();
                    sa.setId(rs.getLong("id"));
                    sa.setStudentId(rs.getInt("student_id"));
                    sa.setSubjectId(rs.getInt("subject_id"));
                    sa.setAttendanceDate(rs.getDate("attendance_date"));
                    sa.setStatus(rs.getString("status"));
                    res.add(sa);
                }
                return res;
            }
        }
    }
}
