package org.delcom.ifs25020springbootpostin.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.delcom.ifs25020springbootpostin.domain.entity.Bahasa;
import org.delcom.ifs25020springbootpostin.domain.entity.Cerita;
import org.delcom.ifs25020springbootpostin.domain.entity.JenisPostingan;
import org.delcom.ifs25020springbootpostin.domain.entity.Nada;
import org.delcom.ifs25020springbootpostin.domain.exception.ValidationException;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class CeritaTest {

    private static final String ISI = "Baru selesai proyek Spring Boot bareng tim.";

    @Test
    void create_dataValid() {
        Cerita c = Cerita.create(5L, "lomba", "santai", "english", "  " + ISI + "  ", " /uploads/a.png ");

        assertNull(c.getId());
        assertEquals(5L, c.getUserId());
        assertEquals(JenisPostingan.LOMBA, c.getJenis());
        assertEquals(Nada.SANTAI, c.getNada());
        assertEquals(Bahasa.INGGRIS, c.getBahasa());
        assertEquals(ISI, c.getIsi());
        assertEquals("/uploads/a.png", c.getGambarPath());
        assertEquals(c.getDibuat(), c.getDiubah());
    }

    @Test
    void create_nilaiTidakDikenal_memakaiBawaan() {
        Cerita c = Cerita.create(1L, "apa", null, "", ISI, " ");

        assertEquals(JenisPostingan.PROYEK, c.getJenis());
        assertEquals(Nada.PROFESIONAL, c.getNada());
        assertEquals(Bahasa.INDONESIA, c.getBahasa());
        assertNull(c.getGambarPath());
    }

    @Test
    void create_tanpaPemilik_ditolak() {
        assertThrows(ValidationException.class, () -> Cerita.create(null, "Proyek", "Santai", "Indonesia", ISI, null));
    }

    @Test
    void create_isiKosongPendekAtauPanjang_ditolak() {
        assertThrows(ValidationException.class, () -> Cerita.create(1L, "Proyek", "Santai", "Indonesia", null, null));
        assertThrows(ValidationException.class, () -> Cerita.create(1L, "Proyek", "Santai", "Indonesia", "  ", null));
        assertThrows(ValidationException.class, () -> Cerita.create(1L, "Proyek", "Santai", "Indonesia", "pendek", null));
        assertThrows(ValidationException.class,
                () -> Cerita.create(1L, "Proyek", "Santai", "Indonesia", "x".repeat(1501), null));
    }

    @Test
    void restore_tanpaId_ditolak() {
        LocalDateTime t = LocalDateTime.now();
        assertThrows(ValidationException.class,
                () -> Cerita.restore(null, 1L, "Proyek", "Santai", "Indonesia", ISI, null, t, t));
    }

    @Test
    void restore_dan_withId() {
        LocalDateTime t = LocalDateTime.of(2026, 1, 2, 3, 4);
        Cerita c = Cerita.restore(4L, 1L, "Proyek", "Santai", "Indonesia", ISI, null, t, t.plusDays(1));

        assertEquals(4L, c.getId());
        assertEquals(t, c.getDibuat());
        assertEquals(t.plusDays(1), c.getDiubah());
        assertEquals(8L, c.withId(8L).getId());
    }

    @Test
    void ubah_menjagaIdPemilikDanWaktuDibuat() {
        LocalDateTime t = LocalDateTime.of(2026, 1, 2, 3, 4);
        Cerita c = Cerita.restore(4L, 1L, "Proyek", "Santai", "Indonesia", ISI, "/uploads/a.png", t, t);

        Cerita baru = c.ubah("Magang", "Inspiratif", "English", "Isi baru yang cukup panjang", null);

        assertEquals(4L, baru.getId());
        assertEquals(1L, baru.getUserId());
        assertEquals(t, baru.getDibuat());
        assertTrue(baru.getDiubah().isAfter(t));
        assertEquals(JenisPostingan.MAGANG, baru.getJenis());
        assertNull(baru.getGambarPath());
    }

    @Test
    void milik_membandingkanPemilik() {
        Cerita c = Cerita.create(7L, "Proyek", "Santai", "Indonesia", ISI, null);

        assertTrue(c.milik(7L));
        assertFalse(c.milik(8L));
    }

    @Test
    void ringkas_memotongCeritaPanjangDanMerapikanSpasi() {
        Cerita pendek = Cerita.create(1L, "Proyek", "Santai", "Indonesia", "Baris satu\n  baris   dua", null);
        assertEquals("Baris satu baris dua", pendek.getRingkas());

        Cerita panjang = Cerita.create(1L, "Proyek", "Santai", "Indonesia", "kata ".repeat(40), null);
        assertTrue(panjang.getRingkas().endsWith("…"));
        assertTrue(panjang.getRingkas().length() <= 60);
    }
}
