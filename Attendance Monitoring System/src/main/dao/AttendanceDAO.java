package main.dao;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface AttendanceDAO<T> {

    // Check if attendance already exists for the block on a specific date
    boolean recordExists(String block, LocalDate date) throws SQLException;

    // Save a batch of attendance entries
    void saveAll(List<T> entries) throws SQLException;
}
