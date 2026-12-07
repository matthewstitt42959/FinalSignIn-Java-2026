package com.finalsignin.src;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.finalsignin.backend.MagData;
import com.finalsignin.backend.SqlQuery;
import com.finalsignin.backend.SqlQuery.LoginResult;
import com.finalsignin.web.LoginThrottle;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Originally src/CardLogin.java (the card-swipe window). A USB card reader types the swipe into the
 * box and presses Enter; MagData reads the name and UIN out of it. Typing a plain UIN also works.
 */
@Controller
public class CardLogin {

    private final SqlQuery query;
    private final LoginFlow flow;
    private final LoginThrottle throttle;

    public CardLogin(SqlQuery query, LoginFlow flow, LoginThrottle throttle) {
        this.query = query;
        this.flow = flow;
        this.throttle = throttle;
    }

    @GetMapping("/card-login")
    public String form() {
        return "card-login";
    }

    @PostMapping("/card-login")
    public String submit(@RequestParam String card, HttpServletRequest request, Model model) {
        if (!throttle.allow(request.getRemoteAddr())) {
            model.addAttribute("error", "Too many attempts. Please wait a minute.");
            return "card-login";
        }
        String raw = card.trim();
        String uin;
        if (raw.startsWith("%")) {
            MagData mag = new MagData(raw);
            if (!mag.getIsValid()) {
                model.addAttribute("error", "The card could not be read. Please swipe again.");
                return "card-login";
            }
            uin = mag.getUIN();
        } else if (raw.matches("\\d{4,12}")) {
            uin = raw;
        } else {
            model.addAttribute("error", "Swipe your card, or type your UIN (numbers only).");
            return "card-login";
        }
        LoginResult result = query.CardVerification(uin);
        if (!result.isSuccess()) {
            model.addAttribute("error", "No student registered for that card.");
            model.addAttribute("offerRegister", true);
            return "card-login";
        }
        return flow.finish(result.getUser(), request);
    }
}
