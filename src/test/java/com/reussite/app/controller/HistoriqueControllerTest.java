package com.reussite.app.controller;

import com.reussite.app.model.Article;
import com.reussite.app.model.Etudiant;
import com.reussite.app.model.Tag;
import com.reussite.app.dto.ArticleApercu;
import com.reussite.app.repository.ArticleRepository;
import com.reussite.app.repository.SyntheseRepository;
import com.reussite.app.repository.TacheRepository;
import com.reussite.app.service.ArticleContentSanitizer;
import com.reussite.app.service.EtudiantService;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class HistoriqueControllerTest {

    @Test
    void exposesDemoArticleOnItsCreationDateInCalendarAndDayDetails() {
        SyntheseRepository syntheses = mock(SyntheseRepository.class);
        TacheRepository taches = mock(TacheRepository.class);
        ArticleRepository articles = mock(ArticleRepository.class);
        EtudiantService etudiantService = mock(EtudiantService.class);
        Clock clock = Clock.fixed(Instant.parse("2026-12-15T12:00:00Z"), ZoneOffset.UTC);
        LocalDate today = LocalDate.now(clock);
        Article article = new Article("Une méthode simple pour mieux retenir ses cours");
        article.setDescription("<p>Revoir une notion <strong>chaque jour</strong>.</p><script>alert('x')</script>");
        article.setDateCreation(today);
        article.ajouterTag(new Tag("Révisions"));

        when(syntheses.findByDateSyntheseBetweenOrderByDateSynthese(any(), any())).thenReturn(List.of());
        when(syntheses.findByDateSynthese(any())).thenReturn(Optional.empty());
        when(taches.findByDateRealisationBetweenOrderByIdAsc(any(), any())).thenReturn(List.of());
        when(articles.findByDateCreationBetweenOrderByDateCreationDescIdDesc(any(), any())).thenReturn(List.of(article));
        when(etudiantService.courant()).thenReturn(new Etudiant("Camille", null, LocalTime.of(21, 0)));

        HistoriqueController controller = new HistoriqueController(syntheses, taches, articles,
                new ArticleContentSanitizer(), etudiantService, clock);
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.historique(null, null, model);

        assertThat(view).isEqualTo("historique");
        assertThat(model.get("joursAvecArticle")).isEqualTo(Set.of(today));
        assertThat(model.get("articlesDuJour")).isEqualTo(List.of(new ArticleApercu(article, "Revoir une notion chaque jour.")));
        assertThat(article.getTags()).extracting(Tag::getLibelle).containsExactly("Révisions");
        verify(articles).findByDateCreationBetweenOrderByDateCreationDescIdDesc(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));
    }

    @Test
    void doesNotShowAnArticleWhenRepositoryIsEmpty() {
        SyntheseRepository syntheses = mock(SyntheseRepository.class);
        TacheRepository taches = mock(TacheRepository.class);
        ArticleRepository articles = mock(ArticleRepository.class);
        EtudiantService etudiantService = mock(EtudiantService.class);
        Clock clock = Clock.fixed(Instant.parse("2026-12-15T12:00:00Z"), ZoneOffset.UTC);

        when(syntheses.findByDateSyntheseBetweenOrderByDateSynthese(any(), any())).thenReturn(List.of());
        when(syntheses.findByDateSynthese(any())).thenReturn(Optional.empty());
        when(taches.findByDateRealisationBetweenOrderByIdAsc(any(), any())).thenReturn(List.of());
        when(articles.findByDateCreationBetweenOrderByDateCreationDescIdDesc(any(), any())).thenReturn(List.of());
        when(etudiantService.courant()).thenReturn(new Etudiant("Camille", null, LocalTime.of(21, 0)));

        HistoriqueController controller = new HistoriqueController(syntheses, taches, articles,
                new ArticleContentSanitizer(), etudiantService, clock);
        ExtendedModelMap model = new ExtendedModelMap();

        controller.historique(null, null, model);

        assertThat(model.get("joursAvecArticle")).isEqualTo(Set.of());
        assertThat(model.get("articlesDuJour")).isEqualTo(List.of());
    }
}