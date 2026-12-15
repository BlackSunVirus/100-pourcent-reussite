package com.reussite.app.repository;

import com.reussite.app.model.Article;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ArticleRepository extends JpaRepository<Article, Long> {

    /**
     * Liste des articles (sans les pièces jointes, chargées à la demande).
     */
    List<Article> findAllByOrderByTitreAsc();

    /** Articles du blog, avec leurs tags pour les cartes et le filtre. */
    @EntityGraph(attributePaths = "tags")
    List<Article> findAllByOrderByDateCreationDescIdDesc();

    /** Articles créés pendant une période, avec leurs tags pour l'affichage du calendrier. */
    @EntityGraph(attributePaths = "tags")
    List<Article> findByDateCreationBetweenOrderByDateCreationDescIdDesc(LocalDate debut, LocalDate fin);

    /** Articles associés à un tag, avec leurs tags pour l'affichage de la liste filtrée. */
    @EntityGraph(attributePaths = "tags")
    List<Article> findByTagsLibelleIgnoreCaseOrderByDateCreationDesc(String libelle);

    /** Page de détail : article + pièces jointes en une seule requête (évite le chargement paresseux). */
    @EntityGraph(attributePaths = {"tags", "piecesJointes"})
    Optional<Article> findWithPiecesJointesById(Long id);

    /** Articles dont on doit retirer le tag avant sa suppression. */
    @EntityGraph(attributePaths = "tags")
    List<Article> findByTags_Id(Long tagId);
}