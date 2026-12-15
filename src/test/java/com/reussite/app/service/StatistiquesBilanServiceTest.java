package com.reussite.app.service;

import com.reussite.app.dto.StatistiquesBilan;
import com.reussite.app.repository.SyntheseRepository;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StatistiquesBilanServiceTest {

    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 12, 15);

    @Test
    void countsCurrentAndBestStreakWhenTodayHasNotBeenAnsweredYet() {
        SyntheseRepository repository = mock(SyntheseRepository.class);
        when(repository.findDatesOrderByDateSynthese()).thenReturn(List.of(
                AUJOURDHUI.minusDays(5), AUJOURDHUI.minusDays(3), AUJOURDHUI.minusDays(2), AUJOURDHUI.minusDays(1)));
        StatistiquesBilanService service = new StatistiquesBilanService(repository, horloge());

        StatistiquesBilan result = service.calculer();

        assertThat(result.serieActuelle()).isEqualTo(3);
        assertThat(result.meilleureSerie()).isEqualTo(3);
        assertThat(result.totalBilans()).isEqualTo(4);
        assertThat(result.joursSemaine()).containsExactly(
                AUJOURDHUI.minusDays(6), AUJOURDHUI.minusDays(5), AUJOURDHUI.minusDays(4),
                AUJOURDHUI.minusDays(3), AUJOURDHUI.minusDays(2), AUJOURDHUI.minusDays(1), AUJOURDHUI);
        assertThat(result.joursAvecBilan()).containsExactlyInAnyOrder(
                AUJOURDHUI.minusDays(5), AUJOURDHUI.minusDays(3), AUJOURDHUI.minusDays(2), AUJOURDHUI.minusDays(1));
    }

    @Test
    void resetsCurrentStreakAfterAGapAndDoesNotCountFutureDates() {
        SyntheseRepository repository = mock(SyntheseRepository.class);
        when(repository.findDatesOrderByDateSynthese()).thenReturn(List.of(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 2), AUJOURDHUI,
                AUJOURDHUI.plusDays(1)));
        StatistiquesBilanService service = new StatistiquesBilanService(repository, horloge());

        StatistiquesBilan result = service.calculer();

        assertThat(result.serieActuelle()).isEqualTo(1);
        assertThat(result.meilleureSerie()).isEqualTo(2);
        assertThat(result.totalBilans()).isEqualTo(3);
        assertThat(result.joursAvecBilan()).contains(AUJOURDHUI).doesNotContain(AUJOURDHUI.plusDays(1));
    }

    private static Clock horloge() {
        return Clock.fixed(Instant.parse("2026-12-15T12:00:00Z"), ZoneOffset.UTC);
    }
}