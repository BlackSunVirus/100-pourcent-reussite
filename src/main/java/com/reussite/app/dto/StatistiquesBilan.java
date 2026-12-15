package com.reussite.app.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public record StatistiquesBilan(int serieActuelle, int meilleureSerie, long totalBilans,
                                List<LocalDate> joursSemaine, Set<LocalDate> joursAvecBilan) {
    public StatistiquesBilan {
        joursSemaine = List.copyOf(joursSemaine);
        joursAvecBilan = Set.copyOf(joursAvecBilan);
    }
}