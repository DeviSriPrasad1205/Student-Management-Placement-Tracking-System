package dao;

import model.Announcement;
import utils.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime; 
import java.util.ArrayList;
import java.util.List;

public class AnnouncementDAO {
    public boolean addAnnouncement(Announcement announcement) {
        String sql = "INSERT INTO announcements (title, message, publish_date, author_role) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        boolean success = false;

        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, announcement.getTitle());
            ps.setString(2, announcement.getMessage());
            ps.setTimestamp(3, Timestamp.valueOf(announcement.getPublishDate())); 
            ps.setString(4, announcement.getAuthorRole());

            int rowsAffected = ps.executeUpdate();
            success = rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Database error adding announcement: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(ps);
            DBUtil.close(conn);
        }
        return success;
    }

    public List<Announcement> getAllAnnouncements() {
        List<Announcement> announcements = new ArrayList<>();
        String sql = "SELECT announcement_id, title, message, publish_date, author_role FROM announcements ORDER BY publish_date DESC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();

            while (rs.next()) {
                Announcement announcement = new Announcement(
                    rs.getInt("announcement_id"),
                    rs.getString("title"),
                    rs.getString("message"),
                    rs.getTimestamp("publish_date").toLocalDateTime(), 
                    rs.getString("author_role")
                );
                announcements.add(announcement);
            }
        } catch (SQLException e) {
            System.err.println("Database error retrieving announcements: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(rs);
            DBUtil.close(ps);
            DBUtil.close(conn);
        }
        return announcements;
    }

    public boolean deleteAnnouncement(int announcementId) {
        String sql = "DELETE FROM announcements WHERE announcement_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        boolean success = false;

        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, announcementId);

            int rowsAffected = ps.executeUpdate();
            success = rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Database error deleting announcement: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(ps);
            DBUtil.close(conn);
        }
        return success;
    }
    
    public boolean updateAnnouncement(Announcement announcement) {
        String sql = "UPDATE announcements SET title = ?, message = ?, publish_date = ?, author_role = ? WHERE announcement_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        boolean success = false;

        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, announcement.getTitle());
            ps.setString(2, announcement.getMessage());
            ps.setTimestamp(3, Timestamp.valueOf(announcement.getPublishDate())); 
            ps.setString(4, announcement.getAuthorRole());
            ps.setInt(5, announcement.getAnnouncementId()); 

            int rowsAffected = ps.executeUpdate();
            success = rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Database error updating announcement: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(ps);
            DBUtil.close(conn);
        }
        return success;
    }
}