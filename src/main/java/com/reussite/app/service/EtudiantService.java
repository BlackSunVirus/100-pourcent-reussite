package com.reussite.app.service;

import java.time.LocalTime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.reussite.app.model.Etudiant;
import com.reussite.app.repository.EtudiantRepository;

/**
 * Application mono-utilisateur, sans compte : l'étudiant est la seule ligne de la table.
 * Elle est créée au premier lancement avec journal.prenom et journal.heure-rappel (application.properties) ;
 * ensuite, prénom, email et heure se changent dans les Réglages (le fichier n'est plus relu).
 */
@Service
public class EtudiantService {

    public static final LocalTime HEURE_PAR_DEFAUT = LocalTime.of(21, 0);

    private final EtudiantRepository etudiants;
    private final String prenomInitial;
    private final LocalTime heureInitiale;

    public EtudiantService(EtudiantRepository etudiants,
                           @Value("${journal.prenom:Étudiant}") String prenomInitial,
                           @Value("${journal.heure-rappel:21:00}") LocalTime heureInitiale) {
        this.etudiants = etudiants;
        this.prenomInitial = prenomInitial;
        this.heureInitiale = heureInitiale;
    }

    @Transactional
    public Etudiant courant() {
        return etudiants.findFirstByOrderByIdAsc()
                .orElseGet(() -> etudiants.save(new Etudiant(prenomInitial, null, heureInitiale)));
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
