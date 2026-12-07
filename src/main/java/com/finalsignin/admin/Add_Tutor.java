package com.finalsignin.admin;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.finalsignin.backend.SqlQuery;
import com.finalsignin.src.RegisterForm;
import com.finalsignin.src.Tutor;

/**
 * Originally admin/Add_Tutor.java. Type a UIN: if the student is already registered they are added as a
 * tutor ("Student Already exists. Click to add student as a Tutor"); otherwise fill in the rest and the
 * new person is registered as a tutor.
 */
@Controller
public class Add_Tutor {

    private final SqlQuery_admin admin;
    private final SqlQuery query;
    private final Tutor tutor;

    public Add_Tutor(SqlQuery_admin admin, SqlQuery query, Tutor tutor) {
        this.admin = admin;
        this.query = query;
        this.tutor = tutor;
    }

    @GetMapping("/admin/add-tutor")
    public String form(Model model) {
        model.addAttribute("form", new RegisterForm());
        model.addAttribute("tutors", tutor.getRecord());
        return "admin/add-tutor";
    }

    @PostMapping("/admin/add-tutor")
    public String add(@ModelAttribute("form") RegisterForm form, Model model, RedirectAttributes flash) {
        String uin = form.getUin().trim();
        if (!uin.matches("\\d{4,12}")) {
            return fail(model, form, List.of("UIN must be 4 to 12 digits."));
        }
        boolean registered = query.findByUin(uin).isPresent();
        if (!registered) {
            List<String> errors = form.validate();
            if (errors.isEmpty() && query.findByUsername(form.getUsername().trim()).isPresent()) {
                errors.add("That username is already taken.");
            }
            if (!errors.isEmpty()) {
                return fail(model, form, errors);
            }
        }
        SqlQuery_admin.TutorOutcome outcome = admin.addTutor(uin, registered ? null : form.toUser(), form.getPassword());
        switch (outcome) {
            case ALREADY_TUTOR -> flash.addFlashAttribute("error", "That student is already a tutor.");
            case ADDED_EXISTING_STUDENT -> flash.addFlashAttribute("message", "Existing student added as a tutor.");
            case ADDED_NEW_USER -> flash.addFlashAttribute("message", "New tutor registered and added.");
        }
        return "redirect:/admin/add-tutor";
    }

    @PostMapping("/admin/remove-tutor")
    public String remove(@RequestParam int tutorNum, RedirectAttributes flash) {
        if (admin.removeTutor(tutorNum)) {
            flash.addFlashAttribute("message", "Tutor removed. They stay registered as a student.");
        } else {
            flash.addFlashAttribute("error", "No such tutor.");
        }
        return "redirect:/admin/add-tutor";
    }

    private String fail(Model model, RegisterForm form, List<String> errors) {
        form.setPassword("");
        form.setConfirmPassword("");
        model.addAttribute("errors", errors);
        model.addAttribute("tutors", tutor.getRecord());
        return "admin/add-tutor";
    }
}
