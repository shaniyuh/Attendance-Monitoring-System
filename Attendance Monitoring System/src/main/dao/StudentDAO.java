package main.dao;

import main.model.Student;
import main.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    
    public List<Student> findAll() throws SQLException {
        String sql = "SELECT * FROM students ORDER BY last_name, first_name";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Student> list = new ArrayList<>();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        }
    }

    public List<Student> findAllByBlock(String block) throws SQLException {
        String sql = "SELECT * FROM students WHERE block = ? ORDER BY last_name, first_name";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, block);
            try (ResultSet rs = ps.executeQuery()) {
                List<Student> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        }
    }

    
    public Student findById(int id) throws SQLException {
        String sql = "SELECT * FROM students WHERE id = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                return null;
            }
        }
    }

    
    public void save(Student s) throws SQLException {
        String sql = "INSERT INTO students (student_number, first_name, middle_name, last_name, email, contact_no, course, year_level, block) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getStudentNumber());
            ps.setString(2, s.getFirstName());
            ps.setString(3, s.getMiddleName());
            ps.setString(4, s.getLastName());
            ps.setString(5, s.getEmail());
            ps.setString(6, s.getContactNo());
            ps.setString(7, s.getCourse());
            ps.setString(8, s.getYearLevel());
            ps.setString(9, s.getBlock());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) s.setId(keys.getInt(1));
            }
        }
    }

    
    public void update(Student s) throws SQLException {
        String sql = "UPDATE students SET student_number=?, first_name=?, middle_name=?, last_name=?, email=?, contact_no=?, course=?, year_level=?, block=? WHERE id=?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getStudentNumber());
            ps.setString(2, s.getFirstName());
            ps.setString(3, s.getMiddleName());
            ps.setString(4, s.getLastName());
            ps.setString(5, s.getEmail());
            ps.setString(6, s.getContactNo());
            ps.setString(7, s.getCourse());
            ps.setString(8, s.getYearLevel());
            ps.setString(9, s.getBlock());
            ps.setInt(10, s.getId());
            ps.executeUpdate();
        }
    }

    
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Student map(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getInt("id"));
        s.setStudentNumber(rs.getString("student_number"));
        s.setFirstName(rs.getString("first_name"));
        s.setMiddleName(rs.getString("middle_name"));
        s.setLastName(rs.getString("last_name"));
        s.setEmail(rs.getString("email"));
        s.setContactNo(rs.getString("contact_no"));
        s.setCourse(rs.getString("course"));
        s.setYearLevel(rs.getString("year_level"));
        s.setBlock(rs.getString("block"));
        return s;
    }
    
    public String getNextStudentNumber() throws SQLException {
        String prefix = "S2025-";
        String sql = "SELECT student_number FROM students WHERE student_number LIKE 'S2025-%' ORDER BY student_number DESC LIMIT 1";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                String last = rs.getString(1);      // e.g., "S2025-003"
                String numPart = last.substring(6); // "003"
                int next = Integer.parseInt(numPart) + 1;
                return prefix + String.format("%03d", next);
            }
        }

        // First record → return S2025-001
        return prefix + "001";
    }

}
  