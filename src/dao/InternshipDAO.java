package dao;

import model.Internship;
import utils.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Date; 
import java.time.LocalDate; 
import java.util.ArrayList;
import java.util.List;

public class InternshipDAO {

    public boolean addInternship(Internship internship) {
        String sql = "INSERT INTO internships (student_id, company, role, application_date, result) VALUES (?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        boolean success = false;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, internship.getStudentId());
            ps.setString(2, internship.getCompany());
            ps.setString(3, internship.getRole());
            ps.setDate(4, Date.valueOf(internship.getApplicationDate())); 
            ps.setString(5, internship.getResult());
            int rowsAffected = ps.executeUpdate();
            success = rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Database error adding internship: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(ps);
            DBUtil.close(conn);
        }
        return success;
    }
    public List<Internship> getInternshipsByStudentId(int studentId) {
        List<Internship> internships = new ArrayList<>();
        String sql = "SELECT internship_id, student_id, company, role, application_date, result FROM internships WHERE student_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            rs = ps.executeQuery();
            while (rs.next()) {
                Internship internship = new Internship(
                    rs.getInt("internship_id"),
                    rs.getInt("student_id"),
                    rs.getString("company"),
                    rs.getString("role"),
                    rs.getDate("application_date").toLocalDate(), 
                    rs.getString("result")
                );
                internships.add(internship);
            }
        } catch (SQLException e) {
            System.err.println("Database error retrieving internships: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(rs);
            DBUtil.close(ps);
            DBUtil.close(conn);
        }
        return internships;
    }

    public boolean updateInternship(Internship internship) {
        String sql = "UPDATE internships SET company = ?, role = ?, application_date = ?, result = ? WHERE internship_id = ? AND student_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        boolean success = false;

        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, internship.getCompany());
            ps.setString(2, internship.getRole());
            ps.setDate(3, Date.valueOf(internship.getApplicationDate()));
            ps.setString(4, internship.getResult());
            ps.setInt(5, internship.getInternshipId());
            ps.setInt(6, internship.getStudentId());

            int rowsAffected = ps.executeUpdate();
            success = rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Database error updating internship: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(ps);
            DBUtil.close(conn);
        }
        return success;
    }

    public boolean deleteInternship(int internshipId) {
        String sql = "DELETE FROM internships WHERE internship_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        boolean success = false;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, internshipId);

            int rowsAffected = ps.executeUpdate();
            success = rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Database error deleting internship: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(ps);
            DBUtil.close(conn);
        }
        return success;
    }
}
