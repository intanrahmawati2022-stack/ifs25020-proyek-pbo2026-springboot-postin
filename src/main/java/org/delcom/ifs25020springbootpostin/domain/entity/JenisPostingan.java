package org.delcom.ifs25020springbootpostin.domain.entity;

import java.util.List;
import java.util.Locale;

public final class JenisPostingan {

    public static final String PROYEK = "Proyek";
    public static final String SERTIFIKAT = "Sertifikat";
    public static final String LOMBA = "Lomba";
    public static final String MAGANG = "Magang";
    public static final String SEMINAR = "Seminar";
    public static final String REFLEKSI = "Refleksi";

    public static final List<String> ALL =
            List.of(PROYEK, SERTIFIKAT, LOMBA, MAGANG, SEMINAR, REFLEKSI);

    private JenisPostingan() {
    }

    /** Mengembalikan jenis yang resmi. Kalau tidak dikenal, pakai Proyek. */
    public static String normalize(String raw) {
        if (raw == null || raw.isBlank()) {
            return PROYEK;
        }
        String text = raw.trim().toLowerCase(Locale.ROOT);
        for (String jenis : ALL) {
            if (jenis.toLowerCase(Locale.ROOT).equals(text)) {
                return jenis;
            }
        }
        return PROYEK;
    }
}
