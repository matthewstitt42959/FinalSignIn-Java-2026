package com.finalsignin.admin;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.finalsignin.backend.SqlQuery;
import com.finalsignin.src.Session_Log;
import com.finalsignin.src.Tutor;
import com.finalsignin.web.WebSession;

import jakarta.servlet.http.HttpSession;

/**
 * Originally admin/SelectionPage_admin.java: the admin's main window (reports, add/remove tutor,
 * add/remove course, delete a student). Now the /admin page; the other admin windows are linked from it.
 */
@Controller
public class SelectionPage_admin {

    private final SqlQuery_admin admin;
    private final SqlQuery query;
    private final Tutor tutor;
    private final Session_Log sessionLog;

    public SelectionPage_admin(SqlQuery_admin admin, SqlQuery query, Tutor tutor, Session_Log sessionLog) {
        this.admin = admin;
        this.query = query;
        this.tutor = tutor;
        this.sessionLog = sessionLog;
    }

    @GetMapping("/admin")
    public String page(Model model) {
        model.addAttribute("users", admin.listUsers());
        model.addAttribute("tutors", tutor.getRecord());
        model.addAttribute("courses", query.getCourses());
        model.addAttribute("active", admin.listActive());
        return "admin/index";
    }

    @PostMapping("/admin/delete-user")
    public String deleteUser(@RequestParam String uin, HttpSession session, RedirectAttributes flash) {
        if (uin.equals(session.getAttribute(WebSession.UIN))) {
            flash.addFlashAttribute("error", "You cannot delete your own account.");
        } else if (admin.deleteUser(uin)) {
            flash.addFlashAttribute("message", "Deleted student " + uin + ".");
        } else {
            flash.addFlashAttribute("error", "No student with that UIN.");
        }
        return "redirect:/admin";
    }

    /** For a student who walked away without signing out: ends their visit and logs the time. */
    @PostMapping("/admin/sign-out-student")
    public String signOutStudent(@RequestParam String uin, RedirectAttributes flash) {
        sessionLog.signOut(uin);
        flash.addFlashAttribute("message", "Signed out student " + uin + ".");
        return "redirect:/admin";
    }

    /** Admin sign-out (admins never have a "visit", so this only ends the browser session). */
    @PostMapping("/admin/logout")
    public String logout(HttpSession session, RedirectAttributes flash) {
        session.invalidate();
        flash.addFlashAttribute("message", "Signed out.");
        return "redirect:/manual-login";
    }
}
