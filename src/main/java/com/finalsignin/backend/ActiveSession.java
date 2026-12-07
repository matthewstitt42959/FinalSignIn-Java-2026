package com.finalsignin.backend;

/** One row of the old SESSION_ACTIVE table: a student who is signed in right now. */
public class ActiveSession {

    private int sessionId;
    private String uin;
    private String logTimeIn; // ISO local date-time
    private boolean internet;
    private boolean printScan;
    private boolean msOffice;
    private boolean testing;
    private boolean studying;
    private String tutor = ""; // "fname lname" or empty

    public ActiveSession() {
    }

    public int getSessionId() { return sessionId; }
    public void setSessionId(int sessionId) { this.sessionId = sessionId; }
    public String getUin() { return uin; }
    public void setUin(String uin) { this.uin = uin; }
    public String getLogTimeIn() { return logTimeIn; }
    public void setLogTimeIn(String logTimeIn) { this.logTimeIn = logTimeIn; }
    public boolean isInternet() { return internet; }
    public void setInternet(boolean internet) { this.internet = internet; }
    public boolean isPrintScan() { return printScan; }
    public void setPrintScan(boolean printScan) { this.printScan = printScan; }
    public boolean isMsOffice() { return msOffice; }
    public void setMsOffice(boolean msOffice) { this.msOffice = msOffice; }
    public boolean isTesting() { return testing; }
    public void setTesting(boolean testing) { this.testing = testing; }
    public boolean isStudying() { return studying; }
    public void setStudying(boolean studying) { this.studying = studying; }
    public String getTutor() { return tutor; }
    public void setTutor(String tutor) { this.tutor = tutor == null ? "" : tutor; }
}
