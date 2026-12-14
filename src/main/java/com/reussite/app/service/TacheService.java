package com.reussite.app.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.reussite.app.model.Confiance;
import com.reussite.app.model.StatutTache;
import com.reussite.app.model.Synthese;
import com.reussite.app.model.Tache;
import com.reussite.app.repository.SyntheseRepository;
import com.reussite.app.repository.TacheRepository;

@Service
public class TacheService {

    private final TacheRepository taches;
    private final SyntheseRepository syntheses;

    public TacheService(TacheRepository taches, SyntheseRepository syntheses) {
        this.taches = taches;
        this.syntheses = syntheses;
    }

    /**
     * Tâches "à faire" ou "en cours".
     */
    @Transactional(readOnly = true)
    public List<Tache> aFaire() {
        return taches.findByStatutInOrderByDateCreationAscIdAsc(EnumSet.of(StatutTache.A_FAIRE, StatutTache.EN_COURS));
    }

    /**
     * Coche une tâche : statut "realisee", rangée sur le jour où elle a été faite.
     */
    @Transactional
    public void realiser(Long id, LocalDate jour) {
        taches.findById(id).ifPresent(t -> {
            if (t.getStatut().isOuverte()) t.realiser(jour);
        });
    }

    @Transactional(readOnly = true)
    public long realiseesCetteSemaine(LocalDate aujourdhui) {
        LocalDate lundi = lundi(aujourdhui);
        return taches.countByDateRealisationBetween(lundi, lundi.plusDays(6));
    }

    /**
     * Les sept jours (lundi à dimanche) de la semaine en cours, pour le bloc "Ma semaine".
     */
    @Transactional(readOnly = true)
    public List<JourSemaine> semaine(LocalDate aujourdhui) {
        LocalDate lundi = lundi(aujourdhui);
        LocalDate dimanche = lundi.plusDays(6);

        Map<LocalDate, List<Tache>> realisees = taches.findByDateRealisationBetweenOrderByIdAsc(lundi, dimanche).stream()
                .collect(Collectors.groupingBy(Tache::getDateRealisation));
        Map<LocalDate, List<Tache>> creees = taches.findByDateCreationBetweenOrderByIdAsc(lundi, dimanche).stream()
                .collect(Collectors.groupingBy(Tache::getDateCreation));
        Map<LocalDate, Confiance> confiances = new HashMap<>();
        for (Synthese s : syntheses.findByDateSyntheseBetweenOrderByDateSynthese(lundi, dimanche)) {
            Confiance c = s.getConfiance();
            if (c != null) confiances.put(s.getDateSynthese(), c);
        }

        List<JourSemaine> jours = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate d = lundi.plusDays(i);
            jours.add(new JourSemaine(d, DatesFr.abregeMajuscule(d),
                    realisees.getOrDefault(d, List.of()),
                    creees.getOrDefault(d, List.of()),
                    confiances.get(d),
                    d.equals(aujourdhui),
                    d.isAfter(aujourdhui)));
        }
        return jours;
    }

    public static LocalDate lundi(LocalDate jour) {
        return jour.with(DayOfWeek.MONDAY);
    }
}
