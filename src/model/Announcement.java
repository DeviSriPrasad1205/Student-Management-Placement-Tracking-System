package model;

import java.time.LocalDateTime; 

public class Announcement {
    private int announcementId;     
    private String title;           
    private String message;        
    private LocalDateTime publishDate; 
    private String authorRole;     

    public Announcement() {
       
    }

    public Announcement(int announcementId, String title, String message, LocalDateTime publishDate, String authorRole) {
        this.announcementId = announcementId;
        this.title = title;
        this.message = message;
        this.publishDate = publishDate;
        this.authorRole = authorRole;
    }

    public Announcement(String title, String message, LocalDateTime publishDate, String authorRole) {
        this.title = title;
        this.message = message;
        this.publishDate = publishDate;
        this.authorRole = authorRole;
    }

    public int getAnnouncementId() {
        return announcementId;
    }

    public void setAnnouncementId(int announcementId) {
        this.announcementId = announcementId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getPublishDate() {
        return publishDate;
    }

    public void setPublishDate(LocalDateTime publishDate) {
        this.publishDate = publishDate;
    }

    public String getAuthorRole() {
        return authorRole;
    }

    public void setAuthorRole(String authorRole) {
        this.authorRole = authorRole;
    }

    @Override
    public String toString() {
        return "Announcement{" +
               "announcementId=" + announcementId +
               ", title='" + title + '\'' +
               ", publishDate=" + publishDate +
               ", authorRole='" + authorRole + '\'' +
               '}';
    }
}