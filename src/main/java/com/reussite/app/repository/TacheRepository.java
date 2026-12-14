package com.reussite.app.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.reussite.app.model.StatutTache;
import com.reussite.app.model.Synthese;
import com.reussite.app.model.Tache;

public interface TacheRepository extends JpaRepository<Tache, Long> {

    List<Tache> findByStatutInOrderByDateCreationAscIdAsc(Collection<StatutTache> statuts);

    List<Tache> findBySyntheseOrderByIdAsc(Synthese synthese);

    List<Tache> findByDateCreationBetweenOrderByIdAsc(LocalDate debut, LocalDate fin);

    List<Tache> findByDateRealisationBetweenOrderByIdAsc(LocalDate debut, LocalDate fin);

    long countByDateRealisationBetween(LocalDate debut, LocalDate fin);
}
