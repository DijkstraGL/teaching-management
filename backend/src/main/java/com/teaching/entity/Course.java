package com.teaching.entity;

public class Course {
    private Integer id;
    private String cno;
    private String name;
    private String teacher;
    private Integer hours;
    private String time;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getCno() { return cno; }
    public void setCno(String cno) { this.cno = cno; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getTeacher() { return teacher; }
    public void setTeacher(String teacher) { this.teacher = teacher; }
    public Integer getHours() { return hours; }
    public void setHours(Integer hours) { this.hours = hours; }
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
}
