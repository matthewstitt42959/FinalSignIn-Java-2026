package com.finalsignin.backend;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

/** One row of the old SESSION_LOG table: a finished visit (sign-in to sign-out). */
public class SessionLogEntry {

    private int sessionId;
    private String uin;
    private String logTimeIn;
    private String logTimeOut;
    private int totalTime; // minutes, like TOTALTIME in the old table
    private String date;   // yyyy-MM-dd of the sign-in
    private boolean internet;
    private boolean printScan;
    private boolean msOffice;
    private boolean testing;
    private boolean studying;
    private String tutor = "";

    public SessionLogEntry() {
    }

    public int getSessionId() { return sessionId; }
    public void setSessionId(int sessionId) { this.sessionId = sessionId; }
    public String getUin() { return uin; }
    public void setUin(String uin) { this.uin = uin; }
    public String getLogTimeIn() { return logTimeIn; }
    public void setLogTimeIn(String logTimeIn) { this.logTimeIn = logTimeIn; }
    public String getLogTimeOut() { return logTimeOut; }
    public void setLogTimeOut(String logTimeOut) { this.logTimeOut = logTimeOut; }
    public int getTotalTime() { return totalTime; }
    public void setTotalTime(int totalTime) { this.totalTime = totalTime; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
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

    /** Comma separated list for the reports, e.g. "Internet, Studying". */
    @JsonIgnore
    public String getPurposes() {
        List<String> p = new ArrayList<>();
        if (internet) p.add("Internet");
        if (printScan) p.add("Printing/Scanning");
        if (msOffice) p.add("Office");
        if (testing) p.add("Testing");
        if (studying) p.add("Studying");
        if (!tutor.isEmpty()) p.add("Tutor");
        return String.join(", ", p);
    }
}
