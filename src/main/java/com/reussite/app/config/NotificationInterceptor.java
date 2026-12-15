package com.reussite.app.config;


import com.reussite.app.service.NotificationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class NotificationInterceptor implements HandlerInterceptor {

    private final NotificationService notificationService;

    /** Pose par "Passer pour l'instant" (OnboardingController) : on ne force plus la page de configuration. */
    public static final String COOKIE_PASSE = "notifications-passees";

    public NotificationInterceptor(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();

        // Autoriser l'accès à la page de configuration, aux ressources statiques et aux erreurs
        if (uri.startsWith("/setup-notifications") ||
                uri.startsWith("/css/") ||
                uri.startsWith("/js/") ||
                uri.startsWith("/images/") ||
                uri.startsWith("/uploads/") ||
                uri.startsWith("/webjars/") ||
                uri.startsWith("/error")) {
            return true;
        }

        // Si non configuré, proposer l'onboarding (sauf si l'utilisateur a cliqué sur "Passer pour l'instant")
        if (!notificationService.isConfigured() && !aPasse(request)) {
            response.sendRedirect("/setup-notifications");
            return false;
        }

        return true;
    }

    private static boolean aPasse(HttpServletRequest request) {
        if (request.getCookies() == null) return false;
        for (jakarta.servlet.http.Cookie c : request.getCookies()) {
            if (COOKIE_PASSE.equals(c.getName())) return true;
        }
        return false;
    }
}
