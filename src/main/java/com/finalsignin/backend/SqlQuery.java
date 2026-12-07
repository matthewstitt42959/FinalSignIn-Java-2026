package com.finalsignin.backend;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Originally backend/SqlQuery.java: every SELECT/INSERT/UPDATE for students and sessions.
 * Method names are kept (ManualVerification, CardVerification, isFlaggedLoggedIn, selection, insert).
 * The differences:
 *  - it reads and writes the JSON DataStore instead of running SQL through JDBC;
 *  - it returns a result instead of opening Swing windows (JOptionPane / new SelectionPage(...));
 *    the controllers in the src package decide which page comes next;
 *  - it holds no per-user fields, so one instance can serve many students at once.
 */
@Service
public class SqlQuery {

    public enum Result { SUCCESS, NOT_FOUND }

    /** What ManualVerification / CardVerification found. */
    public static class LoginResult {
        private final Result result;
        private final RegisteredUser user;

        public LoginResult(Result result, RegisteredUser user) {
            this.result = result;
            this.user = user;
        }

        public Result getResult() { return result; }
        public RegisteredUser getUser() { return user; }
        public boolean isSuccess() { return result == Result.SUCCESS; }
    }

    private final JSON_Connect connect;
    private final PasswordEncoder encoder;
    private final String dummyHash; // so a wrong username takes as long as a wrong password

    public SqlQuery(JSON_Connect connect, PasswordEncoder encoder) {
        this.connect = connect;
        this.encoder = encoder;
        this.dummyHash = encoder.encode("not-a-real-password");
    }

    /** SELECT * FROM REGISTERED_USER_TABLE WHERE USERNAME = ? AND PASSWORD = ? */
    public LoginResult ManualVerification(String user, String pass) {
        RegisteredUser found;
        synchronized (connect) {
            found = findByUsername(user).orElse(null);
        }
        boolean matches = encoder.matches(pass == null ? "" : pass, found == null ? dummyHash : found.getPassword());
        if (found != null && matches) {
            return new LoginResult(Result.SUCCESS, found);
        }
        return new LoginResult(Result.NOT_FOUND, null);
    }

    /**
     * SELECT * FROM REGISTERED_USER_TABLE WHERE UIN = ?
     * Changed on purpose: the original let a swiped card open the admin window too. A card number is
     * not a secret, so admins now always sign in with a password.
     */
    public LoginResult CardVerification(String uin) {
        synchronized (connect) {
            Optional<RegisteredUser> found = findByUin(uin);
            if (found.isPresent() && !found.get().isAdmin()) {
                return new LoginResult(Result.SUCCESS, found.get());
            }
        }
        return new LoginResult(Result.NOT_FOUND, null);
    }

    /** INSERT INTO REGISTERED_USER_TABLE ... Returns false if the UIN or username is taken. */
    public boolean insert(RegisteredUser newUser, String plainPassword) {
        synchronized (connect) {
            if (findByUin(newUser.getUin()).isPresent() || findByUsername(newUser.getUsername()).isPresent()) {
                return false;
            }
            newUser.setPassword(encoder.encode(plainPassword));
            connect.connect().getUsers().add(newUser);
            connect.commit();
            return true;
        }
    }

    /** Select * from SESSION_ACTIVE where UIN = ?  (true means the student is already signed in) */
    public boolean isFlaggedLoggedIn(String uin) {
        synchronized (connect) {
            return getActive(uin).isPresent();
        }
    }

    /**
     * The old SelectionPage ran one UPDATE SESSION_ACTIVE per checkbox (INTERNET, PRINTSCAN, MSOFFICE,
     * TESTING, STUDYING, TUTOR). This does them together.
     * @param tutor "fname lname" of the chosen tutor, or empty for none
     */
    public boolean selection(String uin, boolean internet, boolean printScan, boolean msOffice,
                             boolean testing, boolean studying, String tutor) {
        synchronized (connect) {
            Optional<ActiveSession> active = getActive(uin);
            if (active.isEmpty()) {
                return false;
            }
            ActiveSession a = active.get();
            a.setInternet(internet);
            a.setPrintScan(printScan);
            a.setMsOffice(msOffice);
            a.setTesting(testing);
            a.setStudying(studying);
            a.setTutor(tutor);
            connect.commit();
            return true;
        }
    }

    /** SELECT COURSE, DESCRIPTION, TIME, FEE FROM WAIVERS */
    public List<Course> getCourses() {
        synchronized (connect) {
            return new ArrayList<>(connect.connect().getCourses());
        }
    }

    public Optional<RegisteredUser> findByUin(String uin) {
        synchronized (connect) {
            return connect.connect().getUsers().stream().filter(u -> u.getUin().equals(uin)).findFirst();
        }
    }

    public Optional<RegisteredUser> findByUsername(String username) {
        synchronized (connect) {
            return connect.connect().getUsers().stream()
                    .filter(u -> u.getUsername().equalsIgnoreCase(username == null ? "" : username)).findFirst();
        }
    }

    public Optional<ActiveSession> getActive(String uin) {
        synchronized (connect) {
            return connect.connect().getSessionActive().stream().filter(a -> a.getUin().equals(uin)).findFirst();
        }
    }
}
