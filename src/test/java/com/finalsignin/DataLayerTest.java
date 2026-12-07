package com.finalsignin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.finalsignin.TestSupport.MutableClock;
import com.finalsignin.admin.SqlQuery_admin;
import com.finalsignin.backend.JSON_Connect;
import com.finalsignin.backend.RegisteredUser;
import com.finalsignin.backend.SessionLogEntry;
import com.finalsignin.backend.SqlQuery;
import com.finalsignin.src.Session_Log;

class DataLayerTest {

    @TempDir
    Path dir;

    JSON_Connect connect;
    SqlQuery query;
    SqlQuery_admin admin;
    MutableClock clock;
    Session_Log log;

    @BeforeEach
    void setUp() {
        connect = TestSupport.connect(dir);
        query = new SqlQuery(connect, TestSupport.ENCODER);
        admin = new SqlQuery_admin(connect, TestSupport.ENCODER);
        clock = new MutableClock("2026-12-07T15:00:00Z");
        log = new Session_Log(connect, clock);
    }

    @Test
    void firstRunCreatesTheJsonFileFromTheSeedAndHashesPasswords() throws Exception {
        assertTrue(query.findByUsername("demo-admin").isPresent());
        assertTrue(Files.exists(dir.resolve("data.json")));
        String stored = query.findByUsername("demo-admin").get().getPassword();
        assertTrue(stored.startsWith("$2"), "password should be a BCrypt hash");
        assertFalse(Files.readString(dir.resolve("data.json")).contains("demo-admin-pass"));
    }

    @Test
    void changesSurviveARestart() {
        RegisteredUser u = newUser("5001", "casey");
        assertTrue(query.insert(u, "a-good-password"));
        SqlQuery reopened = new SqlQuery(TestSupport.connect(dir), TestSupport.ENCODER);
        assertTrue(reopened.findByUin("5001").isPresent());
    }

    @Test
    void manualVerificationChecksTheHashedPassword() {
        assertTrue(query.ManualVerification("demo-student", "demo-student-pass").isSuccess());
        assertTrue(query.ManualVerification("DEMO-STUDENT", "demo-student-pass").isSuccess());
        assertFalse(query.ManualVerification("demo-student", "wrong").isSuccess());
        assertFalse(query.ManualVerification("nobody", "demo-student-pass").isSuccess());
        assertFalse(query.ManualVerification(null, null).isSuccess());
    }

    @Test
    void cardVerificationWorksForStudentsButNeverAdmins() {
        assertTrue(query.CardVerification("1001").isSuccess());
        assertFalse(query.CardVerification("0000").isSuccess());
        assertFalse(query.CardVerification("9999").isSuccess());
    }

    @Test
    void insertRejectsDuplicateUinOrUsername() {
        assertTrue(query.insert(newUser("5001", "casey"), "a-good-password"));
        assertFalse(query.insert(newUser("5001", "other"), "a-good-password"));
        assertFalse(query.insert(newUser("5002", "CASEY"), "a-good-password"));
    }

    @Test
    void visitFromSignInToSignOut() {
        assertFalse(query.isFlaggedLoggedIn("1001"));
        log.Login("1001");
        log.Login("1001"); // a second Login must not create a second row
        assertTrue(query.isFlaggedLoggedIn("1001"));
        assertEquals(1, admin.listActive().size());

        assertTrue(query.selection("1001", true, false, false, false, true, "Jordan Lee"));
        clock.plusMinutes(45);
        SessionLogEntry entry = log.signOut("1001").orElseThrow();

        assertEquals(45, entry.getTotalTime());
        assertEquals("2026-12-07", entry.getDate());
        assertEquals("Internet, Studying, Tutor", entry.getPurposes());
        assertEquals("Jordan Lee", entry.getTutor());
        assertFalse(query.isFlaggedLoggedIn("1001"));
        assertTrue(log.signOut("1001").isEmpty());
        assertFalse(query.selection("1001", true, true, true, true, true, ""));
    }

    @Test
    void sessionLogFiltersByDateInclusive() {
        log.Login("1001");
        clock.plusMinutes(10);
        log.signOut("1001");
        LocalDate day = LocalDate.parse("2026-12-07");
        assertEquals(1, admin.sessionLog(day, day).size());
        assertEquals(0, admin.sessionLog(day.plusDays(1), day.plusDays(2)).size());
    }

    @Test
    void addingTutorsAndCourses() {
        // existing student becomes a tutor
        assertEquals(SqlQuery_admin.TutorOutcome.ADDED_EXISTING_STUDENT, admin.addTutor("1002", null, null));
        assertEquals(RegisteredUser.ACCESS_TUTOR, query.findByUin("1002").orElseThrow().getAccess());
        assertEquals(SqlQuery_admin.TutorOutcome.ALREADY_TUTOR, admin.addTutor("1002", null, null));
        // brand new person
        assertEquals(SqlQuery_admin.TutorOutcome.ADDED_NEW_USER, admin.addTutor("5003", newUser("5003", "newtutor"), "a-good-password"));
        assertTrue(query.ManualVerification("newtutor", "a-good-password").isSuccess());
        // removing the tutor keeps the person registered
        int num = connect.connect().getTutors().stream().filter(t -> "1002".equals(t.getUin())).findFirst().orElseThrow().getTutorNum();
        assertTrue(admin.removeTutor(num));
        assertEquals(RegisteredUser.ACCESS_STUDENT, query.findByUin("1002").orElseThrow().getAccess());

        com.finalsignin.backend.Course c = new com.finalsignin.backend.Course();
        c.setCourse("BIO100");
        assertTrue(admin.addCourse(c));
        assertFalse(admin.addCourse(c));
        assertTrue(admin.removeCourse("BIO100"));
        assertFalse(admin.removeCourse("BIO100"));
    }

    @Test
    void deletingAUserRemovesTheirOpenSession() {
        log.Login("1002");
        assertTrue(admin.deleteUser("1002"));
        assertFalse(query.isFlaggedLoggedIn("1002"));
        assertFalse(admin.deleteUser("1002"));
        assertNotEquals(0, admin.listUsers().size());
    }

    private static RegisteredUser newUser(String uin, String username) {
        RegisteredUser u = new RegisteredUser();
        u.setUin(uin);
        u.setFname("Test");
        u.setLname("Person");
        u.setUsername(username);
        u.setEmail(username + "@example.com");
        return u;
    }
}
