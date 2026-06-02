package model;

public class Student {
    private int studentId;
    private int userId;
    private String name;
    private String rollNo;
    private String branch;
    private double cgpa;
    private int activeBacklogs;
    private int batch;
    private String email;
    private String phoneNumber;
    private String internshipStatus; 
    private String placementStatus;  

    public Student() {}

    public Student(int studentId, int userId, String name, String rollNo, String branch, double cgpa,
                   int activeBacklogs, int batch, String email, String phoneNumber,
                   String internshipStatus, String placementStatus) {
        this.studentId = studentId;
        this.userId = userId;
        this.name = name;
        this.rollNo = rollNo;
        this.branch = branch;
        this.cgpa = cgpa;
        this.activeBacklogs = activeBacklogs;
        this.batch = batch;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.internshipStatus = internshipStatus;
        this.placementStatus = placementStatus;
    }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRollNo() { return rollNo; }
    public void setRollNo(String rollNo) { this.rollNo = rollNo; }

    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }

    public double getCgpa() { return cgpa; }
    public void setCgpa(double cgpa) { this.cgpa = cgpa; }

    public int getActiveBacklogs() { return activeBacklogs; }
    public void setActiveBacklogs(int activeBacklogs) { this.activeBacklogs = activeBacklogs; }

    public int getBatch() { return batch; }
    public void setBatch(int batch) { this.batch = batch; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getInternshipStatus() { return internshipStatus; }
    public void setInternshipStatus(String internshipStatus) { this.internshipStatus = internshipStatus; }

    public String getPlacementStatus() { return placementStatus; }
    public void setPlacementStatus(String placementStatus) { this.placementStatus = placementStatus; }

    @Override
    public String toString() {
        return "Student{" +
               "studentId=" + studentId +
               ", userId=" + userId +
               ", name='" + name + '\'' +
               ", rollNo='" + rollNo + '\'' +
               ", branch='" + branch + '\'' +
               ", cgpa=" + cgpa +
               ", activeBacklogs=" + activeBacklogs +
               ", batch=" + batch +
               ", email='" + email + '\'' +
               ", phoneNumber='" + phoneNumber + '\'' +
               ", internshipStatus='" + internshipStatus + '\'' +
               ", placementStatus='" + placementStatus + '\'' +
               '}';
    }
}
