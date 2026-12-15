package com.reussite.app.service;

import com.reussite.app.model.Article;
import com.reussite.app.model.Tag;
import com.reussite.app.repository.ArticleRepository;
import com.reussite.app.repository.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class TagService {

    public static final int LIBELLE_MAX = 30;

    private final TagRepository tags;
    private final ArticleRepository articles;

    public TagService(TagRepository tags, ArticleRepository articles) {
        this.tags = tags;
        this.articles = articles;
    }

    @Transactional(readOnly = true)
    public List<Tag> tous() {
        return tags.findAllByOrderByLibelleAsc();
    }

    /**
     * Transforme les libellés saisis en tags : réutilise l'existant (sans tenir compte de la casse) ou le crée.
     */
    @Transactional
    public Set<Tag> resoudre(Collection<String> libelles) {
        Set<Tag> resultat = new LinkedHashSet<>();
        if (libelles == null) return resultat;
        for (String brut : libelles) {
            String l = nettoyer(brut);
            if (l == null) continue;
            resultat.add(tags.findByLibelleIgnoreCase(l)
                    .orElseGet(() -> tags.save(new Tag(l))));
        }
        return resultat;
    }

    @Transactional
    public Optional<Integer> supprimer(Long id) {
        Tag tag = tags.findById(id).orElse(null);
        if (tag == null) return Optional.empty();

        List<Article> articlesAssocies = articles.findByTags_Id(id);
        articlesAssocies.forEach(article -> article.retirerTag(tag));
        tags.delete(tag);
        return Optional.of(articlesAssocies.size());
    }

    /**
     * Erreur éventuelle sur la saisie, comme SyntheseService.verifier.
     */
    public Optional<String> verifier(Collection<String> libelles) {
        if (libelles == null) return Optional.empty();
        for (String brut : libelles) {
            String l = nettoyer(brut);
            if (l != null && l.length() > LIBELLE_MAX)
                return Optional.of("Un tag fait " + LIBELLE_MAX + " caractères maximum.");
        }
        return Optional.empty();
    }

    private static String nettoyer(String s) {
        if (s == null) return null;
        String t = s.strip().replaceAll("\\s+", " ");
        return t.isEmpty() ? null : t;
    }
}