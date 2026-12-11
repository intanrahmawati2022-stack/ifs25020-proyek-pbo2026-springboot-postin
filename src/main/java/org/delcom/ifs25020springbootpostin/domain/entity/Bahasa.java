package org.delcom.ifs25020springbootpostin.domain.entity;

import java.util.List;
import java.util.Locale;

public final class Bahasa {

    public static final String INDONESIA = "Indonesia";
    public static final String INGGRIS = "English";

    public static final List<String> ALL = List.of(INDONESIA, INGGRIS);

    private Bahasa() {
    }

    /** Mengembalikan bahasa yang resmi. Kalau tidak dikenal, pakai Indonesia. */
    public static String normalize(String raw) {
        if (raw == null || raw.isBlank()) {
            return INDONESIA;
        }
        String text = raw.trim().toLowerCase(Locale.ROOT);
        if (text.startsWith("en") || text.startsWith("ing")) {
            return INGGRIS;
        }
        return INDONESIA;
    }

    public static boolean isInggris(String bahasa) {
        return INGGRIS.equals(bahasa);
    }
}
