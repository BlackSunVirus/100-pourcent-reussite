package com.reussite.app.repository;

import com.reussite.app.model.Article;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ArticleRepository extends JpaRepository<Article, Long> {

    /**
     * Liste des articles (sans les pièces jointes, chargées à la demande).
     */
    List<Article> findAllByOrderByTitreAsc();

    /**
     * Page de détail : article + pièces jointes en une seule requête (évite le chargement paresseux).
     */
    @EntityGraph(attributePaths = "piecesJointes")
    Optional<Article> findWithPiecesJointesById(Long id);

    /***
     * Liste les articles possédant un tag avec le libellé donné.
     */
    List<Article> findByTagsLibelleIgnoreCaseOrderByDateCreationDesc(String libelle);
}