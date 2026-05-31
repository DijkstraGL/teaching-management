package com.teaching.entity;

public class Teacher {
    private Integer id;
    private String tno;
    private String name;
    private String title;
    private String course;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getTno() { return tno; }
    public void setTno(String tno) { this.tno = tno; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }
}
