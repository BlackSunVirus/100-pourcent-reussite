package com.reussite.app.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.reussite.app.config.NotificationInterceptor;

import jakarta.servlet.http.HttpServletResponse;

/**
 * Bouton "Passer pour l'instant" de la page de premiere configuration des notifications.
 * Les notifications deviennent facultatives : on pourra les regler plus tard dans Reglages > Notifications.
 */
@Controller
public class OnboardingController {

    @GetMapping("/setup-notifications/passer")
    public String passer(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from(NotificationInterceptor.COOKIE_PASSE, "1")
                .path("/")
                .maxAge(60L * 60 * 24 * 365 * 5) // 5 ans
                .httpOnly(true)
                .sameSite("Lax")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return "redirect:/";
    }
}
