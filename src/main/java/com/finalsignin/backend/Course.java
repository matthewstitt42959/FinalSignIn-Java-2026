package com.finalsignin.backend;

/** One row of the old WAIVERS table (COURSE, DESCRIPTION, TIME, FEE). */
public class Course {

    private String course;
    private String description;
    private String time;
    private double fee;

    public Course() {
    }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
    public double getFee() { return fee; }
    public void setFee(double fee) { this.fee = fee; }
}
