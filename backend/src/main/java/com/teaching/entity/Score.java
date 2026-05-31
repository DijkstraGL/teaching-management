package com.teaching.entity;

public class Score {
    private Integer id;
    private String student;
    private String course;
    private Integer score;
    private String semester;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getStudent() { return student; }
    public void setStudent(String student) { this.student = student; }
    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
}
