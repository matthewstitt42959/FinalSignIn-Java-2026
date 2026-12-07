package com.finalsignin.backend;

import com.fasterxml.jackson.annotation.JsonIgnore;

/** One row of the old REGISTERED_USER_TABLE. */
public class RegisteredUser {

    public static final int ACCESS_STUDENT = 0;
    public static final int ACCESS_TUTOR = 2; // same value as "access" in Tutor.java
    public static final int ACCESS_ADMIN = 9; // same check as "if (access == 9)" in SqlQuery

    private String uin;
    private String fname;
    private String lname;
    private String username;
    private String password; // BCrypt hash, never plain text
    private String email;
    private int access;

    public RegisteredUser() {
    }

    public String getUin() { return uin; }
    public void setUin(String uin) { this.uin = uin; }
    public String getFname() { return fname; }
    public void setFname(String fname) { this.fname = fname; }
    public String getLname() { return lname; }
    public void setLname(String lname) { this.lname = lname; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public int getAccess() { return access; }
    public void setAccess(int access) { this.access = access; }

    @JsonIgnore
    public boolean isAdmin() {
        return access == ACCESS_ADMIN;
    }
}
