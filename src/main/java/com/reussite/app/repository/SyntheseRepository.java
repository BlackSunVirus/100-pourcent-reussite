package com.reussite.app.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import com.reussite.app.model.Synthese;

public interface SyntheseRepository extends JpaRepository<Synthese, Long> {

    Optional<Synthese> findByDateSynthese(LocalDate date);

    boolean existsByDateSynthese(LocalDate date);

    List<Synthese> findByDateSyntheseBetweenOrderByDateSynthese(LocalDate debut, LocalDate fin);

    @Query("select s.dateSynthese from Synthese s order by s.dateSynthese")
    List<LocalDate> findDatesOrderByDateSynthese();
}
