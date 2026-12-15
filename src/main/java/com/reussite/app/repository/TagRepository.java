package com.reussite.app.repository;

import com.reussite.app.model.Article;
import com.reussite.app.model.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {

    boolean existsByLibelleIgnoreCase(String libelle);

    Optional<Tag> findByLibelleIgnoreCase(String libelle);

    List<Tag> findAllByOrderByLibelleAsc();

    /// Move to articlerepo once its done
    List<Article> findByTagsLibelleIgnoreCaseOrderByDateCreationDesc(String libelle);
}