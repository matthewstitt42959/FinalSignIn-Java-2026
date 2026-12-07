package com.finalsignin.src;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.finalsignin.backend.ActiveSession;
import com.finalsignin.backend.DataStore;
import com.finalsignin.backend.JSON_Connect;
import com.finalsignin.backend.SessionLogEntry;

/**
 * Originally src/Session_Log.java. Same three steps, same names:
 *   Login(uin)  - INSERT INTO SESSION_ACTIVE
 *   Logout(uin) - INSERT INTO SESSION_LOG (copy of the active row) and work out TOTALTIME
 *   Delete(uin) - DELETE FROM SESSION_ACTIVE
 */
@Component
public class Session_Log {

    private final JSON_Connect connect;
    private final Clock clock;

    public Session_Log(JSON_Connect connect, Clock clock) {
        this.connect = connect;
        this.clock = clock;
    }

    public void Login(String uin) {
        synchronized (connect) {
            DataStore db = connect.connect();
            boolean alreadyActive = db.getSessionActive().stream().anyMatch(a -> a.getUin().equals(uin));
            if (alreadyActive) {
                return;
            }
            ActiveSession a = new ActiveSession();
            a.setSessionId(db.getNextSessionId());
            db.setNextSessionId(db.getNextSessionId() + 1);
            a.setUin(uin);
            a.setLogTimeIn(now().toString());
            db.getSessionActive().add(a);
            connect.commit();
        }
    }

    /** Copies the active row into the log with the sign-out time and total minutes. */
    public Optional<SessionLogEntry> Logout(String uin) {
        synchronized (connect) {
            DataStore db = connect.connect();
            Optional<ActiveSession> active = db.getSessionActive().stream().filter(a -> a.getUin().equals(uin)).findFirst();
            if (active.isEmpty()) {
                return Optional.empty();
            }
            ActiveSession a = active.get();
            LocalDateTime in = LocalDateTime.parse(a.getLogTimeIn());
            LocalDateTime out = now();

            SessionLogEntry e = new SessionLogEntry();
            e.setSessionId(a.getSessionId());
            e.setUin(uin);
            e.setLogTimeIn(a.getLogTimeIn());
            e.setLogTimeOut(out.toString());
            e.setTotalTime((int) Math.max(0, Duration.between(in, out).toMinutes()));
            e.setDate(in.toLocalDate().toString());
            e.setInternet(a.isInternet());
            e.setPrintScan(a.isPrintScan());
            e.setMsOffice(a.isMsOffice());
            e.setTesting(a.isTesting());
            e.setStudying(a.isStudying());
            e.setTutor(a.getTutor());
            db.getSessionLog().add(e);
            connect.commit();
            return Optional.of(e);
        }
    }

    public void Delete(String uin) {
        synchronized (connect) {
            Iterator<ActiveSession> it = connect.connect().getSessionActive().iterator();
            boolean removed = false;
            while (it.hasNext()) {
                if (it.next().getUin().equals(uin)) {
                    it.remove();
                    removed = true;
                }
            }
            if (removed) {
                connect.commit();
            }
        }
    }

    /** Convenience for the sign-out button: Logout then Delete, like the old SelectionPage did. */
    public Optional<SessionLogEntry> signOut(String uin) {
        Optional<SessionLogEntry> entry = Logout(uin);
        Delete(uin);
        return entry;
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock).withNano(0);
    }
}
