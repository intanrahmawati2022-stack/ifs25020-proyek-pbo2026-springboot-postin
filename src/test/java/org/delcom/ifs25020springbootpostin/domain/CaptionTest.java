package org.delcom.ifs25020springbootpostin.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.delcom.ifs25020springbootpostin.domain.entity.Caption;
import org.delcom.ifs25020springbootpostin.domain.entity.CatatanKualitas;
import org.delcom.ifs25020springbootpostin.domain.exception.ValidationException;
import java.util.List;
import org.junit.jupiter.api.Test;

class CaptionTest {

    private static final String ISI_PAS = "Gagal build lima kali sebelum akhirnya hijau.\n\n"
            + "Minggu ini saya belajar CI/CD pertama kali bersama tim. Jenkins sempat gagal karena "
            + "konfigurasi database, lalu SonarQube menemukan beberapa kode yang perlu dirapikan. "
            + "Dari situ saya paham kenapa pengujian otomatis penting.\n\n"
            + "Pernah mengalami hal serupa?";

    @Test
    void create_tanpaCerita_ditolak() {
        assertThrows(ValidationException.class, () -> Caption.create(null, "A", "isi", ""));
    }

    @Test
    void create_isiKosong_ditolak() {
        assertThrows(ValidationException.class, () -> Caption.create(1L, "A", "  ", ""));
    }

    @Test
    void create_isiTerlaluPanjang_ditolak() {
        assertThrows(ValidationException.class, () -> Caption.create(1L, "A", "x".repeat(3001), ""));
    }

    @Test
    void create_labelKosong_diisiBawaan() {
        assertEquals("Versi", Caption.create(1L, " ", "isi", "").getLabel());
    }

    @Test
    void hashtag_dirapikanTanpaDuplikatDanMaksimalLima() {
        Caption c = Caption.create(1L, "A", "isi", "#Java, java Spring! #Boot #CI_CD #Vaadin #Lainnya");

        assertEquals("#Java #Spring #Boot #CI_CD #Vaadin", c.getHashtag());
        assertEquals(5, c.getDaftarHashtag().size());
    }

    @Test
    void hashtag_kosong_menghasilkanDaftarKosong() {
        assertTrue(Caption.create(1L, "A", "isi", null).getDaftarHashtag().isEmpty());
    }

    @Test
    void hook_barisPertamaYangTidakKosong() {
        assertEquals("Baris satu", Caption.create(1L, "A", "\n\nBaris satu\nBaris dua", "").getHook());
    }

    @Test
    void captionPendek_tidakTerpotong() {
        Caption c = Caption.create(1L, "A", "Caption pendek saja.", "");

        assertFalse(c.isTerpotong());
        assertEquals("Caption pendek saja.", c.bagianTerlihat());
        assertEquals("", c.bagianTersembunyi());
    }

    @Test
    void captionPanjang_dipotongDiBatasKata() {
        String isi = "kata ".repeat(100).trim();
        Caption c = Caption.create(1L, "A", isi, "");

        assertTrue(c.isTerpotong());
        assertTrue(c.bagianTerlihat().length() <= Caption.BATAS_LIHAT_SELENGKAPNYA);
        assertEquals(isi, c.bagianTerlihat() + c.bagianTersembunyi());
        assertTrue(c.bagianTerlihat().endsWith("kata"));
    }

    @Test
    void periksa_captionBaik_lolosSemua() {
        Caption c = Caption.create(1L, "A", ISI_PAS, "#MahasiswaIT #CICD #SpringBoot");

        List<CatatanKualitas> catatan = c.periksa();

        assertEquals(6, catatan.size());
        assertTrue(catatan.stream().allMatch(CatatanKualitas::baik));
        assertEquals(100, c.skor());
    }

    @Test
    void periksa_captionBermasalah_ditandai() {
        String buruk = "Sangat bangga bisa menyelesaikan proyek ini 🎉🎉🎉";
        Caption c = Caption.create(1L, "A", buruk, "");

        List<CatatanKualitas> catatan = c.periksa();

        assertFalse(cari(catatan, "Panjang").baik());
        assertFalse(cari(catatan, "Hashtag").baik());
        assertFalse(cari(catatan, "Emoji").baik());
        assertFalse(cari(catatan, "Klise").baik());
        assertFalse(cari(catatan, "Ajakan").baik());
        assertTrue(c.skor() < 50);
    }

    @Test
    void periksa_hookTerlaluPanjang_ditandai() {
        Caption c = Caption.create(1L, "A", "x".repeat(150) + "\n\nisi", "");

        assertFalse(cari(c.periksa(), "Hook").baik());
    }

    @Test
    void favorit_bisaDiubah() {
        Caption c = Caption.create(1L, "A", "isi", "");
        assertFalse(c.isFavorit());

        c.setFavorit(true);

        assertTrue(c.isFavorit());
    }

    private static CatatanKualitas cari(List<CatatanKualitas> daftar, String label) {
        return daftar.stream().filter(n -> n.label().equals(label)).findFirst().orElseThrow();
    }

    @Test
    void ubah_menjagaIdCeritaDanFavorit() {
        Caption lama = Caption.restore(9L, 3L, "Lama", "isi lama", "#A", true);

        Caption baru = lama.ubah("Baru", "isi baru", "#B #C");

        assertEquals(9L, baru.getId());
        assertEquals(3L, baru.getCeritaId());
        assertEquals("Baru", baru.getLabel());
        assertEquals("isi baru", baru.getIsi());
        assertEquals("#B #C", baru.getHashtag());
        assertTrue(baru.isFavorit());
    }
}
