package org.example.webfinalwork.config;

import jakarta.servlet.http.HttpSession;
import org.example.webfinalwork.service.UserSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class CsrfControllerAdvice {

    @Autowired
    private UserSessionService userSessionService;

    @ModelAttribute("_csrf")
    public String csrfToken(HttpSession session) {
        return userSessionService.getCsrfToken(session);
    }
}
