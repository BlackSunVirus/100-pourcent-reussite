package com.reussite.app.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.reussite.app.dto.SyntheseForm;
import com.reussite.app.model.Question;
import com.reussite.app.model.Reponse;
import com.reussite.app.model.Synthese;
import com.reussite.app.model.Tache;
import com.reussite.app.model.TypeQuestion;
import com.reussite.app.repository.QuestionRepository;
import com.reussite.app.repository.SyntheseRepository;
import com.reussite.app.repository.TacheRepository;

@Service
public class SyntheseService {

    /**
     * Clé des erreurs qui ne concernent pas une question précise.
     */
    public static final Long ERREUR_GENERALE = 0L;

    private static final int TEXTE_MAX = 2000;
    private static final int TACHE_MAX = 200;
    private static final int DUREE_MAX_MINUTES = 24 * 60;

    private final SyntheseRepository syntheses;
    private final TacheRepository taches;
    private final QuestionRepository questionRepository;
    private final EtudiantService etudiantService;
    private final Clock horloge;

    public SyntheseService(SyntheseRepository syntheses, TacheRepository taches, QuestionRepository questionRepository,
                           EtudiantService etudiantService, Clock horloge) {
        this.syntheses = syntheses;
        this.taches = taches;
        this.questionRepository = questionRepository;
        this.etudiantService = etudiantService;
        this.horloge = horloge;
    }

    @Transactional(readOnly = true)
    public Optional<Synthese> syntheseDu(LocalDate date) {
        return syntheses.findByDateSynthese(date);
    }

    /**
     * Formulaire prérempli avec la synthèse du jour si elle existe déjà (pour la modifier).
     */
    @Transactional(readOnly = true)
    public SyntheseForm formulairePour(LocalDate date) {
        SyntheseForm form = new SyntheseForm();
        syntheses.findByDateSynthese(date).ifPresent(s -> {
            for (Reponse r : s.getReponses()) {
                form.getReponses().put(r.getQuestion().getId(), r.getContenu());
            }
            taches.findBySyntheseOrderByIdAsc(s).stream()
                    .filter(t -> t.getStatut().isOuverte())
                    .forEach(t -> form.getTaches().add(t.getLibelle()));
        });
        return form;
    }

    /**
     * Vérifie les réponses aux questions posées.
     *
     * @return message d'erreur par id de question (ERREUR_GENERALE pour le formulaire entier) ; vide si tout va bien
     */
    public Map<Long, String> verifier(SyntheseForm form, List<Question> questions) {
        Map<Long, String> erreurs = new LinkedHashMap<>();
        boolean auMoinsUneReponse = false;

        for (Question q : questions) {
            if (q.getType() == TypeQuestion.TACHES) {
                for (String t : form.getTaches()) {
                    String l = nettoyer(t);
                    if (l == null) continue;
                    auMoinsUneReponse = true;
                    if (l.length() > TACHE_MAX)
                        erreurs.put(q.getId(), "Une tâche fait " + TACHE_MAX + " caractères maximum.");
                }
                continue;
            }
            String valeur = nettoyer(form.getReponses().get(q.getId()));
            if (valeur == null) continue;
            auMoinsUneReponse = true;
            switch (q.getType()) {
                case TEXTE -> {
                    if (valeur.length() > TEXTE_MAX) erreurs.put(q.getId(), TEXTE_MAX + " caractères maximum.");
                }
                case ECHELLE -> {
                    Integer n = entier(valeur);
                    if (n == null || n < 1 || n > 5) erreurs.put(q.getId(), "Choisis un niveau entre 1 et 5.");
                }
                case DUREE -> {
                    Integer n = entier(valeur);
                    if (n == null || n < 0 || n > DUREE_MAX_MINUTES)
                        erreurs.put(q.getId(), "Indique un nombre de minutes entre 0 et " + DUREE_MAX_MINUTES + ".");
                }
                default -> {
                }
            }
        }
        if (!auMoinsUneReponse) {
            erreurs.put(ERREUR_GENERALE, "Réponds au moins à une question avant d’enregistrer ton bilan.");
        }
        return erreurs;
    }

    /**
     * Créé ou met à jour la synthèse du jour, à partir des questions actives.
     * - Règle 1 : une seule synthèse par jour.
     * - Règle 3 : une réponse (REPONDRE) par question active ; contenu null si elle est laissée vide.
     * Les réponses a des questions désactivées depuis ne sont pas touchées.
     * - Règle 4 : les tâches à reviser sont créées rattachées à cette synthèse. En modification,
     * les tâches encore ouvertes retirées du formulaire sont supprimées ; les autres ne bougent pas.
     */
    @Transactional
    public Synthese enregistrer(LocalDate date, SyntheseForm form) {
        List<Question> questions = questionRepository.findByActiveTrueOrderByOrdreAscIdAsc();
        LocalTime maintenant = LocalTime.now(horloge).truncatedTo(ChronoUnit.SECONDS);
        Synthese synthese = syntheses.findByDateSynthese(date)
                .orElseGet(() -> syntheses.save(new Synthese(etudiantService.courant(), date, maintenant)));
        synthese.setHeureValidation(maintenant);

        boolean questionTaches = false;
        for (Question q : questions) {
            if (q.getType() == TypeQuestion.TACHES) questionTaches = true;
            String contenu = q.getType() == TypeQuestion.TACHES ? null : nettoyer(form.getReponses().get(q.getId()));

            Optional<Reponse> existante = synthese.getReponses().stream()
                    .filter(r -> r.getQuestion().getId().equals(q.getId()))
                    .findFirst();
            if (existante.isPresent()) {
                existante.get().setContenu(contenu);
            } else {
                synthese.getReponses().add(new Reponse(synthese, q, contenu));
            }
        }

        if (questionTaches) {
            synchroniserTaches(synthese, form.getTaches());
        }
        return synthese;
    }

    private void synchroniserTaches(Synthese synthese, List<String> libelles) {
        Set<String> demandees = new LinkedHashSet<>();
        for (String libelle : libelles) {
            String l = nettoyer(libelle);
            if (l != null) demandees.add(l);
        }
        for (Tache existante : taches.findBySyntheseOrderByIdAsc(synthese)) {
            boolean gardee = demandees.remove(existante.getLibelle());
            if (!gardee && existante.getStatut().isOuverte()) {
                taches.delete(existante);
            }
        }
        for (String libelle : demandees) {
            taches.save(new Tache(synthese, libelle));
        }
    }

    /**
     * Nombre de soirs d'affilée avec une synthèse (on part d'aujourd'hui, ou d'hier si pas encore remplie).
     */
    @Transactional(readOnly = true)
    public int serieDeSoirs(LocalDate aujourdhui) {
        LocalDate jour = syntheses.existsByDateSynthese(aujourdhui) ? aujourdhui : aujourdhui.minusDays(1);
        int serie = 0;
        while (syntheses.existsByDateSynthese(jour)) {
            serie++;
            jour = jour.minusDays(1);
        }
        return serie;
    }

    private static String nettoyer(String s) {
        if (s == null) return null;
        String t = s.strip();
        return t.isEmpty() ? null : t;
    }

    private static Integer entier(String s) {
        try {
            return Integer.valueOf(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
