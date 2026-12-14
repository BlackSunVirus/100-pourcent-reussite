package com.reussite.app.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.reussite.app.model.Question;
import com.reussite.app.model.TypeQuestion;
import com.reussite.app.repository.QuestionRepository;

/**
 * Questions du bilan. Utilise par le formulaire (questions actives)
 * et prévu pour la page Réglages > Questions du bilan.
 * Règle 2 : une question n'est jamais modifiée ni supprimée, seulement désactivée.
 */
@Service
public class QuestionService {

    private final QuestionRepository questions;

    public QuestionService(QuestionRepository questions) {
        this.questions = questions;
    }

    /**
     * Questions posées ce soir, dans l'ordre.
     */
    @Transactional(readOnly = true)
    public List<Question> actives() {
        return questions.findByActiveTrueOrderByOrdreAscIdAsc();
    }

    /**
     * Toutes les questions (actives ou non), pour les Réglages.
     */
    @Transactional(readOnly = true)
    public List<Question> toutes() {
        return questions.findAllByOrderByOrdreAscIdAsc();
    }

    /**
     * Interrupteur "poser cette question chaque soir".
     */
    @Transactional
    public void activer(Long id, boolean active) {
        questions.findById(id).ifPresent(q -> q.setActive(active));
    }

    /**
     * "+ Ajouter une question" : ajoutée a la fin, active.
     */
    @Transactional
    public Question ajouter(String libelle, TypeQuestion type) {
        if (libelle == null || libelle.isBlank()) {
            throw new IllegalArgumentException("Le libellé de la question est obligatoire.");
        }
        if (type == TypeQuestion.TACHES && questions.findAll().stream().anyMatch(q -> q.getType() == TypeQuestion.TACHES)) {
            throw new IllegalArgumentException("Il ne peut y avoir qu'une question de type « Ajout de tâches ».");
        }
        int ordre = questions.findAll().stream().mapToInt(Question::getOrdre).max().orElse(0) + 1;
        return questions.save(new Question(libelle.strip(), type, ordre));
    }

    /**
     * Nouvel ordre : liste des ids dans l'ordre voulu.
     */
    @Transactional
    public void reordonner(List<Long> idsDansLOrdre) {
        for (int i = 0; i < idsDansLOrdre.size(); i++) {
            int ordre = i + 1;
            questions.findById(idsDansLOrdre.get(i)).ifPresent(q -> q.setOrdre(ordre));
        }
    }
}
