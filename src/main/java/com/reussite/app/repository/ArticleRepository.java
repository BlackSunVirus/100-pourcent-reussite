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

    /** Formulaire de modification : article + pièces jointes + tags. */
    @EntityGraph(attributePaths = {"piecesJointes", "tags"})
    Optional<Article> findWithPiecesJointesAndTagsById(Long id);

    /**
     * AJOUT (déplacée depuis TagRepository) : articles d'une catégorie.
     * Article n'a pas de date de création, donc tri par titre.
     */
    List<Article> findByTagsLibelleIgnoreCaseOrderByTitreAsc(String libelle);
}