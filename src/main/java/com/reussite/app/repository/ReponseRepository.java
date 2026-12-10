package com.reussite.app.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.reussite.app.model.Reponse;
import com.reussite.app.model.ReponseId;
import com.reussite.app.model.Synthese;

public interface ReponseRepository extends JpaRepository<Reponse, ReponseId> {

    List<Reponse> findBySyntheseOrderByQuestionOrdreAsc(Synthese synthese);
}
