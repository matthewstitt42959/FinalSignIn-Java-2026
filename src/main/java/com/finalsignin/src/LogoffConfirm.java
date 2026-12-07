package com.finalsignin.src;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.finalsignin.web.WebSession;

import jakarta.servlet.http.HttpSession;

/** The old "Student is Signed in. This action will log off the account?" Yes/No dialog. */
@Controller
public class LogoffConfirm {

    private final Session_Log sessionLog;

    public LogoffConfirm(Session_Log sessionLog) {
        this.sessionLog = sessionLog;
    }

    @GetMapping("/logoff-confirm")
    public String form(HttpSession session) {
        return session.getAttribute(WebSession.PENDING_LOGOFF) == null ? "redirect:/manual-login" : "logoff-confirm";
    }

    @PostMapping("/logoff-confirm")
    public String answer(@RequestParam String choice, HttpSession session, RedirectAttributes flash) {
        Object uin = session.getAttribute(WebSession.PENDING_LOGOFF);
        session.removeAttribute(WebSession.PENDING_LOGOFF);
        if (uin != null && "yes".equals(choice)) {
            sessionLog.signOut(uin.toString());
            flash.addFlashAttribute("message", "The earlier session was signed out. You can sign in again now.");
        }
        return "redirect:/manual-login";
    }
}
