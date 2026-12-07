package com.finalsignin.backend;

/** One row of the old TUTOR table (TUTORNUM, F_NAME, L_NAME, USERNAME). */
public class TutorRecord {

    private int tutorNum;
    private String uin;
    private String fname;
    private String lname;
    private String username;

    public TutorRecord() {
    }

    public int getTutorNum() { return tutorNum; }
    public void setTutorNum(int tutorNum) { this.tutorNum = tutorNum; }
    public String getUin() { return uin; }
    public void setUin(String uin) { this.uin = uin; }
    public String getFname() { return fname; }
    public void setFname(String fname) { this.fname = fname; }
    public String getLname() { return lname; }
    public void setLname(String lname) { this.lname = lname; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    /** Same text the old combo box showed: "num fname lname". */
    public String display() {
        return tutorNum + " " + fname + " " + lname;
    }
}
