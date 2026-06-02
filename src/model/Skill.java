package model;

public class Skill {
    private int skillId;        
    private int studentId;      
    private String skillName;   
    private double progress;   

    public Skill() {
    }

    public Skill(int skillId, int studentId, String skillName, double progress) {
        this.skillId = skillId;
        this.studentId = studentId;
        this.skillName = skillName;
        this.progress = progress;
    }

    public Skill(int studentId, String skillName, double progress) {
        this.studentId = studentId;
        this.skillName = skillName;
        this.progress = progress;
    }

    public int getSkillId() {
        return skillId;
    }

    public void setSkillId(int skillId) {
        this.skillId = skillId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public double getProgress() {
        return progress;
    }

    public void setProgress(double progress) {
        this.progress = progress;
    }

    @Override
    public String toString() {
        return "Skill{" +
               "skillId=" + skillId +
               ", studentId=" + studentId +
               ", skillName='" + skillName + '\'' +
               ", progress=" + progress +
               '}';
    }
}