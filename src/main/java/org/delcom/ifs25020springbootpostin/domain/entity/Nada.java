package org.delcom.ifs25020springbootpostin.domain.entity;

import java.util.List;
import java.util.Locale;

public final class Nada {

    public static final String PROFESIONAL = "Profesional";
    public static final String SANTAI = "Santai";
    public static final String INSPIRATIF = "Inspiratif";

    public static final List<String> ALL = List.of(PROFESIONAL, SANTAI, INSPIRATIF);

    private Nada() {
    }

    /** Mengembalikan nada yang resmi. Kalau tidak dikenal, pakai Profesional. */
    public static String normalize(String raw) {
        if (raw == null || raw.isBlank()) {
            return PROFESIONAL;
        }
        String text = raw.trim().toLowerCase(Locale.ROOT);
        for (String nada : ALL) {
            if (nada.toLowerCase(Locale.ROOT).equals(text)) {
                return nada;
            }
        }
        return PROFESIONAL;
    }
}
