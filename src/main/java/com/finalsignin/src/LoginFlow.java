package com.finalsignin.src;

import org.springframework.stereotype.Component;

import com.finalsignin.backend.RegisteredUser;
import com.finalsignin.backend.SqlQuery;
import com.finalsignin.web.WebSession;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * The "what happens after the student is found" part that SqlQuery.ManualVerification and
 * CardVerification used to do inline (isFlaggedLoggedIn(), Session_Log.Login(), then
 * new SelectionPage(UIN) or new SelectionPage_admin(UIN) depending on access == 9).
 */
@Component
public class LoginFlow {

    private final SqlQuery query;
    private final Session_Log sessionLog;

    public LoginFlow(SqlQuery query, Session_Log sessionLog) {
        this.query = query;
        this.sessionLog = sessionLog;
    }

    /** @return the view/redirect to show next */
    public String finish(RegisteredUser user, HttpServletRequest request) {
        HttpSession session = request.getSession(true);
        request.changeSessionId(); // new session id after login

        if (user.isAdmin()) {
            signIn(session, user);
            return "redirect:/admin";
        }
        if (query.isFlaggedLoggedIn(user.getUin())) {
            // "Student is Signed in. This action will log off the account?"
            session.setAttribute(WebSession.PENDING_LOGOFF, user.getUin());
            return "redirect:/logoff-confirm";
        }
        sessionLog.Login(user.getUin());
        signIn(session, user);
        return "redirect:/selection";
    }

    private void signIn(HttpSession session, RegisteredUser user) {
        session.setAttribute(WebSession.UIN, user.getUin());
        session.setAttribute(WebSession.ACCESS, user.getAccess());
        session.setAttribute(WebSession.NAME, user.getFname() + " " + user.getLname());
    }
}
