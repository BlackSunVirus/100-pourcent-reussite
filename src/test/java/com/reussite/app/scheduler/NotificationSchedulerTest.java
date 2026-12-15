package com.reussite.app.scheduler;

import com.reussite.app.model.Etudiant;
import com.reussite.app.service.EtudiantService;
import com.reussite.app.service.RappelService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;

import static org.mockito.Mockito.*;

class NotificationSchedulerTest {

    private RappelService rappelService;
    private EtudiantService etudiantService;
    private Clock[] horloge;
    private NotificationScheduler scheduler;

    @BeforeEach
    void setUp() {
        rappelService = mock(RappelService.class);
        etudiantService = mock(EtudiantService.class);
        horloge = new Clock[]{ Clock.fixed(Instant.parse("2026-12-14T20:00:00Z"), ZoneId.of("Europe/Paris")) }; // 21:00 a Paris
        scheduler = new NotificationScheduler(rappelService, etudiantService, new Clock() {
            public ZoneId getZone() { return horloge[0].getZone(); }
            public Clock withZone(ZoneId zone) { return horloge[0].withZone(zone); }
            public Instant instant() { return horloge[0].instant(); }
        });
        when(etudiantService.courant()).thenReturn(new Etudiant("Camille", null, LocalTime.of(21, 0)));
        when(rappelService.envoyerSiBesoin()).thenReturn(RappelService.Resultat.ENVOYE);
    }

    @Test
    void sendsOneReminderPerDay() {
        scheduler.sendDailyReminders();
        scheduler.sendDailyReminders();
        verify(rappelService, times(1)).envoyerSiBesoin();
    }

    @Test
    void doesNotSendBeforeConfiguredTime() {
        when(etudiantService.courant()).thenReturn(new Etudiant("Camille", null, LocalTime.of(22, 0)));
        scheduler.sendDailyReminders();
        verify(rappelService, never()).envoyerSiBesoin();
    }

    @Test
    void sendsLaterIfReminderTimeIsAlreadyPassed() {
        when(etudiantService.courant()).thenReturn(new Etudiant("Camille", null, LocalTime.of(18, 0)));
        scheduler.sendDailyReminders();
        verify(rappelService, times(1)).envoyerSiBesoin();
    }

    @Test
    void retriesFiveMinutesAfterAFailure() {
        when(rappelService.envoyerSiBesoin()).thenThrow(new RuntimeException("réseau")).thenReturn(RappelService.Resultat.ENVOYE);
        scheduler.sendDailyReminders();
        scheduler.sendDailyReminders();
        horloge[0] = Clock.fixed(Instant.parse("2026-12-14T20:05:00Z"), ZoneId.of("Europe/Paris"));
        scheduler.sendDailyReminders();
        verify(rappelService, times(2)).envoyerSiBesoin();
    }
}
