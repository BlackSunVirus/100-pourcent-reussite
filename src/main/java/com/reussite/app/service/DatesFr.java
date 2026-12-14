package com.reussite.app.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Mise en forme des dates en français, comme dans la maquette.
 */
public final class DatesFr {

    private static final Locale FR = Locale.FRENCH;
    private static final DateTimeFormatter JOUR_LONG = DateTimeFormatter.ofPattern("EEEE d MMMM", FR);
    private static final DateTimeFormatter JOUR_NUM = DateTimeFormatter.ofPattern("EEEE d", FR);
    private static final DateTimeFormatter ABREGE = DateTimeFormatter.ofPattern("EEE d", FR);
    private static final DateTimeFormatter MOIS = DateTimeFormatter.ofPattern("MMMM", FR);

    private DatesFr() {
    }

    /**
     * "Jeudi 10 décembre"
     */
    public static String jourLong(LocalDate d) {
        return majuscule(JOUR_LONG.format(d));
    }

    /**
     * "jeudi 10"
     */
    public static String jourNumero(LocalDate d) {
        return JOUR_NUM.format(d);
    }

    /**
     * "mar. 8"
     */
    public static String abrege(LocalDate d) {
        return ABREGE.format(d);
    }

    /**
     * "Lun. 7"
     */
    public static String abregeMajuscule(LocalDate d) {
        return majuscule(abrege(d));
    }

    /**
     * "7 au 13 décembre" ou "29 décembre au 4 janvier"
     */
    public static String periode(LocalDate debut, LocalDate fin) {
        if (debut.getMonth() == fin.getMonth()) {
            return debut.getDayOfMonth() + " au " + fin.getDayOfMonth() + " " + MOIS.format(fin);
        }
        return debut.getDayOfMonth() + " " + MOIS.format(debut) + " au " + fin.getDayOfMonth() + " " + MOIS.format(fin);
    }

    private static String majuscule(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
