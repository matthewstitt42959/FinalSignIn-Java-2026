package com.finalsignin.backend;

import java.util.ArrayList;
import java.util.List;

/** Everything the app stores. This object is what gets written to the local JSON file. */
public class DataStore {

    private List<RegisteredUser> users = new ArrayList<>();
    private List<TutorRecord> tutors = new ArrayList<>();
    private List<Course> courses = new ArrayList<>();
    private List<ActiveSession> sessionActive = new ArrayList<>();
    private List<SessionLogEntry> sessionLog = new ArrayList<>();
    private int nextSessionId = 1;
    private int nextTutorNum = 1;

    public List<RegisteredUser> getUsers() { return users; }
    public void setUsers(List<RegisteredUser> users) { this.users = users; }
    public List<TutorRecord> getTutors() { return tutors; }
    public void setTutors(List<TutorRecord> tutors) { this.tutors = tutors; }
    public List<Course> getCourses() { return courses; }
    public void setCourses(List<Course> courses) { this.courses = courses; }
    public List<ActiveSession> getSessionActive() { return sessionActive; }
    public void setSessionActive(List<ActiveSession> sessionActive) { this.sessionActive = sessionActive; }
    public List<SessionLogEntry> getSessionLog() { return sessionLog; }
    public void setSessionLog(List<SessionLogEntry> sessionLog) { this.sessionLog = sessionLog; }
    public int getNextSessionId() { return nextSessionId; }
    public void setNextSessionId(int nextSessionId) { this.nextSessionId = nextSessionId; }
    public int getNextTutorNum() { return nextTutorNum; }
    public void setNextTutorNum(int nextTutorNum) { this.nextTutorNum = nextTutorNum; }
}
