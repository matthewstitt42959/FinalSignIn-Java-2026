package com.finalsignin.src;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.finalsignin.backend.ActiveSession;
import com.finalsignin.backend.SessionLogEntry;
import com.finalsignin.backend.SqlQuery;
import com.finalsignin.backend.TutorRecord;

import jakarta.servlet.http.HttpSession;

/**
 * Originally src/SelectionPage.java: the page a student sees after signing in. Check what you are here
 * for (Internet, Printing/Scanning, Word/Excel/Access/PowerPoint, Testing, Studying, Tutor), pick a
 * tutor, see the course list (Course, Time, Fee), and sign out.
 */
@Controller
public class SelectionPage {

    private final SqlQuery query;
    private final Tutor tutor;
    private final Session_Log sessionLog;

    public SelectionPage(SqlQuery query, Tutor tutor, Session_Log sessionLog) {
        this.query = query;
        this.tutor = tutor;
        this.sessionLog = sessionLog;
    }

    @GetMapping("/selection")
    public String page(HttpSession session, Model model) {
        String uin = session.getAttribute("SESSION_UIN").toString();
        Optional<ActiveSession> active = query.getActive(uin);
        if (active.isEmpty()) {
            session.invalidate(); // signed out elsewhere (for example by an admin)
            return "redirect:/manual-login";
        }
        model.addAttribute("active", active.get());
        model.addAttribute("tutors", tutor.getRecord());
        model.addAttribute("courses", query.getCourses());
        return "selection";
    }

    @PostMapping("/selection")
    public String save(HttpSession session,
                       @RequestParam(defaultValue = "false") boolean internet,
                       @RequestParam(defaultValue = "false") boolean printScan,
                       @RequestParam(defaultValue = "false") boolean msOffice,
                       @RequestParam(defaultValue = "false") boolean testing,
                       @RequestParam(defaultValue = "false") boolean studying,
                       @RequestParam(required = false) Integer tutorNum,
                       RedirectAttributes flash) {
        String uin = session.getAttribute("SESSION_UIN").toString();
        String tutorName = "";
        if (tutorNum != null) {
            Optional<TutorRecord> t = tutor.selectTutor(tutorNum);
            if (t.isEmpty()) {
                flash.addFlashAttribute("error", "That tutor is not available.");
                return "redirect:/selection";
            }
            tutorName = t.get().getFname() + " " + t.get().getLname();
        }
        if (!query.selection(uin, internet, printScan, msOffice, testing, studying, tutorName)) {
            return "redirect:/manual-login";
        }
        flash.addFlashAttribute("message", "Saved. Have a good session!");
        return "redirect:/selection";
    }

    @PostMapping("/signout")
    public String signOut(HttpSession session, RedirectAttributes flash) {
        String uin = session.getAttribute("SESSION_UIN").toString();
        Optional<SessionLogEntry> entry = sessionLog.signOut(uin);
        session.invalidate();
        String text = entry.map(e -> "Signed out. Your visit was " + e.getTotalTime() + " minute(s).").orElse("Signed out.");
        flash.addFlashAttribute("message", text);
        return "redirect:/manual-login";
    }
}
