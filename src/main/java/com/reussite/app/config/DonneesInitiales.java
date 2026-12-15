package com.reussite.app.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.reussite.app.model.Question;
import com.reussite.app.model.TypeQuestion;
import com.reussite.app.repository.QuestionRepository;
import com.reussite.app.service.EtudiantService;

/**
 * Au démarrage : créé l'étudiant (mono-utilisateur) et les questions prédéfinies
 * de la maquette Réglages, si elles n'existent pas encore.
 */
@Component
@Order(1)
public class DonneesInitiales implements CommandLineRunner {

    private final QuestionRepository questions;
    private final EtudiantService etudiantService;

    public DonneesInitiales(QuestionRepository questions, EtudiantService etudiantService) {
        this.questions = questions;
        this.etudiantService = etudiantService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        etudiantService.courant();
        if (questions.count() == 0) creerQuestionsParDefaut();
        ajouterNoteDeLaJournee();
    }

    private void creerQuestionsParDefaut() {
        questions.save(new Question("Qu’est-ce que tu as fait aujourd’hui ?", TypeQuestion.TEXTE, 1));
        questions.save(new Question("Qu’est-ce que tu as réussi ?", TypeQuestion.TEXTE, 2));
        questions.save(new Question("Qu’est-ce que tu as trouvé dur ?", TypeQuestion.TEXTE, 3));
        questions.save(new Question("Qu’est-ce que tu aimerais réviser ?", TypeQuestion.TACHES, 4));
        questions.save(new Question("Tu te sens à l’aise avec les cours du jour ?", TypeQuestion.ECHELLE, 5));

        Question duree = new Question("Combien de temps as-tu révisé ?", TypeQuestion.DUREE, 6);
        duree.setActive(false); // désactivée par défaut, comme sur la page d'accueil de la maquette
        questions.save(duree);
    }

    /** Question « note de la journée » (barre de 1 à 5), ajoutée aussi aux bases déjà existantes. */
    private void ajouterNoteDeLaJournee() {
        boolean existe = questions.findAll().stream()
                .anyMatch(q -> NOTE_JOURNEE.equalsIgnoreCase(q.getLibelle()));
        if (!existe) questions.save(new Question(NOTE_JOURNEE, TypeQuestion.ECHELLE, 7));
    }

    private static final String NOTE_JOURNEE = "Quelle note donnes-tu à ta journée ?";
}
