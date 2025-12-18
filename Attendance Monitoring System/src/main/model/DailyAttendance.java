// ==========================
// File: main/model/DailyAttendance.java
// ==========================
package main.model;

import java.sql.Time;
import java.sql.Date;

public class DailyAttendance extends Attendance{



    private Time checkInTime;
    private String remarks;
    private String createdBy;


    public Time getCheckInTime() { return checkInTime; }
    public void setCheckInTime(Time checkInTime) { this.checkInTime = checkInTime; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
}