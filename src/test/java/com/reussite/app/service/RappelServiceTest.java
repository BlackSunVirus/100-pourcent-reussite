package com.reussite.app.service;

import com.reussite.app.model.Etudiant;
import com.reussite.app.model.Synthese;
import com.reussite.app.model.Tache;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class RappelServiceTest {

    private NotificationService notificationService;
    private SyntheseService syntheseService;
    private RappelService rappel;

    @BeforeEach
    void setUp() {
        notificationService = mock(NotificationService.class);
        EtudiantService etudiantService = mock(EtudiantService.class);
        syntheseService = mock(SyntheseService.class);
        TacheService tacheService = mock(TacheService.class);
        Clock clock = Clock.fixed(Instant.parse("2026-12-14T20:00:00Z"), ZoneId.of("Europe/Paris"));
        rappel = new RappelService(notificationService, etudiantService, syntheseService, tacheService, clock);

        when(notificationService.isConfigured()).thenReturn(true);
        when(etudiantService.courant()).thenReturn(new Etudiant("Camille", null, LocalTime.of(21, 0)));
        when(syntheseService.syntheseDu(LocalDate.of(2026, 12, 14))).thenReturn(Optional.empty());
        when(tacheService.aFaire()).thenReturn(List.of(mock(Tache.class)));
    }

    @Test
    void sendsReminder() {
        assertEquals(RappelService.Resultat.ENVOYE, rappel.envoyerSiBesoin());
        verify(notificationService).sendNotification(contains("1 tâche à réviser"));
    }

    @Test
    void doesNotSendIfTodaysSynthesisIsAlreadySaved() {
        when(syntheseService.syntheseDu(LocalDate.of(2026, 12, 14))).thenReturn(Optional.of(mock(Synthese.class)));
        assertEquals(RappelService.Resultat.BILAN_DEJA_REMPLI, rappel.envoyerSiBesoin());
        verify(notificationService, never()).sendNotification(anyString());
    }

    @Test
    void doesNotSendIfNoChannelConfigured() {
        when(notificationService.isConfigured()).thenReturn(false);
        assertEquals(RappelService.Resultat.NON_CONFIGURE, rappel.envoyerSiBesoin());
        verify(notificationService, never()).sendNotification(anyString());
    }
}
