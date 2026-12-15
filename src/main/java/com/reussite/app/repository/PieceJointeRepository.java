package com.reussite.app.repository;

import com.reussite.app.model.PieceJointe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PieceJointeRepository extends JpaRepository<PieceJointe, Long> {

    List<PieceJointe> findByArticleIdOrderByNomFichierAsc(Long idArticle);

    /**
     * Pour le téléchargement / la suppression via /articles/{idArticle}/pieces-jointes/{id} :
     * vérifie que la pièce appartient bien à l'article de l'URL.
     */
    Optional<PieceJointe> findByIdAndArticleId(Long id, Long idArticle);
}