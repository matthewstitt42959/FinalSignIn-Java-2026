package com.finalsignin.src;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.finalsignin.backend.SqlQuery;
import com.finalsignin.backend.SqlQuery.LoginResult;
import com.finalsignin.web.LoginThrottle;

import jakarta.servlet.http.HttpServletRequest;

/** Originally src/ManualLogin.java (the username / password window). Now the /manual-login page. */
@Controller
public class ManualLogin {

    private final SqlQuery query;
    private final LoginFlow flow;
    private final LoginThrottle throttle;

    public ManualLogin(SqlQuery query, LoginFlow flow, LoginThrottle throttle) {
        this.query = query;
        this.flow = flow;
        this.throttle = throttle;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/manual-login";
    }

    @GetMapping("/manual-login")
    public String form() {
        return "manual-login";
    }

    @PostMapping("/manual-login")
    public String submit(@RequestParam String username, @RequestParam String password,
                         HttpServletRequest request, Model model) {
        if (!throttle.allow(request.getRemoteAddr())) {
            model.addAttribute("error", "Too many attempts. Please wait a minute.");
            return "manual-login";
        }
        LoginResult result = query.ManualVerification(username.trim(), password);
        if (!result.isSuccess()) {
            // the old window asked: "No Student Registered. Would you like to Register?"
            model.addAttribute("error", "No student registered with that username and password.");
            model.addAttribute("offerRegister", true);
            return "manual-login";
        }
        return flow.finish(result.getUser(), request);
    }
}
