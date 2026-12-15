package com.reussite.app.config;


import com.reussite.app.service.NotificationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class NotificationInterceptor implements HandlerInterceptor {

    private final NotificationService notificationService;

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

        // Si non configuré, forcer l'onboarding
        if (!notificationService.isConfigured()) {
            response.sendRedirect("/setup-notifications");
            return false;
        }

        return true;
    }
}
