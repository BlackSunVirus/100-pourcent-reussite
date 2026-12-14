package com.reussite.app.service;

import java.time.LocalTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.reussite.app.model.Etudiant;
import com.reussite.app.repository.EtudiantRepository;

/**
 * Application mono-utilisateur, sans compte : l'étudiant est la seule ligne de la table.
 * Elle est créée au premier besoin ; prénom, email et heure se changent dans les Réglages.
 */
@Service
public class EtudiantService {

    public static final LocalTime HEURE_PAR_DEFAUT = LocalTime.of(21, 0);

    private final EtudiantRepository etudiants;

    public EtudiantService(EtudiantRepository etudiants) {
        this.etudiants = etudiants;
    }

    @Transactional
    public Etudiant courant() {
        return etudiants.findFirstByOrderByIdAsc()
                .orElseGet(() -> etudiants.save(new Etudiant("Étudiant", null, HEURE_PAR_DEFAUT)));
    }

    /**
     * Pour la page Réglages > Mon compte / Rappel du soir.
     */
    @Transactional
    public Etudiant modifier(String prenom, String email, LocalTime heureSynthese) {
        Etudiant e = courant();
        if (prenom != null && !prenom.isBlank()) e.setPrenom(prenom.strip());
        e.setEmail(email == null || email.isBlank() ? null : email.strip());
        if (heureSynthese != null) e.setHeureSynthese(heureSynthese);
        return e;
    }
}
