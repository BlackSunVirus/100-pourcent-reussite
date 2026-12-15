package com.reussite.app.service;

import com.reussite.app.dto.StatistiquesBilan;
import com.reussite.app.repository.SyntheseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
public class StatistiquesBilanService {

    private final SyntheseRepository syntheses;
    private final Clock horloge;

    public StatistiquesBilanService(SyntheseRepository syntheses, Clock horloge) {
        this.syntheses = syntheses;
        this.horloge = horloge;
    }

    @Transactional(readOnly = true)
    public StatistiquesBilan calculer() {
        LocalDate aujourdhui = LocalDate.now(horloge);
        TreeSet<LocalDate> dates = syntheses.findDatesOrderByDateSynthese().stream()
                .filter(date -> !date.isAfter(aujourdhui))
                .collect(Collectors.toCollection(TreeSet::new));

        LocalDate debutSerie = dates.contains(aujourdhui) ? aujourdhui : aujourdhui.minusDays(1);
        int serieActuelle = serieDepuis(dates, debutSerie);
        int meilleureSerie = meilleureSerie(dates);
        List<LocalDate> joursSemaine = IntStream.rangeClosed(0, 6)
                .mapToObj(decalage -> aujourdhui.minusDays(6L - decalage))
                .toList();
        Set<LocalDate> joursAvecBilan = joursSemaine.stream()
                .filter(dates::contains)
                .collect(Collectors.toSet());

        return new StatistiquesBilan(serieActuelle, meilleureSerie, dates.size(), joursSemaine, joursAvecBilan);
    }

    private static int serieDepuis(Set<LocalDate> dates, LocalDate debut) {
        int serie = 0;
        while (dates.contains(debut)) {
            serie++;
            debut = debut.minusDays(1);
        }
        return serie;
    }

    private static int meilleureSerie(Set<LocalDate> dates) {
        int meilleure = 0;
        int serie = 0;
        LocalDate precedente = null;
        for (LocalDate date : dates) {
            serie = precedente != null && date.equals(precedente.plusDays(1)) ? serie + 1 : 1;
            meilleure = Math.max(meilleure, serie);
            precedente = date;
        }
        return meilleure;
    }
}