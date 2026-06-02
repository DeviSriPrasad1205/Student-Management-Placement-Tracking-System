package dao;

import model.Student;
import utils.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {
    public Student getStudentByUsername(String username) {
        Student student = null;
        String query = "SELECT s.* FROM students s JOIN users u ON s.user_id = u.user_id WHERE u.username = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(query);
            ps.setString(1, username);
            rs = ps.executeQuery();
            if (rs.next()) {
                student = new Student();
                student.setStudentId(rs.getInt("student_id"));
                student.setUserId(rs.getInt("user_id"));
                student.setName(rs.getString("name"));
                student.setRollNo(rs.getString("roll_no"));
                student.setBranch(rs.getString("branch"));
                student.setCgpa(rs.getDouble("cgpa"));
                student.setActiveBacklogs(rs.getInt("active_backlogs"));
                student.setBatch(rs.getInt("batch"));
                student.setEmail(rs.getString("email"));
                student.setPhoneNumber(rs.getString("phone_number"));
                student.setInternshipStatus(rs.getString("internship_status"));
                student.setPlacementStatus(rs.getString("placement_status"));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching student by username: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(rs);
            DBUtil.close(ps);
            DBUtil.close(conn);
        }
        return student;
    }

    public Student getStudentById(int studentId) {
        Student student = null;
        String query = "SELECT student_id, user_id, name, roll_no, branch, cgpa, " +
                       "active_backlogs, batch, email, phone_number, internship_status, placement_status " +
                       "FROM students WHERE student_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(query);
            ps.setInt(1, studentId);
            rs = ps.executeQuery();

            if (rs.next()) {
                student = new Student();
                student.setStudentId(rs.getInt("student_id"));
                student.setUserId(rs.getInt("user_id"));
                student.setName(rs.getString("name"));
                student.setRollNo(rs.getString("roll_no"));
                student.setBranch(rs.getString("branch"));
                student.setCgpa(rs.getDouble("cgpa"));
                student.setActiveBacklogs(rs.getInt("active_backlogs"));
                student.setBatch(rs.getInt("batch"));
                student.setEmail(rs.getString("email"));
                student.setPhoneNumber(rs.getString("phone_number"));
                student.setInternshipStatus(rs.getString("internship_status"));
                student.setPlacementStatus(rs.getString("placement_status"));
            }

        } catch (SQLException e) {
            System.err.println("Error fetching student by ID: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(rs);
            DBUtil.close(ps);
            DBUtil.close(conn);
        }
        return student;
    }

    public Student getStudentByRollNo(String rollNo) {
        Student student = null;
        String query = "SELECT student_id, user_id, name, roll_no, branch, cgpa, " +
                       "active_backlogs, batch, email, phone_number, internship_status, placement_status " +
                       "FROM students WHERE roll_no = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(query);
            ps.setString(1, rollNo);
            rs = ps.executeQuery();
            if (rs.next()) {
                student = new Student();
                student.setStudentId(rs.getInt("student_id"));
                student.setUserId(rs.getInt("user_id"));
                student.setName(rs.getString("name"));
                student.setRollNo(rs.getString("roll_no"));
                student.setBranch(rs.getString("branch"));
                student.setCgpa(rs.getDouble("cgpa"));
                student.setActiveBacklogs(rs.getInt("active_backlogs"));
                student.setBatch(rs.getInt("batch"));
                student.setEmail(rs.getString("email"));
                student.setPhoneNumber(rs.getString("phone_number"));
                student.setInternshipStatus(rs.getString("internship_status"));
                student.setPlacementStatus(rs.getString("placement_status"));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching student by Roll No: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(rs);
            DBUtil.close(ps);
            DBUtil.close(conn);
        }
        return student;
    }

    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        String query = "SELECT student_id, user_id, name, roll_no, branch, cgpa, " +
                       "active_backlogs, batch, email, phone_number, internship_status, placement_status " +
                       "FROM students";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(query);
            rs = ps.executeQuery();
            while (rs.next()) {
                Student student = new Student();
                student.setStudentId(rs.getInt("student_id"));
                student.setUserId(rs.getInt("user_id"));
                student.setName(rs.getString("name"));
                student.setRollNo(rs.getString("roll_no"));
                student.setBranch(rs.getString("branch"));
                student.setCgpa(rs.getDouble("cgpa"));
                student.setActiveBacklogs(rs.getInt("active_backlogs"));
                student.setBatch(rs.getInt("batch"));
                student.setEmail(rs.getString("email"));
                student.setPhoneNumber(rs.getString("phone_number"));
                student.setInternshipStatus(rs.getString("internship_status"));
                student.setPlacementStatus(rs.getString("placement_status"));
                students.add(student);
            }

        } catch (SQLException e) {
            System.err.println("Database error retrieving all students: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(rs);
            DBUtil.close(ps);
            DBUtil.close(conn);
        }
        return students;
    }

    public boolean addStudent(Student student) {
        String sql = "INSERT INTO students (user_id, name, roll_no, branch, cgpa, " +
                     "active_backlogs, batch, email, phone_number, internship_status, placement_status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        boolean success = false;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, student.getUserId());
            ps.setString(2, student.getName());
            ps.setString(3, student.getRollNo());
            ps.setString(4, student.getBranch());
            ps.setDouble(5, student.getCgpa());
            ps.setInt(6, student.getActiveBacklogs());
            ps.setInt(7, student.getBatch());
            ps.setString(8, student.getEmail());
            ps.setString(9, student.getPhoneNumber());
            ps.setString(10, student.getInternshipStatus());
            ps.setString(11, student.getPlacementStatus());

            int rowsAffected = ps.executeUpdate();
            success = rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Database error adding student: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(ps);
            DBUtil.close(conn);
        }
        return success;
    }

    public boolean updateStudent(Student student) {
        String sql = "UPDATE students SET name = ?, roll_no = ?, branch = ?, cgpa = ?, " +
                     "active_backlogs = ?, batch = ?, email = ?, phone_number = ?, " +
                     "internship_status = ?, placement_status = ? WHERE student_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        boolean success = false;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, student.getName());
            ps.setString(2, student.getRollNo());
            ps.setString(3, student.getBranch());
            ps.setDouble(4, student.getCgpa());
            ps.setInt(5, student.getActiveBacklogs());
            ps.setInt(6, student.getBatch());
            ps.setString(7, student.getEmail());
            ps.setString(8, student.getPhoneNumber());
            ps.setString(9, student.getInternshipStatus());
            ps.setString(10, student.getPlacementStatus());
            ps.setInt(11, student.getStudentId());
            
            int rowsAffected = ps.executeUpdate();
            success = rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Database error updating student: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(ps);
            DBUtil.close(conn);
        }
        return success;
    }

    public boolean checkRollNoExists(String rollNo, int excludeStudentId) {
        String sql = "SELECT COUNT(*) FROM students WHERE roll_no = ? AND student_id != ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        boolean exists = false;

        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, rollNo);
            ps.setInt(2, excludeStudentId);
            rs = ps.executeQuery();

            if (rs.next()) {
                exists = rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Database error checking roll number existence: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(rs);
            DBUtil.close(ps);
            DBUtil.close(conn);
        }
        return exists;
    }

    public boolean deleteStudent(int studentId) {
        String selectUserIdSql = "SELECT user_id FROM students WHERE student_id = ?";
        String deleteStudentSql = "DELETE FROM students WHERE student_id = ?";
        Connection conn = null;
        PreparedStatement psSelect = null;
        PreparedStatement psDeleteStudent = null;
        ResultSet rs = null;
        boolean studentDeleted = false;
        int userIdToDelete = -1;

        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false); 

            psSelect = conn.prepareStatement(selectUserIdSql);
            psSelect.setInt(1, studentId);
            rs = psSelect.executeQuery();
            if (rs.next()) {
                userIdToDelete = rs.getInt("user_id");
            }

            psDeleteStudent = conn.prepareStatement(deleteStudentSql);
            psDeleteStudent.setInt(1, studentId);
            int rowsAffected = psDeleteStudent.executeUpdate();
            studentDeleted = (rowsAffected > 0);

            if (studentDeleted && userIdToDelete != -1) {
                UserDAO userDAO = new UserDAO(); 
                try {
                    boolean userDeleted = userDAO.deleteUser(conn, userIdToDelete); 
                    if (!userDeleted) {
                        System.err.println("Warning: Failed to delete user with ID " + userIdToDelete + " associated with student ID " + studentId + " (UserDAO.deleteUser returned false).");
                    }
                } catch (SQLException userDeleteEx) {
                    System.err.println("Error calling UserDAO.deleteUser from StudentDAO.deleteStudent: " + userDeleteEx.getMessage());
                    userDeleteEx.printStackTrace();
                    
                }
            }
            conn.commit(); 

        } catch (SQLException e) {
            System.err.println("Database error deleting student (and associated user): " + e.getMessage());
            e.printStackTrace();
            try {
                if (conn != null) conn.rollback(); 
            } catch (SQLException ex) {
                System.err.println("Error rolling back transaction: " + ex.getMessage());
                ex.printStackTrace();
            }
        } finally {
            DBUtil.close(rs);
            DBUtil.close(psSelect);
            DBUtil.close(psDeleteStudent);
            DBUtil.close(conn);
        }
        return studentDeleted;
    }
}