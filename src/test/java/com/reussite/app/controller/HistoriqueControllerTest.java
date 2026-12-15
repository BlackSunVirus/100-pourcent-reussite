package com.reussite.app.controller;

import com.reussite.app.model.Etudiant;
import com.reussite.app.repository.SyntheseRepository;
import com.reussite.app.repository.TacheRepository;
import com.reussite.app.service.EtudiantService;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class HistoriqueControllerTest {

    @Test
    void exposesDemoArticleOnItsCreationDateInCalendarAndDayDetails() {
        SyntheseRepository syntheses = mock(SyntheseRepository.class);
        TacheRepository taches = mock(TacheRepository.class);
        EtudiantService etudiantService = mock(EtudiantService.class);
        Clock clock = Clock.fixed(Instant.parse("2026-12-15T12:00:00Z"), ZoneOffset.UTC);
        LocalDate today = LocalDate.now(clock);

        when(syntheses.findByDateSyntheseBetweenOrderByDateSynthese(any(), any())).thenReturn(List.of());
        when(syntheses.findByDateSynthese(any())).thenReturn(Optional.empty());
        when(taches.findByDateRealisationBetweenOrderByIdAsc(any(), any())).thenReturn(List.of());
        when(etudiantService.courant()).thenReturn(new Etudiant("Camille", null, LocalTime.of(21, 0)));

        HistoriqueController controller = new HistoriqueController(syntheses, taches, etudiantService, clock);
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.historique(null, null, model);

        assertThat(view).isEqualTo("historique");
        assertThat(((Set<?>) model.get("joursAvecArticle")).stream().anyMatch(today::equals)).isTrue();
        List<?> articlesDuJour = (List<?>) model.get("articlesDuJour");
        assertThat(articlesDuJour).hasSize(1);
        assertThat(((Map<?, ?>) articlesDuJour.get(0)).get("dateCreation")).isEqualTo(today);
    }
}