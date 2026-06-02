package dao;

import model.Skill;
import utils.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SkillDAO {

    public boolean addSkill(Skill skill) {
        String sql = "INSERT INTO skills (student_id, skill_name, progress) VALUES (?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        boolean success = false;

        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, skill.getStudentId());
            ps.setString(2, skill.getSkillName());
            ps.setDouble(3, skill.getProgress());

            int rowsAffected = ps.executeUpdate();
            success = rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Database error adding skill: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(ps);
            DBUtil.close(conn);
        }
        return success;
    }

    public List<Skill> getSkillsByStudentId(int studentId) {
        List<Skill> skills = new ArrayList<>();
        String sql = "SELECT skill_id, student_id, skill_name, progress FROM skills WHERE student_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            rs = ps.executeQuery();

            while (rs.next()) {
                Skill skill = new Skill(
                    rs.getInt("skill_id"),
                    rs.getInt("student_id"),
                    rs.getString("skill_name"),
                    rs.getDouble("progress")
                );
                skills.add(skill);
            }
        } catch (SQLException e) {
            System.err.println("Database error retrieving skills: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(rs);
            DBUtil.close(ps);
            DBUtil.close(conn);
        }
        return skills;
    }

    public boolean updateSkill(Skill skill) {
        String sql = "UPDATE skills SET skill_name = ?, progress = ? WHERE skill_id = ? AND student_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        boolean success = false;

        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, skill.getSkillName());
            ps.setDouble(2, skill.getProgress());
            ps.setInt(3, skill.getSkillId());
            ps.setInt(4, skill.getStudentId());

            int rowsAffected = ps.executeUpdate();
            success = rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Database error updating skill: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(ps);
            DBUtil.close(conn);
        }
        return success;
    }
    
    public boolean deleteSkill(int skillId) {
        String sql = "DELETE FROM skills WHERE skill_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        boolean success = false;

        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, skillId);

            int rowsAffected = ps.executeUpdate();
            success = rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Database error deleting skill: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(ps);
            DBUtil.close(conn);
        }
        return success;
    }
}