package main.model;

public class Student {
    private int id; // DB auto PK
    private String studentNumber; // student_number (Student ID in UI)
    private String firstName;
    private String middleName;
    private String lastName;
    private String email;
    private String contactNo;
    private String course;
    private String yearLevel;
    private String block = "block-c"; // default

    // getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getStudentNumber() { return studentNumber; }
    public void setStudentNumber(String studentNumber) { this.studentNumber = studentNumber; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getMiddleName() { return middleName; }
    public void setMiddleName(String middleName) { this.middleName = middleName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getContactNo() { return contactNo; }
    public void setContactNo(String contactNo) { this.contactNo = contactNo; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public String getYearLevel() { return yearLevel; }
    public void setYearLevel(String yearLevel) { this.yearLevel = yearLevel; }

    public String getBlock() { return block; }
    public void setBlock(String block) { this.block = block; }

    public String getFullName() {
        String m = (middleName == null || middleName.trim().isEmpty()) ? "" : " " + middleName;
        return firstName + m + " " + lastName;
    }
}
