package com.finalsignin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.finalsignin.backend.SqlQuery;

@SpringBootTest(properties = "finalsignin.data-file=build/test-data/webflow-${random.uuid}.json")
@AutoConfigureMockMvc
class WebFlowTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    SqlQuery query;

    /** Opens a page (so the session gets a form token) and returns that session. */
    private MockHttpSession browser() throws Exception {
        MockHttpSession session = new MockHttpSession();
        mvc.perform(get("/manual-login").session(session)).andExpect(status().isOk());
        return session;
    }

    private static String token(MockHttpSession s) {
        return s.getAttribute("csrfToken").toString();
    }

    private MockHttpSession signIn(String username, String password) throws Exception {
        MockHttpSession s = browser();
        mvc.perform(post("/manual-login").session(s).param("_csrf", token(s)).param("username", username).param("password", password))
                .andExpect(status().is3xxRedirection());
        return s;
    }

    @Test
    void loginPageLoads() throws Exception {
        mvc.perform(get("/")).andExpect(redirectedUrl("/manual-login"));
        mvc.perform(get("/manual-login")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Sign in")));
        mvc.perform(get("/register")).andExpect(status().isOk());
        mvc.perform(get("/card-login")).andExpect(status().isOk());
    }

    @Test
    void formsWithoutTheTokenAreRefused() throws Exception {
        mvc.perform(post("/manual-login").param("username", "demo-student").param("password", "demo-student-pass"))
                .andExpect(status().isForbidden());
        MockHttpSession s = browser();
        mvc.perform(post("/manual-login").session(s).param("_csrf", "wrong").param("username", "demo-student").param("password", "demo-student-pass"))
                .andExpect(status().isForbidden());
    }

    @Test
    void wrongPasswordShowsTheRegisterOffer() throws Exception {
        MockHttpSession s = browser();
        mvc.perform(post("/manual-login").session(s).param("_csrf", token(s)).param("username", "demo-student").param("password", "nope"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("No student registered")));
    }

    @Test
    void studentVisitFromLoginToSignOut() throws Exception {
        MockHttpSession s = signIn("demo-student", "demo-student-pass");
        assertTrue(query.isFlaggedLoggedIn("1001"));

        mvc.perform(get("/selection").session(s)).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Welcome")));
        mvc.perform(post("/selection").session(s).param("_csrf", token(s)).param("internet", "true").param("studying", "true").param("tutorNum", "1"))
                .andExpect(redirectedUrl("/selection"));
        assertEquals("Jordan Lee", query.getActive("1001").orElseThrow().getTutor());
        assertTrue(query.getActive("1001").orElseThrow().isInternet());

        // a second sign-in while the first is open asks whether to log it off
        MockHttpSession second = browser();
        mvc.perform(post("/manual-login").session(second).param("_csrf", token(second)).param("username", "demo-student").param("password", "demo-student-pass"))
                .andExpect(redirectedUrl("/logoff-confirm"));
        mvc.perform(get("/logoff-confirm").session(second)).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Student is signed in")));
        mvc.perform(post("/logoff-confirm").session(second).param("_csrf", token(second)).param("choice", "no"))
                .andExpect(redirectedUrl("/manual-login"));
        assertTrue(query.isFlaggedLoggedIn("1001"));

        mvc.perform(post("/signout").session(s).param("_csrf", token(s))).andExpect(redirectedUrl("/manual-login"));
        assertTrue(!query.isFlaggedLoggedIn("1001"));
    }

    @Test
    void cardSwipeAndTypedUinBothSignIn() throws Exception {
        MockHttpSession s = browser();
        mvc.perform(post("/card-login").session(s).param("_csrf", token(s)).param("card", "%SAM STUDENT?;123456100100?"))
                .andExpect(redirectedUrl("/selection"));
        mvc.perform(post("/signout").session(s).param("_csrf", token(s))).andExpect(redirectedUrl("/manual-login"));

        MockHttpSession t = browser();
        mvc.perform(post("/card-login").session(t).param("_csrf", token(t)).param("card", "1002")).andExpect(redirectedUrl("/selection"));
        mvc.perform(post("/signout").session(t).param("_csrf", token(t)));

        // admins cannot sign in by card
        MockHttpSession a = browser();
        mvc.perform(post("/card-login").session(a).param("_csrf", token(a)).param("card", "0000"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("No student registered")));
    }

    @Test
    void registrationValidatesAndCreatesAnAccount() throws Exception {
        MockHttpSession s = browser();
        mvc.perform(post("/register").session(s).param("_csrf", token(s)).param("uin", "12").param("fname", "A").param("lname", "B")
                .param("username", "ab").param("password", "short").param("confirmPassword", "different")
                .param("email", "x").param("confirmEmail", "y"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("UIN must be")));

        mvc.perform(post("/register").session(s).param("_csrf", token(s)).param("uin", "7001").param("fname", "Ann").param("lname", "Lee")
                .param("username", "ann.lee").param("password", "a-good-password").param("confirmPassword", "a-good-password")
                .param("email", "ann@example.com").param("confirmEmail", "ann@example.com"))
                .andExpect(redirectedUrl("/manual-login"));
        assertTrue(query.ManualVerification("ann.lee", "a-good-password").isSuccess());
    }

    @Test
    void adminPagesAreOnlyForAdmins() throws Exception {
        mvc.perform(get("/admin")).andExpect(redirectedUrl("/manual-login"));
        MockHttpSession student = signIn("riley", "riley-demo-pass");
        mvc.perform(get("/admin").session(student)).andExpect(redirectedUrl("/manual-login"));
        mvc.perform(get("/admin/reports/pdf").session(student).param("type", "users")).andExpect(redirectedUrl("/manual-login"));
        mvc.perform(post("/signout").session(student).param("_csrf", token(student)));

        MockHttpSession admin = signIn("demo-admin", "demo-admin-pass");
        mvc.perform(get("/admin").session(admin)).andExpect(status().isOk());
        mvc.perform(get("/admin/add-tutor").session(admin)).andExpect(status().isOk());
        mvc.perform(get("/admin/add-course").session(admin)).andExpect(status().isOk());
        mvc.perform(get("/admin/reports").session(admin)).andExpect(status().isOk());
    }

    @Test
    void adminCanAddCoursesAndTutorsAndReadReports() throws Exception {
        MockHttpSession admin = signIn("demo-admin", "demo-admin-pass");
        mvc.perform(post("/admin/add-course").session(admin).param("_csrf", token(admin)).param("course", "BIO100")
                .param("description", "Intro Biology").param("time", "F 9:00").param("fee", "25"))
                .andExpect(redirectedUrl("/admin/add-course"));
        assertTrue(query.getCourses().stream().anyMatch(c -> c.getCourse().equals("BIO100") && c.getFee() == 25.0));

        mvc.perform(post("/admin/add-tutor").session(admin).param("_csrf", token(admin)).param("uin", "1002"))
                .andExpect(redirectedUrl("/admin/add-tutor"));
        assertEquals(2, query.findByUin("1002").orElseThrow().getAccess());

        // one finished visit so the usage report has a row
        MockHttpSession student = signIn("demo-student", "demo-student-pass");
        mvc.perform(post("/signout").session(student).param("_csrf", token(student)));

        String today = LocalDate.now().toString();
        mvc.perform(get("/admin/reports/log").session(admin).param("start", today).param("end", today))
                .andExpect(status().isOk());
        mvc.perform(get("/admin/reports/log").session(admin).param("start", today).param("end", "2000-01-01"))
                .andExpect(redirectedUrl("/admin/reports"));

        for (String type : new String[] { "sessions", "users" }) {
            MvcResult pdf = mvc.perform(get("/admin/reports/pdf").session(admin).param("type", type).param("start", today).param("end", today))
                    .andExpect(status().isOk()).andReturn();
            assertEquals("application/pdf", pdf.getResponse().getContentType());
            byte[] bytes = pdf.getResponse().getContentAsByteArray();
            assertTrue(bytes.length > 500, "PDF should not be empty");
            assertEquals("%PDF", new String(bytes, 0, 4, java.nio.charset.StandardCharsets.US_ASCII));
        }
    }
}
