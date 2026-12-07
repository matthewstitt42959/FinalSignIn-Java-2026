package com.finalsignin.web;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.web.servlet.HandlerInterceptor;

import com.finalsignin.backend.RegisteredUser;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Two jobs that the Swing app never needed:
 *  1. every POST form must carry the hidden _csrf token that belongs to the visitor's session;
 *  2. /admin pages need an admin, /selection and /signout need a signed-in student.
 */
public class SessionGuard implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
        HttpSession session = req.getSession(false);

        if ("POST".equals(req.getMethod())) {
            Object expected = session == null ? null : session.getAttribute(WebSession.CSRF);
            String given = req.getParameter("_csrf");
            if (expected == null || given == null || !MessageDigest.isEqual(
                    expected.toString().getBytes(StandardCharsets.UTF_8), given.getBytes(StandardCharsets.UTF_8))) {
                res.sendError(HttpServletResponse.SC_FORBIDDEN, "This form expired. Go back, reload the page and try again.");
                return false;
            }
        }

        String path = req.getRequestURI();
        Object uin = session == null ? null : session.getAttribute(WebSession.UIN);
        Object access = session == null ? null : session.getAttribute(WebSession.ACCESS);
        boolean admin = uin != null && Integer.valueOf(RegisteredUser.ACCESS_ADMIN).equals(access);

        if (path.startsWith("/admin") && !admin) {
            res.sendRedirect("/manual-login");
            return false;
        }
        if ((path.equals("/selection") || path.equals("/signout")) && (uin == null || admin)) {
            res.sendRedirect("/manual-login");
            return false;
        }
        return true;
    }
}
