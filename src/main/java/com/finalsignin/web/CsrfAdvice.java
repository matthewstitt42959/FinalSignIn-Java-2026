package com.finalsignin.web;

import java.security.SecureRandom;
import java.util.Base64;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpSession;

/** Gives every page a csrfToken for its hidden form field (created once per browser session). */
@ControllerAdvice
public class CsrfAdvice {

    private static final SecureRandom RANDOM = new SecureRandom();

    @ModelAttribute("csrfToken")
    public String csrfToken(HttpSession session) {
        Object existing = session.getAttribute(WebSession.CSRF);
        if (existing != null) {
            return existing.toString();
        }
        byte[] bytes = new byte[24];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        session.setAttribute(WebSession.CSRF, token);
        return token;
    }

    @ModelAttribute("signedInName")
    public String signedInName(HttpSession session) {
        Object name = session.getAttribute(WebSession.NAME);
        return name == null ? null : name.toString();
    }
}
