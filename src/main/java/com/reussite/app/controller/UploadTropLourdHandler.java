package com.reussite.app.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.support.RequestContextUtils;

/**
 * Fichier trop lourd (au-delà de spring.servlet.multipart.*) : au lieu d'une page d'erreur du navigateur,
 * on revient sur le formulaire avec un message.
 */
@ControllerAdvice
public class UploadTropLourdHandler {

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String tropLourd(HttpServletRequest request) {
        RequestContextUtils.getOutputFlashMap(request).put("errorMessage",
                "Fichier trop lourd : 5 Mo max pour la photo, 20 Mo max par pièce jointe. Rien n'a été enregistré.");
        String retour = request.getHeader("Referer");
        return "redirect:" + (retour != null && retour.contains("/articles") ? retour : "/articles/nouveau");
    }
}
