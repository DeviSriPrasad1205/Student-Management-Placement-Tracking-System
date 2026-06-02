package model;

import java.time.LocalDate; 

public class Internship {
    private int internshipId;     
    private int studentId;        
    private String company;       
    private String role;          
    private LocalDate applicationDate; 
    private String result;       

    public Internship() {
        
    }

    public Internship(int internshipId, int studentId, String company, String role, LocalDate applicationDate, String result) {
        this.internshipId = internshipId;
        this.studentId = studentId;
        this.company = company;
        this.role = role;
        this.applicationDate = applicationDate;
        this.result = result;
    }

    public Internship(int studentId, String company, String role, LocalDate applicationDate, String result) {
        this.studentId = studentId;
        this.company = company;
        this.role = role;
        this.applicationDate = applicationDate;
        this.result = result;
    }

    public int getInternshipId() {
        return internshipId;
    }

    public void setInternshipId(int internshipId) {
        this.internshipId = internshipId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDate getApplicationDate() {
        return applicationDate;
    }

    public void setApplicationDate(LocalDate applicationDate) {
        this.applicationDate = applicationDate;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    @Override
    public String toString() {
        return "Internship{" +
               "internshipId=" + internshipId +
               ", studentId=" + studentId +
               ", company='" + company + '\'' +
               ", role='" + role + '\'' +
               ", applicationDate=" + applicationDate +
               ", result='" + result + '\'' +
               '}';
    }
}