package com.reussite.app.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.reussite.app.model.Question;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    /**
     * Questions posées ce soir, dans l'ordre choisi.
     */
    List<Question> findByActiveTrueOrderByOrdreAscIdAsc();

    /**
     * Toutes les questions, pour la page Réglages.
     */
    List<Question> findAllByOrderByOrdreAscIdAsc();
}
