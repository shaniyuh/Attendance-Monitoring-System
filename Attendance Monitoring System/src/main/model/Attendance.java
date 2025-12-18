package main.model;


import java.sql.Time;
import java.sql.Date;


public class Attendance {
private long id;
private int studentId;

private Date attendanceDate  ;
private String status; // PRESENT OR ABSENT


// getters/setters omitted for brevity - you should generate them
public long getId() { return id; }
public void setId(long id) { this.id = id; }
public int getStudentId() { return studentId; }
public void setStudentId(int studentId) { this.studentId = studentId; }

public Date getAttendanceDate() { return attendanceDate; }
public void setAttendanceDate(Date attendanceDate) { this.attendanceDate = attendanceDate; }
public String getStatus() { return status; }
public void setStatus(String status) { this.status = status; }
}