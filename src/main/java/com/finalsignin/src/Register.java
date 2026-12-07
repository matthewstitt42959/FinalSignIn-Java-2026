package com.finalsignin.src;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.finalsignin.backend.SqlQuery;

/** Originally src/Register.java (UIN, names, username, password + confirm, e-mail + confirm). */
@Controller
public class Register {

    private final SqlQuery query;

    public Register(SqlQuery query) {
        this.query = query;
    }

    @GetMapping("/register")
    public String form(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String submit(@ModelAttribute("form") RegisterForm form, Model model, RedirectAttributes flash) {
        List<String> errors = form.validate();
        if (errors.isEmpty() && !query.insert(form.toUser(), form.getPassword())) {
            errors.add("That UIN or username is already registered.");
        }
        if (!errors.isEmpty()) {
            form.setPassword("");
            form.setConfirmPassword("");
            model.addAttribute("errors", errors);
            return "register";
        }
        flash.addFlashAttribute("message", "You are registered. Please sign in.");
        return "redirect:/manual-login";
    }
}
