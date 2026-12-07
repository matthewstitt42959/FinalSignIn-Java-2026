package com.finalsignin.admin;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.finalsignin.backend.ActiveSession;
import com.finalsignin.backend.Course;
import com.finalsignin.backend.DataStore;
import com.finalsignin.backend.JSON_Connect;
import com.finalsignin.backend.RegisteredUser;
import com.finalsignin.backend.SessionLogEntry;
import com.finalsignin.backend.TutorRecord;

/**
 * Originally admin/SqlQuery_admin.java: the queries only the admin windows used
 * (find a student, add a tutor or course, delete a student, read the log for reports).
 */
@Service
public class SqlQuery_admin {

    private final JSON_Connect connect;
    private final PasswordEncoder encoder;

    public SqlQuery_admin(JSON_Connect connect, PasswordEncoder encoder) {
        this.connect = connect;
        this.encoder = encoder;
    }

    public List<RegisteredUser> listUsers() {
        synchronized (connect) {
            List<RegisteredUser> users = new ArrayList<>(connect.connect().getUsers());
            users.sort(Comparator.comparing(RegisteredUser::getLname, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(RegisteredUser::getFname, String.CASE_INSENSITIVE_ORDER));
            return users;
        }
    }

    public List<ActiveSession> listActive() {
        synchronized (connect) {
            return new ArrayList<>(connect.connect().getSessionActive());
        }
    }

    /** DELETE FROM REGISTERED_USER_TABLE WHERE UIN = ? (also removes their tutor row and any open session) */
    public boolean deleteUser(String uin) {
        synchronized (connect) {
            DataStore db = connect.connect();
            boolean removed = db.getUsers().removeIf(u -> u.getUin().equals(uin));
            if (removed) {
                db.getTutors().removeIf(t -> uin.equals(t.getUin()));
                db.getSessionActive().removeIf(a -> a.getUin().equals(uin));
                connect.commit();
            }
            return removed;
        }
    }

    public enum TutorOutcome { ADDED_EXISTING_STUDENT, ADDED_NEW_USER, ALREADY_TUTOR }

    /**
     * The old Add_Tutor window said "Student Already exists. Click to add student as a Tutor".
     * If the UIN is already registered that student becomes a tutor; otherwise the new person is
     * registered first and then made a tutor.
     * @param newUser used only when the UIN is not registered yet
     */
    public TutorOutcome addTutor(String uin, RegisteredUser newUser, String plainPassword) {
        synchronized (connect) {
            DataStore db = connect.connect();
            Optional<RegisteredUser> existing = db.getUsers().stream().filter(u -> u.getUin().equals(uin)).findFirst();
            TutorOutcome outcome;
            RegisteredUser person;
            if (existing.isPresent()) {
                person = existing.get();
                if (db.getTutors().stream().anyMatch(t -> uin.equals(t.getUin()))) {
                    return TutorOutcome.ALREADY_TUTOR;
                }
                if (!person.isAdmin()) {
                    person.setAccess(RegisteredUser.ACCESS_TUTOR);
                }
                outcome = TutorOutcome.ADDED_EXISTING_STUDENT;
            } else {
                person = newUser;
                person.setAccess(RegisteredUser.ACCESS_TUTOR);
                person.setPassword(encoder.encode(plainPassword));
                db.getUsers().add(person);
                outcome = TutorOutcome.ADDED_NEW_USER;
            }
            TutorRecord t = new TutorRecord();
            t.setTutorNum(db.getNextTutorNum());
            db.setNextTutorNum(db.getNextTutorNum() + 1);
            t.setUin(person.getUin());
            t.setFname(person.getFname());
            t.setLname(person.getLname());
            t.setUsername(person.getUsername());
            db.getTutors().add(t);
            connect.commit();
            return outcome;
        }
    }

    /** "Select A Tutor to Remove From The Menu Below": the person stays a registered student. */
    public boolean removeTutor(int tutorNum) {
        synchronized (connect) {
            DataStore db = connect.connect();
            Optional<TutorRecord> t = db.getTutors().stream().filter(x -> x.getTutorNum() == tutorNum).findFirst();
            if (t.isEmpty()) {
                return false;
            }
            db.getTutors().remove(t.get());
            db.getUsers().stream().filter(u -> u.getUin().equals(t.get().getUin()) && u.getAccess() == RegisteredUser.ACCESS_TUTOR)
                    .forEach(u -> u.setAccess(RegisteredUser.ACCESS_STUDENT));
            connect.commit();
            return true;
        }
    }

    /** Returns false if a course with that name already exists. */
    public boolean addCourse(Course course) {
        synchronized (connect) {
            DataStore db = connect.connect();
            if (db.getCourses().stream().anyMatch(c -> c.getCourse().equalsIgnoreCase(course.getCourse()))) {
                return false;
            }
            db.getCourses().add(course);
            connect.commit();
            return true;
        }
    }

    public boolean removeCourse(String courseName) {
        synchronized (connect) {
            boolean removed = connect.connect().getCourses().removeIf(c -> c.getCourse().equals(courseName));
            if (removed) {
                connect.commit();
            }
            return removed;
        }
    }

    /** SELECT ... FROM SESSION_LOG for the usage report, limited to a date range (both ends included). */
    public List<SessionLogEntry> sessionLog(LocalDate start, LocalDate end) {
        synchronized (connect) {
            List<SessionLogEntry> rows = new ArrayList<>();
            for (SessionLogEntry e : connect.connect().getSessionLog()) {
                LocalDate d = LocalDate.parse(e.getDate());
                if (!d.isBefore(start) && !d.isAfter(end)) {
                    rows.add(e);
                }
            }
            rows.sort(Comparator.comparing(SessionLogEntry::getLogTimeIn));
            return rows;
        }
    }
}
