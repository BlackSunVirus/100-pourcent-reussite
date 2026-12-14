package com.reussite.app.scheduler;

import com.reussite.app.model.Etudiant;
import com.reussite.app.model.Synthese;
import com.reussite.app.model.Tache;
import com.reussite.app.service.EtudiantService;
import com.reussite.app.service.NotificationService;
import com.reussite.app.service.SyntheseService;
import com.reussite.app.service.TacheService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;

class NotificationSchedulerTest {

    private NotificationService notificationService;
    private EtudiantService etudiantService;
    private SyntheseService syntheseService;
    private TacheService tacheService;
    private NotificationScheduler scheduler;

    @BeforeEach
    void setUp() {
        notificationService = mock(NotificationService.class);
        etudiantService = mock(EtudiantService.class);
        syntheseService = mock(SyntheseService.class);
        tacheService = mock(TacheService.class);
        Clock clock = Clock.fixed(Instant.parse("2026-12-14T20:00:00Z"), ZoneId.of("Europe/Paris"));
        scheduler = new NotificationScheduler(notificationService, etudiantService,
                syntheseService, tacheService, clock);

        when(notificationService.isConfigured()).thenReturn(true);
        when(etudiantService.courant()).thenReturn(new Etudiant("Camille", null, LocalTime.of(21, 0)));
        when(syntheseService.syntheseDu(LocalDate.of(2026, 12, 14))).thenReturn(Optional.empty());
        when(tacheService.aFaire()).thenReturn(List.of(mock(Tache.class)));
    }

    @Test
    void sendsOneReminderAtConfiguredTime() {
        scheduler.sendDailyReminders();
        scheduler.sendDailyReminders();

        verify(notificationService, times(1)).sendNotification(contains("1 tâche à réviser"));
    }

    @Test
    void doesNotSendBeforeConfiguredTime() {
        when(etudiantService.courant()).thenReturn(new Etudiant("Camille", null, LocalTime.of(22, 0)));

        scheduler.sendDailyReminders();

        verify(notificationService, never()).sendNotification(anyString());
    }

    @Test
    void doesNotSendIfTodaysSynthesisIsAlreadySaved() {
        when(syntheseService.syntheseDu(LocalDate.of(2026, 12, 14))).thenReturn(Optional.of(mock(Synthese.class)));

        scheduler.sendDailyReminders();

        verify(notificationService, never()).sendNotification(anyString());
    }
}
