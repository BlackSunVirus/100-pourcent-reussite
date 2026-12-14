package com.reussite.app.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.reussite.app.model.Etudiant;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    /**
     * Application mono-utilisateur : le premier (et seul) étudiant.
     */
    Optional<Etudiant> findFirstByOrderByIdAsc();
}
